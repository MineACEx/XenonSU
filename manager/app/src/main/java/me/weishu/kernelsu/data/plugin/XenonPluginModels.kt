package me.weishu.kernelsu.data.plugin

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

val PluginJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    encodeDefaults = true
    prettyPrint = true
}

@Serializable
enum class PluginCapability {
    @SerialName("home_widget") HOME_WIDGET,
    @SerialName("coui_page") COUI_PAGE,
    @SerialName("webui") WEBUI,
    @SerialName("stealth_preset") STEALTH_PRESET,
    @SerialName("quick_action") QUICK_ACTION,
    @SerialName("theme_pack") THEME_PACK,
    @SerialName("icon_pack") ICON_PACK,
    @SerialName("font_pack") FONT_PACK,
    @SerialName("string_pack") STRING_PACK,
    @SerialName("ui_slots") UI_SLOTS,
    @SerialName("dex_code") DEX_CODE,
    @SerialName("automation_hooks") AUTOMATION_HOOKS,
}

@Serializable
enum class PluginPermission(val wire: String, val isHighRisk: Boolean) {
    @SerialName("shell.readonly") SHELL_READONLY("shell.readonly", isHighRisk = false),
    @SerialName("shell.root") SHELL_ROOT("shell.root", isHighRisk = true),
    @SerialName("stealth.write") STEALTH_WRITE("stealth.write", isHighRisk = true),
    @SerialName("theme.write") THEME_WRITE("theme.write", isHighRisk = false),
    @SerialName("ui.inject") UI_INJECT("ui.inject", isHighRisk = false),
    @SerialName("code.dex") CODE_DEX("code.dex", isHighRisk = true),
    @SerialName("network") NETWORK("network", isHighRisk = false);

    companion object {
        fun fromWire(raw: String): PluginPermission? = entries.firstOrNull { it.wire == raw }
    }
}

@Immutable
@Serializable
data class PluginHomeWidgetSpec(
    val title: String = "",
    val subtitle: String = "",
    val size: String = "compact", // "compact" (1x1) or "wide" (2x1)
    val icon: String = "tune", // bolt, battery, memory, speed, shield, terminal, tune, wifi
    val readCommand: String = "",
    val unit: String = "",
    val refreshSeconds: Int = 5,
    val tapAction: String = "open_page", // "open_page", "open_webui", "refresh", "run_command"
    val tapCommand: String = "",
)

@Immutable
@Serializable
data class PluginCouiItem(
    val id: String,
    val type: String, // "metric", "switch", "slider", "dropdown", "button", "text"
    val title: String,
    val summary: String = "",
    val readCommand: String = "",
    val writeCommand: String = "", // replaces {{value}} with "1"/"0", slider int, or selected option
    val onValue: String = "1",
    val min: Int = 0,
    val max: Int = 100,
    val step: Int = 1,
    val unit: String = "",
    val options: List<String> = emptyList(),
    val requireRoot: Boolean = false,
)

@Immutable
@Serializable
data class PluginCouiSection(
    val title: String = "",
    val items: List<PluginCouiItem> = emptyList(),
)

@Immutable
@Serializable
data class PluginCouiPageSpec(
    val title: String = "",
    val subtitle: String = "",
    val sections: List<PluginCouiSection> = emptyList(),
)

@Immutable
@Serializable
data class PluginWebUiSpec(
    val entry: String = "webui/index.html",
    val title: String = "",
)

@Immutable
@Serializable
data class PluginStealthPresetSpec(
    val description: String = "",
    val customPaths: List<String> = emptyList(),
    val unameRelease: String = "",
)

@Immutable
@Serializable
data class PluginQuickActionSpec(
    val id: String,
    val title: String,
    val summary: String = "",
    val command: String,
    val requireRoot: Boolean = false,
)

