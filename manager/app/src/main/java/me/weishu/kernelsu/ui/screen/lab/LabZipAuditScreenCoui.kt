package me.weishu.kernelsu.ui.screen.lab

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.ButtonMaterial
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CircularProgressIndicator
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.icon.extended.Delete
import io.github.suqi8.coui.kmp.icon.extended.Refresh
import io.github.suqi8.coui.kmp.icon.extended.Share
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.lab.AuditFinding
import me.weishu.kernelsu.data.lab.AuditRecommendation
import me.weishu.kernelsu.data.lab.AuditRiskLevel
import me.weishu.kernelsu.data.lab.ConflictSeverity
import me.weishu.kernelsu.data.lab.ZipAuditReport
import me.weishu.kernelsu.data.lab.ZipInspectionResult
import me.weishu.kernelsu.ui.component.markdown.MarkdownContent
import me.weishu.kernelsu.ui.theme.LocalEnableBlur
import me.weishu.kernelsu.ui.util.BlurredBar
import me.weishu.kernelsu.ui.util.LocalCustomBgActive
import me.weishu.kernelsu.ui.util.pageContainerColor
import me.weishu.kernelsu.ui.util.glassCardColors
import me.weishu.kernelsu.ui.util.glassCardModifier
import me.weishu.kernelsu.ui.util.rememberBlurBackdrop

/**
 * Pre-flash ZIP security audit page (COUI build).
 *
 * Follows the exact visual grammar of [LabConflictScreenCoui]: BlurredBar top chrome,
 * capsule primary button at the bottom, ThinkingDisclosure above the structured report,
 * and Share / Refresh / Delete round actions beneath the report.
 */
