package me.weishu.kernelsu.data.backup

import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** A block device this page can image. */
data class BackupPartition(
    /** Name under /dev/block/by-name, without the slot suffix. */
    val name: String,
    /** What it holds, in the user's terms. */
    val label: String,
    /** Slotted partitions exist as `<name>_a` and `<name>_b` on an A/B device. */
    val slotted: Boolean,
)

/**
 * Images partitions to /sdcard/Download with `dd`.
 *
 * Deliberately a separate store from [BackupRepository]: that one is a preferences file and
 * restores through ksud, while these are raw block devices. Mixing them into one archive would
 * mean one format that is half text and half binary.
 *
 * Nothing here decides what is safe to write back - it only reads. A partition image is a
 * recovery artefact, and restoring one is a fastboot operation, not something this page offers.
 */
class PartitionBackupRepository {

    /** Every device exists on every install; only whether it is slotted changes. */
    private val catalog = listOf(
        BackupPartition("boot", "boot", slotted = true),
        BackupPartition("init_boot", "init_boot", slotted = true),
        BackupPartition("vendor_boot", "vendor_boot", slotted = true),
        BackupPartition("dtbo", "dtbo", slotted = true),
        BackupPartition("vbmeta", "vbmeta", slotted = true),
        BackupPartition("persist", "persist", slotted = false),
    )

    /** True when the device keeps two copies of the slotted partitions. */
    val isAbDevice: Boolean = runCatching {
        shell("getprop ro.boot.slot_suffix").trim().isNotEmpty()
    }.getOrDefault(false)

    /** The slot currently booted: "_a", "_b", or "" on a non-A/B device. */
    private val currentSlot: String = runCatching {
        shell("getprop ro.boot.slot_suffix").trim()
    }.getOrDefault("")

    val partitions: List<BackupPartition> get() = catalog

    /**
     * Images [names] into Download, one file each.
     *
     * @param slot "_a" or "_b" for the slotted partitions, ignored for the others.
     * @return the files written, or the first failure.
     */
    suspend fun backup(
        names: Set<String>,
        slot: String,
        onProgress: (String) -> Unit = {},
    ): Result<List<File>> = withContext(Dispatchers.IO) {
        if (names.isEmpty()) return@withContext Result.failure(
            IllegalArgumentException("no partition selected")
        )
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val dir = File("/sdcard/Download")
        if (!dir.isDirectory) return@withContext Result.failure(
            IllegalStateException("Download folder is not available")
        )
        val written = mutableListOf<File>()
        for (name in names) {
            val entry = catalog.firstOrNull { it.name == name }
                ?: return@withContext Result.failure(
                    IllegalArgumentException("unknown partition " + name)
                )
            val suffix = if (entry.slotted && isAbDevice) slot else ""
            val device = "/dev/block/by-name/" + name + suffix
            // `su -c` rather than libsu for the same reason as the module tools: an interactive
            // shell inherits this app's mount namespace, and the raw device nodes are not
            // reachable from there.
            if (!deviceExists(device)) {
                return@withContext Result.failure(
                    IllegalStateException("" + name + suffix + " is not present on this device")
                )
            }
            val target = File(dir, "" + name + suffix + "_" + stamp + ".img")
            onProgress(name + suffix)
            // bs=4M keeps dd from issuing a syscall per 512 bytes on a 100MB boot image;
            // conv=fsync makes the file complete before dd reports success, so the size check
            // below is meaningful.
            val cmd = "dd if=" + device + " of=" + target.absolutePath + " bs=4M conv=fsync 2>&1"
            val output = shell(cmd)
            val source = partitionSize(device)
            if (!target.isFile || target.length() == 0L) {
                return@withContext Result.failure(
                    IllegalStateException("dd failed for " + name + suffix + ": " + output.trim())
                )
            }
            // A short read is the failure mode that matters here: dd can exit 0 after writing
            // a truncated image, and that image would look like a valid backup.
            if (source > 0L && target.length() != source) {
                val partial = target.length()
                target.delete()
                return@withContext Result.failure(
                    IllegalStateException(
                        name + suffix + ": wrote " + partial + " of " + source + " bytes"
                    )
                )
            }
            written += target
        }
        Result.success(written)
    }

    private fun deviceExists(device: String): Boolean =
        runCatching { shell("[ -e " + device + " ] && echo yes || echo no").trim() == "yes" }
            .getOrDefault(false)

    private fun partitionSize(device: String): Long = runCatching {
        shell("blockdev --getsize64 " + device).trim().toLong()
    }.getOrDefault(0L)

    private fun shell(command: String): String {
        val process = ProcessBuilder("su", "-c", command)
            .redirectErrorStream(true)
            .start()
        val output = process.inputStream.bufferedReader().use { it.readText() }
        process.waitFor()
        return output
    }
}
