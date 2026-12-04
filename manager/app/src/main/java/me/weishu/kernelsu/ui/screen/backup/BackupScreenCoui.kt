package me.weishu.kernelsu.ui.screen.backup

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import io.github.suqi8.coui.kmp.basic.IconButton
import me.weishu.kernelsu.data.backup.BackupDocument
import me.weishu.kernelsu.data.backup.BackupSection
import me.weishu.kernelsu.ui.component.coui.CardRowDivider
import me.weishu.kernelsu.ui.theme.LocalEnableBlur
import me.weishu.kernelsu.ui.util.BlurredBar
import me.weishu.kernelsu.ui.util.LocalCustomBgActive
import me.weishu.kernelsu.ui.util.pageContainerColor
import me.weishu.kernelsu.ui.util.glassCardColors
import me.weishu.kernelsu.ui.util.glassCardModifier
import me.weishu.kernelsu.ui.util.rememberBlurBackdrop
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBarDefaults
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.preference.ButtonPreference
import io.github.suqi8.coui.kmp.preference.CheckboxPreference
import io.github.suqi8.coui.kmp.preference.InputPreference
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** A section's visible label. One place so the picker and the import dialog cannot drift. */
@Composable
internal fun sectionTitle(section: BackupSection): String = stringResource(
    when (section) {
        BackupSection.ProfileTemplate -> R.string.backup_section_profile_template
        BackupSection.Theme -> R.string.backup_section_theme
        BackupSection.Settings -> R.string.backup_section_settings
        BackupSection.AiLab -> R.string.backup_section_ai_lab
    }
)

/** One icon per backup group, so the three checkbox rows read like the rest of the page. */
@Composable
internal fun sectionIcon(section: BackupSection): androidx.compose.ui.graphics.vector.ImageVector =
    when (section) {
        BackupSection.ProfileTemplate -> Icons.Rounded.Description
        BackupSection.Theme -> Icons.Rounded.Palette
        BackupSection.Settings -> Icons.Rounded.Tune
        BackupSection.AiLab -> Icons.Rounded.AutoAwesome
    }

@Composable
internal fun sectionSummary(section: BackupSection): String = stringResource(
    when (section) {
        BackupSection.ProfileTemplate -> R.string.backup_section_profile_template_summary
        BackupSection.Theme -> R.string.backup_section_theme_summary
        BackupSection.Settings -> R.string.backup_section_settings_summary
        BackupSection.AiLab -> R.string.backup_section_ai_lab_summary
    }
)

