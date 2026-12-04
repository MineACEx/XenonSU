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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.lab.AuditRecommendation
import me.weishu.kernelsu.data.lab.AuditRiskLevel
import me.weishu.kernelsu.ui.component.markdown.MarkdownContent
import me.weishu.kernelsu.ui.component.material.ExpressiveScaffold
import me.weishu.kernelsu.ui.component.material.SegmentedColumn
import me.weishu.kernelsu.ui.component.material.SegmentedListItem
import me.weishu.kernelsu.ui.component.material.TopBarBackButton
import me.weishu.kernelsu.ui.component.material.expressiveTopAppBarColors

@Composable
fun LabZipAuditScreenMaterial(state: LabZipAuditUiState, actions: LabZipAuditActions) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    ExpressiveScaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(R.string.lab_zip_audit_title)) },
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
            if (state.error != null) {
                Text(
                    text = when (state.error) {
                        "not_configured" -> stringResource(R.string.lab_not_configured)
                        "free_exhausted" -> stringResource(R.string.lab_free_exhausted)
                        else -> stringResource(R.string.lab_failed, state.error)
                    },
                    color = MaterialTheme.colorScheme.error,
                )
                Spacer(Modifier.height(8.dp))
            }

            state.inspection?.let { insp ->
                Text(
                    text = insp.displayTitle,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(
                        R.string.lab_zip_audit_stats,
                        insp.totalFiles,
                        insp.scriptFilesCount,
                        insp.binaryFiles.size,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(Modifier.height(12.dp))
            } ?: run {
                Text(stringResource(R.string.lab_zip_audit_empty))
                Spacer(Modifier.height(12.dp))
            }

            if (state.thinking.isNotBlank()) {
                ThinkingDisclosure(thinking = state.thinking, streaming = state.running)
                Spacer(Modifier.height(8.dp))
            }

            state.report?.let { report ->
                val riskLabel = stringResource(
                    when (report.riskLevel) {
                        AuditRiskLevel.High -> R.string.lab_zip_audit_risk_high
                        AuditRiskLevel.Medium -> R.string.lab_zip_audit_risk_medium
                        AuditRiskLevel.Low -> R.string.lab_zip_audit_risk_low
                    }
                )
                val recLabel = stringResource(
                    when (report.recommendation) {
                        AuditRecommendation.Avoid -> R.string.lab_zip_audit_rec_avoid
                        AuditRecommendation.Caution -> R.string.lab_zip_audit_rec_caution
                        AuditRecommendation.Install -> R.string.lab_zip_audit_rec_install
                    }
                )
                Text("$riskLabel · $recLabel", style = MaterialTheme.typography.titleMedium)
                if (report.headline.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(report.headline, style = MaterialTheme.typography.bodyMedium)
                }
                if (report.summary.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(report.summary, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp, max = 420.dp)
                        .padding(vertical = 8.dp),
                ) {
                    MarkdownContent(
                        content = report.toMarkdown(),
                        isMarkdown = true,
                    )
                }
            } ?: if (state.answer.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp, max = 420.dp)
                        .padding(vertical = 8.dp),
                ) {
                    MarkdownContent(
                        content = state.answer,
                        isMarkdown = true,
                    )
                }
            } else Unit

            Spacer(Modifier.height(12.dp))

            SegmentedColumn(
                modifier = Modifier.padding(bottom = 13.dp),
                content = buildList {
                    add {
                        SegmentedListItem(
                            onClick = actions.onPickZip,
                            enabled = !state.running && !state.inspecting,
                            headlineContent = {
                                Text(
                                    stringResource(
                                        if (state.inspection == null) R.string.lab_zip_audit_pick
                                        else R.string.lab_zip_audit_change
                                    )
                                )
                            },
                        )
                    }
                    if (state.inspection != null) {
                        add {
                            SegmentedListItem(
                                onClick = if (state.running) actions.onCancel else actions.onRun,
                                enabled = state.running || state.configured,
                                headlineContent = {
                                    Text(
                                        stringResource(
                                            if (state.running) R.string.lab_stop
                                            else R.string.lab_zip_audit_start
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
                    }
                    if (state.hasResult && !state.running) {
                        val exportText = state.report?.toMarkdown() ?: state.answer
                        add {
                            SegmentedListItem(
                                onClick = { actions.onExport(exportText) },
                                headlineContent = { Text(stringResource(R.string.lab_export)) },
                            )
                        }
                        add {
                            SegmentedListItem(
                                onClick = actions.onDelete,
                                headlineContent = { Text(stringResource(R.string.lab_delete)) },
                            )
                        }
                    }
                },
            )

            if (state.hasResult && !state.running) {
                Text(
                    text = stringResource(R.string.lab_ai_disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