@Composable
fun LabZipAuditScreenCoui(state: LabZipAuditUiState, actions: LabZipAuditActions) {
    val enableBlur = LocalEnableBlur.current
    val scrollBehavior = COUIScrollBehavior()
    val backdrop = rememberBlurBackdrop(enableBlur)
    val barColor = if (backdrop != null || LocalCustomBgActive.current) Color.Transparent else colorScheme.surface
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = pageContainerColor(),
        topBar = {
            BlurredBar(backdrop = backdrop, scrollBehavior = scrollBehavior) {
                TopAppBar(
                    color = barColor,
                    title = stringResource(R.string.lab_zip_audit_title),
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
                            colors = ButtonDefaults.textButtonColors(
                                color = colorScheme.primary,
                                textColor = colorScheme.labelOnColor,
                            ),
                        )
                    }
                },
            )
        },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal),
        bottomBar = {
            if (state.running || !state.hasResult) {
                val hasZip = state.inspection != null
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp)
                        .padding(bottom = 32.dp),
                ) {
                    Button(
                        onClick = when {
                            state.running -> actions.onCancel
                            !hasZip -> actions.onPickZip
                            else -> actions.onRun
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        enabled = when {
                            state.inspecting -> false
                            state.running -> true
                            !hasZip -> true
                            else -> state.configured
                        },
                        minHeight = 0.dp,
                        insideMargin = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        material = ButtonMaterial.Auto,
                        pressScaleEnabled = true,
                        colors = if (state.running) ButtonDefaults.buttonColors()
                        else ButtonDefaults.buttonColorsPrimary(),
                    ) {
                        Text(
                            text = stringResource(
                                when {
                                    state.running -> R.string.lab_stop
                                    !hasZip -> R.string.lab_zip_audit_pick
                                    else -> R.string.lab_zip_audit_start
                                }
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

                // Local read-only inspection progress or package overview card.
                if (state.inspecting) {
                    item {
                        Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth().glassCardModifier(), colors = glassCardColors()) {
                            Row(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircularProgressIndicator(progress = null, size = 18.dp)
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = stringResource(R.string.lab_zip_audit_inspecting),
                                    fontSize = 13.sp,
                                    color = colorScheme.labelSecondary,
                                )
                            }
                        }
                    }
                } else if (state.inspection != null) {
                    item {
                        ZipPackageCard(
                            inspection = state.inspection,
                            canChange = !state.running,
                            onChangeZip = actions.onPickZip,
                        )
                    }
                } else {
                    item {
                        Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth().glassCardModifier(), colors = glassCardColors()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = stringResource(R.string.lab_zip_audit_empty),
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp,
                                    color = colorScheme.labelSecondary,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = stringResource(R.string.lab_zip_audit_readonly_note),
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    color = colorScheme.labelTertiary,
                                )
                            }
                        }
                    }
                }

                if (state.error != null) {
                    item {
                        Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth().glassCardModifier(), colors = glassCardColors()) {
                            Text(
                                text = when (state.error) {
                                    "not_configured" -> stringResource(R.string.lab_not_configured)
                                    "free_exhausted" -> stringResource(R.string.lab_free_exhausted)
                                    else -> stringResource(R.string.lab_failed, state.error)
                                },
                                modifier = Modifier.padding(16.dp),
                                fontSize = 13.sp,
                                color = colorScheme.error,
                            )
                        }
                    }
                }

                if (state.running && state.thinking.isBlank()) {
                    item {
                        Row(
                            modifier = Modifier.padding(top = 10.dp, start = 4.dp, end = 4.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            BrailleThinkingSpinner(
                                color = colorScheme.primary,
                                fontSize = 14.sp,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.lab_thinking_now),
                                fontSize = 13.sp,
                                color = colorScheme.labelSecondary,
                            )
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

                state.report?.let { report ->
                    item { AuditVerdictCard(report) }

                    item { AuditFindingsCard(report.findings) }

                    if (report.behavior.isNotEmpty()) {
                        item { AuditBehaviorCard(report.behavior) }
                    }

                    if (report.uncovered.isNotBlank()) {
                        item { AuditUncoveredCard(report.uncovered) }
                    }
                }

                // Fallback raw view while streaming or when the model replied in plain Markdown.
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

                if (state.hasResult && !state.running) {
                    item {
                        val exportText = state.report?.toMarkdown() ?: state.answer
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            IconButton(
                                onClick = { actions.onExport(exportText) },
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
                                    contentDescription = stringResource(R.string.lab_zip_audit_rerun),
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

                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun ZipPackageCard(
    inspection: ZipInspectionResult,
    canChange: Boolean,
    onChangeZip: () -> Unit,
) {
    Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth().glassCardModifier(), colors = glassCardColors()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.FolderZip,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = inspection.displayTitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.labelPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val sub = buildList {
                        if (inspection.moduleId.isNotBlank() && inspection.moduleId != inspection.displayTitle) {
                            add(inspection.moduleId)
                        }
                        if (inspection.moduleVersion.isNotBlank()) add(inspection.moduleVersion)
                        if (inspection.moduleAuthor.isNotBlank()) add(inspection.moduleAuthor)
                    }.joinToString(" · ").ifBlank { inspection.fileName }
                    Text(
                        text = sub,
                        fontSize = 12.sp,
                        color = colorScheme.labelSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (canChange) {
                    Spacer(Modifier.width(8.dp))
                    TextButton(
                        text = stringResource(R.string.lab_zip_audit_change),
                        onClick = onChangeZip,
                        minHeight = 32.dp,
                        insideMargin = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(
                    R.string.lab_zip_audit_stats,
                    inspection.totalFiles,
                    inspection.scriptFilesCount,
                    inspection.binaryFiles.size,
                ),
                fontSize = 12.sp,
                color = colorScheme.labelTertiary,
            )

            if (!inspection.hasModuleProp) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.lab_zip_audit_no_module_prop),
                    fontSize = 12.sp,
                    color = colorScheme.error,
                )
            }
            if (inspection.unsafePaths.isNotEmpty() || inspection.duplicatePaths.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(
                        R.string.lab_zip_audit_archive_anomalies,
                        inspection.unsafePaths.size + inspection.duplicatePaths.size,
                    ),
                    fontSize = 12.sp,
                    color = colorScheme.error,
                )
            }
            if (inspection.binaryFiles.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.lab_zip_audit_binary_notice, inspection.binaryFiles.size),
                    fontSize = 12.sp,
                    color = colorScheme.labelSecondary,
                )
            }
        }
    }
}

