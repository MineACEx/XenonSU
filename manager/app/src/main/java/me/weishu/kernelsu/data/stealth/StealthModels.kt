package me.weishu.kernelsu.data.stealth

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.ui.util.getRootShell

object StealthFlags {
    const val BUILTIN_PATHS = 1 shl 0
    const val UNAME_SPOOF = 1 shl 1
    const val RADAR = 1 shl 2
    const val STATFS_SPOOF = 1 shl 3
    const val SOCKET_HIDE = 1 shl 4
    const val HIDE_MANAGER = 1 shl 5
    const val PROP_SHADOW = 1 shl 6
    const val DEFAULT = BUILTIN_PATHS or RADAR or STATFS_SPOOF or SOCKET_HIDE or HIDE_MANAGER
}

object StealthAction {
    const val PATH_BLOCKED = 1
    const val UNAME_SPOOFED = 2
    const val STATFS_SPOOFED = 3
    const val SOCKET_BLOCKED = 4
    const val MANAGER_BLOCKED = 5
    const val PROP_SHADOWED = 6
}

@Immutable
data class StealthRadarEvent(
    val seq: Long,
    val timestampNs: Long,
    val uid: Int,
    val pid: Int,
    val syscallNr: Int,
    val action: Int,
    val comm: String,
    val path: String,
) {
    val syscallName: String
        get() = when (syscallNr) {
            // arm64 generic Linux syscall numbers
            43 -> "statfs"
            44 -> "fstatfs"
            48 -> "faccessat"
            56 -> "openat"
            78 -> "readlinkat"
            79 -> "newfstatat"
            160 -> "uname"
            203 -> "connect"
            291 -> "statx"
            439 -> "faccessat2"
            // x86_64 Linux syscall numbers
            42 -> "connect"
            63 -> "uname"
            137 -> "statfs"
            138 -> "fstatfs"
            257 -> "openat"
            262 -> "newfstatat"
            267 -> "readlinkat"
            269 -> "faccessat"
            332 -> "statx"
            else -> "sys#$syscallNr"
        }

    companion object {
        fun parse(line: String): StealthRadarEvent? {
            val parts = line.split('\t')
            if (parts.size < 8) return null
            val seq = parts[0].toLongOrNull() ?: return null
            val ts = parts[1].toLongOrNull() ?: 0L
            val uid = parts[2].toIntOrNull() ?: return null
            val pid = parts[3].toIntOrNull() ?: 0
            val nr = parts[4].toIntOrNull() ?: 0
            val action = parts[5].toIntOrNull() ?: StealthAction.PATH_BLOCKED
            val comm = parts[6]
            val path = parts.subList(7, parts.size).joinToString("\t")
            return StealthRadarEvent(
                seq = seq,
                timestampNs = ts,
                uid = uid,
                pid = pid,
                syscallNr = nr,
                action = action,
                comm = comm,
                path = path,
            )
        }
    }
}

@Serializable
data class StealthPersistedConfig(
    val enabled: Boolean = false,
    val flags: Int = StealthFlags.DEFAULT,
    val uids: List<Int> = emptyList(),
    val paths: List<String> = emptyList(),
    val unameRelease: String = "",
)

@Immutable
data class StealthSnapshot(
    val supported: Boolean = false,
    val enabled: Boolean = false,
    val flags: Int = StealthFlags.DEFAULT,
    val totalBlocked: Int = 0,
    val unameRelease: String = "",
    val targetUids: List<Int> = emptyList(),
    val customPaths: List<String> = emptyList(),
    val radarEvents: List<StealthRadarEvent> = emptyList(),
)

object StealthPathValidator {
    private val forbidden = setOf(
        "/",
        "/system",
        "/system/bin",
        "/system/lib",
        "/system/lib64",
        "/vendor",
        "/product",
        "/apex",
        "/data",
        "/data/data",
        "/data/user",
        "/data/app",
        "/proc",
        "/dev",
        "/sys",
        "/etc",
        "/mnt",
        "/storage",
        "/sdcard",
    )

    fun normalize(raw: String): String {
        val trimmed = raw.trim()
        return if (trimmed.length > 1) trimmed.trimEnd('/') else trimmed
    }

    fun isValid(raw: String): Boolean {
        val path = normalize(raw)
        if (!path.startsWith('/')) return false
        if (path.length < 2 || path.length >= 128) return false
        if (path in forbidden) return false
        return true
    }
}

