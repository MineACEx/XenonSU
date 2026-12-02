package me.weishu.kernelsu.data.lab

import android.content.Context
import androidx.core.content.edit
import me.weishu.kernelsu.ksuApp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The rules the bundled free tier runs under.
 *
 * The key ships inside the app, so it cannot be kept secret and cannot be made to cost nothing.
 * What it can be is bounded, and the bounds live here rather than in the network layer so the
 * reasoning is one place:
 *
 * - One analysis per day at most, counted on the device. A determined user can clear app data to
 *   reset the count, but the point is to stop habitual use from draining a shared quota, not to
 *   be unbypassable.
 * - Fixed endpoint, model and key: the settings page shows nothing to edit.
 */
object FreeTier {

    private fun prefs() = ksuApp.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun today(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    /** Analyses already used today. Resets by itself when the stored date is not today. */
    fun usedToday(): Int {
        val stored = prefs()
        if (stored.getString(KEY_DAY, null) != today()) return 0
        return stored.getInt(KEY_COUNT, 0)
    }

    fun remaining(): Int = (FREE_DAILY_LIMIT - usedToday()).coerceAtLeast(0)

    /** Records one use. Called only after the request succeeded, so a failed call costs nothing. */
    fun consume() {
        val day = today()
        val used = usedToday()
        prefs().edit {
            putString(KEY_DAY, day)
            putInt(KEY_COUNT, used + 1)
        }
    }

    /**
     * The free tier reads module files like any other provider.
     *
     * It used to be limited to the module list, on the reasoning that a tool loop multiplies one
     * question into a dozen requests. That produced answers that could not see the files they were
     * judging, which is the whole point of the feature. The daily cap is what bounds the cost.
     */
    fun allowsTools(): Boolean = true

    private const val PREFS = "ai_lab_free"
    private const val KEY_DAY = "day"
    private const val KEY_COUNT = "count"
}

/**
 * Whether the user has accepted the lab's terms.
 *
 * Stored as a plain flag with its timestamp: the terms name a third-party service that receives
 * module contents, so the acceptance needs a date attached to be meaningful later.
 */
object LabConsent {

    private fun prefs() = ksuApp.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    val accepted: Boolean get() = prefs().getBoolean(KEY_ACCEPTED, false)

    val acceptedAt: Long get() = prefs().getLong(KEY_AT, 0L)

    fun accept() {
        prefs().edit {
            putBoolean(KEY_ACCEPTED, true)
            putLong(KEY_AT, System.currentTimeMillis())
        }
    }

    private const val PREFS = "ai_lab_consent"
    private const val KEY_ACCEPTED = "accepted"
    private const val KEY_AT = "accepted_at"
}
