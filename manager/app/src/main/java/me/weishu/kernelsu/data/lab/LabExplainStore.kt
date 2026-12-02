package me.weishu.kernelsu.data.lab

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import me.weishu.kernelsu.ksuApp

/**
 * Explanations kept on disk, one per module.
 *
 * Without this an explanation lived only in the page's `remember` state: leaving the page
 * threw it away, and the delete button on the answer had nothing to delete - it only cleared
 * a value that was already gone on the next visit. Persisting it makes the page open on the
 * previous explanation and makes delete mean what it says.
 *
 * Plain preferences again, for the same reason as [LabSettingsRepository]: these are
 * generated notes on a device this app already roots. A single JSON-per-module key keeps the
 * read path cheap and lets one module be deleted without rewriting the others.
 */
class LabExplainStore {

    private fun prefs(): SharedPreferences =
        ksuApp.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** The stored explanation for [moduleId], or null when there is none. */
    fun read(moduleId: String): StoredExplain? {
        val raw = prefs().getString(KEY_PREFIX + moduleId, null) ?: return null
        // A record written by an older build, or one half-written when the process died, must
        // not take the page down. Anything unreadable counts as "no explanation yet".
        return runCatching { StoredExplain.decode(raw) }.getOrNull()
    }

    fun write(moduleId: String, answer: String, thinking: String, toolCalls: Int) {
        if (answer.isBlank()) return
        val record = StoredExplain(answer, thinking, toolCalls, System.currentTimeMillis())
        prefs().edit { putString(KEY_PREFIX + moduleId, record.encode()) }
    }

    fun delete(moduleId: String) {
        prefs().edit { remove(KEY_PREFIX + moduleId) }
    }

    private companion object {
        const val PREFS = "xenon_lab_explain"
        const val KEY_PREFIX = "explain_"
    }
}

/** What is kept for one module. */
data class StoredExplain(
    val answer: String,
    val thinking: String,
    val toolCalls: Int,
    val savedAt: Long,
) {

    // Hand-rolled rather than a serializer dependency: three strings and a number do not
    // justify pulling kotlinx.serialization into the lab, and the format has to stay
    // readable if it is ever inspected on the device.
    // The answer and the reasoning carry newlines and could carry the separator itself, so the
    // four scalars are written first and the two texts follow with their lengths in front of
    // them. Nothing is split on a delimiter: the reader walks the string by offset instead.
    fun encode(): String = buildString {
        append(toolCalls).append(SEP)
        append(savedAt).append(SEP)
        append(answer.length).append(SEP)
        append(thinking.length).append(SEP)
        append(answer)
        append(thinking)
    }

    companion object {
        private const val SEP = '\u0001'

        fun decode(raw: String): StoredExplain {
            // Four scalars, then the two texts back to back.
            var cursor = 0
            fun nextScalar(): Long {
                val end = raw.indexOf(SEP, cursor)
                require(end >= 0) { "truncated header" }
                val value = raw.substring(cursor, end).toLong()
                cursor = end + 1
                return value
            }
            val toolCalls = nextScalar().toInt()
            val savedAt = nextScalar()
            val answerLen = nextScalar().toInt()
            val thinkingLen = nextScalar().toInt()
            require(answerLen >= 0 && thinkingLen >= 0) { "negative length" }
            require(cursor + answerLen + thinkingLen <= raw.length) { "truncated body" }
            val answer = raw.substring(cursor, cursor + answerLen)
            val start = cursor + answerLen
            val thinking = raw.substring(start, start + thinkingLen)
            return StoredExplain(answer, thinking, toolCalls, savedAt)
        }
    }
}
