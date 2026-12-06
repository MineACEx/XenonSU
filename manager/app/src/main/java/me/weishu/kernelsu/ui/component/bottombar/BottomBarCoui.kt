package me.weishu.kernelsu.ui.component.bottombar

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cottage
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Cottage
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.LocalMainPagerState
import me.weishu.kernelsu.ui.theme.LocalEnableFloatingBottomBar
import me.weishu.kernelsu.ui.theme.LocalEnableFloatingBottomBarBlur
import me.weishu.kernelsu.ui.util.BlurredBar
import me.weishu.kernelsu.ui.util.LocalCustomBgLivePreview
import me.weishu.kernelsu.ui.util.LocalCustomBgState
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBar
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBarDefaults
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBarItem
import io.github.suqi8.coui.kmp.basic.NavigationBar
import io.github.suqi8.coui.kmp.basic.NavigationBarDisplayMode
import io.github.suqi8.coui.kmp.basic.NavigationBarItem
import io.github.suqi8.coui.kmp.basic.NavigationItem
import io.github.suqi8.coui.kmp.blur.Backdrop
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.effect.LocalMaterialBackdrop
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * The manager's bottom navigation in COUI.
 *
 * Both forms are the library's own widgets: [NavigationBar] for the filled bar and
 * [FloatingNavigationBar] for the floating capsule. The manager used to wrap the floating form in
 * a Miuix-specific [me.weishu.kernelsu.ui.component.FloatingBottomBar] port; that widget carried its
 * own pointerInput that swallowed taps, so this now uses the COUI capsule directly.
 */
@Composable
fun BottomBarCoui(
    blurBackdrop: LayerBackdrop?,
    backdrop: Backdrop,
    navigationBadge: NavigationBadgeState,
    modifier: Modifier,
) {
    val fullFeatured = Natives.isFullFeatured()
    if (!fullFeatured) return

    val mainState = LocalMainPagerState.current
    val enableFloatingBottomBar = LocalEnableFloatingBottomBar.current
    val enableFloatingBottomBarBlur = LocalEnableFloatingBottomBarBlur.current

    val items = BottomBarDestination.entries.map { destination ->
        NavigationItem(
            label = stringResource(destination.label),
            icon = destination.icon,
        )
    }
    val bgState = LocalCustomBgState.current
    val livePreview = LocalCustomBgLivePreview.current
    val tabOpacity = (livePreview?.tabBarOpacityOverride ?: bgState.tabBarOpacity).coerceIn(0.10f, 1.0f)
    if (!enableFloatingBottomBar) {
        BlurredBar(blurBackdrop) {
            NavigationBar(
                modifier = modifier,
                color = if (blurBackdrop != null) {
                    COUITheme.colorScheme.backgroundWithCard.copy(alpha = (tabOpacity * 0.45f).coerceIn(0f, 0.85f))
                } else {
                    COUITheme.colorScheme.backgroundWithCard.copy(alpha = tabOpacity)
                },
                mode = NavigationBarDisplayMode.IconAndText,
            ) {
                BottomBarDestination.entries.forEachIndexed { index, destination ->
                    val selected = mainState.selectedPage == index
                    NavigationBarItem(
                        modifier = Modifier.weight(1f),
                        icon = if (selected) destination.icon else destination.iconUnselected,
                        label = stringResource(destination.label),
                        selected = selected,
                        onClick = { mainState.animateToPage(index) },
                        badge = navigationBadgeCountFor(index, navigationBadge),
                    )
                }
            }
        }
    } else {
        // Equal margins on all three sides. FloatingNavigationBar already keeps the capsule clear
        // of the navigation bar through its own defaultWindowInsetsPadding, so adding the inset
        // here as well pushed the bar up twice; only the side margin is ours to apply.
        val sideMargin = FloatingNavigationBarDefaults.HorizontalOutSidePadding
        val materialBackdrop = LocalMaterialBackdrop.current
        FloatingNavigationBar(
            modifier = modifier.padding(
                start = sideMargin,
                end = sideMargin,
                bottom = sideMargin,
            ),
            // The capsule's own navigation-bar inset is switched off: the Scaffold already
            // reserves the navigation-bar height for its bottomBar slot, so leaving it on added
            // the inset a second time and pushed the bar far off the screen edge.
            defaultWindowInsetsPadding = false,
            // Caption-bar inset is handled by the Scaffold slot, so the capsule must not add it.
            //
            // materialEffect is driven by the backdrop alone, not by the blur switch. The capsule's
            // frost is the whole point of the floating form: gating it on a second preference meant
            // any state where that preference lagged (or was never persisted) left the bar flat even
            // though the user had turned 凝光视效 on. When the backdrop is present the glass is drawn;
            // when it is not (blur disabled or no render-effect support) COUI falls back to its own
            // opaque fill by itself.
            materialEffect = materialBackdrop != null,
        ) {
            BottomBarDestination.entries.forEachIndexed { index, destination ->
                val selected = mainState.selectedPage == index
                FloatingNavigationBarItem(
                    selected = selected,
                    onClick = { mainState.animateToPage(index) },
                    icon = if (selected) destination.icon else destination.iconUnselected,
                    label = stringResource(destination.label),
                    badge = navigationBadgeCountFor(index, navigationBadge),
                )
            }
        }
    }
}

enum class BottomBarDestination(
    @get:StringRes val label: Int,
    val icon: ImageVector,
    /** Drawn while the tab is not selected. */
    val iconUnselected: ImageVector,
) {
    Home(R.string.home, Icons.Rounded.Cottage, Icons.Outlined.Cottage),
    SuperUser(R.string.superuser, Icons.Rounded.Shield, Icons.Outlined.Shield),
    Module(R.string.nav_extensions, Icons.Rounded.Extension, Icons.Outlined.Extension),
    Setting(R.string.settings, Icons.Rounded.Settings, Icons.Outlined.Settings)
}

/**
 * The badge count a COUI navigation item should show for [index], or null for no badge.
 *
 * COUI's NavigationBarItem / NavigationRailItem / FloatingNavigationBarItem all take an `Int?`
 * badge and draw the COUI dot or count capsule themselves, so the manager no longer composes a
 * Badge of its own.
 */
internal fun navigationBadgeCountFor(
    index: Int,
    state: NavigationBadgeState,
): Int? = badgeFor(index, state)?.count?.takeIf { it > 0 }