object StealthRepository {
    private const val CONFIG_FILE = "/data/adb/ksu/.stealth_config.json"
    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    fun readSnapshot(): StealthSnapshot {
        val supported = runCatching { Natives.isStealthSupported() }.getOrDefault(false)
        if (!supported) {
            return StealthSnapshot(supported = false)
        }
        val enabled = runCatching { Natives.isStealthEnabled() }.getOrDefault(false)
        val flags = runCatching { Natives.stealthGetFlags() }.getOrDefault(StealthFlags.DEFAULT)
        val totalBlocked = runCatching { Natives.stealthGetTotalBlocked() }.getOrDefault(0)
        val uname = runCatching { Natives.stealthGetUname() }.getOrDefault("")
        val uids = runCatching { Natives.stealthListUids().toList() }.getOrDefault(emptyList())
        val paths = runCatching { Natives.stealthListPaths().toList() }.getOrDefault(emptyList())
        val radar = runCatching {
            Natives.stealthReadRadar().mapNotNull(StealthRadarEvent::parse)
        }.getOrDefault(emptyList())

        return StealthSnapshot(
            supported = true,
            enabled = enabled,
            flags = flags,
            totalBlocked = totalBlocked,
            unameRelease = uname,
            targetUids = uids.sorted(),
            customPaths = paths.sorted(),
            radarEvents = radar,
        )
    }

    fun persistCurrentConfig(snapshot: StealthSnapshot) {
        if (!snapshot.supported) return
        val cfg = StealthPersistedConfig(
            enabled = snapshot.enabled,
            flags = snapshot.flags,
            uids = snapshot.targetUids,
            paths = snapshot.customPaths,
            unameRelease = snapshot.unameRelease,
        )
        val encoded = json.encodeToString(cfg)
        val escaped = encoded.replace("'", "'\"'\"'")
        runCatching {
            val shell = getRootShell()
            shell.newJob()
                .add("mkdir -p /data/adb/ksu && printf '%s\n' '$escaped' > $CONFIG_FILE && chmod 600 $CONFIG_FILE")
                .exec()
        }
    }

    fun setEnabled(enabled: Boolean): Boolean =
        runCatching { Natives.setStealthEnabled(enabled) }.getOrDefault(false)

    fun setFlags(flags: Int): Boolean =
        runCatching { Natives.stealthSetFlags(flags) }.getOrDefault(false)

    fun setUname(release: String): Boolean =
        runCatching { Natives.stealthSetUname(release.trim()) }.getOrDefault(false)

    fun addUid(uid: Int): Boolean =
        runCatching { Natives.stealthAddUid(uid) }.getOrDefault(false)

    fun removeUid(uid: Int): Boolean =
        runCatching { Natives.stealthDelUid(uid) }.getOrDefault(false)

    fun addPath(path: String): Boolean {
        val norm = StealthPathValidator.normalize(path)
        if (!StealthPathValidator.isValid(norm)) return false
        return runCatching { Natives.stealthAddPath(norm) }.getOrDefault(false)
    }

    fun removePath(path: String): Boolean =
        runCatching { Natives.stealthDelPath(path) }.getOrDefault(false)

    fun clearRadar(): Boolean =
        runCatching { Natives.stealthClearRadar() }.getOrDefault(false)

    /**
     * Clones `/dev/__properties__` into `/data/adb/ksu/stealth_props` and sanitizes
     * bootloader/ADB/debug properties in Bionic `prop_area` files so per-app shadow
     * opens take effect immediately without requiring a reboot.
     */
    fun syncPropertyShadow(cacheDir: java.io.File): Int {
        val workDir = java.io.File(cacheDir, "stealth_props_stage")
        return runCatching {
            workDir.deleteRecursively()
            workDir.mkdirs()
            val shell = getRootShell()
            shell.newJob()
                .add("cp -a /dev/__properties__/. '${workDir.absolutePath}/' 2>/dev/null || true")
                .add("chmod -R 644 '${workDir.absolutePath}' && chmod 755 '${workDir.absolutePath}'")
                .exec()
            var patched = 0
            workDir.listFiles()?.forEach { file ->
                if (file.isFile) {
                    val bytes = runCatching { file.readBytes() }.getOrNull() ?: return@forEach
                    val count = StealthPropShadowSanitizer.sanitizeInPlace(bytes)
                    if (count > 0) {
                        file.writeBytes(bytes)
                        patched += count
                    }
                }
            }
            shell.newJob()
                .add("mkdir -p /data/adb/ksu/stealth_props")
                .add("rm -rf /data/adb/ksu/stealth_props/*")
                .add("cp -a '${workDir.absolutePath}/.' /data/adb/ksu/stealth_props/ 2>/dev/null || true")
                .add("chmod 755 /data/adb/ksu/stealth_props && chmod 644 /data/adb/ksu/stealth_props/* 2>/dev/null || true")
                .exec()
            workDir.deleteRecursively()
            patched
        }.getOrDefault(0)
    }
}

