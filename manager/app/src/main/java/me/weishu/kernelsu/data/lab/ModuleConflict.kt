package me.weishu.kernelsu.data.lab

import androidx.compose.runtime.Immutable

/** How badly a pair conflicts, as the model reports it. Unknown values fall back to [Medium]. */
enum class ConflictSeverity {
    High, Medium, Low;

    companion object {
        fun fromWire(raw: String?): ConflictSeverity = when (raw?.lowercase()) {
            "high", "critical", "severe" -> High
            "low", "minor", "info" -> Low
            else -> Medium
        }
    }
}

/** One conflicting pair. [modules] holds module ids so the UI can resolve names. */
@Immutable
data class ModuleConflict(
    val modules: List<String>,
    val severity: ConflictSeverity,
    val reason: String,
    val suggestion: String,
)

/**
 * The analysis result.
 *
 * [score] is the model's own health score for the installed set, 0-100, with [scoreReason] saying
 * what pulled it down. It is reported separately from the conflict list because a set can have
 * several low-severity overlaps and still be fine, and the number is what makes that legible.
 */
/** The kind of advice an [AdviceItem] carries, which decides how it is drawn. */
enum class AdviceKind {
    /** Something that can break the device if ignored. */
    Warning,

    /** A step the user should take now. */
    Action,

    /** Optional: worth knowing, not urgent. */
    Tip;

    companion object {
        fun fromWire(raw: String?): AdviceKind = when (raw?.lowercase()) {
            "warning", "warn", "risk", "danger" -> Warning
            "action", "fix", "todo", "step" -> Action
            else -> Tip
        }
    }
}

/**
 * One piece of guidance, shown above the conflicts and the score.
 *
 * The report used to lead with the number, which reads as a verdict with no reasoning attached.
 * Advice first, score last: the number summarises what the advice already said.
 */
@Immutable
data class AdviceItem(
    val kind: AdviceKind,
    val title: String,
    val detail: String,
)

@Immutable
data class ConflictReport(
    val conflicts: List<ModuleConflict>,
    /** The one-paragraph overview the model writes before any of the structured fields. */
    val summary: String,
    /** Ordered guidance, drawn above the conflicts. */
    val advice: List<AdviceItem>,
    /** Prose the model writes beyond the structured list: caveats, what it could not judge. */
    val remarks: String,
    val modulesAnalyzed: Int,
    val score: Int?,
    val scoreReason: String,
) {
    val hasConflicts: Boolean get() = conflicts.isNotEmpty()

    /** A plain-text rendering, used by the export action. */
    fun toMarkdown(): String = buildString {
        appendLine("# Module conflict report")
        appendLine()
        if (score != null) {
            appendLine("Score: " + score + "/100" + if (scoreReason.isNotBlank()) " — " + scoreReason else "")
            appendLine()
        }
        appendLine("Modules analysed: " + modulesAnalyzed)
        appendLine()
        if (summary.isNotBlank()) {
            appendLine(summary)
            appendLine()
        }
        if (advice.isNotEmpty()) {
            appendLine("## Advice")
            appendLine()
            advice.forEach { item ->
                appendLine("- **" + item.kind.name + " · " + item.title + "** — " + item.detail)
            }
            appendLine()
        }
        if (conflicts.isEmpty()) {
            appendLine("No real conflict found.")
        } else {
            appendLine("## Conflicts (" + conflicts.size + ")")
            appendLine()
            conflicts.forEachIndexed { index, conflict ->
                appendLine((index + 1).toString() + ". **" + conflict.modules.joinToString(" + ") + "** — " + conflict.severity.name)
                if (conflict.reason.isNotBlank()) appendLine("   - " + conflict.reason)
                if (conflict.suggestion.isNotBlank()) appendLine("   - Suggestion: " + conflict.suggestion)
                appendLine()
            }
        }
        if (remarks.isNotBlank()) {
            appendLine("## Notes")
            appendLine()
            appendLine(remarks)
        }
    }
}
