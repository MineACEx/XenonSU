package me.weishu.kernelsu.ui.screen.colorpalette

import androidx.compose.runtime.Immutable
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import me.weishu.kernelsu.ui.screen.settings.SettingsUiState
import me.weishu.kernelsu.ui.theme.ColorMode

@Immutable
data class ColorPaletteUiState(
    val uiState: SettingsUiState,
    val currentColorMode: ColorMode,
    val currentPaletteStyle: PaletteStyle,
    val currentColorSpec: ColorSpec.SpecVersion,
)

@Immutable
data class ColorPaletteScreenActions(
    val onBack: () -> Unit,
    val onSetThemeMode: (Int) -> Unit,
    val onSetMiuixMonet: (Boolean) -> Unit,
    val onSetKeyColor: (Int) -> Unit,
    val onSetColorMode: (ColorMode) -> Unit,
    val onSetColorStyle: (String) -> Unit,
    val onSetColorSpec: (String) -> Unit,
    val onSetEnableBlur: (Boolean) -> Unit,
    val onSetEnableFloatingBottomBar: (Boolean) -> Unit,
    val onSetEnableFloatingBottomBarBlur: (Boolean) -> Unit,
    val onSetEnableNavigationBadge: (Boolean) -> Unit,
    val onSetEnablePredictiveBack: (Boolean) -> Unit,
    val onSetEnableSwipeDismiss: (Boolean) -> Unit,
    val onSetPagerInterceptionMode: (Int) -> Unit,
    val onSetPageScale: (Float) -> Unit,
    val onSetHideFingerprint: (Boolean) -> Unit,
    val onSetModuleDescriptionMaxLines: (Int) -> Unit,
    val onSetLauncherIcon: (String) -> Unit,
    val onSetAccentFollowsIcon: (Boolean) -> Unit,
    val onSetCustomBackgroundEnabled: (Boolean) -> Unit,
    val onPickCustomBackground: () -> Unit,
    val onClearCustomBackground: () -> Unit,
    val onSetCustomBackgroundCardBlur: (Boolean) -> Unit,
    val onSetCustomBackgroundDim: (Float) -> Unit,
    val onSetCustomBackgroundCardOpacity: (Float) -> Unit,
    val onSetCustomBackgroundCardBlurRadius: (Float) -> Unit,
    val onSetCustomBackgroundCardBorder: (Boolean) -> Unit,
    val onSetTabBarOpacity: (Float) -> Unit,
    val onSetTabBarBlurRadius: (Float) -> Unit,
    val onSetHeroBgEnabled: (Boolean) -> Unit = {},
    val onPickHeroBg: () -> Unit = {},
    val onClearHeroBg: () -> Unit = {},
    val onSetHeroBgDim: (Float) -> Unit = {},
)
