package me.weishu.kernelsu.ui.screen.lab

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import io.github.suqi8.coui.kmp.icon.extended.Delete
import io.github.suqi8.coui.kmp.icon.extended.Share
import io.github.suqi8.coui.kmp.icon.extended.Refresh
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.weishu.kernelsu.R
import io.github.suqi8.coui.kmp.basic.IconButton
import me.weishu.kernelsu.data.lab.AdviceItem
import me.weishu.kernelsu.data.lab.AdviceKind
import me.weishu.kernelsu.data.lab.ConflictSeverity
import me.weishu.kernelsu.data.lab.ModuleConflict
import me.weishu.kernelsu.ui.component.coui.CardRowDivider
import me.weishu.kernelsu.ui.component.markdown.MarkdownContent
import me.weishu.kernelsu.ui.theme.LocalEnableBlur
import me.weishu.kernelsu.ui.util.BlurredBar
import me.weishu.kernelsu.ui.util.LocalCustomBgActive
import me.weishu.kernelsu.ui.util.pageContainerColor
import me.weishu.kernelsu.ui.util.glassCardColors
import me.weishu.kernelsu.ui.util.glassCardModifier
import me.weishu.kernelsu.ui.util.rememberBlurBackdrop
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.ButtonMaterial
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBarDefaults
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic

/**
 * The analysis page.
 *
 * The primary action is pinned at the bottom as a capsule with the same footprint as the floating
 * tab bar: same height, same three-side margin, same pill shape. The shape comes from Button's
 * default CornerRadius (Dp.Unspecified) — passing a radius replaces the capsule with a rounded
 * rectangle, which is not what the tab bar looks like.
 */
