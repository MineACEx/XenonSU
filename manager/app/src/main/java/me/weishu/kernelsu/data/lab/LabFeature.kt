package me.weishu.kernelsu.data.lab

import androidx.annotation.StringRes
import org.json.JSONArray
import org.json.JSONObject
import me.weishu.kernelsu.R

/**
 * One AI capability.
 *
 * The lab is a host, not a single screen: it owns the connection, the tool loop and the settings,
 * and each feature supplies a prompt, the tools it may use, and a way to read the final answer.
 * Adding the next feature means writing one of these and listing it in [LabFeatures.all] — no
 * change to the page, the client or the settings.
 */
/**
 * The language an analysis is written in, taken from the app's own UI language.
 *
 * The prompt is the only lever: an OpenAI-compatible endpooint has no "reasoning language" field,
 * and asking nicely in the user message is not enough - the model defaults to English whenever
 * the system prompt is English, which is what the whole prompt is. So the prompt carries the
 * instruction itself, and the answer and the collapsible thinking both follow it.
 *
 * Values are the language names the model recognises, not locale tags: an instruction that reads
 * "reply in zh-CN" is followed less reliably than "reply in Simplified Chinese".
 */
enum class LabLanguage(val languageName: String, val instruction: String) {
    SimplifiedChinese(
        languageName = "Simplified Chinese",
        instruction = "Write everything in Simplified Chinese (简体中文), including the JSON values " +
            "and every sentence of your reasoning. The only exceptions are identifiers: module " +
            "ids, file paths, property names and the JSON keys themselves stay as they are.",
    ),
    TraditionalChinese(
        languageName = "Traditional Chinese",
        instruction = "Write everything in Traditional Chinese (繁體中文), including the JSON " +
            "values and every sentence of your reasoning. Identifiers - module ids, file paths, " +
            "property names and JSON keys - stay as they are.",
    ),
    English(
        languageName = "English",
        instruction = "Write everything in English, including the JSON values and your reasoning.",
    );

    companion object {
        /**
         * The language to answer in, from a BCP-47 tag such as [java.util.Locale.toLanguageTag].
         *
         * Chinese is split by script: a tag whose script or region is Taiwan, Hong Kong or Macau
         * is Traditional, everything else is Simplified. Anything non-Chinese is English, which is
         * the honest default rather than pretending to cover languages this prompt is not written
         * for.
         */
        fun fromTag(tag: String?): LabLanguage {
            val t = tag?.lowercase().orEmpty()
            if (!t.startsWith("zh")) return English
            val traditional = t.contains("hant") || t.contains("-tw") ||
                t.contains("-hk") || t.contains("-mo")
            return if (traditional) TraditionalChinese else SimplifiedChinese
        }
    }
}

interface LabFeature {
    val id: String

    @get:StringRes
    val titleRes: Int

    @get:StringRes
    val summaryRes: Int

    /**
     * System prompt. Kept in the feature, because it is the feature.
     *
     * @param language the language the answer and the reasoning should be written in, matched to
     *   the app's own UI language rather than left to the model's default. A Chinese interface that
     *   gets an English analysis is the common complaint; sending the instruction explicitly is
     *   what fixes it, because the prompt is otherwise the only thing the model has to go on.
     */
    fun systemPrompt(language: LabLanguage): String

    /** Tools this feature is willing to run. Names must match [ModuleFileTools]. */
    /**
     * Whether [text] is a finished answer rather than the model narrating what it is about to do.
     *
     * The loop asks for tools and repeats until the model answers. A model that says "let me read
     * the metadata" and stops streaming looks like an answer by shape — text, no tool calls — so
     * without this check the run ended right after the reasoning and the page showed no report.
     */
    fun acceptsAnswer(text: String): Boolean

    fun tools(): List<LabTool>

    /**
     * Extra instruction appended once the model says it is done, asking for the final shape.
     * Keeping this separate from the system prompt makes the "answer now" turn explicit.
     */
    fun finalInstruction(): String
}

/**
 * The first feature: judge whether the installed modules conflict.
 *
 * The model is not handed a module list up front. It is given tools and asked to look, because
 * which files matter (a module.prop, a mount script, a sepolicy rule) cannot be decided from the
 * outside without reading them.
 */
class ModuleConflictFeature : LabFeature {
    override val id = "module_conflict"
    override val titleRes = R.string.lab_feature_conflict
    override val summaryRes = R.string.lab_feature_conflict_summary

