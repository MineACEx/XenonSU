use const_format::concatcp;
use log::{info, warn};
use std::ffi::c_char;
use std::fs;
use std::os::unix::fs::PermissionsExt;
use std::path::Path;

use crate::{defs, feature_id::FeatureId, ksu_uapi, ksucalls, utils};

const STEALTH_CONFIG_PATH: &str = concatcp!(defs::WORKING_DIR, ".stealth_config.json");
const PROP_DEV_DIR: &str = "/dev/__properties__";
const PROP_SHADOW_DIR: &str = concatcp!(defs::WORKING_DIR, "stealth_props");

const PROP_AREA_MAGIC: u32 = 0x504f_5250;
const PROP_AREA_HEADER_SIZE: usize = 128;
const PROP_VALUE_MAX: usize = 92;

const SHADOW_OVERRIDES: &[(&str, &str)] = &[
    ("ro.boot.verifiedbootstate", "green"),
    ("ro.boot.vbmeta.device_state", "locked"),
    ("ro.boot.flash.locked", "1"),
    ("ro.boot.warranty_bit", "0"),
    ("ro.debuggable", "0"),
    ("ro.secure", "1"),
    ("ro.build.tags", "release-keys"),
    ("ro.build.type", "user"),
    ("sys.usb.state", "none"),
    ("sys.usb.config", "none"),
    ("persist.sys.usb.config", "none"),
    ("init.svc.adbd", "stopped"),
    ("service.adb.root", "0"),
];

const fn make_cmd(op: u32) -> ksu_uapi::ksu_stealth_ctl_cmd {
    ksu_uapi::ksu_stealth_ctl_cmd {
        op,
        flags: 0,
        uid: 0,
        count: 0,
        total: 0,
        extra: 0,
        data: 0,
        text: [0 as c_char; ksu_uapi::KSU_STEALTH_PATH_MAX as usize],
    }
}

fn fill_text(dst: &mut [c_char], value: &str) {
    dst.fill(0 as c_char);
    let max_len = dst.len().saturating_sub(1);
    for (slot, byte) in dst.iter_mut().take(max_len).zip(value.bytes()) {
        *slot = byte as c_char;
    }
}

fn read_u32_le(buf: &[u8], off: usize) -> Option<u32> {
    let slice = buf.get(off..off + 4)?;
    Some(u32::from_le_bytes([slice[0], slice[1], slice[2], slice[3]]))
}

fn read_cstr(buf: &[u8], off: usize, max_len: usize) -> Option<String> {
    let end = (off + max_len).min(buf.len());
    let slice = buf.get(off..end)?;
    let nul = slice.iter().position(|&b| b == 0).unwrap_or(slice.len());
    Some(String::from_utf8_lossy(&slice[..nul]).into_owned())
}

fn sanitize_prop_area_bytes(buf: &mut [u8]) -> usize {
    if buf.len() < PROP_AREA_HEADER_SIZE + 20 {
        return 0;
    }
    let Some(magic) = read_u32_le(buf, 8) else {
        return 0;
    };
    if magic != PROP_AREA_MAGIC {
        return 0;
    }

    let mut modified = 0usize;
    let mut stack: Vec<(usize, String)> = vec![(0usize, String::new())];
    let mut visited = 0usize;

    while let Some((bt_rel, prefix)) = stack.pop() {
        visited += 1;
        if visited > 4096 {
            break;
        }
        let bt_off = PROP_AREA_HEADER_SIZE + bt_rel;
        if bt_off + 20 > buf.len() {
            continue;
        }
        let Some(namelen) = read_u32_le(buf, bt_off) else {
            continue;
        };
        let Some(prop_off) = read_u32_le(buf, bt_off + 4) else {
            continue;
        };
        let Some(left) = read_u32_le(buf, bt_off + 8) else {
            continue;
        };
        let Some(right) = read_u32_le(buf, bt_off + 12) else {
            continue;
        };
        let Some(children) = read_u32_le(buf, bt_off + 16) else {
            continue;
        };

        let seg_len = (namelen as usize).min(256);
        let segment = if seg_len > 0 {
            read_cstr(buf, bt_off + 20, seg_len).unwrap_or_default()
        } else {
            String::new()
        };

        let full_name = if prefix.is_empty() {
            segment
        } else if segment.is_empty() {
            prefix.clone()
        } else {
            format!("{prefix}.{segment}")
        };

        if left != 0 {
            stack.push((left as usize, prefix.clone()));
        }
        if right != 0 {
            stack.push((right as usize, prefix));
        }
        if children != 0 {
            stack.push((children as usize, full_name.clone()));
        }

        // One combined condition: the property has a shadow override, its value slot fits,
        // and the serial is readable. Nesting these made clippy ask for a collapsible if.
        if prop_off != 0
            && !full_name.is_empty()
            && let Some(&(_, replacement)) =
                SHADOW_OVERRIDES.iter().find(|&&(key, _)| key == full_name)
        {
            let info_off = PROP_AREA_HEADER_SIZE + (prop_off as usize);
            if info_off + 4 + PROP_VALUE_MAX <= buf.len()
                && let Some(old_serial) = read_u32_le(buf, info_off)
            {
                let val_bytes = replacement.as_bytes();
                if val_bytes.len() < PROP_VALUE_MAX {
                    let new_serial = ((val_bytes.len() as u32) << 24) | (old_serial & 0x00ff_ffff);
                    buf[info_off..info_off + 4].copy_from_slice(&new_serial.to_le_bytes());
                    let dst = &mut buf[info_off + 4..info_off + 4 + PROP_VALUE_MAX];
                    dst.fill(0);
                    dst[..val_bytes.len()].copy_from_slice(val_bytes);
                    modified += 1;
                }
            }
        }
    }

    modified
}

