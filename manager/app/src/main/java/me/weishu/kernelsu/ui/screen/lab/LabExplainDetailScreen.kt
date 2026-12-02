package me.weishu.kernelsu.ui.screen.lab

import android.content.Context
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
import me.weishu.kernelsu.data.lab.LabClient
import me.weishu.kernelsu.data.lab.LabExplainStore
import me.weishu.kernelsu.data.lab.LabLanguage
import me.weishu.kernelsu.data.lab.LabProgress
import me.weishu.kernelsu.data.lab.LabSession
import me.weishu.kernelsu.data.lab.LabSettingsRepository
import me.weishu.kernelsu.data.lab.ModuleExplainFeature
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import java.util.Locale

/**
 * The explanation of one module, as its own page.
 *
 * A pushed route rather than a section of the picker: Back from here returns to the module list,
 * which is where the user came from. Sharing one back stack entry with the picker meant Back
 * skipped the list entirely and landed on the lab home.
 *
 * The module id arrives as a route argument, so a process death and restore lands on the same
 * module instead of an empty page.
 */
@Composable
fun LabExplainDetailScreen(moduleId: String) {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings = remember { LabSettingsRepository() }
    val client = remember { LabClient(settings) }
    val language = remember { LabLanguage.fromTag(Locale.getDefault().toLanguageTag()) }
    val session = remember(language) { LabSession(client, settings, language = language) }
    val feature = remember { ModuleExplainFeature() }
    // Explanations outlive the page: without this, leaving threw the answer away and the
    // delete button had nothing to delete.
    val store = remember { LabExplainStore() }
    val stored = remember(moduleId) { store.read(moduleId) }

    var running by remember { mutableStateOf(false) }
    var step by remember { mutableStateOf("") }
    var toolCalls by remember(moduleId) { mutableStateOf(stored?.toolCalls ?: 0) }
    var answer by remember(moduleId) { mutableStateOf(stored?.answer.orEmpty()) }
    var reasoning by remember(moduleId) { mutableStateOf(stored?.thinking.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }
    var job by remember { mutableStateOf<Job?>(null) }

    fun toast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/markdown"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(answer.toByteArray(Charsets.UTF_8))
                    } ?: error("cannot open the chosen file")
                }.isSuccess
            }
            toast(if (ok) "saved" else "save failed")
        }
    }

    fun explain() {
        if (!settings.isConfigured) {
            error = "not_configured"
            return
        }
        job = scope.launch {
            running = true
            error = null
            toolCalls = 0
            answer = ""
            reasoning = ""
            step = ""
            val result = session.run(
                feature = feature,
                // The id is quoted back in the message as well as passed to every tool call: a
                // model that loses track of which module it is on writes a confident explanation
                // of a different one.
                userMessage = "Explain what the installed module `" + moduleId + "` does. " +
                    "Start with read_module_metadata for " + moduleId + ", then look at its files.",
                onText = { answer += it },
                onThinking = { reasoning += it },
                onProgress = { progress: LabProgress ->
                    step = progress.step
                    toolCalls = progress.toolCalls
                },
            )
            running = false
            step = ""
            result.onFailure { error = it.message ?: it.javaClass.simpleName }
            // Only a finished answer is kept. A cancelled or failed run leaves the previous
            // explanation on disk rather than replacing it with a half paragraph.
            if (result.isSuccess && answer.isNotBlank()) {
                store.write(moduleId, answer, reasoning, toolCalls)
            }
        }
    }

    val state = LabExplainUiState(
        modules = emptyList(),
        loadingModules = false,
        selected = moduleId,
        running = running,
        step = step,
        toolCalls = toolCalls,
        answer = answer,
        thinking = reasoning,
        error = error,
        configured = settings.isConfigured,
    )

    val actions = LabExplainActions(
        onBack = {
            job?.cancel()
            navigator.pop()
        },
        onSelect = {},
        onRun = { explain() },
        onCancel = {
            job?.cancel()
            job = null
            running = false
            step = ""
        },
        onExport = { exportLauncher.launch("module-" + moduleId + ".md") },
        onClear = {
            answer = ""
            reasoning = ""
            error = null
            toolCalls = 0
            // Deleting a saved explanation has to delete it on disk too, otherwise it comes
            // back the next time the page opens.
            store.delete(moduleId)
        },
    )

    when (LocalUiMode.current) {
        UiMode.Coui -> LabExplainScreenCoui(state, actions)
        UiMode.Material -> LabExplainScreenMaterial(state, actions)
    }
}
