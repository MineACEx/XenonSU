package me.weishu.kernelsu.data.plugin

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import me.weishu.kernelsu.ksuApp
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

/**
 * Local-first plugin registry, safe ZIP inspector/installer, and built-in official demo catalog.
 */
object XenonPluginStore {
    const val MANIFEST_NAME = "xenon-plugin.json"
    private const val PREF_NAME = "xenon_plugins"
    private const val KEY_STORE_URL = "store_index_url"
    private const val KEY_DISABLED_IDS = "disabled_ids"
    private const val KEY_PINNED_IDS = "pinned_home_ids"
    private const val KEY_UI_OVERRIDE = "active_ui_override_json"
    private const val KEY_THEME_SNAPSHOT = "theme_snapshot_json"
    private const val MAX_PLUGIN_BYTES = 20L * 1024L * 1024L // 20 MB uncompressed guard
    private const val MAX_ENTRY_COUNT = 256

    private val ID_REGEX = Regex("^[a-z0-9][a-z0-9._-]{2,63}$")
    private val DANGEROUS_PATTERNS = listOf(
        Regex("\\brm\\s+-[rf]*\\s+/(\\s|$|system|data|vendor|dev)"),
        Regex("\\bdd\\s+.*of=/dev/block"),
        Regex("\\bformat\\b|\\bmkfs\\."),
        Regex("curl\\s+.*\\|\\s*sh|wget\\s+.*\\|\\s*sh"),
    )

    private val _pluginsFlow = MutableStateFlow<List<InstalledXenonPlugin>>(emptyList())
    val pluginsFlow: StateFlow<List<InstalledXenonPlugin>> = _pluginsFlow.asStateFlow()

    private val _storeUrlFlow = MutableStateFlow(XenonPluginExecutor.DEFAULT_STORE_INDEX_URL)
    val storeUrlFlow: StateFlow<String> = _storeUrlFlow.asStateFlow()

    private val _activeUiOverrideFlow = MutableStateFlow(PluginUiOverride())
    val activeUiOverrideFlow: StateFlow<PluginUiOverride> = _activeUiOverrideFlow.asStateFlow()

    private val _themeVersionFlow = MutableStateFlow(0L)
    val themeVersionFlow: StateFlow<Long> = _themeVersionFlow.asStateFlow()

    fun notifyThemeChanged() {
        _themeVersionFlow.value = System.currentTimeMillis()
    }

    @Volatile
    private var initialized = false

    fun ensureInitialized(context: Context = ksuApp) {
        if (!initialized) {
            synchronized(this) {
                if (!initialized) {
                    val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                    _storeUrlFlow.value = prefs.getString(
                        KEY_STORE_URL,
                        XenonPluginExecutor.DEFAULT_STORE_INDEX_URL,
                    ) ?: XenonPluginExecutor.DEFAULT_STORE_INDEX_URL
                    val rawOverride = prefs.getString(KEY_UI_OVERRIDE, null)
                    if (!rawOverride.isNullOrBlank()) {
                        runCatching {
                            PluginJson.decodeFromString(PluginUiOverride.serializer(), rawOverride)
                        }.getOrNull()?.let { _activeUiOverrideFlow.value = it }
                    }
                    reload(context)
                    initialized = true
                }
            }
        }
    }

