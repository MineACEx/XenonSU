package me.weishu.kernelsu.ui.screen.lab

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.markdown.MarkdownContent
import me.weishu.kernelsu.ui.component.material.ExpressiveScaffold
import me.weishu.kernelsu.ui.component.material.SegmentedColumn
import me.weishu.kernelsu.ui.component.material.SegmentedListItem
import me.weishu.kernelsu.ui.component.material.TopBarBackButton
import me.weishu.kernelsu.ui.component.material.expressiveTopAppBarColors

@Composable
fun LabConflictScreenMaterial(state: LabConflictUiState, actions: LabConflictActions) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    ExpressiveScaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(R.string.lab_analysis_title)) },
                navigationIcon = { TopBarBackButton(onClick = actions.onBack) },
                scrollBehavior = scrollBehavior,
                colors = expressiveTopAppBarColors(),
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal
        ),
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            if (state.error != null && state.error != "not_configured") {
                Text(stringResource(R.string.lab_failed, state.error))
            }

            if (state.thinking.isNotBlank()) {
                ThinkingDisclosure(thinking = state.thinking, streaming = state.running)
            }

            if (state.report?.score != null) {
                Text(stringResource(R.string.lab_score_label))
                Text(state.report.score.toString() + " / 100")
                if (state.report.scoreReason.isNotBlank()) Text(state.report.scoreReason)
            }

            if (state.answer.isNotBlank()) {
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
            } else if (!state.running) {
                Text(stringResource(R.string.lab_analysis_empty))
            }

            Spacer(modifier = Modifier.height(12.dp))

            SegmentedColumn(
                modifier = Modifier.padding(bottom = 13.dp),
                content = buildList {
                    add {
                        SegmentedListItem(
                            onClick = if (state.running) actions.onCancel else actions.onRun,
                            enabled = state.running || state.configured,
                            headlineContent = {
                                Text(
                                    stringResource(
                                        if (state.running) R.string.lab_stop
                                        else R.string.lab_analysis_start
                                    )
                                )
                            },
                            supportingContent = if (!state.running && !state.configured) {
                                { Text(stringResource(R.string.lab_not_configured)) }
                            } else {
                                null
                            },
                        )
                    }
                    if (state.report != null && !state.running) {
                        add {
                            SegmentedListItem(
                                onClick = { actions.onExport(state.report.toMarkdown()) },
                                headlineContent = { Text(stringResource(R.string.lab_export)) },
                            )
                        }
                        add {
                            SegmentedListItem(
                                onClick = actions.onScore,
                                headlineContent = { Text(stringResource(R.string.lab_score)) },
                            )
                        }
                    }
                },
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