@Immutable
@Serializable
data class PluginLifecycleSpec(
    val onInstallCommand: String = "",
    val onEnableCommand: String = "",
    val onDisableCommand: String = "",
    val restoreCommand: String = "",
    val uninstallCommand: String = "",
    val requireRoot: Boolean = false,
)

@Immutable
@Serializable
data class PluginThemeSpec(
    val accentColorHex: String? = null, // e.g. "#007AFF"
    val cardOpacity: Float? = null, // 0.10f..0.95f
    val cardBlurRadius: Float? = null, // 10f..90f
    val cardBorderEnabled: Boolean? = null,
    val cardBorderColorHex: String? = null, // e.g. "#660A84FF" (global card border override)
    val cardBorderWidthDp: Float? = null, // 0.5f..3.0f
    val cardSurfaceTintHex: String? = null, // e.g. "#140A84FF" (global card surface tint)
    val cardCornerRadiusDp: Float? = null, // 8f..32f
    val tabBarOpacity: Float? = null, // 0.10f..1.0f
    val tabBarBlurRadius: Float? = null, // 0f..80f
    val heroBgDim: Float? = null, // 0f..0.75f
)

@Immutable
@Serializable
data class PluginUiOverride(
    val ownerPluginId: String = "",
    val cardBorderColorHex: String? = null,
    val cardBorderWidthDp: Float? = null,
    val cardSurfaceTintHex: String? = null,
    val cardCornerRadiusDp: Float? = null,
) {
    val isActive: Boolean
        get() = cardBorderColorHex != null || cardSurfaceTintHex != null || cardCornerRadiusDp != null
}

@Immutable
@Serializable
data class PluginThemeSnapshot(
    val ownerPluginId: String = "",
    val keyColor: Int = 0,
    val miuixMonet: Boolean = true,
    val cardOpacity: Float = 0.72f,
    val cardBlurRadius: Float = 36f,
    val cardBorderEnabled: Boolean = true,
    val tabBarOpacity: Float = 0.72f,
    val tabBarBlurRadius: Float = 36f,
    val heroBgDim: Float = 0.25f,
)

@Immutable
@Serializable
data class PluginIconPackSpec(
    val description: String = "",
    /** Map of XenonSU icon slot id (e.g. "nav_home", "nav_extensions", "action_sort") -> relative path inside plugin dir (e.g. "icons/nav_home.png"). */
    val icons: Map<String, String> = emptyMap(),
    /** Whether bitmap icons should keep their original colors (false) or be tinted by the current theme color (true). */
    val tintable: Boolean = false,
)

@Immutable
@Serializable
data class PluginFontPackSpec(
    val description: String = "",
    /** Relative path to a .ttf or .otf font file inside the plugin dir, e.g. "fonts/custom.ttf". */
    val fontPath: String = "",
    /** Optional bold weight font path. */
    val boldFontPath: String = "",
)

@Immutable
@Serializable
data class PluginStringPackSpec(
    val description: String = "",
    /** Map of XenonSU string key (e.g. "nav_home", "nav_extensions", "home_title") -> replacement text. */
    val overrides: Map<String, String> = emptyMap(),
)

@Immutable
@Serializable
data class PluginUiSlotSpec(
    /** Target slot id: "home.top", "home.bottom", "superuser.top", "extensions.top", "settings.top", "settings.bottom". */
    val slot: String,
    val title: String,
    val subtitle: String = "",
    val badge: String = "",
    /** Optional shell command whose stdout replaces/appends subtitle. */
    val readCommand: String = "",
    /** "open_page", "open_webui", "open_dex", "run_command", "none" */
    val tapAction: String = "open_page",
    val tapCommand: String = "",
    val dexRoute: String = "main",
    val requireRoot: Boolean = false,
)

