package me.weishu.kernelsu.ui.screen.lab

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.weishu.kernelsu.R
import io.github.suqi8.coui.kmp.basic.IconButton
import me.weishu.kernelsu.ui.component.markdown.MarkdownContent
import me.weishu.kernelsu.ui.theme.LocalEnableBlur
import me.weishu.kernelsu.ui.util.BlurredBar
import me.weishu.kernelsu.ui.util.LocalCustomBgActive
import me.weishu.kernelsu.ui.util.pageContainerColor
import me.weishu.kernelsu.ui.util.glassCardColors
import me.weishu.kernelsu.ui.util.glassCardModifier
import me.weishu.kernelsu.ui.util.Motion
import me.weishu.kernelsu.ui.util.rememberBlurBackdrop
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.ButtonMaterial
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.CircularProgressIndicator
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.icon.basic.ArrowRight
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.icon.extended.Delete
import io.github.suqi8.coui.kmp.icon.extended.Refresh
import io.github.suqi8.coui.kmp.icon.extended.Share
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic

/**
 * The module explanation page, COUI build.
 *
 * Two shapes on one page: a picker before a module is chosen, the answer after. The chosen module
 * stays named at the top throughout, because an explanation with no subject on screen is a wall
 * of prose the reader has to guess the subject of.
 */
