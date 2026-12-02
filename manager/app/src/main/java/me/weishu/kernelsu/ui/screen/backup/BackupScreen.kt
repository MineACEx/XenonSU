package me.weishu.kernelsu.ui.screen.backup

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.backup.BackupRepository
import me.weishu.kernelsu.data.backup.BackupSection
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.navigation3.Route
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Exports the selected configuration groups to a JSON file and restores them back.
 *
 * The file carries the name and app version it was made with, and both are shown before anything
 * is written: a backup restored onto a different build is the case worth warning about, and it is
 * the only way the user can tell two files apart in a folder.
 */
@Composable
fun BackupScreen() {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { BackupRepository() }

    var sections by remember { mutableStateOf(BackupSection.entries.toSet()) }
    var exportName by remember {
        mutableStateOf(
            "XenonSU-" + SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())
        )
    }
    var pending by remember { mutableStateOf<me.weishu.kernelsu.data.backup.BackupDocument?>(null) }
    var busy by remember { mutableStateOf(false) }

    fun toast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    val createLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        // The document is already created at this point, so a failure here has to say so rather
        // than leave an empty file behind pretending to be a backup.
        scope.launch {
            busy = true
            val text = repo.export(sections, exportName).getOrElse {
                busy = false
                toast(context.getString(R.string.backup_export_failed, it.message ?: ""))
                return@launch
            }
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(text.toByteArray(Charsets.UTF_8))
                    } ?: error("cannot open the chosen file")
                }.isSuccess
            }
            busy = false
            toast(
                if (ok) context.getString(R.string.backup_export_done)
                else context.getString(R.string.backup_export_failed, "")
            )
        }
    }

    val openLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            busy = true
            val text = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        input.readBytes().toString(Charsets.UTF_8)
                    } ?: error("cannot read the chosen file")
                }
            }
            val document = text.fold(
                onSuccess = { repo.parse(it) },
                onFailure = { Result.failure(it) },
            ).getOrElse {
                busy = false
                toast(context.getString(R.string.backup_import_invalid, it.message ?: ""))
                return@launch
            }
            busy = false
            // Nothing is written yet: the dialog shows the name, version and contents, and the
            // user picks what to take.
            pending = document
        }
    }

    val actions = BackupActions(
        onBack = { navigator.pop() },
        onToggleSection = { section, checked ->
            sections = if (checked) sections + section else sections - section
        },
        onExportNameChange = { exportName = it },
        onExport = {
            createLauncher.launch(exportName.ifBlank { "XenonSU-backup" } + ".json")
        },
        onPickImportFile = {
            openLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream"))
        },
        onConfirmImport = { sectionsToApply ->
            val document = pending ?: return@BackupActions
            scope.launch {
                busy = true
                val summary = repo.apply(document, sectionsToApply).getOrElse {
                    busy = false
                    toast(context.getString(R.string.backup_import_failed, it.message ?: ""))
                    return@launch
                }
                busy = false
                pending = null
                // Restoring writes preferences another screen may already hold in memory, so the
                // new values only show up after the activity reloads.
                toast(
                    context.getString(
                        R.string.backup_import_done,
                        summary.templatesAdded,
                        summary.preferencesWritten,
                    ) + "\n" + context.getString(R.string.backup_restart_hint)
                )
            }
        },
        onDismissImport = { pending = null },
        onOpenPartitionBackup = { navigator.push(Route.PartitionBackup) }
    )

    val state = BackupUiState(
        sections = sections,
        exportName = exportName,
        pending = pending,
        busy = busy,
    )

    when (LocalUiMode.current) {
        UiMode.Coui -> BackupScreenCoui(state, actions)
        UiMode.Material -> BackupScreenMaterial(state, actions)
    }
}