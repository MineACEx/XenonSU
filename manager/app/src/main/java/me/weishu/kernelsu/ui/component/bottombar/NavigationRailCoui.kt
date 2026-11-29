package me.weishu.kernelsu.ui.component.bottombar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.repository.SettingsRepositoryImpl
import me.weishu.kernelsu.ui.LocalMainPagerState
import io.github.suqi8.coui.kmp.basic.NavigationRail
import io.github.suqi8.coui.kmp.basic.NavigationRailDisplayMode
import io.github.suqi8.coui.kmp.basic.NavigationRailItem
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun NavigationRailCoui(
    navigationBadge: NavigationBadgeState,
    modifier: Modifier = Modifier,
) {
    val fullFeatured = Natives.isFullFeatured()
    if (!fullFeatured) return

    val mainState = LocalMainPagerState.current

    val items = BottomBarDestination.entries.map { destination ->
        Pair(stringResource(destination.label), destination.icon)
    }
    val settingsRepo = remember { SettingsRepositoryImpl() }
    // COUI replaced the mutable rail state with a display mode; keep the same persisted setting.
    val expanded = settingsRepo.navigationRailExpanded
    LaunchedEffect(expanded) {
        // The setting is only written from the settings screen; nothing to mirror back here.
    }

    NavigationRail(
        modifier = modifier,
        color = COUITheme.colorScheme.backgroundWithCard,
        mode = if (expanded) {
            NavigationRailDisplayMode.IconAndText
        } else {
            NavigationRailDisplayMode.IconOnly
        },
    ) {
        items.forEachIndexed { index, (label, icon) ->
            NavigationRailItem(
                selected = mainState.selectedPage == index,
                onClick = {
                    mainState.animateToPage(index)
                },
                icon = icon,
                label = label,
                badge = navigationBadgeCountFor(index, navigationBadge),
            )
        }
    }
}