    fun setUiOverride(override: PluginUiOverride, context: Context = ksuApp) {
        val raw = PluginJson.encodeToString(PluginUiOverride.serializer(), override)
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_UI_OVERRIDE, raw)
            .apply()
        _activeUiOverrideFlow.value = override
    }

    fun clearUiOverride(context: Context = ksuApp) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_UI_OVERRIDE)
            .apply()
        _activeUiOverrideFlow.value = PluginUiOverride()
    }

    fun saveThemeSnapshotIfAbsent(snapshot: PluginThemeSnapshot, context: Context = ksuApp) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_THEME_SNAPSHOT)) {
            val raw = PluginJson.encodeToString(PluginThemeSnapshot.serializer(), snapshot)
            prefs.edit().putString(KEY_THEME_SNAPSHOT, raw).apply()
        }
    }

    fun consumeThemeSnapshot(context: Context = ksuApp): PluginThemeSnapshot? {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_THEME_SNAPSHOT, null) ?: return null
        prefs.edit().remove(KEY_THEME_SNAPSHOT).apply()
        return runCatching {
            PluginJson.decodeFromString(PluginThemeSnapshot.serializer(), raw)
        }.getOrNull()
    }

    fun pluginsRootDir(context: Context = ksuApp): File =
        File(context.filesDir, "xenon_plugins").apply { mkdirs() }

    fun getStoreUrl(context: Context = ksuApp): String {
        ensureInitialized(context)
        return _storeUrlFlow.value
    }

    fun setStoreUrl(url: String, context: Context = ksuApp) {
        val clean = url.trim().ifBlank { XenonPluginExecutor.DEFAULT_STORE_INDEX_URL }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_STORE_URL, clean)
            .apply()
        _storeUrlFlow.value = clean
    }

    fun reload(context: Context = ksuApp) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val disabled = prefs.getStringSet(KEY_DISABLED_IDS, emptySet()).orEmpty()
        val pinned = prefs.getStringSet(KEY_PINNED_IDS, emptySet()).orEmpty()
        val root = pluginsRootDir(context)
        val list = mutableListOf<InstalledXenonPlugin>()
        root.listFiles()?.filter { it.isDirectory }?.forEach { dir ->
            val mf = File(dir, MANIFEST_NAME)
            if (!mf.exists()) return@forEach
            val parsed = runCatching {
                PluginJson.decodeFromString(XenonPluginManifest.serializer(), mf.readText())
            }.getOrNull() ?: return@forEach
            val metaFile = File(dir, ".xenon_meta")
            val sha = runCatching { metaFile.readText().trim() }.getOrDefault("")
            list.add(
                InstalledXenonPlugin(
                    manifest = parsed,
                    installDirPath = dir.absolutePath,
                    enabled = parsed.id !in disabled,
                    pinnedToHome = parsed.id in pinned,
                    installedAt = dir.lastModified(),
                    sha256 = sha,
                )
            )
        }
        list.sortBy { it.manifest.name.lowercase() }
        _pluginsFlow.value = list
    }

    fun findById(pluginId: String, context: Context = ksuApp): InstalledXenonPlugin? {
        ensureInitialized(context)
        return _pluginsFlow.value.firstOrNull { it.id == pluginId }
    }

    fun setEnabled(pluginId: String, enabled: Boolean, context: Context = ksuApp) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val disabled = prefs.getStringSet(KEY_DISABLED_IDS, emptySet()).orEmpty().toMutableSet()
        if (enabled) disabled.remove(pluginId) else disabled.add(pluginId)
        prefs.edit().putStringSet(KEY_DISABLED_IDS, disabled).apply()
        reload(context)
        if (enabled) {
            me.weishu.kernelsu.ui.screen.plugin.XenonPluginHooks.dispatch(
                "on_plugin_enable",
                mapOf("pluginId" to pluginId),
            )
        } else {
            XenonDexRuntime.unloadPlugin(pluginId)
        }
    }

    fun setPinnedToHome(pluginId: String, pinned: Boolean, context: Context = ksuApp) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val set = prefs.getStringSet(KEY_PINNED_IDS, emptySet()).orEmpty().toMutableSet()
        if (pinned) set.add(pluginId) else set.remove(pluginId)
        prefs.edit().putStringSet(KEY_PINNED_IDS, set).apply()
        reload(context)
    }

    fun uninstall(pluginId: String, context: Context = ksuApp) {
        XenonDexRuntime.unloadPlugin(pluginId)
        val dir = File(pluginsRootDir(context), pluginId)
        if (dir.exists()) dir.deleteRecursively()
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val disabled = prefs.getStringSet(KEY_DISABLED_IDS, emptySet()).orEmpty().toMutableSet()
        val pinned = prefs.getStringSet(KEY_PINNED_IDS, emptySet()).orEmpty().toMutableSet()
        disabled.remove(pluginId)
        pinned.remove(pluginId)
        prefs.edit()
            .putStringSet(KEY_DISABLED_IDS, disabled)
            .putStringSet(KEY_PINNED_IDS, pinned)
            .apply()
        reload(context)
    }

    fun copyUriToCache(context: Context, uri: Uri): Result<File> = runCatching {
        val dir = File(context.cacheDir, "plugin_staging").apply { mkdirs() }
        val outFile = File(dir, "import_${System.currentTimeMillis()}.zip")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(outFile).use { out -> input.copyTo(out) }
        } ?: error("Unable to open selected file")
        outFile
    }

    /**
     * Pure JVM-safe ZIP inspection (Manifest validation, Zip-Slip guard, SHA-256, static risk scan).
     */
    fun inspectZipFile(zipFile: File): Result<PluginZipInspection> = runCatching {
        require(zipFile.exists() && zipFile.length() > 0L) { "ZIP file does not exist or is empty" }
        val sha256 = sha256File(zipFile)

        ZipFile(zipFile).use { zf ->
            var manifestEntry: ZipEntry? = null
            var fileCount = 0
            var totalBytes = 0L
            val scriptFiles = mutableListOf<String>()
            val staticWarnings = mutableListOf<String>()

            val entries = zf.entries()
            while (entries.hasMoreElements()) {
                val entry = entries.nextElement()
                val name = entry.name.replace('\\', '/')
                if (name.startsWith("/") || name.split('/').any { it == ".." }) {
                    error("Unsafe path in ZIP archive: $name")
                }
                if (entry.isDirectory) continue
                fileCount++
                if (fileCount > MAX_ENTRY_COUNT) {
                    error("ZIP archive exceeds maximum entry count ($MAX_ENTRY_COUNT)")
                }
                val size = entry.size.coerceAtLeast(0L)
                totalBytes += size
                if (totalBytes > MAX_PLUGIN_BYTES) {
                    error("ZIP archive exceeds 20 MB uncompressed limit")
                }
                if (name == MANIFEST_NAME) {
                    manifestEntry = entry
                }
                if (name.endsWith(".sh") || name.endsWith(".js") || name.endsWith(".html")) {
                    scriptFiles.add(name)
                    if (size <= 256 * 1024) {
                        val content = zf.getInputStream(entry).bufferedReader().use { it.readText() }
                        scanTextForWarnings(name, content, staticWarnings)
                    }
                } else if (name.endsWith(".dex")) {
                    scriptFiles.add(name)
                    staticWarnings.add("$name: 包含可执行 DEX 字节码（将在管理器进程内运行，请仅安装可信来源插件）")
                }
            }

            val mfEntry = manifestEntry
                ?: error("Missing required '$MANIFEST_NAME' at ZIP root")
            val mfText = zf.getInputStream(mfEntry).bufferedReader().use { it.readText() }
            val manifest = PluginJson.decodeFromString(XenonPluginManifest.serializer(), mfText)
            validateManifest(manifest)

            // Also scan inline commands inside manifest.json
            scanManifestCommands(manifest, staticWarnings)

            PluginZipInspection(
                manifest = manifest,
                sha256 = sha256,
                fileCount = fileCount,
                totalUncompressedBytes = totalBytes,
                scriptFiles = scriptFiles,
                staticWarnings = staticWarnings.distinct(),
                sourcePath = zipFile.absolutePath,
            )
        }
    }

    fun installFromZipFile(
        zipFile: File,
        context: Context = ksuApp,
    ): Result<InstalledXenonPlugin> = runCatching {
        val inspection = inspectZipFile(zipFile).getOrThrow()
        val manifest = inspection.manifest
        val targetDir = File(pluginsRootDir(context), manifest.id)
        val targetCanonical = targetDir.canonicalPath
        if (targetDir.exists()) targetDir.deleteRecursively()
        targetDir.mkdirs()

        ZipFile(zipFile).use { zf ->
            val entries = zf.entries()
            while (entries.hasMoreElements()) {
                val entry = entries.nextElement()
                val name = entry.name.replace('\\', '/')
                if (name.startsWith("/") || name.split('/').any { it == ".." }) {
                    error("Unsafe path in ZIP archive: $name")
                }
                val outFile = File(targetDir, name)
                val outCanonical = outFile.canonicalPath
                if (!outCanonical.startsWith(targetCanonical + File.separator) && outCanonical != targetCanonical) {
                    error("Zip-Slip blocked: $name")
                }
                if (entry.isDirectory) {
                    outFile.mkdirs()
                } else {
                    outFile.parentFile?.mkdirs()
                    zf.getInputStream(entry).use { input ->
                        FileOutputStream(outFile).use { out -> input.copyTo(out) }
                    }
                    if (name.endsWith(".sh")) {
                        outFile.setExecutable(true, false)
                    }
                }
            }
        }

        File(targetDir, ".xenon_meta").writeText(inspection.sha256)

        // Auto-pin home widget plugins on first install for instant gratification.
        if (PluginCapability.HOME_WIDGET in manifest.capabilities) {
            setPinnedToHome(manifest.id, pinned = true, context = context)
        } else {
            reload(context)
        }

        findById(manifest.id, context) ?: error("Plugin installed but failed to reload")
    }

    fun validateManifest(manifest: XenonPluginManifest) {
        require(ID_REGEX.matches(manifest.id)) {
            "Invalid plugin id '${manifest.id}' (must match ${ID_REGEX.pattern})"
        }
        require(manifest.name.isNotBlank()) { "Plugin name cannot be blank" }
        require(manifest.version.isNotBlank()) { "Plugin version cannot be blank" }
        require(manifest.capabilities.isNotEmpty()) { "Plugin must declare at least one capability" }
    }

    private fun scanManifestCommands(manifest: XenonPluginManifest, out: MutableList<String>) {
        val cmds = buildList {
            manifest.homeWidget?.let {
                add("homeWidget.readCommand" to it.readCommand)
                add("homeWidget.tapCommand" to it.tapCommand)
            }
            manifest.couiPage?.sections?.forEach { sec ->
                sec.items.forEach { item ->
                    add("couiPage.${item.id}.readCommand" to item.readCommand)
                    add("couiPage.${item.id}.writeCommand" to item.writeCommand)
                }
            }
            manifest.quickActions.forEach { act ->
                add("quickAction.${act.id}" to act.command)
            }
            manifest.lifecycle?.let { lc ->
                add("lifecycle.onInstallCommand" to lc.onInstallCommand)
                add("lifecycle.onEnableCommand" to lc.onEnableCommand)
                add("lifecycle.onDisableCommand" to lc.onDisableCommand)
                add("lifecycle.restoreCommand" to lc.restoreCommand)
                add("lifecycle.uninstallCommand" to lc.uninstallCommand)
            }
        }
        for ((label, cmd) in cmds) {
            if (cmd.isNotBlank()) scanTextForWarnings(label, cmd, out)
        }
    }

    private fun scanTextForWarnings(source: String, content: String, out: MutableList<String>) {
        for (pattern in DANGEROUS_PATTERNS) {
            if (pattern.containsMatchIn(content)) {
                out.add("$source: matched high-risk shell pattern (${pattern.pattern})")
            }
        }
    }

    private fun sha256File(file: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { fis ->
            val buf = ByteArray(8192)
            while (true) {
                val n = fis.read(buf)
                if (n <= 0) break
                md.update(buf, 0, n)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    // -------------------------------------------------------------------------
    // Built-in Official Demo Plugins (materialized as real .zip archives)
    // -------------------------------------------------------------------------

    fun builtInDemoCatalog(): List<PluginStoreEntry> = listOf(
        PluginStoreEntry(
            id = "xenon.demo.telemetry",
            name = "设备遥测卡片",
            version = "1.0.0",
            versionCode = 1,
            author = "XenonSU Official",
            description = "主页 Bento 实时温度/负载小组件 + 原生 COUI 硬件遥测面板，示范 HOME_WIDGET 与 COUI_PAGE。",
            category = "monitor",
            capabilities = listOf(PluginCapability.HOME_WIDGET, PluginCapability.COUI_PAGE),
            permissions = listOf(PluginPermission.SHELL_READONLY.wire),
            builtInDemoId = "xenon.demo.telemetry",
        ),
        PluginStoreEntry(
            id = "xenon.demo.toolbox",
            name = "系统快捷工具箱",
            version = "1.0.0",
            versionCode = 1,
            author = "XenonSU Official",
            description = "原生 COUI 声明式控制页 + 一键维护脚本 + 莫奈配色增强 WebUI，示范全栈插件能力。",
            category = "tools",
            capabilities = listOf(
                PluginCapability.COUI_PAGE,
                PluginCapability.QUICK_ACTION,
                PluginCapability.WEBUI,
            ),
            permissions = listOf(PluginPermission.SHELL_READONLY.wire, PluginPermission.SHELL_ROOT.wire),
            builtInDemoId = "xenon.demo.toolbox",
        ),
        PluginStoreEntry(
            id = "xenon.demo.stealth_pack",
            name = "隐身路径增强包",
            version = "1.0.0",
            versionCode = 1,
            author = "XenonSU Official",
            description = "一键向 Xenon Stealth v2 导入常见检测路径前缀，示范 STEALTH_PRESET 规则包能力。",
            category = "stealth",
            capabilities = listOf(PluginCapability.STEALTH_PRESET),
            permissions = listOf(PluginPermission.STEALTH_WRITE.wire),
            builtInDemoId = "xenon.demo.stealth_pack",
        ),
        PluginStoreEntry(
            id = "xenon.demo.frost_theme",
            name = "极光液态玻璃主题包",
            version = "1.0.0",
            versionCode = 1,
            author = "XenonSU Official",
            description = "一键覆写全局强调色、卡片玻璃透明度/模糊半径、G2 描边与底部 TAB/下拉菜单毛玻璃参数。",
            category = "theme",
            capabilities = listOf(PluginCapability.THEME_PACK),
            permissions = listOf(PluginPermission.THEME_WRITE.wire),
            builtInDemoId = "xenon.demo.frost_theme",
        ),
        PluginStoreEntry(
            id = "xenon.demo.iconpack",
            name = "霓虹图标包与全页插槽示例",
            version = "2.0.0",
            versionCode = 2,
            author = "XenonSU Official",
            description = "演示 v2 插件引擎：热替换底栏与顶栏图标包、覆盖界面文案、在主页与设置页注入原生卡片插槽与事件钩子。",
            category = "theme",
            capabilities = listOf(
                PluginCapability.ICON_PACK,
                PluginCapability.STRING_PACK,
                PluginCapability.UI_SLOTS,
                PluginCapability.AUTOMATION_HOOKS,
            ),
            permissions = listOf(PluginPermission.UI_INJECT.wire, PluginPermission.SHELL_READONLY.wire),
            builtInDemoId = "xenon.demo.iconpack",
        ),
    )

    fun materializeBuiltInDemoZip(demoId: String, context: Context = ksuApp): Result<File> = runCatching {
        val dir = File(context.cacheDir, "plugin_demos").apply { mkdirs() }
        val outZip = File(dir, "${demoId}.zip")
        val manifest: XenonPluginManifest
        val binaryFiles: Map<String, ByteArray>
        if (demoId == "xenon.demo.iconpack") {
            val pair = demoIconPackPlugin()
            manifest = pair.first
            binaryFiles = pair.second
        } else {
            val (mf, textFiles) = when (demoId) {
                "xenon.demo.telemetry" -> demoTelemetryPlugin()
                "xenon.demo.toolbox" -> demoToolboxPlugin()
                "xenon.demo.stealth_pack" -> demoStealthPackPlugin()
                "xenon.demo.frost_theme" -> demoFrostThemePlugin()
                else -> error("Unknown built-in demo plugin: $demoId")
            }
            manifest = mf
            binaryFiles = textFiles.mapValues { it.value.toByteArray(Charsets.UTF_8) }
        }
        val manifestJson = PluginJson.encodeToString(XenonPluginManifest.serializer(), manifest)
        ZipOutputStream(FileOutputStream(outZip)).use { zos ->
            zos.putNextEntry(ZipEntry(MANIFEST_NAME))
            zos.write(manifestJson.toByteArray(Charsets.UTF_8))
            zos.closeEntry()
            for ((path, bytes) in binaryFiles) {
                zos.putNextEntry(ZipEntry(path))
                zos.write(bytes)
                zos.closeEntry()
            }
        }
        outZip
    }

    private fun demoIconPackPlugin(): Pair<XenonPluginManifest, Map<String, ByteArray>> {
        val manifest = XenonPluginManifest(
            schemaVersion = 2,
            id = "xenon.demo.iconpack",
            name = "霓虹图标包与全页插槽示例",
            version = "2.0.0",
            versionCode = 2,
            author = "XenonSU Official",
            description = "演示 v2 插件引擎：热替换底栏与顶栏图标包、覆盖界面文案、在主页与设置页注入原生卡片插槽与事件钩子。",
            capabilities = listOf(
                PluginCapability.ICON_PACK,
                PluginCapability.STRING_PACK,
                PluginCapability.UI_SLOTS,
                PluginCapability.AUTOMATION_HOOKS,
            ),
            permissions = listOf(PluginPermission.UI_INJECT.wire, PluginPermission.SHELL_READONLY.wire),
            iconPack = PluginIconPackSpec(
                description = "程序化生成的极光双色扁平图标包，覆盖底栏与顶栏核心图标槽位。",
                icons = mapOf(
                    "nav_home" to "icons/nav_home.png",
                    "nav_superuser" to "icons/nav_superuser.png",
                    "nav_extensions" to "icons/nav_extensions.png",
                    "nav_settings" to "icons/nav_settings.png",
                ),
                tintable = false,
            ),
            stringPack = PluginStringPackSpec(
                description = "自定义底栏标签示例",
                overrides = mapOf(
                    "nav_home" to "控制台",
                    "nav_extensions" to "扩展中心",
                ),
            ),
            uiSlots = listOf(
                PluginUiSlotSpec(
                    slot = "settings.top",
                    title = "Xenon 插件引擎 v2 已接管图标与文案",
                    subtitle = "停用或卸载本插件即可瞬间还原原生 ColorOS 图标与文案",
                    badge = "ICON PACK",
                    tapAction = "none",
                ),
            ),
            automationHooks = listOf(
                PluginAutomationHookSpec(
                    id = "boot_greet",
                    event = "on_plugin_enable",
                    toastMessage = "霓虹图标包与全页插槽已实时生效",
                ),
            ),
        )
        val icons = mapOf(
            "icons/nav_home.png" to renderDemoGlyphPng(0xFF0A84FF.toInt(), 0xFF5AC8FA.toInt(), "H"),
            "icons/nav_superuser.png" to renderDemoGlyphPng(0xFF30D158.toInt(), 0xFF64D2FF.toInt(), "S"),
            "icons/nav_extensions.png" to renderDemoGlyphPng(0xFFBF5AF2.toInt(), 0xFFFF375F.toInt(), "E"),
            "icons/nav_settings.png" to renderDemoGlyphPng(0xFFFF9F0A.toInt(), 0xFFFF375F.toInt(), "⚙"),
        )
        return manifest to icons
    }

    private fun renderDemoGlyphPng(colorStart: Int, colorEnd: Int, glyph: String): ByteArray {
        val size = 96
        val bmp = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bmp)
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        paint.shader = android.graphics.LinearGradient(
            0f, 0f, size.toFloat(), size.toFloat(),
            colorStart, colorEnd, android.graphics.Shader.TileMode.CLAMP,
        )
        val rect = android.graphics.RectF(8f, 8f, size - 8f, size - 8f)
        canvas.drawRoundRect(rect, 28f, 28f, paint)
        paint.shader = null
        paint.color = android.graphics.Color.WHITE
        paint.textAlign = android.graphics.Paint.Align.CENTER
        paint.textSize = 46f
        paint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
        val fm = paint.fontMetrics
        val baseline = size / 2f - (fm.ascent + fm.descent) / 2f
        canvas.drawText(glyph, size / 2f, baseline, paint)
        val out = java.io.ByteArrayOutputStream()
        bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
        bmp.recycle()
        return out.toByteArray()
    }

    private fun demoTelemetryPlugin(): Pair<XenonPluginManifest, Map<String, String>> {
        val manifest = XenonPluginManifest(
            id = "xenon.demo.telemetry",
            name = "设备遥测卡片",
            version = "1.0.0",
            versionCode = 1,
            author = "XenonSU Official",
            description = "主页 Bento 实时负载小组件 + 原生 COUI 硬件遥测面板。",
            capabilities = listOf(PluginCapability.HOME_WIDGET, PluginCapability.COUI_PAGE),
            permissions = listOf(PluginPermission.SHELL_READONLY.wire),
            homeWidget = PluginHomeWidgetSpec(
                title = "系统负载",
                subtitle = "点击查看实时遥测",
                size = "compact",
                icon = "speed",
                readCommand = "awk '{printf \"%.1fh\", \$1/3600}' /proc/uptime 2>/dev/null || echo '--'",
                unit = "",
                refreshSeconds = 5,
                tapAction = "open_page",
            ),
            couiPage = PluginCouiPageSpec(
                title = "设备实时遥测",
                subtitle = "由声明式 JSON 渲染的原生 COUI 页面",
                sections = listOf(
                    PluginCouiSection(
                        title = "核心指标",
                        items = listOf(
                            PluginCouiItem(
                                id = "uptime",
                                type = "metric",
                                title = "系统运行时长",
                                readCommand = "awk '{h=int(\$1/3600); m=int((\$1%3600)/60); printf \"%dh %dm\", h, m}' /proc/uptime 2>/dev/null || echo '--'",
                            ),
                            PluginCouiItem(
                                id = "mem_avail",
                                type = "metric",
                                title = "可用内存",
                                readCommand = "awk '/MemAvailable/ {printf \"%.0f MB\", \$2/1024}' /proc/meminfo",
                            ),
                            PluginCouiItem(
                                id = "kernel_ver",
                                type = "metric",
                                title = "内核版本",
                                readCommand = "uname -r",
                            ),
                        ),
                    ),
                ),
            ),
        )
        return manifest to emptyMap()
    }

    private fun demoToolboxPlugin(): Pair<XenonPluginManifest, Map<String, String>> {
        val manifest = XenonPluginManifest(
            id = "xenon.demo.toolbox",
            name = "系统快捷工具箱",
            version = "1.0.0",
            versionCode = 1,
            author = "XenonSU Official",
            description = "原生 COUI 声明式控制页 + 快捷 Root 脚本 + 莫奈主题 WebUI。",
            capabilities = listOf(
                PluginCapability.COUI_PAGE,
                PluginCapability.QUICK_ACTION,
                PluginCapability.WEBUI,
            ),
            permissions = listOf(PluginPermission.SHELL_READONLY.wire, PluginPermission.SHELL_ROOT.wire),
            couiPage = PluginCouiPageSpec(
                title = "系统快捷工具箱",
                subtitle = "声明式 COUI 控件与 Root 命令联动示例",
                sections = listOf(
                    PluginCouiSection(
                        title = "系统状态",
                        items = listOf(
                            PluginCouiItem(
                                id = "selinux",
                                type = "metric",
                                title = "SELinux 模式",
                                readCommand = "getenforce",
                                requireRoot = true,
                            ),
                            PluginCouiItem(
                                id = "trim_cache",
                                type = "button",
                                title = "释放系统页面缓存",
                                summary = "执行 sync && echo 3 > /proc/sys/vm/drop_caches",
                                writeCommand = "sync && echo 3 > /proc/sys/vm/drop_caches && echo '缓存已释放'",
                                requireRoot = true,
                            ),
                        ),
                    ),
                ),
            ),
            quickActions = listOf(
                PluginQuickActionSpec(
                    id = "check_uptime",
                    title = "查看运行时间与内存概况",
                    summary = "只读查询 uptime 与 /proc/meminfo",
                    command = "uptime && head -n 3 /proc/meminfo",
                    requireRoot = false,
                ),
                PluginQuickActionSpec(
                    id = "drop_caches",
                    title = "一键清理内存页缓存",
                    summary = "需要 Root 权限，安全释放可回收缓存",
                    command = "sync && echo 3 > /proc/sys/vm/drop_caches && echo 'Done: drop_caches=3'",
                    requireRoot = true,
                ),
            ),
            webui = PluginWebUiSpec(
                entry = "webui/index.html",
                title = "工具箱 WebUI",
            ),
        )
        val html = """
            <!DOCTYPE html>
            <html lang="zh-CN">
            <head>
              <meta charset="utf-8" />
              <meta name="viewport" content="width=device-width,initial-scale=1,viewport-fit=cover" />
              <style>
                :root {
                  --bg: var(--xenon-surface, #f5f6f8);
                  --card: var(--xenon-card, #ffffff);
                  --fg: var(--xenon-on-surface, #111111);
                  --sub: var(--xenon-on-surface-variant, #666666);
                  --accent: var(--xenon-primary, #007aff);
                }
                * { box-sizing: border-box; font-family: -apple-system, BlinkMacSystemFont, sans-serif; }
                body { margin: 0; padding: 16px; background: var(--bg); color: var(--fg); }
                .card { background: var(--card); border-radius: 18px; padding: 16px; margin-bottom: 12px; }
                h2 { margin: 0 0 6px; font-size: 18px; }
                p { margin: 0 0 12px; font-size: 13px; color: var(--sub); }
                button {
                  width: 100%; border: 0; border-radius: 14px; padding: 12px;
                  background: var(--accent); color: #fff; font-size: 15px; font-weight: 600;
                }
                pre {
                  margin: 12px 0 0; padding: 12px; border-radius: 12px;
                  background: rgba(127,127,127,0.12); font-size: 12px; overflow-x: auto;
                  white-space: pre-wrap; word-break: break-all;
                }
              </style>
            </head>
            <body>
              <div class="card">
                <h2>XenonSU 增强 WebUI</h2>
                <p>自动继承当前莫奈主题色，并通过 window.xenon JS Bridge 安全执行命令。</p>
                <button onclick="probe()">读取设备内核与架构信息</button>
                <pre id="out">点击上方按钮开始...</pre>
              </div>
              <script>
                function probe() {
                  const res = window.xenon ? window.xenon.exec("uname -a && getprop ro.product.model", false) : "Bridge unavailable";
                  document.getElementById("out").textContent = res;
                  if (window.xenon) window.xenon.toast("读取成功");
                }
              </script>
            </body>
            </html>
        """.trimIndent()
        return manifest to mapOf("webui/index.html" to html)
    }

    private fun demoStealthPackPlugin(): Pair<XenonPluginManifest, Map<String, String>> {
        val manifest = XenonPluginManifest(
            id = "xenon.demo.stealth_pack",
            name = "隐身路径增强包",
            version = "1.0.0",
            versionCode = 1,
            author = "XenonSU Official",
            description = "一键向 Xenon Stealth v2 追加常见工具临时目录与调试残留路径前缀。",
            capabilities = listOf(PluginCapability.STEALTH_PRESET),
            permissions = listOf(PluginPermission.STEALTH_WRITE.wire),
            stealthPreset = PluginStealthPresetSpec(
                description = "追加 /data/local/tmp/frida-server、/data/local/tmp/re.frida.server、/data/local/tmp/magisk 等常见痕迹路径。",
                customPaths = listOf(
                    "/data/local/tmp/frida-server",
                    "/data/local/tmp/re.frida.server",
                    "/data/local/tmp/magisk",
                ),
            ),
        )
        return manifest to emptyMap()
    }

    private fun demoFrostThemePlugin(): Pair<XenonPluginManifest, Map<String, String>> {
        val manifest = XenonPluginManifest(
            id = "xenon.demo.frost_theme",
            name = "极光液态玻璃主题包",
            version = "1.0.0",
            versionCode = 1,
            author = "XenonSU Official",
            description = "一键调整全局强调色、卡片玻璃透明度/模糊半径、G2 描边与底部 TAB/下拉菜单毛玻璃参数。",
            capabilities = listOf(PluginCapability.THEME_PACK),
            permissions = listOf(PluginPermission.THEME_WRITE.wire),
            themePack = PluginThemeSpec(
                accentColorHex = "#0A84FF",
                cardOpacity = 0.58f,
                cardBlurRadius = 56f,
                cardBorderEnabled = true,
                cardBorderColorHex = "#660A84FF",
                cardBorderWidthDp = 1.25f,
                cardSurfaceTintHex = "#120A84FF",
                cardCornerRadiusDp = 22f,
                tabBarOpacity = 0.62f,
                tabBarBlurRadius = 48f,
                heroBgDim = 0.28f,
            ),
            lifecycle = PluginLifecycleSpec(
                restoreCommand = "echo 'Theme restored to snapshot'",
            ),
        )
        return manifest to emptyMap()
    }
}
