package me.weishu.kernelsu.data.lab

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import me.weishu.kernelsu.ksuApp
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder

/**
 * Translates one module's metadata for display, on demand.
 *
 * A module.prop is written in whatever language its author uses, which on a Chinese device is
 * usually the opposite of what the reader wants. Running the model on every recomposition would
 * be wasteful and slow, so a translation is computed once and cached on disk, keyed by the hash
 * of the source text: an updated module gets a fresh translation, an unchanged one costs nothing.
 *
 * Two channels, tried in order. The model reads the description properly - it knows "Zygisk" and
 * "overlayfs" are product names and leaves them alone - while the machine-translation API needs no
 * key and has no per-minute ceiling worth worrying about. The model goes first because quality is
 * the point; MyMemory is the fallback for when the free tier is rate limited, which it is the
 * moment a user taps through several modules in a row.
 *
 * Both are free and neither needs configuration. A translation is a small mechanical job; making
 * the user set up a key before they can read a module's own description would be a poor trade,
 * and spending their quota on it would be worse.
 */
class ModuleTranslator {

    private fun prefs() = ksuApp.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Which language to translate into, matching the interface. */
    fun targetLanguage(): LabLanguage =
        LabLanguage.fromTag(java.util.Locale.getDefault().toLanguageTag())

    /**
     * The cached translation of [moduleId], or null.
     *
     * The stored value is prefixed with the hash of the description it was produced from, so a
     * module updated by its author invalidates its own translation instead of showing a stale one.
     */
    fun cached(moduleId: String, description: String): String? {
        val stored = prefs().getString(key(moduleId), null) ?: return null
        if (!stored.startsWith(stamp(description) + "|")) return null
        return stored.substringAfter('|').takeIf { it.isNotBlank() }
    }

    /**
     * The cache key for one description.
     *
     * The language is part of it: switching the interface from Chinese to English has to produce a
     * new translation, and keying on the text alone would keep handing back the old one.
     */
    private fun stamp(description: String): String =
        (description + "|" + targetLanguage().name).hashCode().toString()

    fun has(moduleId: String, description: String): Boolean = cached(moduleId, description) != null

    fun clear(moduleId: String) {
        prefs().edit { remove(key(moduleId)) }
    }

