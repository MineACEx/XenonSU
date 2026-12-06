package me.weishu.kernelsu.ui.screen.settings

import androidx.compose.runtime.Immutable
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import me.weishu.kernelsu.ui.UiMode

@Immutable
data class SettingsUiState(
    val uiMode: String = UiMode.DEFAULT_VALUE,
    val checkUpdate: Boolean = true,
    val checkModuleUpdate: Boolean = true,
    val themeMode: Int = 0,
    val miuixMonet: Boolean = false,
    val keyColor: Int = 0,
    val colorStyle: String = PaletteStyle.TonalSpot.name,
    val colorSpec: String = ColorSpec.SpecVersion.SPEC_2025.name,
    val enablePredictiveBack: Boolean = true,
    val enableSwipeDismiss: Boolean = true,
    val pagerInterceptionMode: Int = 1,
    val enableBlur: Boolean = true,
    val enableFloatingBottomBar: Boolean = false,
    val enableFloatingBottomBarBlur: Boolean = false,
    val enableNavigationBadge: Boolean = true,
    val pageScale: Float = 1.0f,
    /** Mask the middle of the device fingerprint on the home card until long-pressed. */
    val hideFingerprint: Boolean = false,
    /** Take the accent colour from the chosen launcher icon. */
    val accentFollowsIcon: Boolean = false,
    val moduleDescriptionMaxLines: Int = 4,
    val enableWebDebugging: Boolean = false,
    /** Key of the [me.weishu.kernelsu.data.repository.LauncherIcon] the user picked. */
    val launcherIcon: String = "xenon",

    // Su Compat
    val suCompatStatus: String = "",
    val suCompatMode: Int = 0, // 0: enable default, 1: disable until reboot, 2: disable always
    val isSuEnabled: Boolean = false,

    // Kernel Umount
    val kernelUmountStatus: String = "",
    val isKernelUmountEnabled: Boolean = false,

    // SELinux Hide
    val selinuxHideStatus: String = "",
    val isSelinuxHideEnabled: Boolean = false,

    // SU Log
    val sulogStatus: String = "",
    val isSulogEnabled: Boolean = false,

    // Umount Modules
    val isDefaultUmountModules: Boolean = false,

    // ADB Root
    val adbRootStatus: String = "",
    val isAdbRootEnabled: Boolean = false,

    // Shell SU ADB Only
    val shellSuAdbOnlyStatus: String = "",
    val isShellSuAdbOnlyEnabled: Boolean = false,

    val isLkmMode: Boolean = false,
    val isLateLoadMode: Boolean = false,

    // Auto Jailbreak
    val autoJailbreak: Boolean = false,

    // Soft Reboot
    val useSoftReboot: Boolean = false,
    /** Route GitHub downloads through a public mirror. */
    val githubMirror: Boolean = false,
    // Custom background & frosted glass cards
    val customBackgroundEnabled: Boolean = false,
    val hasCustomBackground: Boolean = false,
    val customBackgroundCardBlur: Boolean = false,
    val customBackgroundDim: Float = 0.25f,
    val customBackgroundCardOpacity: Float = 0.62f,
    val customBackgroundCardBlurRadius: Float = 44f,
    val customBackgroundCardBorder: Boolean = true,
    val tabBarOpacity: Float = 0.72f,
    val tabBarBlurRadius: Float = 36f,
    val customBackgroundVersion: Long = 0L,
    val heroBgEnabled: Boolean = false,
    val hasHeroBg: Boolean = false,
    val heroBgDim: Float = 0.32f,
    val heroBgVersion: Long = 0L,
)

@Immutable
data class SettingsScreenActions(
    val onSetCheckUpdate: (Boolean) -> Unit,
    val onSetCheckModuleUpdate: (Boolean) -> Unit,
    val onOpenTheme: () -> Unit,
    val onSetUiModeIndex: (Int) -> Unit,
    val onOpenProfileTemplate: () -> Unit,
    val onSetSuCompatMode: (Int) -> Unit,
    val onSetKernelUmountEnabled: (Boolean) -> Unit,
    val onSetSelinuxHideEnabled: (Boolean) -> Unit,
    val onOpenStealth: () -> Unit = {},
    val onSetSulogEnabled: (Boolean) -> Unit,
    val onSetAdbRootEnabled: (Boolean) -> Unit,
    val onSetShellSuAdbOnlyEnabled: (Boolean) -> Unit,
    val onSetDefaultUmountModules: (Boolean) -> Unit,
    val onSetEnableWebDebugging: (Boolean) -> Unit,
    val onSetLauncherIcon: (String) -> Unit,
    val onSetAccentFollowsIcon: (Boolean) -> Unit,
    val onSetAutoJailbreak: (Boolean) -> Unit,
    val onSetGithubMirror: (Boolean) -> Unit,
    val onSetUseSoftReboot: (Boolean) -> Unit,
    val onOpenLabSettings: () -> Unit,
    val onOpenBackup: () -> Unit,
    val onOpenPartitionBackup: () -> Unit,
    val onOpenAbout: () -> Unit,
    val onOpenPlugins: () -> Unit = {},
)
