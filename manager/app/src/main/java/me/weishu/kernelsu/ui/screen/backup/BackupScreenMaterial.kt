package me.weishu.kernelsu.ui.screen.backup

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.backup.BackupDocument
import me.weishu.kernelsu.data.backup.BackupSection
import me.weishu.kernelsu.ui.component.material.ExpressiveScaffold
import me.weishu.kernelsu.ui.component.material.SegmentedColumn
import me.weishu.kernelsu.ui.component.material.SegmentedListItem
import me.weishu.kernelsu.ui.component.material.TopBarBackButton
import me.weishu.kernelsu.ui.component.material.expressiveTopAppBarColors
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BackupScreenMaterial(
    state: BackupUiState,
    actions: BackupActions,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    ExpressiveScaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(R.string.backup_title)) },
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
                .verticalScroll(rememberScrollState()),
        ) {
            SegmentedColumn(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 13.dp),
                content = BackupSection.entries.map { section ->
                    {
                        SegmentedListItem(
                            checked = section in state.sections,
                            onCheckedChange = { checked ->
                                actions.onToggleSection(section, checked)
                            },
                            headlineContent = { Text(sectionTitle(section)) },
                            supportingContent = { Text(sectionSummary(section)) },
                        )
                    }
                },
            )

            SegmentedColumn(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 13.dp),
                content = listOf {
                    SegmentedListItem(
                        onClick = actions.onExport,
                        enabled = state.canExport,
                        headlineContent = { Text(stringResource(R.string.backup_export)) },
                        supportingContent = { Text(stringResource(R.string.backup_export_summary)) },
                        leadingContent = {
                            Icon(Icons.Filled.FileUpload, stringResource(R.string.backup_export))
                        },
                        trailingContent = {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null)
                        },
                    )
                },
            )

            SegmentedColumn(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 13.dp),
                content = listOf {
                    SegmentedListItem(
                        onClick = actions.onPickImportFile,
                        enabled = !state.busy,
                        headlineContent = { Text(stringResource(R.string.backup_import)) },
                        supportingContent = { Text(stringResource(R.string.backup_import_summary)) },
                        leadingContent = {
                            Icon(Icons.Filled.FileDownload, stringResource(R.string.backup_import))
                        },
                        trailingContent = {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null)
                        },
                    )
                },
            )
        }
    }

    state.pending?.let { document ->
        ImportConfirmDialogMaterial(
            document = document,
            onDismissRequest = actions.onDismissImport,
            onConfirm = actions.onConfirmImport,
        )
    }
}

@Composable
private fun ImportConfirmDialogMaterial(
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

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(document.name) },
        text = {
            Column {
                Text(
                    buildString {
                        append(stringResource(R.string.backup_import_version, document.appVersion))
                        date?.let { append(" | ").append(it) }
                        if (document.device.isNotBlank()) append(" | ").append(document.device)
                    }
                )
                available.forEach { section ->
                    androidx.compose.material3.Checkbox(
                        checked = section in selected,
                        onCheckedChange = { checked ->
                            selected = if (checked) selected + section else selected - section
                        },
                    )
                    Text(
                        stringResource(
                            R.string.backup_import_count,
                            document.countOf(section),
                        ) + " " + sectionTitle(section)
                    )
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(
                onClick = { onConfirm(selected) },
                enabled = selected.isNotEmpty(),
            ) { Text(stringResource(R.string.backup_import_confirm)) }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismissRequest) {
                Text(stringResource(android.R.string.cancel))
            }
        },
    )
}