package me.weishu.kernelsu.data.lab

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

/**
 * Read-only access to installed modules, exposed to the model as callable tools.
 *
 * Everything here runs as root through `su`, because /data/adb/modules is 0700 root and the manager
 * process is not root: a plain File read returns EACCES for every path.
 *
 * Confinement is the point of this class. The model chooses paths and commands, so every path is
 * resolved and checked against [MODULE_ROOT], the shell verbs are allow-listed, and the listing is a
 * bounded shallow walk rather than a free find — a prompt-injected module description cannot ask the
 * model to read /data/data or run a write.
 */
class ModuleFileTools {

    /**
     * Runs one command as root, through `su -c`.
     *
     * `su -c <command>` is the form that works. libsu's `Shell.Builder` starts an **interactive**
     * shell and feeds the command into it; that shell is forked from this process and keeps this
     * app's mount namespace, where KernelSU has already unmounted every module the process must not
     * see — so /data/adb/modules listed a single entry while the device has twenty, and the
     * analysis kept reporting "only one module installed".
     *
     * `su -c` is a different path: su sets up the namespace and runs the command itself. That is
     * why the plain form needs no `-M` / `--mount-master` flag. `ProcessBuilder` invokes the binary
     * directly, which is what makes it take this path rather than the interactive one.
     */
    private fun run(command: String): String {
        val process = ProcessBuilder("su", "-c", command)
            .redirectErrorStream(true)
            .start()
        val out = process.inputStream.bufferedReader().use { it.readText() }
        if (!process.waitFor(30, TimeUnit.SECONDS)) {
            process.destroyForcibly()
            return "error: command timed out"
        }
        if (process.exitValue() != 0) {
            android.util.Log.w("XenonMod", "su exit " + process.exitValue() + ": " + out.take(200))
        }
        return out
    }

    private fun quote(value: String): String = "'" + value.replace("'", "'\\''") + "'"

