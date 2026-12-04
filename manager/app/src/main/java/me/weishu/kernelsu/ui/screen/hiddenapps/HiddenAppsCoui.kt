package me.weishu.kernelsu.ui.screen.hiddenapps

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.AppIconImage
import me.weishu.kernelsu.ui.component.coui.CardRowDivider
import me.weishu.kernelsu.ui.theme.LocalEnableBlur
import me.weishu.kernelsu.ui.util.BlurredBar
import me.weishu.kernelsu.ui.util.LocalCustomBgActive
import me.weishu.kernelsu.ui.util.pageContainerColor
import me.weishu.kernelsu.ui.util.glassCardColors
import me.weishu.kernelsu.ui.util.glassCardModifier
import me.weishu.kernelsu.ui.util.rememberBlurBackdrop
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.InfiniteProgressIndicator
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.preference.SwitchPreference
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment

/**
 * Pick which apps never appear in the superuser list.
 *
 * Rows are built with [items] rather than composed up front: the installed app list is a few
 * hundred entries, and composing them all at once in a single `item {}` made the page stutter and
 * allocate every switch before the first frame.
 */
@Composable
fun HiddenAppsScreenCoui(
    state: HiddenAppsUiState,
    actions: HiddenAppsActions,
) {
    val enableBlur = LocalEnableBlur.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    val scrollBehavior = COUIScrollBehavior()
    val dynamicTopPadding by remember {
        derivedStateOf { 12.dp * (1f - scrollBehavior.state.collapsedFraction) }
    }
    val backdrop = rememberBlurBackdrop(enableBlur)
    val blurActive = backdrop != null
    val barColor = if (blurActive || LocalCustomBgActive.current) Color.Transparent else colorScheme.backgroundWithCard

    val visible = remember(state.apps, state.query) {
        val q = state.query.trim()
        if (q.isEmpty()) state.apps
        else state.apps.filter {
            it.label.contains(q, ignoreCase = true) || it.packageName.contains(q, ignoreCase = true)
        }
    }

    Scaffold(
        containerColor = pageContainerColor(),
        topBar = {
            BlurredBar(backdrop = backdrop, scrollBehavior = scrollBehavior) {
                TopAppBar(
                    color = barColor,
                    title = stringResource(R.string.hidden_apps_title),
                    navigationIcon = {
                        IconButton(onClick = actions.onBack) {
                            val layoutDirection = LocalLayoutDirection.current
                            Icon(
                                modifier = Modifier.graphicsLayer {
                                    if (layoutDirection == LayoutDirection.Rtl) scaleX = -1f
                                },
                                imageVector = COUIIcons.Back,
                                contentDescription = null,
                                tint = colorScheme.labelPrimary,
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior,
                    // Same bar as the other pages: no rule under the title, which was the thin
                    // line plus dim band left over from the first pass.
                    showDivider = false,
                    bottomContent = {
                        HiddenAppsSearchBar(
                            query = state.query,
                            onQueryChange = actions.onQueryChange,
                            topPadding = dynamicTopPadding,
                        )
                    },
                )
            }
        },
        modifier = Modifier.fillMaxHeight(),
    ) { innerPadding ->
        // The backdrop must wrap only the scrolling content, inside the Scaffold: putting
        // layerBackdrop on the Scaffold's own modifier makes the backdrop sample the container it
        // is recorded into, and HWUI recurses through RenderTree until the stack overflows.
        Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxHeight()
                    .scrollEndHaptic()
                    .overScrollVertical()
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding() + 16.dp,
                ),
                overscrollEffect = null,
            ) {
                item {
                    Text(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                        text = stringResource(R.string.hidden_apps_summary),
                        color = colorScheme.labelSecondary,
                        fontSize = androidx.compose.ui.unit.TextUnit(13f, androidx.compose.ui.unit.TextUnitType.Sp),
                    )
                }
                items(
                    items = visible,
                    key = { it.packageName },
                ) { app ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp).glassCardModifier(),
                        colors = glassCardColors(),
                    ) {
                        HiddenAppRow(
                            app = app,
                            checked = app.packageName in state.hidden,
                            onCheckedChange = { actions.onToggle(app.packageName, it) },
                        )
                    }
                }
                if (visible.isEmpty()) {
                    // While the superuser screen's scan is still running the app cache is empty, so
                    // show the spinner rather than the "nothing to list" message.
                    val stillLoading = state.apps.isEmpty()
                    item {
                        if (stillLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                InfiniteProgressIndicator(color = colorScheme.primary)
                            }
                        } else {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 4.dp).glassCardModifier(),
                                colors = glassCardColors(),
                            ) {
                                Text(
                                    modifier = Modifier.padding(16.dp),
                                    text = stringResource(R.string.hidden_apps_empty),
                                    color = colorScheme.labelSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HiddenAppRow(
    app: HiddenAppEntry,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    // Same icon treatment as the superuser list: AppIconImage resolves the icon in a launched
    // effect for the rows that are actually on screen, caches it, and shows a placeholder box
    // until it arrives. Only visible rows ever ask for one.
    SwitchPreference(
        title = app.label,
        summary = app.packageName,
        startAction = {
            AppIconImage(
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(40.dp),
                packageInfo = app.packageInfo,
                label = app.label,
            )
        },
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
