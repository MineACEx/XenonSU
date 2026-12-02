package me.weishu.kernelsu.data.backup

import org.json.JSONArray
import org.json.JSONObject

/** Version of the backup file layout itself, not of the app that wrote it. */
const val BACKUP_SCHEMA_VERSION = 1

/** The groups a backup can carry. Each one is independent: a file may hold any subset. */
enum class BackupSection(val key: String) {
    ProfileTemplate("profile_template"),
    Theme("theme"),
    Settings("settings"),

    /**
     * The AI lab's own connection settings: provider, endpoint, model, protocol, thinking level.
     *
     * Separate from [Settings] because they live in a different preferences file (`ai_lab`) and
     * because the API key is deliberately excluded — it is encrypted with a per-install Keystore
     * entry, so it cannot be decrypted on another device and carrying it in a file would only
     * produce an import that looks successful and then fails to authenticate.
     */
    AiLab("ai_lab");

    companion object {
        fun fromKey(key: String): BackupSection? = entries.firstOrNull { it.key == key }
    }
}

/** Stored preference value types, needed because JSON has no Int/Float distinction. */
internal enum class PrefType { Bool, Int, Long, Float, String, StringSet }

/**
 * Everything one backup file carries, already parsed.
 *
 * The maps stay untyped on purpose: their shapes differ per [BackupSection] and the writer already
 * knows the exact preference keys, so a typed model here would only duplicate that knowledge.
 */
class BackupDocument(
    val schema: Int,
    /** Name the user typed when exporting. */
    val name: String,
    /** Version string of the app that wrote the file, shown before importing. */
    val appVersion: String,
    /** Numeric version of the same build, used to detect a downgrade. */
    val versionCode: Int,
    val createdAt: Long,
    val device: String,
    /** Template id to its raw template JSON, verbatim as ksud stores it. */
    val profileTemplates: Map<String, String>,
    /** Preference key to value, already typed back to what [PrefType] says. */
    val theme: Map<String, Any>,
    val settings: Map<String, Any>,
    /** AI lab settings, from the separate `ai_lab` preferences file. */
    val aiLab: Map<String, Any>,
) {
    /** Sections this file actually has content for. */
    val availableSections: Set<BackupSection>
        get() = buildSet {
            if (profileTemplates.isNotEmpty()) add(BackupSection.ProfileTemplate)
            if (theme.isNotEmpty()) add(BackupSection.Theme)
            if (settings.isNotEmpty()) add(BackupSection.Settings)
            if (aiLab.isNotEmpty()) add(BackupSection.AiLab)
        }

    fun isEmpty(): Boolean = availableSections.isEmpty()

    fun countOf(section: BackupSection): Int = when (section) {
        BackupSection.ProfileTemplate -> profileTemplates.size
        BackupSection.Theme -> theme.size
        BackupSection.Settings -> settings.size
        BackupSection.AiLab -> aiLab.size
    }
}

/** Raises this rather than a bare Exception so the UI can show the reason in the user's language. */
class BackupFormatException(message: String) : Exception(message)

internal fun Map<String, Any>.toJson(): JSONObject = JSONObject().also { json ->
    forEach { (key, value) ->
        json.put(key, if (value is Set<*>) JSONArray(value.toList()) else value)
    }
}

/**
 * Reads a preference map back out of JSON using an explicit key table.
 *
 * Guessing from the JSON type is not enough: a stored Float comes back as Double, and
 * SharedPreferences refuses that for an int-preferenced key. The table is the same one the writer
 * uses, so both sides always agree on which keys belong to a section and what type each holds.
 */
internal fun JSONObject.toPrefsMap(types: Map<String, PrefType>): Map<String, Any> {
    val out = LinkedHashMap<String, Any>()
    for ((key, type) in types) {
        if (!has(key) || isNull(key)) continue
        // A value written by an older build as the wrong type is dropped rather than crashing the
        // whole import: the rest of the backup is still worth applying.
        runCatching {
            when (type) {
                PrefType.Bool -> out[key] = getBoolean(key)
                PrefType.Int -> out[key] = getInt(key)
                PrefType.Long -> out[key] = getLong(key)
                PrefType.Float -> out[key] = getDouble(key).toFloat()
                PrefType.String -> out[key] = getString(key)
                PrefType.StringSet -> out[key] = getJSONArray(key).let { array ->
                    (0 until array.length()).map { array.getString(it) }.toSet()
                }
            }
        }
    }
    return out
}