object StealthPropShadowSanitizer {
    private const val PROP_AREA_MAGIC = 0x504f5250
    private const val HEADER_SIZE = 128
    private const val VALUE_MAX = 92

    private val overrides = mapOf(
        "ro.boot.verifiedbootstate" to "green",
        "ro.boot.vbmeta.device_state" to "locked",
        "ro.boot.flash.locked" to "1",
        "ro.boot.warranty_bit" to "0",
        "ro.debuggable" to "0",
        "ro.secure" to "1",
        "ro.build.tags" to "release-keys",
        "ro.build.type" to "user",
        "sys.usb.state" to "none",
        "sys.usb.config" to "none",
        "persist.sys.usb.config" to "none",
        "init.svc.adbd" to "stopped",
        "service.adb.root" to "0",
    )

    private fun readU32LE(buf: ByteArray, off: Int): Int {
        return (buf[off].toInt() and 0xFF) or
            ((buf[off + 1].toInt() and 0xFF) shl 8) or
            ((buf[off + 2].toInt() and 0xFF) shl 16) or
            ((buf[off + 3].toInt() and 0xFF) shl 24)
    }

    private fun writeU32LE(buf: ByteArray, off: Int, value: Int) {
        buf[off] = (value and 0xFF).toByte()
        buf[off + 1] = ((value ushr 8) and 0xFF).toByte()
        buf[off + 2] = ((value ushr 16) and 0xFF).toByte()
        buf[off + 3] = ((value ushr 24) and 0xFF).toByte()
    }

    private fun readCStr(buf: ByteArray, off: Int, maxLen: Int): String {
        val end = minOf(off + maxLen, buf.size)
        var i = off
        while (i < end && buf[i].toInt() != 0) i++
        return String(buf, off, i - off, Charsets.UTF_8)
    }

    fun sanitizeInPlace(buf: ByteArray): Int {
        if (buf.size < HEADER_SIZE + 20) return 0
        if (readU32LE(buf, 8) != PROP_AREA_MAGIC) return 0

        var modified = 0
        val stack = ArrayDeque<Pair<Int, String>>()
        stack.addLast(0 to "")
        var visited = 0

        while (stack.isNotEmpty() && visited < 4096) {
            visited++
            val (btRel, prefix) = stack.removeLast()
            val btOff = HEADER_SIZE + btRel
            if (btRel < 0 || btOff + 20 > buf.size) continue

            val nameLen = readU32LE(buf, btOff).coerceIn(0, 256)
            val propOff = readU32LE(buf, btOff + 4)
            val left = readU32LE(buf, btOff + 8)
            val right = readU32LE(buf, btOff + 12)
            val children = readU32LE(buf, btOff + 16)

            val seg = if (nameLen > 0) readCStr(buf, btOff + 20, nameLen) else ""
            val fullName = when {
                prefix.isEmpty() -> seg
                seg.isEmpty() -> prefix
                else -> "$prefix.$seg"
            }

            if (left > 0) stack.addLast(left to prefix)
            if (right > 0) stack.addLast(right to prefix)
            if (children > 0) stack.addLast(children to fullName)

            if (propOff > 0 && fullName.isNotEmpty()) {
                val replacement = overrides[fullName]
                if (replacement != null) {
                    val infoOff = HEADER_SIZE + propOff
                    if (infoOff + 4 + VALUE_MAX <= buf.size) {
                        val valBytes = replacement.toByteArray(Charsets.UTF_8)
                        if (valBytes.size < VALUE_MAX) {
                            val oldSerial = readU32LE(buf, infoOff)
                            val newSerial = (valBytes.size shl 24) or (oldSerial and 0x00FF_FFFF)
                            writeU32LE(buf, infoOff, newSerial)
                            buf.fill(0, infoOff + 4, infoOff + 4 + VALUE_MAX)
                            valBytes.copyInto(buf, infoOff + 4)
                            modified++
                        }
                    }
                }
            }
        }
        return modified
    }
}
