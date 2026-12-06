package me.weishu.kernelsu.data.plugin

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.data.repository.SettingsRepositoryImpl
import me.weishu.kernelsu.data.stealth.StealthRepository
import me.weishu.kernelsu.ui.util.getRootShell
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class PluginExecResult(
    val exitCode: Int,
    val output: String,
    val deniedReason: String? = null,
) {
    val isSuccess: Boolean get() = deniedReason == null && exitCode == 0
}

data class StealthPresetApplyResult(
    val addedPaths: Int,
    val skippedPaths: Int,
    val unameApplied: Boolean,
    val error: String? = null,
)

/**
 * Permission-gated runtime bridge for XenonSU plugins (shell, stealth presets, store HTTP).
 */
object XenonPluginExecutor {

    const val DEFAULT_STORE_INDEX_URL =
        "https://raw.githubusercontent.com/MineACEx/XenonSU-Plugins/main/index.json"

    suspend fun runCommand(
        plugin: InstalledXenonPlugin,
        command: String,
        requireRoot: Boolean = false,
    ): PluginExecResult = withContext(Dispatchers.IO) {
        val cmd = command.trim()
        if (cmd.isEmpty()) return@withContext PluginExecResult(0, "")

        val hasRootPerm = plugin.manifest.hasPermission(PluginPermission.SHELL_ROOT)
        val hasReadPerm = plugin.manifest.hasPermission(PluginPermission.SHELL_READONLY) || hasRootPerm

        if (requireRoot && !hasRootPerm) {
            return@withContext PluginExecResult(
                exitCode = -1,
                output = "",
                deniedReason = "Plugin '${plugin.manifest.name}' did not declare shell.root permission.",
            )
        }
        if (!requireRoot && !hasReadPerm) {
            return@withContext PluginExecResult(
                exitCode = -1,
                output = "",
                deniedReason = "Plugin '${plugin.manifest.name}' did not declare shell.readonly permission.",
            )
        }

        runCatching {
            if (requireRoot || hasRootPerm) {
                val out = mutableListOf<String>()
                val err = mutableListOf<String>()
                val res = getRootShell().newJob()
                    .add("export XENON_PLUGIN_DIR='${plugin.installDirPath.replace("'", "'\\''")}'")
                    .add(cmd)
                    .to(out, err)
                    .exec()
                val combined = (out + err).joinToString("\n").trim()
                PluginExecResult(exitCode = res.code, output = combined)
            } else {
                val proc = ProcessBuilder("sh", "-c", cmd)
                    .redirectErrorStream(true)
                    .apply {
                        environment()["XENON_PLUGIN_DIR"] = plugin.installDirPath
                    }
                    .start()
                val text = proc.inputStream.bufferedReader().use { it.readText() }.trim()
                val code = proc.waitFor()
                PluginExecResult(exitCode = code, output = text)
            }
        }.getOrElse { e ->
            PluginExecResult(exitCode = -1, output = e.message ?: "Execution failed")
        }
    }

    suspend fun applyStealthPreset(plugin: InstalledXenonPlugin): StealthPresetApplyResult =
        withContext(Dispatchers.IO) {
            if (!plugin.manifest.hasPermission(PluginPermission.STEALTH_WRITE)) {
                return@withContext StealthPresetApplyResult(
                    0, 0, false,
                    error = "Plugin did not declare stealth.write permission.",
                )
            }
            val preset = plugin.manifest.stealthPreset
                ?: return@withContext StealthPresetApplyResult(0, 0, false, error = "No stealth preset defined.")

            var added = 0
            var skipped = 0
            for (path in preset.customPaths) {
                if (StealthRepository.addPath(path)) added++ else skipped++
            }
            var unameApplied = false
            if (preset.unameRelease.isNotBlank()) {
                unameApplied = StealthRepository.setUname(preset.unameRelease.trim())
            }
            val snap = StealthRepository.readSnapshot()
            StealthRepository.persistCurrentConfig(snap)
            StealthPresetApplyResult(addedPaths = added, skippedPaths = skipped, unameApplied = unameApplied)
        }

