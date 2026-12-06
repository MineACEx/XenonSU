package me.weishu.kernelsu.ui.navigation3

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import me.weishu.kernelsu.ui.screen.flash.FlashIt
import me.weishu.kernelsu.ui.screen.modulerepo.RepoModuleArg
import me.weishu.kernelsu.ui.screen.scriptrun.ScriptRunArg
import me.weishu.kernelsu.ui.util.FlashItSerializer
import me.weishu.kernelsu.ui.util.RepoModuleArgSerializer
import me.weishu.kernelsu.ui.util.ScriptRunArgSerializer
import me.weishu.kernelsu.ui.util.TemplateInfoSerializer
import me.weishu.kernelsu.ui.viewmodel.TemplateViewModel
import io.github.suqi8.coui.kmp.nav.core.NavKey

/**
 * Type-safe navigation keys for miuix-nav.
 * Each destination is a NavKey (data object/data class) and can be saved/restored in the back stack.
 */
@Serializable
sealed interface Route : NavKey, Parcelable {
    @Parcelize
    @Serializable
    data object Main : Route

    @Parcelize
    @Serializable
    data object Home : Route

    @Parcelize
    @Serializable
    data object SuperUser : Route

    @Parcelize
    @Serializable
    data object Module : Route

    @Parcelize
    @Serializable
    data object Settings : Route

    @Parcelize
    @Serializable
    data object About : Route

    @Parcelize
    @Serializable
    data object Sulog : Route

    /** Pick which apps stay out of the superuser list. */
    @Parcelize
    @Serializable
    data object HiddenApps : Route

    /** Kernel-level per-app stealth cloaking & probe radar. */
    @Parcelize
    @Serializable
    data object Stealth : Route

    /** XenonSU Plugin Center (installed plugins + local .zip import). */
    @Parcelize
    @Serializable
    data object Plugins : Route

    /** Dedicated online Plugin Store page (mirrors ModuleRepo). */
    @Parcelize
    @Serializable
    data object PluginStore : Route

    /** Native COUI declarative page rendered from a plugin's manifest. */
    @Parcelize
    @Serializable
    data class PluginCouiPage(val pluginId: String) : Route

    /** Isolated Monet-themed WebUI host for a XenonSU plugin. */
    @Parcelize
    @Serializable
    data class PluginWebUi(val pluginId: String) : Route

    /** Dynamic DEX View / ComposeView host for a compiled XenonCodePlugin route. */
    @Parcelize
    @Serializable
    data class PluginDexView(val pluginId: String, val routeKey: String = "main") : Route

    /** Dedicated studio for creating/editing a custom Home dashboard card. */
    @Parcelize
    @Serializable
    data class CustomCardEditor(val slotId: String) : Route

    @Parcelize
    @Serializable
    data object ColorPalette : Route

    @Parcelize
    @Serializable
    data object AppProfileTemplate : Route

    @Parcelize
    @Serializable
    data class TemplateEditor(
        @Serializable(with = TemplateInfoSerializer::class) val template: TemplateViewModel.TemplateInfo,
        val readOnly: Boolean
    ) : Route

    @Parcelize
    @Serializable
    data class AppProfile(val uid: Int) : Route

    @Parcelize
    @Serializable
    data object Install : Route

    @Parcelize
    @Serializable
    data class ModuleRepoDetail(@Serializable(with = RepoModuleArgSerializer::class) val module: RepoModuleArg) : Route

    @Parcelize
    @Serializable
    data object ModuleRepo : Route

    @Parcelize
    @Serializable
    data class Flash(@Serializable(with = FlashItSerializer::class) val flashIt: FlashIt) : Route

    @Parcelize
    @Serializable
    data class ExecuteModuleAction(val moduleId: String, val fromShortcut: Boolean = false) : Route

    @Parcelize
    @Serializable
    data class ScriptRun(@Serializable(with = ScriptRunArgSerializer::class) val arg: ScriptRunArg) : Route

    /** The lab home: one row per registered feature. */
    @Parcelize
    @Serializable
    data object Lab : Route

    /** The AI lab's provider settings. */
    @Parcelize
    @Serializable
    data object LabSettings : Route

    /** The module-conflict report page. */
    @Parcelize
    @Serializable
    data object LabConflict : Route

    /** The module picker for explanations. */
    @Parcelize
    @Serializable
    data object LabExplain : Route

    /** The explanation of one module, as its own pushed page. */
    @Parcelize
    @Serializable
    data class LabExplainDetail(val moduleId: String) : Route

    /** Pre-flash read-only AI security audit of a local module ZIP. */
    @Parcelize
    @Serializable
    data object LabZipAudit : Route

    /** Export and restore the configuration groups. */
    @Parcelize
    @Serializable
    data object Backup : Route

    /** Image boot-class partitions to Download. Read-only; restoring is a fastboot job. */
    @Parcelize
    @Serializable
    data object PartitionBackup : Route
}