@Composable
fun LabConflictScreenCoui(state: LabConflictUiState, actions: LabConflictActions) {
    val enableBlur = LocalEnableBlur.current
    val scrollBehavior = COUIScrollBehavior()
    val backdrop = rememberBlurBackdrop(enableBlur)
    val barColor = if (backdrop != null || LocalCustomBgActive.current) Color.Transparent else colorScheme.surface
    // Whether the delete confirmation is up. Local, not in the screen state: it is a transient
    // question about the report, and putting it in the shared state would make the ViewModel care
    // about a dialog.
    var showDeleteConfirm by remember { mutableStateOf(false) }
    // Declared here, not inside the bottomBar slot: the list's disclaimer item needs the same
    // answer, and the two slots are separate composables.
    val hasResult = state.report != null || state.answer.isNotBlank() || state.restoring

    Scaffold(
        containerColor = pageContainerColor(),
        topBar = {
            BlurredBar(backdrop = backdrop, scrollBehavior = scrollBehavior) {
                TopAppBar(
                    color = barColor,
                    title = stringResource(R.string.lab_analysis_title),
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
                    showDivider = false,
                )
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
                                actions.onDelete()
                            },
                            modifier = Modifier.weight(1f),
                            // Accent, matching the button that opened it: one colour for
                            // "the action this dialog is about", not one per severity.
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
        bottomBar = {
            // Measured from the running tab bar with uiautomator, not derived from a constant:
            // the pill sits at [96,2245]-[1060,2414] on a 1156px-wide 480dpi screen. That is 32.dp
            // on every side and 56.dp tall. FloatingNavigationBarDefaults.HorizontalOutSidePadding
            // is only half of it, because the tab pages carry an extra horizontal inset above the
            // bar; copying the constant alone is what made this button twice too wide.
            // Hidden once there is a result and nothing is running: the answer card already
            // carries its own re-run button, so this one only duplicated it and pushed the report
            // up the page. It stays while a run is in progress, where it is the stop button.
            if (state.running || !hasResult) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .padding(bottom = 32.dp),
            ) {
                Button(
                    onClick = if (state.running) actions.onCancel else actions.onRun,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    enabled = state.running || state.configured,
                    // CornerRadius stays at its default (Dp.Unspecified), which is the capsule.
                    //
                    // minHeight and insideMargin are the real reason this button was too tall:
                    // Button's inner Row carries defaultMinSize(minHeight = 44.dp) plus
                    // insideMargin's 8.dp vertical padding, and both are applied below the Box
                    // this modifier reaches. Zeroing them lets height(56.dp) actually mean 56.dp.
                    minHeight = 0.dp,
                    insideMargin = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    // The floating action button's surface treatment, borrowed: COUI's material
                    // layer adds the frosted fill and the press scale, which is what makes a
                    // primary action feel like a physical control.
                    material = ButtonMaterial.Auto,
                    pressScaleEnabled = true,
                    colors = if (state.running) ButtonDefaults.buttonColors()
                    else ButtonDefaults.buttonColorsPrimary(),
                ) {
                    Text(
                        text = stringResource(
                            if (state.running) R.string.lab_stop else R.string.lab_analysis_start
                        ),
                        fontSize = 16.sp,
                    )
                }
            }
            }
        },
    ) { innerPadding ->
        Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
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
                if (state.usingFree) {
                    item {
                        Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth().glassCardModifier(), colors = glassCardColors()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = if (state.freeRemaining > 0) {
                                        stringResource(
                                            R.string.lab_free_limit,
                                            state.freeRemaining,
                                            state.freeLimit,
                                        )
                                    } else {
                                        stringResource(R.string.lab_free_exhausted)
                                    },
                                    fontSize = 13.sp,
                                    color = if (state.freeRemaining > 0) colorScheme.labelSecondary
                                    else colorScheme.error,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = stringResource(R.string.lab_free_disclaimer),
                                    fontSize = 12.sp,
                                    color = colorScheme.labelTertiary,
                                )
                            }
                        }
                    }
                }

                if (state.error != null && state.error != "not_configured") {
                    item {
                        Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth().glassCardModifier(), colors = glassCardColors()) {
                            Text(
                                text = if (state.error == "free_exhausted") {
                                    stringResource(R.string.lab_free_exhausted)
                                } else {
                                    stringResource(R.string.lab_failed, state.error)
                                },
                                modifier = Modifier.padding(16.dp),
                                fontSize = 13.sp,
                                color = colorScheme.error,
                            )
                        }
                    }
                }

                // What the model is doing right now. Without it a run is a spinner with no
                // subject: the tool that is being called is the only thing that tells the user
                // the model is reading their modules rather than thinking in the abstract.
                if (state.running && (state.step.isNotBlank() || state.thinking.isBlank())) {
                    item {
                        Row(
                            modifier = Modifier.padding(top = 8.dp, start = 4.dp, end = 4.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            BrailleThinkingSpinner(
                                color = colorScheme.primary,
                                fontSize = 14.sp,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = state.step.ifBlank { stringResource(R.string.lab_thinking_now) },
                                fontSize = 13.sp,
                                color = colorScheme.labelSecondary,
                                modifier = Modifier.weight(1f),
                            )
                            if (state.toolCalls > 0) {
                                Text(
                                    // The count only: the step itself is already the line to the
                                    // left, and lab_step would print it a second time.
                                    text = stringResource(R.string.lab_tool_call_count, state.toolCalls),
                                    fontSize = 12.sp,
                                    color = colorScheme.labelTertiary,
                                )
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

                // The advice and the summary come before the score: the number is a summary of
                // what is written above it, and leading with it reads as a grade with no comments.
                state.report?.let { report ->
                    if (report.summary.isNotBlank() || report.advice.isNotEmpty()) {
                        item {
                            Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth().glassCardModifier(), colors = glassCardColors()) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    if (report.summary.isNotBlank()) {
                                        Text(
                                            text = report.summary,
                                            fontSize = 14.sp,
                                            lineHeight = 20.sp,
                                            color = colorScheme.labelPrimary,
                                        )
                                    }
                                    report.advice.forEach { advice ->
                                        if (report.summary.isNotBlank() ||
                                            advice != report.advice.first()
                                        ) {
                                            Spacer(Modifier.height(12.dp))
                                        }
                                        AdviceRow(advice)
                                    }
                                }
                            }
                        }
                    }
                }

                if (state.report?.score != null) {
                    item {
                        Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth().glassCardModifier(), colors = glassCardColors()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = stringResource(R.string.lab_score_label),
                                    fontSize = 13.sp,
                                    color = colorScheme.labelSecondary,
                                )
                                Text(
                                    text = state.report.score.toString() + " / 100",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = scoreColor(state.report.score),
                                )
                                if (state.report.scoreReason.isNotBlank()) {
                                    Text(
                                        text = state.report.scoreReason,
                                        fontSize = 12.sp,
                                        color = colorScheme.labelTertiary,
                                    )
                                }
                            }
                        }
                    }
                }

                // The raw answer is only shown when it could not be parsed. A parsed report is
                // already laid out below as a score card and one row per conflict, so repeating the
                // JSON above it made the page read as a debug view with a summary underneath.
                if (state.answer.isNotBlank() && state.report == null) {
                    item {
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
                }

                state.report?.let { report ->
                    if (report.conflicts.isNotEmpty()) {
                        item {
                            Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth().glassCardModifier(), colors = glassCardColors()) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = stringResource(
                                            R.string.lab_conflict_count,
                                            report.conflicts.size,
                                        ),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    report.conflicts.forEach { conflict ->
                                        ConflictRow(conflict)
                                        Spacer(Modifier.height(10.dp))
                                    }
                                }
                            }
                        }
                    }

                    if (!state.running) {
                        // Two round actions under the answer card, in one row, left-aligned: the
                        // same shape and weight as the toolbar buttons on the module page. They act
                        // on the answer above them, so they sit with it rather than in a card of
                        // their own.
                        item {
                            // Aligned with the cards rather than inset past them: the list carries
                            // padding(horizontal = 12.dp) and the cards sit flush against that
                            // edge, so the row needs no offset of its own to line up with them.
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                // The same secondary-button material the back button in the top bar
                                // uses. Against the page background a flat secondaryVariant disc
                                // read as disabled; the material gives it the edge lighting and the
                                // press scale that make a round action look tappable.
                                IconButton(
                                    onClick = { actions.onExport(report.toMarkdown()) },
                                    material = true,
                                    backgroundColor = Color.Transparent,
                                ) {
                                    Icon(
                                        imageVector = COUIIcons.Share,
                                        contentDescription = stringResource(R.string.lab_export),
                                        tint = colorScheme.labelPrimary,
                                    )
                                }
                                // Refresh, not Favorites: the heart suggested bookmarking the
                                // report, which this never did. The action re-asks the model with
                                // the previous findings in hand, i.e. it re-runs the analysis.
                                IconButton(
                                    onClick = actions.onScore,
                                    material = true,
                                    backgroundColor = Color.Transparent,
                                ) {
                                    Icon(
                                        imageVector = COUIIcons.Refresh,
                                        contentDescription = stringResource(R.string.lab_score),
                                        tint = colorScheme.labelPrimary,
                                    )
                                }
                                // Pushed to the far end so its right edge lines up with the card's.
                                Spacer(Modifier.weight(1f))
                                // Delete: the only destructive action on the page, so it is the
                                // only red control and it asks before acting. Sized and shaped like
                                // its neighbours so the row still reads as one group.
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

                // At the end of the list, not in the bottom bar: it belongs to the report above
                // it and scrolls with the content. Pinned to the window it read as chrome, and it
                // sat under the answer card while the answer itself was still scrolled up.
                if (hasResult && !state.running) {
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
                }

                if (state.answer.isBlank() && state.report == null && !state.running) {
                    item {
                        Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth().glassCardModifier(), colors = glassCardColors()) {
                            Text(
                                text = stringResource(R.string.lab_analysis_empty),
                                modifier = Modifier.padding(16.dp),
                                fontSize = 13.sp,
                                color = colorScheme.labelTertiary,
                            )
                        }
                    }
                }

                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun scoreColor(score: Int): Color = when {
    score >= 80 -> colorScheme.labelPrimary
    score >= 60 -> colorScheme.labelSecondary
    else -> colorScheme.error
}

@Composable
private fun ConflictRow(conflict: ModuleConflict) {
    val tint = when (conflict.severity) {
        ConflictSeverity.High -> colorScheme.error
        ConflictSeverity.Medium -> colorScheme.labelPrimary
        ConflictSeverity.Low -> colorScheme.labelTertiary
    }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = tint,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = conflict.modules.joinToString(" + "),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(
                    when (conflict.severity) {
                        ConflictSeverity.High -> R.string.lab_conflict_severity_high
                        ConflictSeverity.Medium -> R.string.lab_conflict_severity_medium
                        ConflictSeverity.Low -> R.string.lab_conflict_severity_low
                    }
                ),
                fontSize = 12.sp,
                color = tint,
            )
        }
        if (conflict.reason.isNotBlank()) {
            Text(text = conflict.reason, fontSize = 12.sp, color = colorScheme.labelSecondary)
        }
        if (conflict.suggestion.isNotBlank()) {
            Text(text = conflict.suggestion, fontSize = 12.sp, color = colorScheme.labelTertiary)
        }
    }
}

/**
 * One piece of advice: a coloured mark by kind, then the headline and the detail.
 *
 * The kind is carried by colour and by a short label rather than by an icon, because the three
 * kinds are not three actions — they are three urgencies, and a label says that faster than a
 * glyph the user has to learn.
 */
@Composable
private fun AdviceRow(advice: AdviceItem) {
    val accent = when (advice.kind) {
        AdviceKind.Warning -> colorScheme.error
        AdviceKind.Action -> colorScheme.primary
        AdviceKind.Tip -> colorScheme.labelSecondary
    }
    val label = when (advice.kind) {
        AdviceKind.Warning -> stringResource(R.string.lab_advice_warning)
        AdviceKind.Action -> stringResource(R.string.lab_advice_action)
        AdviceKind.Tip -> stringResource(R.string.lab_advice_tip)
    }
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        // A bar rather than a dot: it stays legible next to two or three lines of detail.
        Box(
            modifier = Modifier
                .padding(top = 3.dp)
                .size(width = 3.dp, height = 16.dp)
                .background(accent, RoundedCornerShape(2.dp)),
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = accent,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = advice.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.labelPrimary,
                )
            }
            if (advice.detail.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = advice.detail,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = colorScheme.labelSecondary,
                )
            }
        }
    }
}