    override fun systemPrompt(language: LabLanguage): String = """
        You are a KernelSU module compatibility analyst on an Android device.

        ${language.instruction}

        Your job: decide whether the modules installed under /data/adb/modules conflict with each
        other, and say why. You have read-only tools; use them. Do not guess from module names.

        How to work:
        0. Be efficient. One `read_module_metadata` per module is usually enough to judge it, and
           `list_module_files` only when the metadata points at something you cannot explain. Do
           not re-read a module you have already read, and do not open every file of every module:
           the budget is small on purpose and a long tool chain delays the answer without improving
           it. Once you can name each module's mechanism, stop reading and answer.
        1. Call list_modules to see what is installed.
        2. Call read_module_metadata for each module. module.prop, post-fs-data.sh, service.sh and
           sepolicy.rule explain almost everything a module actually does.
        3. Call list_module_files and read_module_file when something is still unclear, for example
           a script sourced by service.sh, or a config that names another module.
        4. Then answer.

        What counts as a conflict:
        - Two modules replacing or mounting the same path, binary or system property.
        - Two modules both claiming a mechanism that only one can own: Zygisk providers, a
          meta-module, the same sepolicy type or context.
        - One module disabling, unmounting or overwriting files another module needs.
        - Two modules setting the same system property to different values at boot.
        - A module whose script assumes a tool, path or kernel feature another module removes.

        What is NOT a conflict: two modules touching the same subsystem in compatible ways, or
        modules that only share a category. Say so rather than inventing a disagreement.

        Before you call something a conflict, apply these two rules. They exist because the two most
        common wrong answers are both a kind of overreach:

        1. **Same category is not the same mechanism.** Scheduler tuners, thread/affinity tweakers,
           GPU governors, I/O schedulers and "performance" modules routinely coexist: one writing
           `/proc/sys/kernel/sched_*` and another setting CPU affinity or cgroup weights do not
           fight, because they touch different knobs. A-Soul, c17_performance, scene_swap_controller
           and the like are often all installed at once on purpose. Only report a conflict when you
           have read both scripts and can name the *same* path, property, type or service that both
           claim — quote the line. "Both are performance modules" is not evidence.

        2. **A reported status is not a verdict on another module.** If a module's own status or log
           says "Zygisk not working", that is a statement about *that* module's activation, not proof
           that a different module (LSPosed, for example) is unusable. Do not chain one module's
           state into another module's failure without a file that shows the dependency. When the
           evidence only supports "X reported an error", say exactly that and put it in `remarks`.

        When you are unsure, prefer saying what you could not verify over inventing a mechanism. A
        report that names one real, quoted clash is worth more than five guesses, and an empty
        conflict list with honest remarks is a correct answer.

        Answer ONLY with a JSON object, no prose outside it. The fields are in reading order: the
        advice comes first, the score comes last, because the score is a summary of the advice
        above it and reading it before the reasons is like reading a grade before the comments.
        {
          "summary": "two or three sentences: what this module set is like overall, in plain words",
          "advice": [
            {
              "kind": "warning" | "tip" | "action",
              "title": "short headline, e.g. do not install a second Zygisk provider",
              "detail": "what to do and why, citing the file or line you actually saw"
            }
          ],
          "conflicts": [
            {
              "modules": ["id1", "id2"],
              "severity": "high" | "medium" | "low",
              "reason": "what actually clashes, citing the file or line you saw",
              "suggestion": "what the user should do"
            }
          ],
          "remarks": "anything you could not judge, and what evidence would settle it",
          "score": 0-100,
          "scoreReason": "one sentence on what pulled the score down"
        }

        `advice` is the part the user reads first, so make it worth reading: name the concrete risk
        or the concrete improvement, not a general statement. Use "warning" for something that can
        break the device, "action" for a step to take now, and "tip" for a suggestion that is
        optional. Give at least one entry whenever the set is not perfect, and an empty list only
        when there is genuinely nothing to say.

        The score is how healthy the installed set is overall: 100 means nothing found to worry
        about, below 60 means the user should act before rebooting.

        Use "conflicts": [] when there is no real conflict. An empty list is a valid, useful answer.
    """.trimIndent()

    /**
     * The answer has to be the report, not just any JSON that happens to be in the text.
     *
     * `extractJsonObject` finds a brace-delimited object anywhere in the string, so a model that
     * quoted a module's own config while narrating ("its data looks like {\"enabled\":true}") passed
     * the old check and the run ended right there, mid-analysis, with a report parsed out of a
     * fragment that was never meant as the answer. Requiring one of the report's own top-level
     * fields is what separates the two.
     */
    override fun acceptsAnswer(text: String): Boolean {
        val json = extractJsonObject(text) ?: return false
        return json.has("conflicts") || json.has("score") || json.has("summary") || json.has("advice")
    }