@Composable
fun BackupScreenCoui(
    state: BackupUiState,
    actions: BackupActions,
) {
    val enableBlur = LocalEnableBlur.current
    val scrollBehavior = COUIScrollBehavior()
    val backdrop = rememberBlurBackdrop(enableBlur)
    val barColor = if (backdrop != null || LocalCustomBgActive.current) Color.Transparent else colorScheme.surface

    Scaffold(
        containerColor = pageContainerColor(),
        topBar = {
            BlurredBar(backdrop = backdrop, scrollBehavior = scrollBehavior) {
                TopAppBar(
                    color = barColor,
                    title = stringResource(R.string.backup_title),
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
        popupHost = { },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal),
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
                item {
                    Card(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth().glassCardModifier(),
                        colors = glassCardColors(),
                    ) {
                        BackupSection.entries.forEachIndexed { index, section ->
                            if (index > 0) CardRowDivider()
                            CheckboxPreference(
                                title = sectionTitle(section),
                                summary = sectionSummary(section),
                                // Every row in this page has a leading icon; these three were the
                                // only ones without, which is what made the page look half-finished.
                                startAction = {
                                    Icon(
                                        imageVector = sectionIcon(section),
                                        // BasicComponent places startAction in a Row with
                                        // Alignment.CenterVertically, so no per-icon alignment is
                                        // needed here; adding one fails because this lambda has no
                                        // RowScope receiver.
                                        modifier = Modifier.padding(end = 6.dp),
                                        contentDescription = null,
                                        tint = colorScheme.labelPrimary,
                                    )
                                },
                                checked = section in state.sections,
                                onCheckedChange = { checked ->
                                    actions.onToggleSection(section, checked)
                                },
                            )
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth().glassCardModifier(),
                        colors = glassCardColors(),
                    ) {
                        // A plain preference row, shaped exactly like the export and import rows
                        // around it: COUI's own 16dp lead-in, a 24dp icon column, the label, then
                        // the field. Built by hand before, this row carried its own padding and a
                        // vertically centred icon, which made it both taller than its neighbours
                        // and 4dp off their left edge.
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier.size(24.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DriveFileRenameOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp),
                                    tint = colorScheme.labelPrimary,
                                )
                            }
                            Spacer(Modifier.width(16.dp))
                            Text(
                                text = stringResource(R.string.backup_name),
                                fontSize = 16.sp,
                                color = colorScheme.labelPrimary,
                                modifier = Modifier.padding(end = 12.dp),
                            )
                            InputPreference(
                                value = state.exportName,
                                onValueChange = actions.onExportNameChange,
                                hint = stringResource(R.string.backup_name_hint),
                                maxCount = 60,
                                modifier = Modifier.weight(1f),
                                insideMargin = androidx.compose.foundation.layout.PaddingValues(0.dp),
                            )
                        }
                        CardRowDivider()
                        // The same shape as the import row, because the two are the same kind of
                        // act: a whole row you tap. It used to be a ButtonPreference - a title
                        // with a capsule button at the right - which made export look like a
                        // different sort of operation from import and put its target at the far
                        // edge of the card.
                        ArrowPreference(
                            title = stringResource(R.string.backup_export),
                            summary = stringResource(R.string.backup_export_summary),
                            startAction = {
                                Icon(
                                    Icons.Rounded.FileUpload,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = null,
                                    tint = colorScheme.labelPrimary,
                                )
                            },
                            onClick = actions.onExport,
                            enabled = state.canExport,
                        )
                    }
                }

                item {
                    Card(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth().glassCardModifier(),
                        colors = glassCardColors(),
                    ) {
                        ArrowPreference(
                            title = stringResource(R.string.backup_import),
                            summary = stringResource(R.string.backup_import_summary),
                            startAction = {
                                Icon(
                                    Icons.Rounded.FileDownload,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = null,
                                    tint = colorScheme.labelPrimary,
                                )
                            },
                            onClick = actions.onPickImportFile,
                            enabled = !state.busy,
                        )
                    }
                }

            }
        }
    }

    state.pending?.let { document ->
        ImportConfirmDialogCoui(
            document = document,
            onDismissRequest = actions.onDismissImport,
            onConfirm = actions.onConfirmImport,
        )
    }
}

/**
 * Shows what the chosen file says about itself before anything is written.
 *
 * Only the sections the file actually carries are offered: ticking a group that is absent from the
 * file would claim to restore something it never had.
 */
@Composable
private fun ImportConfirmDialogCoui(
    document: BackupDocument,
    onDismissRequest: () -> Unit,
    onConfirm: (Set<BackupSection>) -> Unit,
) {
    val available = remember(document) { document.availableSections.toList() }
    var selected by remember(document) { mutableStateOf(document.availableSections) }
    val date = remember(document.createdAt) {
        if (document.createdAt <= 0L) null
        else SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(document.createdAt))
    }

    io.github.suqi8.coui.kmp.overlay.OverlayDialog(
        show = true,
        title = document.name,
        summary = buildString {
            append(stringResource(R.string.backup_import_version, document.appVersion))
            date?.let { append(" | ").append(it) }
            if (document.device.isNotBlank()) append(" | ").append(document.device)
        },
        onDismissRequest = onDismissRequest,
        content = {
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
                available.forEach { section ->
                    CheckboxPreference(
                        title = sectionTitle(section),
                        summary = stringResource(
                            R.string.backup_import_count,
                            document.countOf(section),
                        ),
                        checked = section in selected,
                        onCheckedChange = { checked ->
                            selected = if (checked) selected + section else selected - section
                        },
                    )
                }
            }
            Box(modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 24.dp)) {
                ButtonPreference(
                    title = stringResource(R.string.backup_import_confirm),
                    summary = stringResource(R.string.backup_import_confirm_summary),
                    buttonText = stringResource(R.string.backup_import_confirm_action),
                    startAction = {
                        Icon(
                            Icons.Rounded.Tune,
                            modifier = Modifier.padding(end = 6.dp),
                            contentDescription = null,
                            tint = colorScheme.labelPrimary,
                        )
                    },
                    onButtonClick = { onConfirm(selected) },
                    enabled = selected.isNotEmpty(),
                )
            }
        },
    )
}