    fun applyThemePack(plugin: InstalledXenonPlugin): Result<String> = runCatching {
        if (!plugin.manifest.hasPermission(PluginPermission.THEME_WRITE)) {
            error("Plugin did not declare theme.write permission.")
        }
        val spec = plugin.manifest.themePack ?: error("No themePack defined.")
        val repo = SettingsRepositoryImpl()

        // Snapshot current appearance before first plugin override so One-Tap Restore is exact.
        XenonPluginStore.saveThemeSnapshotIfAbsent(
            PluginThemeSnapshot(
                ownerPluginId = plugin.id,
                keyColor = repo.keyColor,
                miuixMonet = repo.miuixMonet,
                cardOpacity = repo.customBackgroundCardOpacity,
                cardBlurRadius = repo.customBackgroundCardBlurRadius,
                cardBorderEnabled = repo.customBackgroundCardBorder,
                tabBarOpacity = repo.tabBarOpacity,
                tabBarBlurRadius = repo.tabBarBlurRadius,
                heroBgDim = repo.heroBgDim,
            )
        )

        spec.accentColorHex?.trim()?.let { hex ->
            val parsed = android.graphics.Color.parseColor(hex)
            repo.keyColor = parsed
            repo.miuixMonet = true
        }
        spec.cardOpacity?.let { repo.customBackgroundCardOpacity = it.coerceIn(0.10f, 0.95f) }
        spec.cardBlurRadius?.let { repo.customBackgroundCardBlurRadius = it.coerceIn(10f, 90f) }
        spec.cardBorderEnabled?.let { repo.customBackgroundCardBorder = it }
        spec.tabBarOpacity?.let { repo.tabBarOpacity = it.coerceIn(0.10f, 1.0f) }
        spec.tabBarBlurRadius?.let { repo.tabBarBlurRadius = it.coerceIn(0f, 80f) }
        spec.heroBgDim?.let { repo.heroBgDim = it.coerceIn(0f, 0.75f) }

        val uiOverride = PluginUiOverride(
            ownerPluginId = plugin.id,
            cardBorderColorHex = spec.cardBorderColorHex?.trim()?.takeIf { it.isNotEmpty() },
            cardBorderWidthDp = spec.cardBorderWidthDp?.coerceIn(0.5f, 3.0f),
            cardSurfaceTintHex = spec.cardSurfaceTintHex?.trim()?.takeIf { it.isNotEmpty() },
            cardCornerRadiusDp = spec.cardCornerRadiusDp?.coerceIn(8f, 32f),
        )
        if (uiOverride.isActive) {
            XenonPluginStore.setUiOverride(uiOverride)
        }
        XenonPluginStore.notifyThemeChanged()
        plugin.manifest.name
    }

    /**
     * One-tap restore for a plugin: runs lifecycle restore script, rolls back stealth preset paths,
     * and restores snapshotted theme & global UI overrides.
     */
    suspend fun restorePlugin(plugin: InstalledXenonPlugin): String = withContext(Dispatchers.IO) {
        val notes = mutableListOf<String>()

        // 1. Restore theme snapshot & clear global UI overrides if applicable
        if (plugin.manifest.themePack != null ||
            XenonPluginStore.activeUiOverrideFlow.value.ownerPluginId == plugin.id
        ) {
            XenonPluginStore.consumeThemeSnapshot()?.let { snap ->
                val repo = SettingsRepositoryImpl()
                repo.keyColor = snap.keyColor
                repo.miuixMonet = snap.miuixMonet
                repo.customBackgroundCardOpacity = snap.cardOpacity
                repo.customBackgroundCardBlurRadius = snap.cardBlurRadius
                repo.customBackgroundCardBorder = snap.cardBorderEnabled
                repo.tabBarOpacity = snap.tabBarOpacity
                repo.tabBarBlurRadius = snap.tabBarBlurRadius
                repo.heroBgDim = snap.heroBgDim
            }
            XenonPluginStore.clearUiOverride()
            XenonPluginStore.notifyThemeChanged()
            notes.add("UI & 主题已复原")
        }

        // 2. Roll back stealth preset paths if applicable
        val stealth = plugin.manifest.stealthPreset
        if (stealth != null && stealth.customPaths.isNotEmpty() &&
            plugin.manifest.hasPermission(PluginPermission.STEALTH_WRITE)
        ) {
            var removed = 0
            for (path in stealth.customPaths) {
                if (StealthRepository.removePath(path)) removed++
            }
            val snap = StealthRepository.readSnapshot()
            StealthRepository.persistCurrentConfig(snap)
            notes.add("隐身路径已移除 $removed 条")
        }

        // 3. Run declared restore / uninstall shell script
        val lc = plugin.manifest.lifecycle
        val script = lc?.restoreCommand?.ifBlank { lc.uninstallCommand }.orEmpty()
        if (script.isNotBlank()) {
            val res = runCommand(plugin, script, requireRoot = lc?.requireRoot == true)
            notes.add(res.deniedReason ?: res.output.ifBlank { if (res.isSuccess) "恢复脚本已执行" else "Exit ${res.exitCode}" })
        }

        notes.joinToString(" · ").ifBlank { "已完成复原" }
    }

    suspend fun uninstallPluginWithRestore(plugin: InstalledXenonPlugin): String {
        val summary = restorePlugin(plugin)
        XenonPluginStore.uninstall(plugin.id)
        return summary
    }

    suspend fun fetchStoreIndex(url: String): Result<PluginStoreIndex> = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 10000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "XenonSU-PluginCenter/1.2.0")
            }
            try {
                if (conn.responseCode !in 200..299) {
                    error("HTTP ${conn.responseCode}")
                }
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                PluginJson.decodeFromString(PluginStoreIndex.serializer(), body)
            } finally {
                conn.disconnect()
            }
        }
    }

    suspend fun downloadZipToFile(url: String, destFile: File): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10000
                readTimeout = 20000
                requestMethod = "GET"
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "XenonSU-PluginCenter/1.2.0")
            }
            try {
                if (conn.responseCode !in 200..299) {
                    error("HTTP ${conn.responseCode}")
                }
                conn.inputStream.use { input ->
                    FileOutputStream(destFile).use { out ->
                        input.copyTo(out)
                    }
                }
                destFile
            } finally {
                conn.disconnect()
            }
        }
    }
}
