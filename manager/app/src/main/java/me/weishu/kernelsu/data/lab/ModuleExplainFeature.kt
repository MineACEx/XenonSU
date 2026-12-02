package me.weishu.kernelsu.data.lab

import me.weishu.kernelsu.R
import org.json.JSONObject

/**
 * The second feature: explain what one installed module actually does.
 *
 * The conflict feature answers a question about the whole set; this one answers the question a
 * user has about a single module they just installed and do not understand. That question needs
 * different tools: the conflict feature reads metadata and stops, while an explanation has to
 * follow the scripts - a service.sh that sources bin/helper.sh and sets a property is only
 * explicable once both files have been read.
 *
 * The answer is prose, not JSON. An explanation is read by a person, and forcing it through a
 * schema would only produce a field called "explanation" holding the same paragraph.
 */
class ModuleExplainFeature : LabFeature {
    override val id = "module_explain"
    override val titleRes = R.string.lab_feature_explain
    override val summaryRes = R.string.lab_feature_explain_summary

    override fun systemPrompt(language: LabLanguage): String = """
        You explain Android KernelSU modules to the person who installed them.

        ${language.instruction}

        Your job: read the module's files and explain, in plain language, what it actually does.
        You have read-only tools; use them. Do not guess from the module's name or its one-line
        description - those are the author's summary, not the mechanism.

        How to work:
        1. Call read_module_metadata for the module. module.prop tells you what it claims to be;
           the scripts tell you what it does.
        2. Call list_module_files to see everything it ships. Do not stop at the metadata: a
           module's real work is usually in a script the metadata only mentions.
        3. Call read_module_file for each file that matters - anything a script sources, any
           config it writes, any sepolicy rule it applies. Follow the chain until you can
           describe the behaviour without saying "and then it does something".
        4. Then answer.

        Be efficient: do not re-read a file, and do not open binaries or fonts. Once you can
        explain each piece, stop reading.

        Write the explanation for someone technical enough to have rooted their phone but not
        familiar with this module. Structure it with Markdown:

        ## What it does
        Two or three sentences. The headline: what changes on the device because this module
        exists. No preamble, no restating the module's own description.

        ## How it works
        The mechanism, step by step. Name the script and the file, quote the line that matters,
        and say what it changes - a property, a mounted path, a sepolicy rule, a sysfs node.
        This is the part the user cannot get anywhere else, so make it concrete.

        ## When it runs
        At boot via post-fs-data / late_start service, on demand, or continuously in the
        background. Say which, and what that means for the user (does it need a reboot?).

        ## Things to know
        What could surprise them: it writes to a path that another module also writes; it
        needs a kernel feature that may be absent; it only affects certain apps; it can be
        safely disabled without uninstalling. Leave this section out entirely if there is
        genuinely nothing to say - an invented caveat is worse than none.

        Rules:
        - Base every claim on a file you actually read. If something is not in the files, say
          you could not determine it instead of filling the gap with a plausible guess.
        - Keep product names, module ids, file paths, properties and commands exactly as they
          are. Translate the explanation, never the identifiers.
        - Do not judge whether the module is good, safe or worth installing. Explain it.
        - Plain Markdown only: headings, paragraphs, bullets, inline code. No tables, no HTML.
    """.trimIndent()

    /**
     * Any substantial prose is an answer here.
     *
     * The conflict feature has to recognise its own JSON, because a model narrating mid-analysis
     * can emit a brace-delimited fragment that parses. This feature's answer is prose, so the test
     * is length, not shape - the short replies that must not end the run are the running
     * commentary ("let me check service.sh") and those are one line, not several paragraphs.
     */
    override fun acceptsAnswer(text: String): Boolean {
        val trimmed = text.trim()
        if (trimmed.length < ACCEPT_MIN_LENGTH) return false
        // Markdown headings are the requested shape; their presence is the strongest signal that
        // the model has moved from narrating to explaining.
        if (trimmed.contains("## ")) return true
        // A long answer without headings is still an answer - a model that ignored the format is
        // not a model that failed.
        return trimmed.length >= FALLBACK_MIN_LENGTH
    }

    override fun tools(): List<LabTool> = listOf(
        LabTool(
            name = ModuleFileTools.TOOL_READ_METADATA,
            description = "Read a module's module.prop, post-fs-data.sh, service.sh, uninstall.sh, " +
                "sepolicy.rule and customize.sh in one call. Start here.",
            parameters = schema(
                mapOf("module_id" to stringProp("The module id, as shown in the module list.")),
                required = listOf("module_id"),
            ),
        ),
        LabTool(
            name = ModuleFileTools.TOOL_LIST_FILES,
            description = "List every file the module ships, up to three levels deep. Use this " +
                "before reading individual files: the metadata only names a few of them.",
            parameters = schema(
                mapOf("module_id" to stringProp("The module id.")),
                required = listOf("module_id"),
            ),
        ),
        LabTool(
            name = ModuleFileTools.TOOL_READ_FILE,
            description = "Read one text file inside the module. Paths outside the module are " +
                "refused. Follow sourced scripts and configs called out by the metadata.",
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
            description = "Run ONE read-only shell command as root with /data/adb/modules as the " +
                "working directory. Useful for grepping across a module or checking a file's size. " +
                "Allowed first words: ls, cat, head, tail, grep, wc, stat, file, sort, uniq, sed, " +
                "awk, cut, find, readlink, sha256sum, md5sum, du, basename, dirname. No pipes, no " +
                "redirection, no writes, paths stay inside the module tree.",
            parameters = schema(
                mapOf("command" to stringProp("One command, e.g. grep -n mount /data/adb/modules/zygisksu")),
                required = listOf("command"),
            ),
        ),
    )

    override fun finalInstruction(): String =
        "You have used your tool budget. Do not call any more tools. Write the explanation now, " +
            "in the same language as the interface, in the Markdown structure described earlier, " +
            "using only what you have already read. If something remains unclear, say so in the " +
            "text instead of leaving the answer empty."

    private fun stringProp(description: String) =
        JSONObject().put("type", "string").put("description", description)

    private fun schema(
        properties: Map<String, JSONObject>,
        required: List<String> = emptyList(),
    ): JSONObject = JSONObject()
        .put("type", "object")
        .put("properties", JSONObject().also { obj -> properties.forEach { (k, v) -> obj.put(k, v) } })
        .put("required", org.json.JSONArray(required))
        .put("additionalProperties", false)

    private companion object {
        /** Below this, the text is narration, not an explanation. */
        const val ACCEPT_MIN_LENGTH = 240

        /** Without headings, an answer still has to be this long to count. */
        const val FALLBACK_MIN_LENGTH = 600
    }
}
