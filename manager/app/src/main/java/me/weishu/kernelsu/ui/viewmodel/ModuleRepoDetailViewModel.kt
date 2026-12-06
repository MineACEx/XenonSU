package me.weishu.kernelsu.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import me.weishu.kernelsu.data.lab.ModuleTranslator
import me.weishu.kernelsu.data.model.RepoModuleDetail
import me.weishu.kernelsu.data.registry.ModuleNotInIndexException
import me.weishu.kernelsu.data.repository.ModuleRepoRepository
import me.weishu.kernelsu.data.repository.ModuleRepoRepositoryImpl

/** Loads the registry detail (and README) of one module for the detail screen. */
class ModuleRepoDetailViewModel(
    private val repo: ModuleRepoRepository = ModuleRepoRepositoryImpl(),
) : ViewModel() {

    data class State(
        val moduleId: String? = null,
        val detail: RepoModuleDetail? = null,
        val loaded: Boolean = false,
        /** Not in the current index (e.g. suspended): never offer installation. */
        val notInIndex: Boolean = false,
        val loadFailed: Boolean = false,
        val translatedReadmeHtml: String? = null,
        val translatedChangelogs: Map<String, String> = emptyMap(),
        val showTranslated: Boolean = false,
        val translating: Boolean = false,
    )

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    private val translator = ModuleTranslator()
    private var job: Job? = null
    private var translateJob: Job? = null

    private fun readmeCacheKey(moduleId: String) = "repo_detail_readme_$moduleId"
    private fun releaseCacheKey(moduleId: String, tag: String) = "repo_detail_rel_${moduleId}_$tag"

    /** Loads [moduleId] unless it is already loaded; [force] reloads (retry). */
    fun load(moduleId: String, force: Boolean = false) {
        val current = _state.value
        if (!force && current.moduleId == moduleId && (current.loaded || job?.isActive == true)) return
        if (current.moduleId != moduleId) {
            translateJob?.cancel()
            _state.value = State(moduleId = moduleId)
        }
        job?.cancel()
        job = viewModelScope.launch {
            _state.update { it.copy(loaded = false) }
            repo.fetchDetail(moduleId)
                .onSuccess { detail ->
                    val cachedReadme = detail.readmeHtml?.let { html ->
                        translator.cached(readmeCacheKey(moduleId), html)
                    }
                    val cachedReleases = buildMap {
                        detail.releases.forEach { rel ->
                            val changelog = rel.changelogHtml
                            if (!changelog.isNullOrBlank()) {
                                translator.cached(releaseCacheKey(moduleId, rel.tag), changelog)?.let {
                                    put(rel.tag, it)
                                }
                            }
                        }
                    }
                    val hasCached = cachedReadme != null || cachedReleases.isNotEmpty()
                    _state.update {
                        it.copy(
                            detail = detail,
                            notInIndex = false,
                            loadFailed = false,
                            loaded = true,
                            translatedReadmeHtml = cachedReadme,
                            translatedChangelogs = cachedReleases,
                            showTranslated = hasCached,
                        )
                    }
                }
                .onFailure { e ->
                    _state.update {
                        if (e is ModuleNotInIndexException) {
                            it.copy(detail = null, notInIndex = true, loaded = true)
                        } else {
                            it.copy(loadFailed = it.detail == null, loaded = true)
                        }
                    }
                }
        }
    }

    /**
     * Same tap-to-translate / tap-again-to-restore lifecycle as the Module page:
     * - While running: cancel in-flight translation.
     * - When already showing translation: clear cached translations and restore original text.
     * - Otherwise: translate README and all release changelogs via [ModuleTranslator].
     */
    fun toggleTranslate() {
        val current = _state.value
        val moduleId = current.moduleId ?: return
        val detail = current.detail ?: return

        if (current.translating) {
            translateJob?.cancel()
            translateJob = null
            _state.update { it.copy(translating = false) }
            return
        }

        if (current.showTranslated) {
            translator.clear(readmeCacheKey(moduleId))
            detail.releases.forEach { rel ->
                translator.clear(releaseCacheKey(moduleId, rel.tag))
            }
            _state.update {
                it.copy(
                    translatedReadmeHtml = null,
                    translatedChangelogs = emptyMap(),
                    showTranslated = false,
                    translating = false,
                )
            }
            return
        }

        translateJob = viewModelScope.launch {
            _state.update { it.copy(translating = true) }
            val semaphore = Semaphore(3)
            coroutineScope {
                val readmeHtml = detail.readmeHtml
                if (!readmeHtml.isNullOrBlank()) {
                    launch {
                        semaphore.withPermit {
                            translator.translateHtml(readmeCacheKey(moduleId), readmeHtml)
                                .onSuccess { translated ->
                                    _state.update {
                                        it.copy(
                                            translatedReadmeHtml = translated,
                                            showTranslated = true,
                                        )
                                    }
                                }
                        }
                    }
                }
                detail.releases.forEach { rel ->
                    val changelog = rel.changelogHtml
                    if (!changelog.isNullOrBlank()) {
                        launch {
                            semaphore.withPermit {
                                translator.translateHtml(releaseCacheKey(moduleId, rel.tag), changelog)
                                    .onSuccess { translated ->
                                        _state.update {
                                            it.copy(
                                                translatedChangelogs = it.translatedChangelogs + (rel.tag to translated),
                                                showTranslated = true,
                                            )
                                        }
                                    }
                            }
                        }
                    }
                }
            }
            _state.update {
                val anyTranslated = it.translatedReadmeHtml != null || it.translatedChangelogs.isNotEmpty()
                it.copy(translating = false, showTranslated = anyTranslated)
            }
        }
    }
}
