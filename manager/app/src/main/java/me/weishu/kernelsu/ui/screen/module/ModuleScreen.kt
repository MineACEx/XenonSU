package me.weishu.kernelsu.ui.screen.module

import android.content.Intent
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import me.weishu.kernelsu.data.script.ScriptRepository
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.SearchStatus
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.navigation3.Route
import me.weishu.kernelsu.ui.screen.flash.FlashIt
import me.weishu.kernelsu.ui.screen.modulerepo.downloadFailureMessage
import me.weishu.kernelsu.ui.screen.scriptrun.ScriptRunArg
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.util.download
import me.weishu.kernelsu.ui.util.module.Shortcut
import me.weishu.kernelsu.ui.util.ModuleTranslationState
import me.weishu.kernelsu.ui.util.ModuleTranslationStore
import me.weishu.kernelsu.ui.viewmodel.ModuleViewModel
import me.weishu.kernelsu.ui.webui.WebUIActivity

@Composable
fun ModulePager(
    bottomInnerPadding: Dp,
    isCurrentPage: Boolean = true,
) {
    val uiMode = LocalUiMode.current
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val resource = LocalResources.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val viewModel = viewModel<ModuleViewModel>()
    val scope = rememberCoroutineScope()
    val rawUiState by viewModel.uiState.collectAsStateWithLifecycle()

    val webUILauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { viewModel.fetchModuleList(resort = false) }

    // Request notification permission for download progress notifications
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* Download works regardless of result */ }
    val latestIsCurrentPage by rememberUpdatedState(isCurrentPage)
    val initialResumeHandled = rememberSaveable { mutableStateOf(false) }

    var hasActivated by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(isCurrentPage) {
        if (isCurrentPage) {
            if (!hasActivated) {
                hasActivated = true
                viewModel.refreshEnvironmentState()
                viewModel.initializePreferences()
                val state = viewModel.uiState.value
                if (!state.hasLoaded && !state.isRefreshing) {
                    viewModel.fetchModuleList()
                }
                if (Build.VERSION.SDK_INT >= 33) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else if (!rawUiState.searchStatus.isCollapsed()) {
            viewModel.updateSearchStatus(rawUiState.searchStatus.copy(searchText = "", current = SearchStatus.Status.COLLAPSED))
        }
    }

    LifecycleResumeEffect(Unit) {
        if (initialResumeHandled.value && latestIsCurrentPage) {
            val state = viewModel.uiState.value
            if (!state.isRefreshing) {
                viewModel.fetchModuleList(
                    checkUpdate = !state.hasLoaded || viewModel.isNeedRefresh,
                    resort = !state.hasLoaded || viewModel.isNeedRefresh,
                )
            }
        }
        initialResumeHandled.value = true
        onPauseOrDispose {}
    }

    // Per-module translation, keyed by module id. Local to this screen: the text is a display
    // detail of the cards that no other page reads.
    var translations by remember { mutableStateOf(emptyMap<String, ModuleTranslationState>()) }
    // Deliberately NOT pre-filled from the cache.
    //
    // Restoring saved translations into this map made the first tap on a card cancel them
    // instead of translating: the map said "already has text", so toggle() took the clear
    // branch, and only a second tap translated. The cache is still what the card draws - the
    // card reads ModuleTranslationStore directly - but this map only holds what the user did
    // in this visit, which is the only thing the toggle can safely decide on.
    val translationJobs = remember { mutableMapOf<String, Job>() }
    val translationScope = rememberCoroutineScope()

    val actions = ModuleActions(
        onRefresh = {
            viewModel.fetchModuleList(checkUpdate = true)
        },
        onSearchStatusChange = {
            viewModel.updateSearchStatus(it)
        },
        onSearchTextChange = { text ->
            viewModel.updateSearchText(text)
        },
        onClearSearch = {
            viewModel.updateSearchText("")
        },
        onRequestUpdateConfirmation = { module, updateInfo ->
            viewModel.requestUpdateConfirmation(module, updateInfo)
        },
        onRequestUninstallConfirmation = { module ->
            viewModel.requestUninstallConfirmation(module)
        },
        onDismissConfirmRequest = {
            viewModel.dismissConfirmRequest()
        },
        onConfirmUpdate = { request ->
            scope.launch {
                download(
                    url = request.downloadUrl,
                    fileName = request.fileName,
                    // Registry releases are size + SHA-256 checked, kept app-private and
                    // re-verified by the flash step; other updateJson sources are unchanged.
                    expected = request.expected,
                    onFailed = { failed ->
                        viewModel.emitEffect(
                            ModuleEffect.Toast(downloadFailureMessage(context, failed, request.fileName))
                        )
                    },
                    onDownloaded = { uri ->
                        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                            navigator.push(Route.Flash(FlashIt.FlashModules(listOf(uri))))
                            viewModel.markNeedRefresh()
                        }
                    },
                    onDownloading = {
                        viewModel.emitEffect(
                            ModuleEffect.Toast(
                                resource.getString(R.string.module_downloading).format(request.module.name)
                            )
                        )
                    },
                )
            }
            viewModel.dismissConfirmRequest()
        },
        onOpenRepo = { navigator.push(Route.ModuleRepo) },
        onToggleSortActionFirst = {
            viewModel.toggleSortActionFirst()
        },
        onToggleSortEnabledFirst = {
            viewModel.toggleSortEnabledFirst()
        },
        onOpenWebUi = { module ->
            webUILauncher.launch(
                Intent(context, WebUIActivity::class.java)
                    .setData(
                        Shortcut.buildShortcutUri(module.id, ShortcutType.WebUI)
                    )
            )
        },
        onToggleModule = { module ->
            viewModel.toggleModule(module)
        },
        onUninstallModule = { module ->
            viewModel.uninstallModule(module)
        },
        onUndoUninstallModule = { module ->
            viewModel.undoUninstallModule(module)
        },
        onOpenFlash = { uris ->
            if (uris.size == 1) {
                // A one-shot script ZIP is offered to be run instead (or installed anyway).
                scope.launch {
                    val script = ScriptRepository.peekOneshot(uris.first())
                    if (script != null) {
                        navigator.push(
                            Route.ScriptRun(ScriptRunArg(uris.first(), offerInstall = true, displayName = script.name))
                        )
                    } else {
                        navigator.push(Route.Flash(FlashIt.FlashModules(uris)))
                    }
                    viewModel.markNeedRefresh()
                }
            } else if (uris.isNotEmpty()) {
                navigator.push(Route.Flash(FlashIt.FlashModules(uris)))
                viewModel.markNeedRefresh()
            }
        },
        onExecuteModuleAction = { module ->
            navigator.push(Route.ExecuteModuleAction(module.id))
            viewModel.markNeedRefresh()
        },
        // The translation itself is local presentation state, so it lives here rather than in
        // the ViewModel: the repository layer has no business holding a cache of strings the
        // user may have already dismissed. ModuleTranslator keeps the disk copy.
        onToggleTranslation = { module ->
            val id = module.id
            val description = module.description
            // The state map is the source of truth, not the Job.
            //
            // Reading `job.isActive` here made the first tap a no-op: launch() returns before the
            // coroutine has actually started, so isActive was still false and the tap fell through
            // to the translate branch - the button then looked dead until the job had begun and a
            // second tap could cancel it. The map already carries the running flag the card draws,
            // so deciding on it keeps the logic and the indicator in agreement.
            val state = translations[id]
            when {
                state?.running == true -> {
                    translationJobs.remove(id)?.cancel()
                    translations = translations - id
                }

                state?.text != null || ModuleTranslationStore.cached(id, description) != null -> {
                    ModuleTranslationStore.clear(id)
                    // Keep an explicit empty entry instead of dropping the key.
                    //
                    // Removing it made the card fall back to cached() at draw time, which had
                    // been cleared on disk but was still remembered by the card's own
                    // remember() - so the translation stayed on screen and the next tap looked
                    // like it had done nothing. A state entry with no text means "show the
                    // original", and the card asks that before it asks the disk.
                    translations = translations + (id to ModuleTranslationState(text = null))
                }

                else -> {
                    translations = translations + (id to ModuleTranslationState(running = true))
                    translationJobs[id] = translationScope.launch {
                        ModuleTranslationStore.translate(id, description)
                            .onSuccess { text ->
                                translations = translations +
                                    (id to ModuleTranslationState(text = text, running = false))
                            }
                            .onFailure { translations = translations - id }
                        translationJobs.remove(id)
                    }
                }
            }
        },
    )

    when (uiMode) {
        UiMode.Coui -> ModulePagerCoui(
            translations = translations,
            uiState = rawUiState,
            confirmDialogState = rawUiState.confirmDialogState,
            moduleEvent = viewModel.moduleEvent,
            actions = actions,
            bottomInnerPadding = bottomInnerPadding,
        )

        UiMode.Material -> ModulePagerMaterial(
            uiState = rawUiState,
            confirmDialogState = rawUiState.confirmDialogState,
            moduleEvent = viewModel.moduleEvent,
            actions = actions,
            bottomInnerPadding = bottomInnerPadding,
        )
    }
}