@Immutable
@Serializable
data class PluginDexCodeSpec(
    /** Relative path to compiled DEX inside plugin ZIP, e.g. "code/classes.dex". */
    val dexPath: String = "code/classes.dex",
    /** Fully qualified class name implementing me.weishu.kernelsu.plugin.api.XenonCodePlugin. */
    val entryClass: String = "",
    /** Optional named routes exposed by this DEX plugin via XenonHostApi.registerCustomView(). */
    val routes: List<String> = listOf("main"),
    val description: String = "",
)

@Immutable
@Serializable
data class PluginAutomationHookSpec(
    val id: String,
    /** Event name: "on_app_start", "on_module_install", "on_module_toggle", "on_stealth_apply", "on_plugin_enable". */
    val event: String,
    val command: String = "",
    val toastMessage: String = "",
    val requireRoot: Boolean = false,
)

@Immutable
@Serializable
data class XenonPluginManifest(
    val schemaVersion: Int = 1,
    val id: String,
    val name: String,
    val version: String,
    val versionCode: Int = 1,
    val author: String = "",
    val description: String = "",
    val minManagerVersion: Int = 10200,
    val capabilities: List<PluginCapability> = emptyList(),
    val permissions: List<String> = emptyList(),
    val homeWidget: PluginHomeWidgetSpec? = null,
    val couiPage: PluginCouiPageSpec? = null,
    val webui: PluginWebUiSpec? = null,
    val stealthPreset: PluginStealthPresetSpec? = null,
    val quickActions: List<PluginQuickActionSpec> = emptyList(),
    val themePack: PluginThemeSpec? = null,
    val iconPack: PluginIconPackSpec? = null,
    val fontPack: PluginFontPackSpec? = null,
    val stringPack: PluginStringPackSpec? = null,
    val uiSlots: List<PluginUiSlotSpec> = emptyList(),
    val dexCode: PluginDexCodeSpec? = null,
    val automationHooks: List<PluginAutomationHookSpec> = emptyList(),
    val lifecycle: PluginLifecycleSpec? = null,
) {
    fun hasRestoreSupport(): Boolean =
        !lifecycle?.restoreCommand.isNullOrBlank() ||
            !lifecycle?.uninstallCommand.isNullOrBlank() ||
            themePack != null ||
            iconPack != null ||
            fontPack != null ||
            stringPack != null ||
            dexCode != null ||
            (stealthPreset != null && stealthPreset.customPaths.isNotEmpty())
    fun parsedPermissions(): List<PluginPermission> =
        permissions.mapNotNull { PluginPermission.fromWire(it) }.distinct()

    fun hasPermission(perm: PluginPermission): Boolean =
        permissions.any { it.equals(perm.wire, ignoreCase = true) }

    fun hasHighRiskPermissions(): Boolean =
        parsedPermissions().any { it.isHighRisk }
}

@Immutable
data class InstalledXenonPlugin(
    val manifest: XenonPluginManifest,
    val installDirPath: String,
    val enabled: Boolean = true,
    val pinnedToHome: Boolean = false,
    val installedAt: Long = 0L,
    val sha256: String = "",
) {
    val id: String get() = manifest.id
}

@Immutable
@Serializable
data class PluginStoreEntry(
    val id: String,
    val name: String,
    val version: String,
    val versionCode: Int = 1,
    val author: String = "",
    val description: String = "",
    val category: String = "general",
    val capabilities: List<PluginCapability> = emptyList(),
    val permissions: List<String> = emptyList(),
    val downloadUrl: String = "",
    val sha256: String = "",
    val builtInDemoId: String? = null,
)

@Immutable
@Serializable
data class PluginStoreIndex(
    val schemaVersion: Int = 1,
    val name: String = "XenonSU Official Plugins",
    val updatedAt: String = "",
    val plugins: List<PluginStoreEntry> = emptyList(),
)

@Immutable
data class PluginZipInspection(
    val manifest: XenonPluginManifest,
    val sha256: String,
    val fileCount: Int,
    val totalUncompressedBytes: Long,
    val scriptFiles: List<String>,
    val staticWarnings: List<String>,
    val sourcePath: String,
)
