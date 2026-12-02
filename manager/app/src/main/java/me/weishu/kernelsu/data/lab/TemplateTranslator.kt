package me.weishu.kernelsu.data.lab

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import me.weishu.kernelsu.ksuApp

/**
 * Translates App Profile template descriptions, and keeps the result.
 *
 * The translation is stored under the description's own hash, so editing a template invalidates
 * just that one and leaves the rest of the page translated. That is the difference between a
 * cache and a snapshot: a snapshot would have to be thrown away wholesale on every edit.
 *
 * One channel, the built-in free model. Translation is short and mechanical, and requiring the
 * user to configure a key before a template's own description can be read would be a poor trade.
 */
class TemplateTranslator {

    private fun prefs() = ksuApp.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun targetLanguage(): LabLanguage =
        LabLanguage.fromTag(java.util.Locale.getDefault().toLanguageTag())

    /** The cached translation of [source], or null. */
    fun cached(source: String): String? {
        if (source.isBlank()) return null
        return prefs().getString(key(source), null)?.takeIf { it.isNotBlank() }
    }

    /** Whether anything at all is translated, which is what the toggle reads. */
    fun hasAny(): Boolean = prefs().all.isNotEmpty()

    fun clearAll() {
        prefs().edit { clear() }
    }

    /**
     * Translates one description and caches it.
     *
     * The prompt is the same rule as the module translator: translate the sentence, never the
     * names. A profile description is full of product and property names that must survive.
     */
    suspend fun translate(source: String): Result<String> = withContext(Dispatchers.IO) {
        // Bounded, like the module translator.
        //
        // Without this the request had no deadline: an unresponsive provider left the page
        // spinning on `translating = true` with nothing on screen and no way back except leaving.
        // A short deadline also keeps the whole pass inside a user's patience, since the loop
        // runs one description at a time.
        withTimeoutOrNull(TRANSLATE_TIMEOUT_MS) {
        runCatching {
            if (source.isBlank()) throw IllegalStateException("nothing to translate")
            cached(source)?.let { return@runCatching it }
            val languageName = targetLanguage().languageName
            val system = """
                You translate Android app-profile template descriptions for display in an app.
                Translate the user's text into $languageName.
                Rules:
                - Translate the sentence, never the names. "Open" becomes a translated word;
                  "OpenAI", "ColorOS", "KernelSU", "Android", "Magisk", "Zygisk" stay as written.
                - Keep file paths, property keys, package names and numbers exactly as they are.
                - Keep it factual and about the same length. Do not add, remove or explain.
                - Reply with the translation only: one line, no labels, no quotes, no fences.
            """.trimIndent()
            val client = LabClient(LabSettingsRepository())
            // Walk the free models until one answers.
            //
            // A 429 from this tier means that specific model's shared quota is busy, so repeating
            // the same request against it cannot succeed - which is what left the page spinning
            // after the first card: the first description took the last of the quota, and every
            // one after it was refused. Trying the next model actually moves forward.
            var reply: String? = null
            var lastFailure: Throwable? = null
            for (model in FREE_MODEL_FALLBACKS) {
                val outcome = client.complete(
                    system = system,
                    user = source,
                    provider = LabProvider.Free,
                    model = model,
                    maxTokens = 1024,
                )
                val text = outcome.getOrNull()
                if (text != null) {
                    reply = text
                    break
                }
                val error = outcome.exceptionOrNull()
                lastFailure = error
                // Only a busy/overloaded provider is worth another model; a bad key or a
                // malformed request fails the same way everywhere, so stop and report it.
                val transient = error is TransientHttpException
                android.util.Log.w(
                    "XenonLab",
                    "translate fallback from " + model + " transient=" + transient + " " +
                        (error?.message?.take(120) ?: ""),
                )
                if (!transient) break
            }
            val answer = reply ?: throw (lastFailure ?: IllegalStateException("no model available"))
            val text = answer.trim().trim('"', '`', ' ', '\n')
            if (text.isEmpty()) throw IllegalStateException("the model returned nothing")
            prefs().edit { putString(key(source), text) }
            text
        }
        } ?: Result.failure(IllegalStateException("translation timed out"))
    }

    private fun key(source: String) = "tp_" + source.hashCode().toString()

    companion object {
        private const val PREFS = "template_translation"

        /** How long one description may take before the row is given up on. */
        private const val TRANSLATE_TIMEOUT_MS = 40_000L
    }
}
