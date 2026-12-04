package me.weishu.kernelsu.ui.screen.colorpalette

import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import me.weishu.kernelsu.KernelSUApplication
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.theme.ColorMode
import me.weishu.kernelsu.ui.viewmodel.SettingsViewModel

@Composable
fun ColorPaletteScreen() {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val activity = LocalActivity.current
    val viewModel = viewModel<SettingsViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pickBackgroundLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.saveCustomBackgroundImage(context, uri)
        }
    }
    val openImagePicker: () -> Unit = {
        pickBackgroundLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }
    val pickHeroBgLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.saveHeroBgImage(context, uri)
        }
    }
    val openHeroImagePicker: () -> Unit = {
        pickHeroBgLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }
    val currentPaletteStyle = try {
        PaletteStyle.valueOf(uiState.colorStyle)
    } catch (_: Exception) {
        PaletteStyle.TonalSpot
    }
    val currentColorSpec = try {
        ColorSpec.SpecVersion.valueOf(uiState.colorSpec)
    } catch (_: Exception) {
        ColorSpec.SpecVersion.SPEC_2025
    }
    val state = ColorPaletteUiState(
        uiState = uiState,
        currentColorMode = ColorMode.fromValue(uiState.themeMode),
        currentPaletteStyle = currentPaletteStyle,
        currentColorSpec = currentColorSpec,
    )
    val actions = ColorPaletteScreenActions(
        onBack = dropUnlessResumed { navigator.pop() },
        onSetThemeMode = viewModel::setThemeMode,
        onSetMiuixMonet = viewModel::setMiuixMonet,
        onSetKeyColor = viewModel::setKeyColor,
        onSetColorMode = viewModel::setColorMode,
        onSetColorStyle = viewModel::setColorStyle,
        onSetColorSpec = viewModel::setColorSpec,
        onSetEnableBlur = viewModel::setEnableBlur,
        onSetEnableFloatingBottomBar = viewModel::setEnableFloatingBottomBar,
        onSetEnableFloatingBottomBarBlur = viewModel::setEnableFloatingBottomBarBlur,
        onSetEnableNavigationBadge = viewModel::setEnableNavigationBadge,
        onSetEnablePredictiveBack = {
            viewModel.setEnablePredictiveBack(it)
            KernelSUApplication.setEnableOnBackInvokedCallback(context.applicationInfo, it)
            activity?.recreate()
        },
        onSetEnableSwipeDismiss = viewModel::setEnableSwipeDismiss,
        onSetPagerInterceptionMode = viewModel::setPagerInterceptionMode,
        onSetPageScale = viewModel::setPageScale,
        onSetHideFingerprint = viewModel::setHideFingerprint,
        onSetModuleDescriptionMaxLines = viewModel::setModuleDescriptionMaxLines,
        onSetLauncherIcon = viewModel::setLauncherIcon,
        onSetAccentFollowsIcon = viewModel::setAccentFollowsIcon,
        onSetCustomBackgroundEnabled = { enabled ->
            if (enabled && !uiState.hasCustomBackground) {
                openImagePicker()
            } else {
                viewModel.setCustomBackgroundEnabled(enabled)
            }
        },
        onPickCustomBackground = openImagePicker,
        onClearCustomBackground = viewModel::clearCustomBackgroundImage,
        onSetCustomBackgroundCardBlur = viewModel::setCustomBackgroundCardBlur,
        onSetCustomBackgroundDim = viewModel::setCustomBackgroundDim,
        onSetCustomBackgroundCardOpacity = viewModel::setCustomBackgroundCardOpacity,
        onSetCustomBackgroundCardBlurRadius = viewModel::setCustomBackgroundCardBlurRadius,
        onSetCustomBackgroundCardBorder = viewModel::setCustomBackgroundCardBorder,
        onSetTabBarOpacity = viewModel::setTabBarOpacity,
        onSetTabBarBlurRadius = viewModel::setTabBarBlurRadius,
        onSetHeroBgEnabled = { enabled ->
            if (enabled && !uiState.hasHeroBg) {
                openHeroImagePicker()
            } else {
                viewModel.setHeroBgEnabled(enabled)
            }
        },
        onPickHeroBg = openHeroImagePicker,
        onClearHeroBg = viewModel::clearHeroBgImage,
        onSetHeroBgDim = viewModel::setHeroBgDim,
    )

    when (LocalUiMode.current) {
        UiMode.Coui -> ColorPaletteScreenCoui(state, actions)
        UiMode.Material -> ColorPaletteScreenMaterial(state, actions)
    }
}
