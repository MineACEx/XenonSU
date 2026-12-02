package me.weishu.kernelsu.ui.util

import me.weishu.kernelsu.data.lab.ModuleTranslator

/** One module's translation, as the card needs to draw it. */
data class ModuleTranslationState(
    /** The translated description, or null while it is still the original. */
    val text: String? = null,
    /** True while a request is in flight. */
    val running: Boolean = false,
)

/**
 * Bridges [ModuleTranslator]'s disk cache to the compose layer.
 *
 * The cache is keyed by module id *and* the source text, so an updated description is treated as
 * untranslated rather than showing a translation of what the module used to say.
 */
object ModuleTranslationStore {

    private val translator = ModuleTranslator()

    fun cached(moduleId: String, description: String): String? =
        translator.cached(moduleId, description)

    fun clear(moduleId: String) = translator.clear(moduleId)

    suspend fun translate(moduleId: String, description: String): Result<String> =
        translator.translate(moduleId, description)
}