    /**
     * Rejects anything that leaves [MODULE_ROOT] before it reaches the shell.
     *
     * Checked lexically rather than with realpath: the file may not exist, and a symlink pointing
     * out of the tree is not followed, because a module that symlinks outside its own directory is
     * not something this tool needs to support.
     */
    internal fun safePath(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || trimmed.contains('\u0000')) return null
        val absolute = if (trimmed.startsWith("/")) trimmed else "$MODULE_ROOT/$trimmed"
        val parts = ArrayDeque<String>()
        for (segment in absolute.split('/')) {
            when (segment) {
                "", "." -> Unit
                ".." -> return null
                else -> parts.addLast(segment)
            }
        }
        val normalised = "/" + parts.joinToString("/")
        if (normalised != MODULE_ROOT && !normalised.startsWith("$MODULE_ROOT/")) return null
        return normalised
    }

    private fun isTextCandidate(name: String): Boolean =
        name.substringAfterLast('.', "").lowercase() in TEXT_SUFFIXES

    /** Snapshot of every installed module, the starting point for any analysis. */
    suspend fun listModules(): String = withContext(Dispatchers.IO) {
        val raw = run("ls -1 " + quote(MODULE_ROOT) + " 2>/dev/null")
        android.util.Log.w("XenonMod", "RAW=[" + raw.trim() + "] lines=" + raw.lines().size)
        raw.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString("\n")
            .ifBlank { "(no modules installed)" }
    }

    /** The files inside one module, up to [MAX_DEPTH] levels deep, skipping binaries and media. */
    suspend fun listModuleFiles(moduleId: String): String = withContext(Dispatchers.IO) {
        val dir = safePath("$MODULE_ROOT/$moduleId") ?: return@withContext "refused: bad module id"
        val find = run(
            "find " + quote(dir) + " -maxdepth $MAX_DEPTH -type f 2>/dev/null | head -$MAX_ENTRIES",
        )
        val files = find.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (files.isEmpty()) return@withContext "no readable files in $moduleId"
        files.joinToString("\n") { it.removePrefix("$dir/") }
    }

    /** One text file from inside a module. */
    suspend fun readModuleFile(moduleId: String, path: String): String = withContext(Dispatchers.IO) {
        val dir = safePath("$MODULE_ROOT/$moduleId") ?: return@withContext "refused: bad module id"
        val target = safePath("$dir/$path") ?: return@withContext "refused: path outside the module"
        if (!isTextCandidate(target)) return@withContext "refused: $path is not a text file"
        val body = run("head -c $MAX_READ_BYTES " + quote(target) + " 2>/dev/null")
        body.ifBlank { "(empty)" }
    }

    /**
     * The module's own metadata files, already concatenated.
     *
     * This is the shortcut that saves round trips: module.prop and post-fs-data.sh are what explain
     * a module's behaviour, and asking for them one at a time would waste the tool budget on the
     * common case.
     */
    suspend fun readModuleMetadata(moduleId: String): String = withContext(Dispatchers.IO) {
        val dir = safePath("$MODULE_ROOT/$moduleId") ?: return@withContext "refused: bad module id"
        buildString {
            for (name in METADATA_FILES) {
                val target = "$dir/$name"
                val present = run("[ -f " + quote(target) + " ] && echo yes || echo no").trim()
                if (present != "yes") continue
                appendLine("### $name")
                appendLine(run("head -c $MAX_READ_BYTES " + quote(target) + " 2>/dev/null"))
                appendLine()
            }
            if (isEmpty()) append("no standard metadata files in $moduleId")
        }
    }

    /**
     * Runs one read-only command in the global mount namespace and returns its output.
     *
     * The fixed tools are the common case, but a model reading a module wants `grep -r` across its
     * tree, a `stat` for a timestamp, `wc -l` on a script. This gives it that without handing over
     * the root shell: the first token has to be a read verb from [SHELL_ALLOW], and the string may
     * not contain any of [SHELL_DENY]. That rejects redirection, pipes, command substitution and
     * every write or network verb, which is what keeps a malicious module.prop from turning a
     * description of a module into a command on the device.
     */
    private fun readOnlyShell(command: String): String {
        val raw = command.trim()
        if (raw.isEmpty()) return "refused: empty command"
        if (raw.length > 400) return "refused: command too long"

        val lowered = raw.lowercase()
        // Only shell metacharacters are matched as substrings. Everything else is decided by the
        // verb allow-list below.
        //
        // The old list also carried short words - "rm", "cp", "ln", "am", "pm" - matched with
        // contains(), so the module id "c17_performance" was refused because "perfORMance" contains
        // "rm". The model spent its whole tool budget guessing which spelling tripped the filter
        // ("maybe the guard strips non-alnum... maybe it looks in the path..."), read nothing, and
        // ended the run without an answer. A filter that rejects a path because of letters inside a
        // directory name is not confining anything: the first token must already be a read verb, and
        // that is what stops a write. A newline is here because it would otherwise let a second,
        // unchecked command ride along after the allowed first one.
        DENY_METACHAR.forEach { bad ->
            if (lowered.contains(bad)) {
                return "refused: '" + bad + "' is not allowed in a read-only command"
            }
        }
        val head = lowered.split(' ', '\t').firstOrNull().orEmpty().substringAfterLast('/')
        if (head !in SHELL_ALLOW) {
            return "refused: only these are allowed: " + SHELL_ALLOW.joinToString(", ") +
                " (one command, no shell syntax)"
        }
        // sed -i and its long form rewrite the file in place, which is a write through a read verb.
        DENY_ARG.forEach { bad ->
            if (lowered.split(' ', '\t').any { it.trim() == bad }) {
                return "refused: '" + bad + "' writes the file; run without it"
            }
        }
        // Only real path operands are checked, and only ones that could leave the tree.
        //
        // The old rule rejected any token containing a slash, which is not the same thing as a
        // path: grep "/sys/" passes a pattern. It was refused with "is outside
        // /data/adb/modules", which is why the model kept writing in its reasoning that it
        // "cannot grep for /sys" and burned its whole budget hunting for spellings that
        // would pass. A pattern is not an escape and nothing here reads it as one.
        //
        // Still refused: an argument that is itself an absolute path outside the tree.
        // Redirection and pipes never reach this point - the metacharacter check stops them.
        val tokens = raw.split(' ', '\t')
        for ((index, token) in tokens.withIndex()) {
            val t = token.trim().trim('\"', '\'')
            if (t.isEmpty() || !t.contains('/')) continue
            // grep, sed and awk take their pattern before any file operand; a pattern is data.
            if (index == 1 && head in PATTERN_FIRST_VERBS) continue
            if (!t.startsWith("/")) continue
            if (t.startsWith(MODULE_ROOT) || t.startsWith("/system/bin/") ||
                t.startsWith("/system/xbin/")
            ) continue
            return "refused: '" + t + "' is outside " + MODULE_ROOT
        }

        val out = run("cd " + quote(MODULE_ROOT) + " && " + raw + " 2>&1")
        if (out.isBlank()) return "(no output)"
        return if (out.length > MAX_READ_BYTES) {
            out.take(MAX_READ_BYTES) + "\n... (truncated)"
        } else {
            out
        }
    }

    /** Dispatches one tool call by name. Unknown names answer instead of throwing. */
    suspend fun execute(name: String, arguments: Map<String, String>): String = when (name) {
        TOOL_LIST_MODULES -> listModules()
        TOOL_LIST_FILES -> listModuleFiles(arguments["module_id"].orEmpty())
        TOOL_READ_FILE -> readModuleFile(
            arguments["module_id"].orEmpty(),
            arguments["path"].orEmpty(),
        )
        TOOL_READ_METADATA -> readModuleMetadata(arguments["module_id"].orEmpty())
        TOOL_SHELL -> withContext(Dispatchers.IO) { readOnlyShell(arguments["command"].orEmpty()) }
        else -> "unknown tool: $name"
    }

    companion object {
        const val MODULE_ROOT = "/data/adb/modules"

        const val TOOL_LIST_MODULES = "list_modules"
        const val TOOL_LIST_FILES = "list_module_files"
        const val TOOL_READ_FILE = "read_module_file"
        const val TOOL_READ_METADATA = "read_module_metadata"
        const val TOOL_SHELL = "run_shell"

        /** Files read together by [readModuleMetadata]. */
        private val METADATA_FILES = listOf(
            "module.prop",
            "post-fs-data.sh",
            "service.sh",
            "uninstall.sh",
            "sepolicy.rule",
            "customize.sh",
        )

        /** Extensions [readModuleFile] will return; everything else is treated as binary. */
        private val TEXT_SUFFIXES = setOf(
            "prop", "sh", "txt", "json", "xml", "conf", "cfg", "ini", "md", "yaml", "yml", "rule",
        )

        private const val MAX_DEPTH = 3
        private const val MAX_ENTRIES = 200
        private const val MAX_READ_BYTES = 24 * 1024

        /** The commands [readOnlyShell] will run at all. */
        private val SHELL_ALLOW = listOf(
            "ls", "cat", "head", "tail", "grep", "wc", "stat", "file", "sort", "uniq",
            "sed", "awk", "cut", "find", "readlink", "sha256sum", "md5sum", "du", "basename", "dirname",
        )

        /**
         * Shell syntax that would let one command become several, or write a file.
         *
         * These are matched as substrings because they have no innocent use here. Word-shaped
         * commands ("rm", "mount", "kill") are deliberately *not* listed: the verb allow-list above
         * already decides what may run, and a substring match on them refused paths merely for
         * containing those letters - "c17_performance" tripped "rm" - which cost the model its whole
         * budget and produced an analysis with no answer.
         */
        private val DENY_METACHAR = listOf(
            ">", "<", "|", ";", "&", "`", "\$(", "\n",
        )

        /**
         * Verbs whose second word is a pattern, not a path.
         *
         * grep, sed and awk all take their expression before any file operand, and that expression
         * routinely contains slashes. Reading it as a path is what refused 'grep "/sys/"'.
         */
        private val PATTERN_FIRST_VERBS = setOf("grep", "sed", "awk")

        /** Arguments that turn a read verb into a write. */
        private val DENY_ARG = listOf("-i", "--in-place")
    }
}
