package me.weishu.kernelsu.ui.screen.lab

import android.content.Context
import android.content.Intent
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
import me.weishu.kernelsu.data.lab.FreeTier
import me.weishu.kernelsu.data.lab.LabClient
import me.weishu.kernelsu.data.lab.LabProgress
import me.weishu.kernelsu.data.lab.LabProvider
import java.util.Locale
import me.weishu.kernelsu.data.lab.LabLanguage
import me.weishu.kernelsu.data.lab.LabSession
import me.weishu.kernelsu.data.lab.LabSettingsRepository
import me.weishu.kernelsu.data.lab.ModuleConflictFeature
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.navigation3.LocalNavigator

/**
 * The module conflict analysis page.
 *
 * Separate from the lab home on purpose: the run is long, streams, and owns its own cancel and
 * export state. Keeping it here means leaving the lab to change a key and coming back does not
 * throw away a finished report.
 */
@Composable
fun LabConflictScreen() {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings = remember { LabSettingsRepository() }
    val client = remember { LabClient(settings) }
    // The language comes from the app's own locale, so a Chinese interface gets a Chinese
    // analysis and the collapsible reasoning is in the same language as the rest of the screen.
    val language = remember { LabLanguage.fromTag(Locale.getDefault().toLanguageTag()) }
    val session = remember(language) { LabSession(client, settings, language = language) }
    val feature = remember { ModuleConflictFeature() }

    var running by remember { mutableStateOf(false) }
    var step by remember { mutableStateOf("") }
    var toolCalls by remember { mutableStateOf(0) }
    var answer by remember { mutableStateOf("") }
    var reasoning by remember { mutableStateOf("") }
    var report by remember { mutableStateOf<me.weishu.kernelsu.data.lab.ConflictReport?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var job by remember { mutableStateOf<Job?>(null) }
    // Restored once, on first composition. The run is long and the page is a secondary screen, so
    // leaving it — to fix a key, to check something in the module list — used to throw the finished
    // report away and force a fresh analysis, which for the free tier also burned a daily use.
    // Starts true and is cleared once the restore below has run — success or not — so the run
    // button never appears for a frame before the stored report lands.
    var restoring by remember { mutableStateOf(true) }
    var freeRemaining by remember { mutableStateOf(FreeTier.remaining()) }
    val prefs = remember { context.getSharedPreferences(LAB_RESULT_PREFS, Context.MODE_PRIVATE) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        val stored = prefs.getString(LAB_RESULT_KEY, null)
        if (stored != null && report == null && answer.isEmpty()) {
            reasoning = prefs.getString(LAB_REASONING_KEY, "").orEmpty()
            withContext(Dispatchers.IO) {
                runCatching { feature.parse(stored, session.moduleCount()) }.getOrNull()
            }?.let { report = it }
        }
        restoring = false
    }

    fun toast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/markdown"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val text = report?.toMarkdown() ?: answer
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(text.toByteArray(Charsets.UTF_8))
                    } ?: error("cannot open the chosen file")
                }.isSuccess
            }
            toast(
                if (ok) context.getString(R.string.lab_export_done)
                else context.getString(R.string.lab_export_failed)
            )
        }
    }

    fun runAnalysis(extraInstruction: String? = null) {
        if (!settings.isConfigured) {
            error = "not_configured"
            return
        }
        // The free tier ships its own key, so the only thing standing between it and a shared
        // quota being drained is this check. It runs before the request, and the counter is only
        // incremented after a successful answer, so a failed call costs the user nothing.
        val usingFree = settings.provider == LabProvider.Free
        if (usingFree && FreeTier.remaining() <= 0) {
            error = "free_exhausted"
            return
        }
        job = scope.launch {
            running = true
            error = null
            toolCalls = 0
            answer = ""
            reasoning = ""
            step = ""
            // Both buttons start from a clean page. The re-run used to keep the old report on
            // screen while the new one streamed, which left the previous verdict sitting above a
            // half-finished answer and made it impossible to tell which one was current.
            report = null
            val result = session.run(
                feature = feature,
                userMessage = extraInstruction
                    ?: "Check the installed modules for conflicts. Start with list_modules.",
                onText = { answer += it },
                onThinking = { reasoning += it },
                onProgress = { progress: LabProgress ->
                    step = progress.step
                    toolCalls = progress.toolCalls
                },
            )
            running = false
            step = ""
            result.fold(
                onSuccess = { raw ->
                    if (usingFree) {
                        FreeTier.consume()
                        freeRemaining = FreeTier.remaining()
                    }
                    report = feature.parse(raw, session.moduleCount())
                    withContext(Dispatchers.IO) {
                        prefs.edit()
                            .putString(LAB_RESULT_KEY, raw)
                            // The reasoning is stored beside the answer, not instead of it: the
                            // disclosure above the answer is part of what the user comes back to
                            // read, and restoring only the report left it empty.
                            .putString(LAB_REASONING_KEY, reasoning)
                            .apply()
                    }
                },
                onFailure = { error = it.message ?: it.javaClass.simpleName },
            )
        }
    }

    val actions = LabConflictActions(
        onBack = { navigator.pop() },
        onRun = { runAnalysis() },
        onCancel = {
            job?.cancel()
            job = null
            running = false
            step = ""
        },
        onExport = {
            exportLauncher.launch("xenonsu-modules-report.md")
        },
        // Re-asks with the current report in hand, so the score is about what was just found
        // rather than a second opinion built from nothing.
        onScore = {
            val previous = report
            runAnalysis(
                extraInstruction = if (previous == null || previous.conflicts.isEmpty()) {
                    "Score how healthy the installed module set is, 0-100, and justify it. " +
                        "Return the same JSON shape."
                } else {
                    "Score how healthy the installed module set is, 0-100, taking these findings " +
                        "into account: " + previous.conflicts.joinToString("; ") {
                            it.modules.joinToString("+") + " (" + it.severity.name + ": " + it.reason + ")"
                        } + ". Return the same JSON shape."
                },
            )
        },
        onDelete = {
            report = null
            answer = ""
            reasoning = ""
            error = null
            // The stored copy goes too, or the next visit would restore what was just deleted.
            prefs.edit().remove(LAB_RESULT_KEY).remove(LAB_REASONING_KEY).apply()
        },
    )

    val state = LabConflictUiState(
        running = running,
        step = step,
        toolCalls = toolCalls,
        answer = answer,
        thinking = reasoning,
        report = report,
        error = error,
        configured = settings.isConfigured,
        usingFree = settings.provider == LabProvider.Free,
        freeRemaining = freeRemaining,
        freeLimit = me.weishu.kernelsu.data.lab.FREE_DAILY_LIMIT,
        restoring = restoring,
    )

    when (LocalUiMode.current) {
        UiMode.Coui -> LabConflictScreenCoui(state, actions)
        UiMode.Material -> LabConflictScreenMaterial(state, actions)
    }
}

/** Where the last finished report is kept between visits to this screen. */
private const val LAB_RESULT_PREFS = "ai_lab_result"
private const val LAB_RESULT_KEY = "last_module_conflict"
private const val LAB_REASONING_KEY = "last_module_conflict_reasoning"