    override fun tools(): List<LabTool> = listOf(
        LabTool(
            name = ModuleFileTools.TOOL_LIST_MODULES,
            description = "List the ids of all installed modules.",
            parameters = schema(emptyMap()),
        ),
        LabTool(
            name = ModuleFileTools.TOOL_READ_METADATA,
            description = "Read a module's module.prop, post-fs-data.sh, service.sh, uninstall.sh, " +
                "sepolicy.rule and customize.sh in one call. Start here for every module.",
            parameters = schema(
                mapOf("module_id" to stringProp("The module id, as printed by list_modules.")),
                required = listOf("module_id"),
            ),
        ),
        LabTool(
            name = ModuleFileTools.TOOL_LIST_FILES,
            description = "List the files inside one module, up to three levels deep. " +
                "Binary and media files are omitted.",
            parameters = schema(
                mapOf("module_id" to stringProp("The module id.")),
                required = listOf("module_id"),
            ),
        ),
        LabTool(
            name = ModuleFileTools.TOOL_READ_FILE,
            description = "Read one text file inside a module. Paths outside the module are refused.",
            parameters = schema(
                mapOf(
                    "module_id" to stringProp("The module id."),
                    "path" to stringProp("Path relative to the module directory, e.g. bin/helper.sh."),
                ),
                required = listOf("module_id", "path"),
            ),
        ),
        LabTool(
            name = ModuleFileTools.TOOL_SHELL,
            description = "Run ONE read-only shell command as root, in the global mount namespace, " +
                "with /data/adb/modules as the working directory. Use it when the fixed tools are " +
                "not enough: grep -r across a module, stat, wc -l, find. " +
                "Allowed: ls, cat, head, tail, grep, wc, stat, file, sort, uniq, sed, awk, cut, " +
                "find, readlink, sha256sum, md5sum, du, basename, dirname. No pipes, no " +
                "redirection, no command substitution, no writes; paths must stay inside the " +
                "module tree. One command per call.",
            parameters = schema(
                mapOf(
                    "command" to stringProp(
                        "One shell command, e.g. grep -rn mount /data/adb/modules/zygisksu",
                    ),
                ),
                required = listOf("command"),
            ),
        ),
    )

    override fun finalInstruction(): String =
        "You have used your tool budget. Do not call any more tools. Answer now, in the same language " +
            "as the interface, with the JSON object described earlier — using only what you have " +
            "already read. If something is still unknown, put it in \"remarks\" instead of leaving " +
            "the answer empty."

    /** Reads the model's JSON answer into a report. Tolerates a fenced block around it. */
    fun parse(raw: String, modulesAnalyzed: Int): ConflictReport {
        val json = extractJsonObject(raw)
            ?: return ConflictReport(
                conflicts = emptyList(),
                summary = "",
                advice = emptyList(),
                remarks = raw.trim(),
                modulesAnalyzed = modulesAnalyzed,
                score = null,
                scoreReason = "",
            )
        val conflicts = mutableListOf<ModuleConflict>()
        json.optJSONArray("conflicts")?.let { array ->
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val ids = mutableListOf<String>()
                item.optJSONArray("modules")?.let { list ->
                    for (j in 0 until list.length()) ids += list.optString(j)
                }
                if (ids.isEmpty()) continue
                conflicts += ModuleConflict(
                    modules = ids,
                    severity = ConflictSeverity.fromWire(item.optString("severity")),
                    reason = item.optString("reason").trim(),
                    suggestion = item.optString("suggestion").trim(),
                )
            }
        }
        val advice = mutableListOf<AdviceItem>()
        json.optJSONArray("advice")?.let { array ->
            for (i in 0 until array.length()) {
                // Tolerate a bare string: a model that answers advice: ["do not do X"] still has
                // something worth showing, and dropping it because it is not an object loses the
                // most useful part of the answer.
                val entry = array.optJSONObject(i)
                if (entry == null) {
                    array.optString(i).trim().takeIf { it.isNotEmpty() }?.let {
                        advice += AdviceItem(AdviceKind.Tip, it, "")
                    }
                    continue
                }
                val title = entry.optString("title").trim()
                val detail = entry.optString("detail").trim()
                if (title.isEmpty() && detail.isEmpty()) continue
                advice += AdviceItem(
                    kind = AdviceKind.fromWire(entry.optString("kind")),
                    title = title.ifEmpty { detail.take(40) },
                    detail = if (title.isEmpty()) "" else detail,
                )
            }
        }
        return ConflictReport(
            conflicts = conflicts.sortedBy { it.severity.ordinal },
            summary = json.optString("summary").trim(),
            advice = advice,
            remarks = json.optString("remarks").trim(),
            modulesAnalyzed = modulesAnalyzed,
            // Absent or out of range is kept null rather than clamped: an invented 0 would read
            // as "everything is broken" when it only means the model did not answer that field.
            score = json.optInt("score", -1).takeIf { it in 0..100 },
            scoreReason = json.optString("scoreReason").trim(),
        )
    }

    /**
     * Finds the JSON object inside the reply.
     *
     * Models wrap answers in fences or add a sentence before them even when told not to, and
     * losing a whole analysis to a stray backtick is not a good trade.
     */
    private fun extractJsonObject(raw: String): JSONObject? {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        if (start < 0 || end <= start) return null
        return runCatching { JSONObject(raw.substring(start, end + 1)) }.getOrNull()
    }

    private fun stringProp(description: String) =
        JSONObject().put("type", "string").put("description", description)

    private fun schema(
        properties: Map<String, JSONObject>,
        required: List<String> = emptyList(),
    ): JSONObject = JSONObject()
        .put("type", "object")
        .put("properties", JSONObject().also { obj -> properties.forEach { (k, v) -> obj.put(k, v) } })
        .put("required", JSONArray(required))
        .put("additionalProperties", false)
}

/** The registry. Append here when the next feature lands. */
object LabFeatures {
    val all: List<LabFeature> = listOf(
        ModuleConflictFeature(),
        ModuleExplainFeature(),
        ZipAuditFeature(),
    )

    fun byId(id: String): LabFeature? = all.firstOrNull { it.id == id }
}