/// Clones `/dev/__properties__` into `/data/adb/ksu/stealth_props` and sanitizes
/// sensitive bootloader/ADB/debug properties in-place for per-app shadow opens.
pub fn sync_property_shadow() {
    let shadow_dir = Path::new(PROP_SHADOW_DIR);
    if let Err(err) = fs::create_dir_all(shadow_dir) {
        warn!("stealth: failed to create {PROP_SHADOW_DIR}: {err}");
        return;
    }
    let _ = fs::set_permissions(shadow_dir, fs::Permissions::from_mode(0o755));

    let Ok(entries) = fs::read_dir(PROP_DEV_DIR) else {
        return;
    };

    let mut total_files = 0usize;
    let mut total_patched = 0usize;
    for entry in entries.flatten() {
        let src = entry.path();
        if !src.is_file() {
            continue;
        }
        let Some(name) = src.file_name() else {
            continue;
        };
        let Ok(mut bytes) = fs::read(&src) else {
            continue;
        };
        total_patched += sanitize_prop_area_bytes(&mut bytes);
        let dst = shadow_dir.join(name);
        if fs::write(&dst, &bytes).is_ok() {
            let _ = fs::set_permissions(&dst, fs::Permissions::from_mode(0o644));
            total_files += 1;
        }
    }
    info!(
        "stealth: synced {total_files} property shadow files ({total_patched} entries sanitized)"
    );
}

/// Loads persisted Xenon Stealth configuration after `boot_completed`.
/// Skips silently in safe mode or when running on a kernel without `KSU_FEATURE_STEALTH`.
pub fn on_boot_completed() {
    if utils::is_safe_mode() {
        warn!("stealth: safe mode active, skipping boot config load");
        return;
    }

    let Ok(state) = ksucalls::get_feature(FeatureId::Stealth as u32) else {
        return;
    };
    if !state.supported {
        return;
    }

    let path = Path::new(STEALTH_CONFIG_PATH);
    if !path.exists() {
        return;
    }

    let raw = match fs::read_to_string(path) {
        Ok(content) => content,
        Err(err) => {
            warn!("stealth: failed to read {STEALTH_CONFIG_PATH}: {err}");
            return;
        }
    };

    let Ok(json) = serde_json::from_str::<serde_json::Value>(&raw) else {
        warn!("stealth: invalid JSON in {STEALTH_CONFIG_PATH}");
        return;
    };

    let enabled = json
        .get("enabled")
        .and_then(serde_json::Value::as_bool)
        .unwrap_or(false);

    let flags = json
        .get("flags")
        .and_then(serde_json::Value::as_u64)
        .unwrap_or(0) as u32;

    if enabled && (flags & ksu_uapi::KSU_STEALTH_FLAG_PROP_SHADOW) != 0 {
        sync_property_shadow();
    }

    if json.get("flags").is_some() {
        let mut cmd = make_cmd(ksu_uapi::KSU_STEALTH_OP_SET_FLAGS);
        cmd.flags = flags;
        if let Err(err) = ksucalls::stealth_ctl(&mut cmd) {
            warn!("stealth: set flags failed: {err}");
        }
    }

    if let Some(uids) = json.get("uids").and_then(serde_json::Value::as_array) {
        let mut clear = make_cmd(ksu_uapi::KSU_STEALTH_OP_CLEAR_UIDS);
        let _ = ksucalls::stealth_ctl(&mut clear);
        for item in uids {
            if let Some(uid) = item.as_u64() {
                let mut cmd = make_cmd(ksu_uapi::KSU_STEALTH_OP_ADD_UID);
                cmd.uid = uid as u32;
                let _ = ksucalls::stealth_ctl(&mut cmd);
            }
        }
    }

    if let Some(paths) = json.get("paths").and_then(serde_json::Value::as_array) {
        let mut clear = make_cmd(ksu_uapi::KSU_STEALTH_OP_CLEAR_PATHS);
        let _ = ksucalls::stealth_ctl(&mut clear);
        for item in paths {
            if let Some(p) = item.as_str() {
                let mut cmd = make_cmd(ksu_uapi::KSU_STEALTH_OP_ADD_PATH);
                fill_text(&mut cmd.text, p);
                let _ = ksucalls::stealth_ctl(&mut cmd);
            }
        }
    }

    if let Some(uname) = json.get("unameRelease").and_then(serde_json::Value::as_str) {
        let mut cmd = make_cmd(ksu_uapi::KSU_STEALTH_OP_SET_UNAME);
        fill_text(&mut cmd.text, uname);
        let _ = ksucalls::stealth_ctl(&mut cmd);
    }

    if let Err(err) = ksucalls::set_feature(FeatureId::Stealth as u32, u64::from(enabled)) {
        warn!("stealth: failed to apply enabled={enabled}: {err}");
    } else {
        info!("stealth: loaded boot config (enabled={enabled})");
    }
}
