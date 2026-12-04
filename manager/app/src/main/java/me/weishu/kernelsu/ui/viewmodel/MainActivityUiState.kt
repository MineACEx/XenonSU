package me.weishu.kernelsu.ui.viewmodel

import androidx.compose.runtime.Immutable
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.theme.AppSettings

@Immutable
data class MainActivityUiState(
    val appSettings: AppSettings,
    val pageScale: Float,
    val enableBlur: Boolean,
    val enableFloatingBottomBar: Boolean,
    val enableFloatingBottomBarBlur: Boolean,
    val enableNavigationBadge: Boolean,
    val enableSwipeDismiss: Boolean,
    val pagerInterceptionMode: Int,
    val moduleDescriptionMaxLines: Int = 4,
    val uiMode: UiMode,
    /** The launcher mark whose colour the accent follows. */
    val launcherIcon: String = "xenon",
    /** Whether colour-bearing controls take their accent from that mark. */
    val accentFollowsIcon: Boolean = false,
    val customBackgroundEnabled: Boolean = false,
    val customBackgroundCardBlur: Boolean = false,
    val customBackgroundDim: Float = 0.25f,
    val customBackgroundCardOpacity: Float = 0.62f,
    val customBackgroundCardBlurRadius: Float = 44f,
    val customBackgroundCardBorder: Boolean = true,
    val tabBarOpacity: Float = 0.72f,
    val tabBarBlurRadius: Float = 36f,
    val customBackgroundVersion: Long = 0L,
    val heroBgEnabled: Boolean = false,
    val heroBgDim: Float = 0.32f,
    val heroBgVersion: Long = 0L,
)
