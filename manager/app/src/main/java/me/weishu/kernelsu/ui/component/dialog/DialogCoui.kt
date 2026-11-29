package me.weishu.kernelsu.ui.component.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.registry.RegistryUrls
import me.weishu.kernelsu.ui.component.markdown.MarkdownContent
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.InfiniteProgressIndicator
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.theme.LocalDismissState
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.window.WindowDialog

@Composable
fun LoadingDialogCoui(
    showDialog: MutableState<Boolean>,
) {
    WindowDialog(
        show = showDialog.value,
        content = {
            // Consume the back gesture before the dialog's own handler
            val navEventState = rememberNavigationEventState(NavigationEventInfo.None)
            NavigationBackHandler(
                state = navEventState,
                isBackEnabled = true,
                onBackCompleted = { },
            )
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start,
                ) {
                    InfiniteProgressIndicator(
                        color = COUITheme.colorScheme.labelPrimary
                    )
                    Text(
                        modifier = Modifier.padding(start = 12.dp),
                        text = stringResource(R.string.processing),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    )
}

@Composable
fun ConfirmDialogCoui(
    visuals: ConfirmDialogVisuals,
    confirm: () -> Unit,
    dismiss: () -> Unit,
    showDialog: MutableState<Boolean>
) {
    WindowDialog(
        show = showDialog.value,
        modifier = Modifier.windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Top)),
        title = visuals.title,
        onDismissRequest = {
            dismiss()
            showDialog.value = false
        },
        content = {
            val dismissState = LocalDismissState.current
            // A dialog body may be arbitrarily long (a changelog). It has to be capped at a
            // definite height: WindowDialog measures `content` with unbounded height, and a
            // verticalScroll inside an unbounded parent throws
            // "Vertically scrollable component was measured with an infinity maximum height
            // constraints". `weight` cannot help either, because it needs a bounded parent too.
            // `heightIn(max = …)` supplies the definite bound the scroll container needs.
            Column {
                val body = visuals.content
                if (body != null) {
                    // MarkdownContent already owns a verticalScroll internally, so this wrapper
                    // must not add a second one: two nested scroll containers, the outer measured
                    // with an unbounded height, is exactly the
                    // "Vertically scrollable component was measured with an infinity maximum height
                    // constraints" crash. The cap is handed to the content instead, which bounds
                    // its own scroll container.
                    // MarkdownContent carries its own unbounded-height verticalScroll, so it needs
                    // a definite height to measure against. `requiredHeightIn` supplies one even
                    // under an infinite parent constraint, which is what WindowDialog hands its
                    // content: `heightIn` alone leaves the parent's Infinity in place.
                    // COUI's `content` slot is deliberately unpadded so a button bar can span the
                    // panel. Text placed here has to bring COUI's own message inset itself, which
                    // is 24dp horizontally (`DialogDefaults.insideMargin.width`) plus a top gap
                    // and the 16dp the layout normally puts under a summary.
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = DialogBodyMaxHeight)
                            // The inset goes on the scroll container's inside, not on this Box:
                            // a padded Box around a child that fills it leaves the child's own
                            // scroll area flush with the panel edge, which is why the text still
                            // looked glued to the sides. The top inset is 0 and the bottom carries
                            // the whole gap, which lifts the message toward the title without
                            // changing the panel height.
                            .padding(start = 24.dp, end = 24.dp, top = 0.dp, bottom = 8.dp),
                    ) {
                        when {
                            // Registry content (and any HTML, which only comes from the registry)
                            // is rendered locked down.
                            visuals.isRestricted || visuals.isHtml -> MarkdownContent(
                                content = body,
                                isMarkdown = !visuals.isHtml,
                                restrictedBaseUrl = RegistryUrls.DEFAULT_BASE_URL,
                            )

                            visuals.isMarkdown -> MarkdownContent(
                                content = body,
                                isMarkdown = true,
                            )

                            // The text block sits higher inside the panel without changing the panel's
                            // height: the same 16dp total is split with less above and more below, so
                            // the message moves up while the gap to the button bar stays.
                            else -> Text(
                                text = body,
                                modifier = Modifier
                                    .verticalScroll(rememberScrollState())
                                    .padding(top = 0.dp, bottom = 32.dp),
                            )
                        }
                    }
                }
                // COUI's own button bar: it owns the capsule size, the 16dp panel inset, the 8dp
                // gap and the automatic horizontal/vertical switch. Do not re-implement it.
                DialogButtonBar(
                    negative = DialogButtonBarAction(
                        text = visuals.dismiss ?: stringResource(id = android.R.string.cancel),
                        onClick = {
                            dismiss()
                            dismissState?.invoke()
                        },
                    ),
                    positive = DialogButtonBarAction(
                        text = visuals.confirm ?: stringResource(id = android.R.string.ok),
                        recommended = true,
                        onClick = {
                            confirm()
                            dismissState?.invoke()
                        },
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    )
}


/** The tallest a scrollable dialog body may get before it scrolls internally. */
private val DialogBodyMaxHeight = 420.dp