@Composable
fun LabExplainScreenCoui(state: LabExplainUiState, actions: LabExplainActions) {
    val enableBlur = LocalEnableBlur.current
    // Local, not in the screen state: this is a transient question about the answer, and the
    // shared state should not have to care about a dialog.
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val scrollBehavior = COUIScrollBehavior()
    val backdrop = rememberBlurBackdrop(enableBlur)
    val barColor = if (backdrop != null || LocalCustomBgActive.current) Color.Transparent else colorScheme.surface
    val layoutDirection = LocalLayoutDirection.current

    Scaffold(
        containerColor = pageContainerColor(),
        topBar = {
            BlurredBar(backdrop = backdrop, scrollBehavior = scrollBehavior) {
                TopAppBar(
                    color = barColor,
                    title = stringResource(R.string.lab_explain_title),
                    navigationIcon = {
                        IconButton(onClick = actions.onBack) {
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
                    // The answer's own actions live in a row under the answer card, matching the
                    // conflict page. In the toolbar they sat at the opposite end of the screen from
                    // the text they act on, and they duplicated what the row now does.
                    scrollBehavior = scrollBehavior,
                    showDivider = false,
                )
            }
        },
        // The action lives in the bottom bar, exactly as on the conflict page: a full-width
        // capsule button above the nav bar. It was a small TextButton inside the header card,
        // which put the primary action of the page in a place the thumb does not reach and made
        // the two AI pages look like different products.
        //
        // Hidden once there is an answer and nothing is running: the page then shows the answer,
        // and re-running is a deliberate act reachable from the toolbar.
        bottomBar = {
            if (state.selected != null && (state.running || !state.hasAnswer)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp)
                        .padding(bottom = 32.dp),
                ) {
                    Button(
                        onClick = if (state.running) actions.onCancel else actions.onRun,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        enabled = state.running || state.configured,
                        minHeight = 0.dp,
                        insideMargin = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        material = ButtonMaterial.Auto,
                        pressScaleEnabled = true,
                        colors = if (state.running) ButtonDefaults.buttonColors()
                        else ButtonDefaults.buttonColorsPrimary(),
                    ) {
                        Text(
                            text = stringResource(
                                if (state.running) R.string.lab_stop else R.string.lab_explain_run
                            ),
                            fontSize = 16.sp,
                        )
                    }
                }
            }
        },
        popupHost = {
            OverlayDialog(
                show = showDeleteConfirm,
                title = stringResource(R.string.lab_delete_title),
                onDismissRequest = { showDeleteConfirm = false },
                content = {
                    Text(
                        text = stringResource(R.string.lab_delete_body),
                        modifier = Modifier.padding(horizontal = 24.dp),
                        fontSize = 14.sp,
                        color = colorScheme.labelSecondary,
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 24.dp, end = 24.dp, bottom = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            text = stringResource(android.R.string.cancel),
                            onClick = { showDeleteConfirm = false },
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(12.dp))
                        TextButton(
                            text = stringResource(R.string.lab_delete_confirm),
                            onClick = {
                                showDeleteConfirm = false
                                actions.onClear()
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.textButtonColors(
                                color = colorScheme.primary,
                                textColor = colorScheme.labelOnColor,
                            )
                        )
                    }
                },
            )
        },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal),
    ) { innerPadding ->
        Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
            // Picking a module swaps the whole page, not just a section, so the swap is animated
            // the way every other page-to-page move in this app is. Without it the list vanished
            // and the answer appeared between two frames, which read as a rendering glitch rather
            // than as navigation.
            AnimatedContent(
                targetState = state.selected,
                transitionSpec = {
                    // The list leaves to the left and the answer arrives from the right, matching
                    // the direction the navigator pushes pages. Both use Motion's shared curve, so
                    // this move is in step with the rest of the UI.
                    Motion.slideInFromEnd() togetherWith Motion.slideOutToEnd()
                },
                label = "explainPage",
            ) { _ ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxHeight()
                    .scrollEndHaptic()
                    .overScrollVertical()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .padding(horizontal = 12.dp),
                contentPadding = innerPadding,
                overscrollEffect = null,
            ) {
                when {
                    state.loadingModules -> item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center,
                        ) { CircularProgressIndicator() }
                    }

                    state.selected == null -> {
                        item {
                            Text(
                                text = stringResource(R.string.lab_explain_pick),
                                fontSize = 13.sp,
                                color = colorScheme.labelSecondaryVariant,
                                modifier = Modifier.padding(start = 4.dp, top = 14.dp, bottom = 8.dp),
                            )
                        }
                        // One card per module, separated by a gap rather than by a divider.
                        // A single card with CardRowDivider between rows read as one long list of
                        // related settings; these are independent choices, and a gap says that.
                        // Each title is left-aligned - ArrowPreference centres nothing, but the
                        // empty summary left the row looking unanchored, so the title now sits on
                        // its own with vertical padding doing the spacing.
                        state.modules.forEach { moduleId ->
                            item(key = moduleId) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp).glassCardModifier(),
                                    showIndication = true,
                                    onClick = { actions.onSelect(moduleId) },
                                    colors = glassCardColors(),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = moduleId,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight(550),
                                            color = colorScheme.labelPrimary,
                                            modifier = Modifier.weight(1f),
                                            textAlign = TextAlign.Start,
                                        )
                                        Icon(
                                            imageVector = COUIIcons.Basic.ArrowRight,
                                            contentDescription = null,
                                            tint = colorScheme.labelTertiary,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        // Same card shape as the conflict page: a Card whose content pads itself
                        // 16dp, with labelPrimary/SecondaryVariant labels and a single action.
                        item {
                            Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth().glassCardModifier(), colors = glassCardColors()) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = state.selected,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight(550),
                                        color = colorScheme.labelPrimary,
                                    )
                                    if (state.running) {
                                        Spacer(Modifier.height(6.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            BrailleThinkingSpinner(
                                                color = colorScheme.primary,
                                                fontSize = 14.sp,
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = if (state.step.isBlank()) {
                                                    stringResource(R.string.lab_thinking_now)
                                                } else {
                                                    stringResource(R.string.lab_step, state.step, state.toolCalls)
                                                },
                                                fontSize = 12.sp,
                                                color = colorScheme.labelSecondaryVariant,
                                            )
                                        }
                                    }

                                }
                            }
                        }

                        if (state.thinking.isNotBlank()) {
                            item {
                                Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth().glassCardModifier(), colors = glassCardColors()) {
                                    ThinkingDisclosure(
                                        thinking = state.thinking,
                                        streaming = state.running,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    )
                                }
                            }
                        }

                        state.error?.let { err ->
                            item {
                                Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth().glassCardModifier(), colors = glassCardColors()) {
                                    Text(
                                        text = if (err == "not_configured") {
                                            stringResource(R.string.lab_not_configured)
                                        } else {
                                            stringResource(R.string.lab_failed, err)
                                        },
                                        modifier = Modifier.padding(16.dp),
                                        fontSize = 13.sp,
                                        color = colorScheme.error,
                                    )
                                }
                            }
                        }

                        if (state.answer.isNotBlank()) {
                            item {
                                // MarkdownContent, not GithubMarkdown.
                                //
                                // GithubMarkdown is a bare WebView laid out WRAP_CONTENT with no
                                // scroll container of its own. Dropped into a LazyColumn item - which
                                // is measured with an unbounded height - a long answer made the
                                // WebView grow to the whole document, and scrolling to the bottom of
                                // it took the app down. Capping it did not help either: the cap only
                                // clipped the document, leaving the rest unreachable.
                                //
                                // MarkdownContent wraps that same WebView in a verticalScroll and
                                // gives it a definite height, which is what the update dialog uses to
                                // show an arbitrarily long changelog in a fixed panel. Same shape
                                // here: the card is capped, the answer scrolls inside it, and the
                                // LazyColumn keeps scrolling the page around it.
                                Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth().glassCardModifier(), colors = glassCardColors()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 120.dp, max = 420.dp)
                                            .padding(12.dp),
                                    ) {
                                        MarkdownContent(
                                            content = state.answer,
                                            isMarkdown = true,
                                        )
                                    }
                                }
                            }
                            // The answer's actions, in the same row the conflict page uses: share,
                            // re-run and delete, acting on the card directly above them.
                            if (!state.running) {
                                item {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        IconButton(
                                            onClick = actions.onExport,
                                            material = true,
                                            backgroundColor = Color.Transparent,
                                        ) {
                                            Icon(
                                                imageVector = COUIIcons.Share,
                                                contentDescription = stringResource(R.string.lab_export),
                                                tint = colorScheme.labelPrimary,
                                            )
                                        }
                                        IconButton(
                                            onClick = actions.onRun,
                                            material = true,
                                            backgroundColor = Color.Transparent,
                                        ) {
                                            Icon(
                                                imageVector = COUIIcons.Refresh,
                                                contentDescription = stringResource(R.string.lab_explain_run),
                                                tint = colorScheme.labelPrimary,
                                            )
                                        }
                                        Spacer(Modifier.weight(1f))
                                        IconButton(
                                            onClick = { showDeleteConfirm = true },
                                            material = true,
                                            backgroundColor = colorScheme.primary,
                                        ) {
                                            Icon(
                                                imageVector = COUIIcons.Delete,
                                                contentDescription = stringResource(R.string.lab_delete),
                                                tint = colorScheme.labelOnColor,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                // The same disclaimer the conflict page ends on: it belongs to the answer above
                // it and scrolls with the content, so it sits at the end of the list rather than
                // pinned to the window.
                if (state.hasAnswer && !state.running) {
                    item {
                        Text(
                            text = stringResource(R.string.lab_ai_disclaimer),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp, bottom = 24.dp),
                            fontSize = 12.sp,
                            color = colorScheme.labelTertiary,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
            }
        }
    }
}

