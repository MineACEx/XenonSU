package me.weishu.kernelsu.ui.screen.backup

import androidx.compose.runtime.Immutable
import me.weishu.kernelsu.data.backup.BackupDocument
import me.weishu.kernelsu.data.backup.BackupSection

@Immutable
data class BackupUiState(
    /** Groups ticked for the next export. */
    val sections: Set<BackupSection> = BackupSection.entries.toSet(),
    /** Name typed for the file being exported. */
    val exportName: String = "",
    /** Parsed file waiting for the user to confirm which parts to restore. */
    val pending: BackupDocument? = null,
    val busy: Boolean = false,
) {
    val canExport: Boolean get() = sections.isNotEmpty() && !busy
}

@Immutable
data class BackupActions(
    val onBack: () -> Unit,
    val onToggleSection: (BackupSection, Boolean) -> Unit,
    val onExportNameChange: (String) -> Unit,
    val onExport: () -> Unit,
    val onPickImportFile: () -> Unit,
    val onConfirmImport: (Set<BackupSection>) -> Unit,
    val onDismissImport: () -> Unit,
    /** Pushes the partition-imaging page, which is a different kind of backup. */
    val onOpenPartitionBackup: () -> Unit,
)