@Composable
private fun AuditVerdictCard(report: ZipAuditReport) {
    val riskColor = when (report.riskLevel) {
        AuditRiskLevel.High -> colorScheme.error
        AuditRiskLevel.Medium -> colorScheme.primary
        AuditRiskLevel.Low -> colorScheme.labelPrimary
    }
    val riskText = stringResource(
        when (report.riskLevel) {
            AuditRiskLevel.High -> R.string.lab_zip_audit_risk_high
            AuditRiskLevel.Medium -> R.string.lab_zip_audit_risk_medium
            AuditRiskLevel.Low -> R.string.lab_zip_audit_risk_low
        }
    )
    val recText = stringResource(
        when (report.recommendation) {
            AuditRecommendation.Avoid -> R.string.lab_zip_audit_rec_avoid
            AuditRecommendation.Caution -> R.string.lab_zip_audit_rec_caution
            AuditRecommendation.Install -> R.string.lab_zip_audit_rec_install
        }
    )

    Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth().glassCardModifier(), colors = glassCardColors()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = riskColor,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = riskText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = riskColor,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .background(riskColor.copy(alpha = 0.12f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = recText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = riskColor,
                    )
                }
            }

            if (report.headline.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = report.headline,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 20.sp,
                    color = colorScheme.labelPrimary,
                )
            }
            if (report.summary.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = report.summary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = colorScheme.labelSecondary,
                )
            }
        }
    }
}

@Composable
private fun AuditFindingsCard(findings: List<AuditFinding>) {
    Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth().glassCardModifier(), colors = glassCardColors()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = if (findings.isEmpty()) {
                    stringResource(R.string.lab_zip_audit_findings_clean)
                } else {
                    stringResource(R.string.lab_zip_audit_findings_count, findings.size)
                },
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = colorScheme.labelPrimary,
            )
            if (findings.isNotEmpty()) {
                findings.forEach { finding ->
                    Spacer(Modifier.height(12.dp))
                    AuditFindingRow(finding)
                }
            }
        }
    }
}

@Composable
private fun AuditFindingRow(finding: AuditFinding) {
    val accent = when (finding.severity) {
        ConflictSeverity.High -> colorScheme.error
        ConflictSeverity.Medium -> colorScheme.primary
        ConflictSeverity.Low -> colorScheme.labelSecondary
    }
    val severityLabel = stringResource(
        when (finding.severity) {
            ConflictSeverity.High -> R.string.lab_conflict_severity_high
            ConflictSeverity.Medium -> R.string.lab_conflict_severity_medium
            ConflictSeverity.Low -> R.string.lab_conflict_severity_low
        }
    )

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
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
                    text = severityLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = accent,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = finding.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.labelPrimary,
                )
            }
            if (finding.file.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = finding.file,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = colorScheme.labelTertiary,
                )
            }
            if (finding.evidence.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colorScheme.surface.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = finding.evidence,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 16.sp,
                        color = colorScheme.labelPrimary,
                    )
                }
            }
            if (finding.detail.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = finding.detail,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = colorScheme.labelSecondary,
                )
            }
            if (finding.suggestion.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = finding.suggestion,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = colorScheme.labelTertiary,
                )
            }
        }
    }
}

@Composable
private fun AuditBehaviorCard(behavior: List<String>) {
    Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth().glassCardModifier(), colors = glassCardColors()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.lab_zip_audit_behavior_title),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = colorScheme.labelPrimary,
            )
            behavior.forEach { item ->
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "• $item",
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = colorScheme.labelSecondary,
                )
            }
        }
    }
}

@Composable
private fun AuditUncoveredCard(uncovered: String) {
    Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth().glassCardModifier(), colors = glassCardColors()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.lab_zip_audit_uncovered_title),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = colorScheme.labelPrimary,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = uncovered,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = colorScheme.labelSecondary,
            )
        }
    }
}
