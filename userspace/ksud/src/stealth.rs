use const_format::concatcp;
use log::{info, warn};
use std::ffi::c_char;
use std::fs;
use std::path::Path;

use crate::{defs, feature_id::FeatureId, ksu_uapi, ksucalls, utils};

const STEALTH_CONFIG_PATH: &str = concatcp!(defs::WORKING_DIR, ".stealth_config.json");

fn make_cmd(op: u32) -> ksu_uapi::ksu_stealth_ctl_cmd {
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

    if let Some(flags) = json.get("flags").and_then(serde_json::Value::as_u64) {
        let mut cmd = make_cmd(ksu_uapi::KSU_STEALTH_OP_SET_FLAGS);
        cmd.flags = flags as u32;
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

    if let Some(uname) = json
        .get("unameRelease")
        .and_then(serde_json::Value::as_str)
    {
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
