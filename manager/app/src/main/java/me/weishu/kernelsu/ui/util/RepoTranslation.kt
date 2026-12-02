package me.weishu.kernelsu.ui.util

import me.weishu.kernelsu.data.lab.ModuleTranslator

/**
 * Which translation, if any, is showing for one repository card.
 *
 * The repository page has no ViewModel of its own for translations: a repository module can be
 * translated the same way an installed one can, but the state has to live somewhere that survives
 * the list scrolling. This holds it per module id, in one place, so the card reads a single object
 * instead of four separate lookups.
 */
data class RepoTranslationState(
    /** The translated summary, when one exists. */
    val text: String? = null,
    /** True while a translation for this card is in flight. */
    val running: Boolean = false,
) {
    val hasTranslation: Boolean get() = text != null
}

/** Shared translation cache and in-flight jobs for the repository list. */
object RepoTranslationStore {

    private val translator = ModuleTranslator()

    /** Finished translations by module id. Kept in memory; the disk cache is the translator's. */
    private val results = mutableMapOf<String, String>()

    /** Read the cached translation for a module, filling from disk on first ask. */
    fun cached(moduleId: String, summary: String): String? {
        results[moduleId]?.let { return it }
        val stored = translator.cached(moduleId, summary) ?: return null
        results[moduleId] = stored
        return stored
    }

    fun put(moduleId: String, text: String) {
        results[moduleId] = text
    }

    fun clear(moduleId: String) {
        results.remove(moduleId)
        translator.clear(moduleId)
    }

    /** Runs one translation. The caller owns cancellation through its coroutine scope. */
    suspend fun translate(moduleId: String, summary: String): Result<String> =
        translator.translate(moduleId, summary).onSuccess { put(moduleId, it) }
}
