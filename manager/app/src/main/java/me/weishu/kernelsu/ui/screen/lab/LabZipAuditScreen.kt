package me.weishu.kernelsu.ui.screen.lab

import android.net.Uri
import android.provider.OpenableColumns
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.lab.FREE_DAILY_LIMIT
import me.weishu.kernelsu.data.lab.FreeTier
import me.weishu.kernelsu.data.lab.LabClient
import me.weishu.kernelsu.data.lab.LabConsent
import me.weishu.kernelsu.data.lab.LabLanguage
import me.weishu.kernelsu.data.lab.LabProvider
import me.weishu.kernelsu.data.lab.LabSession
import me.weishu.kernelsu.data.lab.LabSettingsRepository
import me.weishu.kernelsu.data.lab.ZipAuditFeature
import me.weishu.kernelsu.data.lab.ZipAuditReport
import me.weishu.kernelsu.data.lab.ZipInspectionResult
import me.weishu.kernelsu.data.lab.ZipInspector
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import java.util.Locale

/**
 * Pre-flash security audit page for a local module ZIP.
 *
 * The ZIP is inspected strictly in memory without root or disk extraction, and the AI receives
 * zero tools — it only reads the bounded text snapshot and returns advisory guidance.
 */
@Composable
fun LabZipAuditScreen() {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings = remember { LabSettingsRepository() }
    val client = remember { LabClient(settings) }
    val language = remember { LabLanguage.fromTag(Locale.getDefault().toLanguageTag()) }
    val session = remember(language) { LabSession(client, settings, language = language) }
    val feature = remember { ZipAuditFeature() }

    var inspecting by remember { mutableStateOf(false) }
    var inspection by remember { mutableStateOf<ZipInspectionResult?>(null) }
    var running by remember { mutableStateOf(false) }
    var answer by remember { mutableStateOf("") }
    var reasoning by remember { mutableStateOf("") }
    var report by remember { mutableStateOf<ZipAuditReport?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var job by remember { mutableStateOf<Job?>(null) }
    var freeRemaining by remember { mutableStateOf(FreeTier.remaining()) }
    var pendingExportText by remember { mutableStateOf("") }
    var showConsent by remember { mutableStateOf(false) }

    fun toast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    fun queryMeta(uri: Uri): Pair<String, Long?> {
        var name = uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { null } ?: "module.zip"
        var size: Long? = null
        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIdx >= 0) cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let { name = it }
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) size = cursor.getLong(sizeIdx)
                }
            }
        }
        return name to size
    }

    val pickZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        job?.cancel()
        job = null
        running = false
        answer = ""
        reasoning = ""
        report = null
        error = null
        inspecting = true
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val (fileName, fileSize) = queryMeta(uri)
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        ZipInspector.inspect(stream, fileName, fileSize)
                    } ?: error("cannot open selected file")
                }
            }
            inspecting = false
            result.fold(
                onSuccess = { snapshot ->
                    inspection = snapshot
                },
                onFailure = { cause ->
                    inspection = null
                    error = cause.message ?: cause.javaClass.simpleName
                },
            )
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/markdown"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val text = pendingExportText.ifBlank { report?.toMarkdown() ?: answer }
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(text.toByteArray(Charsets.UTF_8))
                    } ?: error("cannot open destination file")
                }.isSuccess
            }
            toast(
                if (ok) context.getString(R.string.lab_export_done)
                else context.getString(R.string.lab_export_failed),
            )
        }
    }

    fun runAudit() {
        val currentInspection = inspection ?: return
        if (!LabConsent.accepted) {
            showConsent = true
            return
        }
        if (!settings.isConfigured) {
            error = "not_configured"
            return
        }
        val usingFree = settings.provider == LabProvider.Free
        if (usingFree && FreeTier.remaining() <= 0) {
            error = "free_exhausted"
            return
        }
        job?.cancel()
        job = scope.launch {
            running = true
            error = null
            answer = ""
            reasoning = ""
            report = null
            val snapshotPrompt = withContext(Dispatchers.Default) {
                currentInspection.toPromptSnapshot()
            }
            val result = session.run(
                feature = feature,
                userMessage = snapshotPrompt,
                onText = { answer += it },
                onThinking = { reasoning += it },
            )
            running = false
            result.fold(
                onSuccess = { raw ->
                    if (usingFree) {
                        FreeTier.consume()
                        freeRemaining = FreeTier.remaining()
                    }
                    report = feature.parse(raw, currentInspection)
                },
                onFailure = { cause ->
                    error = cause.message ?: cause.javaClass.simpleName
                },
            )
        }
    }

    val actions = LabZipAuditActions(
        onBack = {
            job?.cancel()
            navigator.pop()
        },
        onPickZip = {
            if (!running && !inspecting) {
                pickZipLauncher.launch(
                    arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream"),
                )
            }
        },
        onRun = { runAudit() },
        onCancel = {
            job?.cancel()
            job = null
            running = false
        },
        onExport = { markdown ->
            pendingExportText = markdown
            val baseName = inspection?.moduleId?.ifBlank { null }
                ?: inspection?.fileName?.substringBeforeLast('.')?.ifBlank { null }
                ?: "module"
            val safeName = baseName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            exportLauncher.launch("xenonsu-audit-$safeName.md")
        },
        onDelete = {
            report = null
            answer = ""
            reasoning = ""
            error = null
        },
    )

    val state = LabZipAuditUiState(
        inspecting = inspecting,
        inspection = inspection,
        running = running,
        answer = answer,
        thinking = reasoning,
        report = report,
        error = error,
        configured = settings.isConfigured,
        usingFree = settings.provider == LabProvider.Free,
        freeRemaining = freeRemaining,
        freeLimit = FREE_DAILY_LIMIT,
    )

    when (LocalUiMode.current) {
        UiMode.Coui -> LabZipAuditScreenCoui(state, actions)
        UiMode.Material -> LabZipAuditScreenMaterial(state, actions)
    }

    LabConsentDialog(
        show = showConsent,
        onAgree = {
            LabConsent.accept()
            showConsent = false
            runAudit()
        },
        onDismissRequest = { showConsent = false },
    )
}
