package me.weishu.kernelsu.ui.screen.lab

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import me.weishu.kernelsu.data.lab.LabLanguage
import me.weishu.kernelsu.data.lab.LabProgress
import me.weishu.kernelsu.data.lab.LabSession
import me.weishu.kernelsu.data.lab.LabSettingsRepository
import me.weishu.kernelsu.data.lab.ModuleConflictFeature
import me.weishu.kernelsu.data.lab.ModuleExplainFeature
import me.weishu.kernelsu.data.lab.ModuleFileTools
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.navigation3.Route
import java.util.Locale

/**
 * Explain one installed module.
 *
 * Two steps on one page: pick the module, then read the explanation. Picking is a list rather
 * than a dropdown because module names are long and the user is looking for one they recognise.
 *
 * The explanation streams. It is the longest answer the lab produces - several sections of prose
 * grounded in files just read - so watching it arrive is the difference between a responsive app
 * and one that appears frozen for a minute.
 */
@Composable
fun LabExplainScreen() {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings = remember { LabSettingsRepository() }
    val client = remember { LabClient(settings) }
    val language = remember { LabLanguage.fromTag(Locale.getDefault().toLanguageTag()) }
    val session = remember(language) { LabSession(client, settings, language = language) }
    val feature = remember { ModuleExplainFeature() }
    val tools = remember { ModuleFileTools() }

    // The module list, loaded once. It is read through the same root tool the model uses, so the
    // picker can never offer a module the analysis would then be unable to open.
    var modules by remember { mutableStateOf<List<String>>(emptyList()) }
    var loadingModules by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        modules = withContext(Dispatchers.IO) {
            runCatching { tools.listModules() }.getOrDefault("")
                .lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() && !it.startsWith("(") }
        }
        loadingModules = false
    }

    var selected by remember { mutableStateOf<String?>(null) }
    var running by remember { mutableStateOf(false) }
    var step by remember { mutableStateOf("") }
    var toolCalls by remember { mutableStateOf(0) }
    var answer by remember { mutableStateOf("") }
    var reasoning by remember { mutableStateOf("") }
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

    fun explain(moduleId: String) {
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
                // model that loses track of which module it is on produces a confident
                // explanation of a different one.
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
        }
    }

    val state = LabExplainUiState(
        modules = modules,
        loadingModules = loadingModules,
        selected = selected,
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
        onSelect = { moduleId ->
            // The explanation is its own page now, pushed the same way every other detail screen
            // in this app is. Choosing a module used to swap the content of this page in place,
            // which meant the module picker and the answer shared a back stack entry - so Back from
            // an answer went to the lab home instead of to the list the user came from.
            navigator.push(Route.LabExplainDetail(moduleId))
        },
        onRun = { selected?.let { explain(it) } },
        onCancel = {
            job?.cancel()
            job = null
            running = false
            step = ""
        },
        onExport = { exportLauncher.launch("module-" + (selected ?: "module") + ".md") },
        onClear = {
            answer = ""
            reasoning = ""
            error = null
            toolCalls = 0
        },
    )

    when (LocalUiMode.current) {
        UiMode.Coui -> LabExplainScreenCoui(state, actions)
        UiMode.Material -> LabExplainScreenMaterial(state, actions)
    }
}