    /**
     * Translates the description and stores the result.
     *
     * Only the description is translated. The name, author and version are labels and proper
     * nouns - translating the name would make the card harder to recognise, not easier, and the
     * version string has to stay byte-identical to what the module reports.
     */
    suspend fun translate(moduleId: String, description: String): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (description.isBlank()) throw IllegalStateException("nothing to translate")
                val language = targetLanguage()
                val translated = viaModel(description, language.languageName)
                    ?: viaMachineTranslation(description, language)
                    ?: throw IllegalStateException("no translation channel available")
                prefs().edit {
                    putString(key(moduleId), stamp(description) + "|" + translated)
                }
                translated
            }
        }

    /**
     * Translates an HTML fragment (e.g. repository README or release changelog) using the exact
     * same two-channel pipeline (built-in free model first, MyMemory fallback second) and disk
     * cache, while preserving HTML tags, attributes, links, code blocks, and technical names.
     */
    suspend fun translateHtml(cacheKey: String, html: String): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (html.isBlank()) throw IllegalStateException("nothing to translate")
                cached(cacheKey, html)?.let { return@runCatching it }
                val language = targetLanguage()
                val chunks = splitHtmlChunks(html, HTML_CHUNK_MAX_CHARS)
                val out = StringBuilder(html.length)
                var anyTranslated = false
                for (chunk in chunks) {
                    val translated = viaModelHtml(chunk, language.languageName)
                        ?: viaMachineTranslationHtml(chunk, language)
                    if (translated != null) {
                        out.append(translated)
                        anyTranslated = true
                    } else {
                        out.append(chunk)
                    }
                }
                if (!anyTranslated) throw IllegalStateException("no translation channel available")
                val result = out.toString()
                prefs().edit {
                    putString(key(cacheKey), stamp(html) + "|" + result)
                }
                result
            }
        }

    private suspend fun viaModelHtml(htmlChunk: String, languageName: String): String? {
        val system = """
            You translate GitHub-rendered HTML fragments for Android KernelSU modules (READMEs and release changelogs) into $languageName.

            Rules:
            - Translate ONLY the human-readable prose into $languageName.
            - Preserve ALL HTML tags, structure, attributes, href/src URLs, and entities intact.
            - NEVER translate content inside <code>, <pre>, <kbd>, <var>, or URLs, commit hashes, file paths, shell commands, property keys, or version numbers.
            - Keep product, brand, and project names as written (KernelSU, Zygisk, Magisk, LSPosed, Xposed, Android, ColorOS, HyperOS, MIUI, LineageOS, overlayfs, SELinux, busybox, etc.).
            - Reply with the translated HTML fragment only: no markdown code fences, no commentary.
        """.trimIndent()
        return withTimeoutOrNull(HTML_TRANSLATE_TIMEOUT_MS) {
            val client = LabClient(LabSettingsRepository())
            client.complete(
                system = system,
                user = htmlChunk,
                provider = LabProvider.Free,
                model = FREE_MODEL_FLASH,
                maxTokens = 4096,
            ).getOrNull()
                ?.trim()
                ?.removePrefix("```html")
                ?.removePrefix("```")
                ?.removeSuffix("```")
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
        }
    }

    private fun viaMachineTranslationHtml(html: String, language: LabLanguage): String? {
        val tokenRegex = Regex("<[^>]+>|[^<]+")
        val sb = StringBuilder(html.length)
        var skipDepth = 0
        var translatedAny = false
        for (match in tokenRegex.findAll(html)) {
            val token = match.value
            if (token.startsWith("<")) {
                val lower = token.lowercase()
                if (lower.startsWith("<code") || lower.startsWith("<pre") ||
                    lower.startsWith("<script") || lower.startsWith("<style")
                ) {
                    if (!lower.endsWith("/>")) skipDepth++
                } else if (lower.startsWith("</code") || lower.startsWith("</pre") ||
                    lower.startsWith("</script") || lower.startsWith("</style")
                ) {
                    if (skipDepth > 0) skipDepth--
                }
                sb.append(token)
            } else {
                val trimmed = token.trim()
                if (skipDepth > 0 || trimmed.isEmpty() || trimmed.length <= 1 ||
                    !trimmed.any { it.isLetter() }
                ) {
                    sb.append(token)
                } else {
                    val leading = token.takeWhile { it.isWhitespace() }
                    val trailing = token.takeLastWhile { it.isWhitespace() }
                    val translated = if (trimmed.length <= 450) {
                        viaMachineTranslation(trimmed, language)
                    } else {
                        trimmed.chunked(420).mapNotNull { part ->
                            viaMachineTranslation(part, language) ?: part
                        }.joinToString("")
                    }
                    if (translated != null && translated != trimmed) {
                        sb.append(leading).append(translated).append(trailing)
                        translatedAny = true
                    } else {
                        sb.append(token)
                    }
                }
            }
        }
        return if (translatedAny) sb.toString() else null
    }

    private fun splitHtmlChunks(html: String, maxChars: Int): List<String> {
        if (html.length <= maxChars) return listOf(html)
        val result = mutableListOf<String>()
        val blockEnd = Regex("</(?:p|div|ul|ol|li|h[1-6]|table|pre|blockquote|section|article|tr)>", RegexOption.IGNORE_CASE)
        var start = 0
        while (start < html.length) {
            if (html.length - start <= maxChars) {
                result.add(html.substring(start))
                break
            }
            val limit = start + maxChars
            val candidate = blockEnd.findAll(html, start)
                .takeWhile { it.range.last + 1 <= limit }
                .lastOrNull()
            val cut = if (candidate != null && candidate.range.last + 1 > start + maxChars / 3) {
                candidate.range.last + 1
            } else {
                val tagBoundary = html.lastIndexOf('>', limit)
                if (tagBoundary > start + maxChars / 3) tagBoundary + 1 else limit
            }
            result.add(html.substring(start, cut))
            start = cut
        }
        return result
    }

    /**
     * The model channel: the built-in free provider, no key required.
     *
     * The prompt is deliberately literal. A module description is a short factual line that often
     * carries English technical terms which have to survive; asking for a fluent rewrite is what
     * turns "Zygisk module for X" into prose that no longer says what the module is.
     *
     * Returns null rather than throwing when the channel is unavailable, so the caller can fall
     * through. Null and "the model said nothing" are the same thing here: neither is a translation.
     */
    private suspend fun viaModel(description: String, languageName: String): String? {
        val system = """
            You translate Android KernelSU module descriptions into $languageName for display in an app.

            The single most important rule: translate the SENTENCE, never the NAMES.
            - A word that is a common noun gets translated. "Open" -> 打开. "Color" -> 颜色.
            - A word that is part of a NAME stays exactly as written, even when it is also a common
              noun. "OpenAI" is NOT 开放人工智能, it is OpenAI. "ColorOS" is NOT 多彩操作系统, it is
              ColorOS. The same goes for KernelSU, Zygisk, Magisk, LSPosed, Xposed, Android,
              LineageOS, HyperOS, MIUI, Snapdragon, Adreno, overlayfs, sepolicy, SELinux, busybox,
              and any other product, brand, project, file name, path, command, property key or
              version number.
            - When you cannot tell whether a word is a name or a common noun, keep it as written.
              An untranslated brand name is correct; a translated one is a mistake the reader sees
              immediately.
            - Keep it factual and about the same length. Do not add, remove, embellish or explain.
            - Reply with the translated description only: one line, no label, no quotes, no fences.
        """.trimIndent()
        // A short timeout on purpose: a rate-limited free tier answers 429 quickly, and falling
        // through to the other channel beats making the user watch a spinner.
        return withTimeoutOrNull(TRANSLATE_TIMEOUT_MS) {
            val client = LabClient(LabSettingsRepository())
            client.complete(
                system = system,
                user = description,
                provider = LabProvider.Free,
                model = FREE_MODEL_FLASH,
                maxTokens = 1024,
            ).getOrNull()
                ?.trim()
                ?.trim('"', '`', ' ', '\n')
                ?.takeIf { it.isNotEmpty() }
        }
    }

    /**
     * The machine-translation channel: MyMemory, which needs no key and no account.
     *
     * It is a translation memory, not a model: it returns a translation produced before, so the
     * wording is plain rather than idiomatic. That is fine for a one-line module description, and
     * it is the channel that keeps working when the free model's per-minute limit is exhausted.
     *
     * The failure mode is unusual and has to be handled explicitly: a bad request still answers
     * HTTP 200, puts the complaint in responseStatus, and fills translatedText with an error
     * string. Storing that would leave the card showing English shouting instead of Chinese.
     */
    private fun viaMachineTranslation(description: String, language: LabLanguage): String? {
        val pair = "en|" + machineCode(language)
        val url = ML_ENDPOINT + "?q=" + URLEncoder.encode(description, "UTF-8") +
            "&langpair=" + URLEncoder.encode(pair, "UTF-8")
        val request = Request.Builder().url(url).get().build()
        val raw = runCatching {
            ksuApp.okhttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) null else response.body.string()
            }
        }.getOrNull() ?: return null
        return runCatching {
            val json = JSONObject(raw)
            if (json.optInt("responseStatus", -1) != 200) return@runCatching null
            val text = json.optJSONObject("responseData")
                ?.optString("translatedText")
                ?.trim()
            if (text.isNullOrEmpty()) return@runCatching null
            // The service echoes the input back when it has no match for the pair, and answers
            // with an upper-cased complaint ("QUERY LENGTH LIMIT...", "INVALID LANGUAGE PAIR").
            if (text.equals(description, ignoreCase = true)) return@runCatching null
            if (text.length > 12 && text == text.uppercase()) return@runCatching null
            text
        }.getOrNull()
    }

    /**
     * MyMemory's own language codes.
     *
     * They are not ISO 639-1: the service wants zh-CN for Simplified and zh-TW for Traditional,
     * and rejects a bare "zh" or a full BCP-47 tag with extra subtags.
     */
    private fun machineCode(language: LabLanguage): String = when (language) {
        LabLanguage.SimplifiedChinese -> "zh-CN"
        LabLanguage.TraditionalChinese -> "zh-TW"
        LabLanguage.English -> "en"
    }

    private fun key(moduleId: String) = "tr_" + moduleId

    companion object {
        private const val PREFS = "module_translation"
        private const val ML_ENDPOINT = "https://api.mymemory.translated.net/get"
        private const val TRANSLATE_TIMEOUT_MS = 20_000L
        private const val HTML_TRANSLATE_TIMEOUT_MS = 35_000L
        private const val HTML_CHUNK_MAX_CHARS = 4500
    }
}
