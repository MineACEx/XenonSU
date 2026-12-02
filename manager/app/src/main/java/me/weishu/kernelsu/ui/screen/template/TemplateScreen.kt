package me.weishu.kernelsu.ui.screen.template

import android.content.ClipData
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.navigation3.Route
import me.weishu.kernelsu.ui.util.isNetworkAvailable
import me.weishu.kernelsu.ui.viewmodel.TemplateViewModel
import io.github.suqi8.coui.kmp.basic.SnackbarHostState as CouiSnackbarHostState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.data.lab.TemplateTranslator

@Composable
fun AppProfileTemplateScreen() {
    val uiMode = LocalUiMode.current
    val navigator = LocalNavigator.current
    val viewModel = viewModel<TemplateViewModel>()
    val screenState by viewModel.uiState.collectAsStateWithLifecycle()
    val clipboard = LocalClipboard.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val requestKey = "template_edit"
    val snackBarHost = remember { SnackbarHostState() }
    val miuixSnackbarHost = remember { CouiSnackbarHostState() }

    LaunchedEffect(Unit) {
        if (screenState.templateList.isEmpty()) {
            viewModel.fetchTemplates()
        }
    }

    LaunchedEffect(Unit) {
        navigator.observeResult<Boolean>(requestKey).collect { success ->
            if (success) {
                if (uiMode == UiMode.Coui) {
                    navigator.clearResult(requestKey)
                }
                viewModel.fetchTemplates()
            }
        }
    }

    val importEmptyText = stringResource(R.string.app_profile_template_import_empty)
    val importSuccessText = stringResource(R.string.app_profile_template_import_success)
    val exportEmptyText = stringResource(R.string.app_profile_template_export_empty)

    fun showMessage(message: String) {
        scope.launch {
            if (uiMode == UiMode.Material) {
                snackBarHost.showSnackbar(message)
            } else {
                miuixSnackbarHost.showSnackbar(message)
            }
        }
    }

    // Page-wide translation state. Kept here rather than in the view model: it is a reading aid
    // for one screen, and TemplateTranslator already owns the disk cache.
    var translating by remember { mutableStateOf(false) }
    var translations by remember { mutableStateOf(emptyMap<String, String>()) }
    var translationJob by remember { mutableStateOf<Job?>(null) }
    // Restore what the cache already holds, once, when the page is first built.
    //
    // This is what makes a translation survive leaving and returning. hasAny() below decides
    // what the button means, so the restored entries are also what turns the second press into
    // "undo" rather than a second translation pass.
    val translator = remember { TemplateTranslator() }
    LaunchedEffect(Unit) {
        translations = withContext(Dispatchers.IO) {
            screenState.templateList.mapNotNull { info ->
                translator.cached(info.description)?.let { info.description to it }
            }.toMap()
        }
    }

    val uiState = screenState.copy(
        offline = !isNetworkAvailable(context),
        translating = translating,
        translations = translations,
    )
    val actions = TemplateActions(
        onBack = dropUnlessResumed { navigator.pop() },
        onRefresh = { forceSync ->
            scope.launch {
                viewModel.fetchTemplates(forceSync)
            }
        },
        onImport = {
            scope.launch {
                clipboard.getClipEntry()?.clipData?.getItemAt(0)?.text?.toString()?.let { templateText ->
                    if (templateText.isEmpty()) {
                        showMessage(importEmptyText)
                        return@let
                    }
                    viewModel.importTemplates(
                        templateText,
                        onSuccess = {
                            showMessage(importSuccessText)
                            viewModel.fetchTemplates(false)
                        },
                        onFailure = { showMessage(it) },
                    )
                }
            }
        },
        onExport = {
            scope.launch {
                viewModel.exportTemplates(
                    onTemplateEmpty = {
                        showMessage(exportEmptyText)
                    },
                    callback = { templateText ->
                        clipboard.setClipEntry(
                            ClipEntry(ClipData.newPlainText("template", templateText))
                        )
                    },
                )
            }
        },
        onCreateTemplate = {
            when (uiMode) {
                UiMode.Coui -> navigator.navigateForResult(
                    Route.TemplateEditor(TemplateViewModel.TemplateInfo(), false),
                    requestKey,
                )

                UiMode.Material -> navigator.push(
                    Route.TemplateEditor(TemplateViewModel.TemplateInfo(), false)
                )
            }
        },
        onOpenTemplate = { template ->
            when (uiMode) {
                UiMode.Coui -> navigator.navigateForResult(
                    Route.TemplateEditor(template, !template.local),
                    requestKey,
                )

                UiMode.Material -> navigator.push(
                    Route.TemplateEditor(template, !template.local)
                )
            }
        },
        // Translates every description on the page in one pass and keeps the result until the
        // user presses again: the arranged descriptions are the point of this screen, and they
        // are read, not edited, so a per-row toggle would be more taps for the same job.
        onToggleTranslation = {
            android.util.Log.w("TGLOG", "tap translating=$translating jobs=${translationJob} hasAny=${translator.hasAny()} mapSize=${translations.size} listSize=${screenState.templateList.size}")
            // The translating flag, not the Job: see the module page for why isActive lies here.
            if (translating) {
                translationJob?.cancel()
                translationJob = null
                translating = false
                translations = emptyMap()
            } else if (translator.hasAny() || translations.isNotEmpty()) {
                // Second press undoes the whole pass: the button's own state says it is on.
                translator.clearAll()
                translations = emptyMap()
            } else {
                translating = true
                translationJob = scope.launch {
                    // The spinner is cleared in a finally, not at the end of the happy path.
                    //
                    // Cancelling the pass and hitting an exception both skipped the trailing
                    // assignment, and the page then span forever with nothing to show - which is
                    // exactly what a provider that never answers produced.
                    var result = mutableMapOf<String, String>()
                    var lastError: String? = null
                    android.util.Log.w("TGLOG", "job started")
                    try {
                        // Walk templateList, the list this page actually draws.
                        val sources = screenState.templateList
                            .map { it.description }
                            .filter { it.isNotBlank() }
                            .distinct()
                        if (sources.isEmpty()) {
                            showMessage(exportEmptyText)
                            return@launch
                        }
                        android.util.Log.w("TGLOG", "sources=" + sources.size + " :: " + sources.joinToString(" | ") { it.take(30) })
                        for ((idx, source) in sources.withIndex()) {
                            android.util.Log.w("TGLOG", "loop " + idx + " start")
                            translator.cached(source)?.let {
                                result[source] = it
                                android.util.Log.w("TGLOG", "loop " + idx + " cached")
                                continue
                            }
                            // One attempt per description.
                            //
                            // translate() already walks every free model in turn, so an outer
                            // retry multiplied that: three attempts across six models is eighteen
                            // requests for one line, and eleven lines came to nearly two hundred.
                            // The free tier answers 429 long before that, so the pass spent its
                            // whole time in retry pauses and only the first card ever landed.
                            // A line that fails now is simply reported and skipped.
                            translator.translate(source)
                                .onSuccess { result[source] = it }
                                .onFailure { error ->
                                    lastError = error.message ?: error.javaClass.simpleName
                                }
                            android.util.Log.w("TGLOG", "loop " + idx + " done size=" + result.size + " err=" + lastError)
                            // Publish as we go, so rows that worked appear immediately.
                            translations = result.toMap()
                        }
                        if (result.isEmpty() && lastError != null) showMessage(lastError!!)
                    } finally {
                        android.util.Log.w("TGLOG", "job finally")
                        translating = false
                        translationJob = null
                    }
                }
            }
        },
    )

    when (uiMode) {
        UiMode.Coui -> AppProfileTemplateScreenCoui(
            state = uiState,
            actions = actions,
            snackBarHost = miuixSnackbarHost,
        )

        UiMode.Material -> AppProfileTemplateScreenMaterial(
            state = uiState,
            actions = actions,
            snackBarHost = snackBarHost,
        )
    }
}

/** How long to wait between attempts at one description. */
private const val RETRY_DELAY_MS = 3000L
