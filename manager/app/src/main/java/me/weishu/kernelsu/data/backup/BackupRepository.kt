package me.weishu.kernelsu.data.backup

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.BuildConfig
import me.weishu.kernelsu.ksuApp
import me.weishu.kernelsu.ui.util.deleteAppProfileTemplate
import me.weishu.kernelsu.ui.util.getAppProfileTemplate
import me.weishu.kernelsu.ui.util.listAppProfileTemplates
import me.weishu.kernelsu.ui.util.setAppProfileTemplate
import org.json.JSONObject

private const val TAG = "BackupRepository"

/** Same name [me.weishu.kernelsu.data.repository.SettingsRepositoryImpl] writes to. */
private const val SETTINGS_PREFS = "settings"

/** [me.weishu.kernelsu.data.lab.LabSettingsRepository]'s own preferences file. */
private const val AI_LAB_PREFS = "ai_lab"

/**
 * AI lab keys a backup carries.
 *
 * The API key is absent on purpose, and so is every encrypted blob: `SecretBox` seals it with a
 * key that lives in this install's Android Keystore, so a value copied from another device can
 * never be decrypted here. The provider-specific keys are stored as `<prefix>_<provider id>`, so
 * the table lists the prefixes and each one is expanded over the known providers below.
 */
private val AI_LAB_PREFIXES: Map<String, PrefType> = linkedMapOf(
    "base" to PrefType.String,
    "model" to PrefType.String,
    "protocol" to PrefType.String,
)

/** The keys that are not per-provider. `provider` is which one is selected; `key` is a secret. */
private val AI_LAB_GLOBAL_KEYS: Map<String, PrefType> = linkedMapOf(
    "provider" to PrefType.String,
    "thinking" to PrefType.String,
    "max_tool_rounds" to PrefType.Int,
)

/**
 * Preference keys carried by a backup, split into the two groups the picker offers.
 *
 * The split is a product decision, not a technical one: "theme" is what the appearance page owns
 * and "settings" is everything else. Both live in one SharedPreferences file, so the tables below
 * are what keeps the two checkboxes honest.
 *
 * [me.weishu.kernelsu.data.repository.SettingsRepositoryImpl] keeps a per-install secret under
 * `intent_token`; it is deliberately absent here. Restoring it from someone else's backup would
 * hand them this install's intent token.
 */
private val THEME_KEYS: Map<String, PrefType> = linkedMapOf(
    "color_mode" to PrefType.Int,
    "miuix_monet" to PrefType.Bool,
    "key_color" to PrefType.Int,
    "color_style" to PrefType.String,
    "color_spec" to PrefType.String,
    "launcher_icon" to PrefType.String,
    "accent_follows_icon" to PrefType.Bool,
    "enable_blur" to PrefType.Bool,
    "enable_floating_bottom_bar" to PrefType.Bool,
    "enable_floating_bottom_bar_blur" to PrefType.Bool,
    "enable_navigation_badge" to PrefType.Bool,
    "enable_predictive_back" to PrefType.Bool,
    "enable_swipe_dismiss" to PrefType.Bool,
    "pager_interception_mode" to PrefType.Int,
    "nav_rail_expanded" to PrefType.Bool,
    "page_scale" to PrefType.Float,
    "hide_fingerprint" to PrefType.Bool,
    "module_description_max_lines" to PrefType.Int,
    me.weishu.kernelsu.data.home.HomeCardLayout.PREF_KEY to PrefType.String,
    "custom_bg_enabled" to PrefType.Bool,
    "custom_bg_card_blur" to PrefType.Bool,
    "custom_bg_dim" to PrefType.Float,
    "custom_bg_card_opacity" to PrefType.Float,
    "custom_bg_card_blur_radius" to PrefType.Float,
    "custom_bg_card_border" to PrefType.Bool,
    "tab_bar_opacity" to PrefType.Float,
    "tab_bar_blur_radius" to PrefType.Float,
)

private val SETTINGS_KEYS: Map<String, PrefType> = linkedMapOf(
    "ui_mode" to PrefType.String,
    "check_update" to PrefType.Bool,
    "module_check_update" to PrefType.Bool,
    "enable_web_debugging" to PrefType.Bool,
    "auto_jailbreak" to PrefType.Bool,
    "soft_reboot" to PrefType.Bool,
    "github_mirror" to PrefType.Bool,
    "su_compat_mode" to PrefType.Int,
    "module_sort_enabled_first" to PrefType.Bool,
    "module_sort_action_first" to PrefType.Bool,
    "module_repo_sort" to PrefType.String,
    "module_repo_sort_order" to PrefType.Int,
    "show_system_apps" to PrefType.Bool,
    "show_only_primary_user_apps" to PrefType.Bool,
    "superuser_sort_option" to PrefType.Int,
    "hidden_apps" to PrefType.StringSet,
    "sulog_filters" to PrefType.StringSet,
)

/**
 * Expands [AI_LAB_PREFIXES] over every provider id, producing the flat key table the generic
 * readers and writers take.
 */
private fun aiLabKeys(): Map<String, PrefType> {
    val out = LinkedHashMap<String, PrefType>(AI_LAB_GLOBAL_KEYS)
    for (provider in me.weishu.kernelsu.data.lab.LabProvider.entries) {
        for ((prefix, type) in AI_LAB_PREFIXES) {
            out[prefix + "_" + provider.id] = type
        }
    }
    return out
}

/** Result of a restore, so the page can report what actually landed. */
data class ImportSummary(
    val templatesAdded: Int,
    val templatesSkipped: Int,
    val preferencesWritten: Int,
    /** Sections the user ticked but the file had nothing for. */
    val emptySections: List<BackupSection>,
)

class BackupRepository {

    private fun prefs() = ksuApp.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE)

    /** The AI lab's preferences, a different file from the rest of the app settings. */
    private fun aiPrefs() = ksuApp.getSharedPreferences(AI_LAB_PREFS, Context.MODE_PRIVATE)

    /**
     * Builds the file for the given sections.
     *
     * App profile templates are read one by one through ksud rather than copying the directory:
     * that is the only path the app has to them, and it keeps the stored JSON verbatim so a
     * restored template is byte-identical to what was exported.
     */
    suspend fun export(sections: Set<BackupSection>, name: String): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(sections.isNotEmpty()) { "no section selected" }
                val templateJson = if (BackupSection.ProfileTemplate in sections) {
                    LinkedHashMap<String, String>().also { map ->
                        listAppProfileTemplates().forEach { id ->
                            val stored = runCatching { getAppProfileTemplate(id) }.getOrNull()
                            // ksud prints the file and a trailing newline; a template that failed
                            // to read comes back blank, and storing that would overwrite a good
                            // one on import.
                            if (!stored.isNullOrBlank()) map[id] = stored.trim()
                        }
                    }
                } else {
                    emptyMap()
                }
                val stored = prefs()
                val theme = if (BackupSection.Theme in sections) {
                    readStoredPoints(stored, THEME_KEYS)
                } else {
                    emptyMap()
                }
                val settings = if (BackupSection.Settings in sections) {
                    readStoredPoints(stored, SETTINGS_KEYS)
                } else {
                    emptyMap()
                }
                val aiLab = if (BackupSection.AiLab in sections) {
                    readStoredPoints(aiPrefs(), aiLabKeys())
                } else {
                    emptyMap()
                }

                val device = listOfNotNull(
                    Build.MANUFACTURER?.takeIf { it.isNotBlank() },
                    Build.MODEL?.takeIf { it.isNotBlank() },
                ).joinToString(" ").ifBlank { Build.DEVICE.orEmpty() }

                val root = JSONObject()
                    .put("schema", BACKUP_SCHEMA_VERSION)
                    .put("name", name.trim().ifBlank { "backup" })
                    .put("appVersion", BuildConfig.VERSION_NAME)
                    .put("versionCode", BuildConfig.VERSION_CODE)
                    .put("createdAt", System.currentTimeMillis())
                    .put("device", device)
                    .put("profileTemplates", JSONObject(templateJson))
                    .put("theme", theme.toJson())
                    .put("settings", settings.toJson())
                    .put("aiLab", aiLab.toJson())
                root.toString(2)
            }.onFailure { Log.e(TAG, "export failed", it) }
        }

    /**
     * Reads a file back without touching anything.
     *
     * Import shows the name and version it finds here before asking to apply, so nothing in the
     * file is trusted until the user has seen it.
     */
    suspend fun parse(text: String): Result<BackupDocument> = withContext(Dispatchers.IO) {
        runCatching {
            val root = runCatching { JSONObject(text) }.getOrElse {
                throw BackupFormatException("not a XenonSU backup")
            }
            val schema = root.optInt("schema", 0)
            if (schema <= 0) throw BackupFormatException("missing schema")
            if (schema > BACKUP_SCHEMA_VERSION) {
                throw BackupFormatException("backup is newer than this app (schema $schema)")
            }

            val templates = LinkedHashMap<String, String>()
            root.optJSONObject("profileTemplates")?.let { json ->
                json.keys().forEach { id ->
                    val raw = json.optString(id)
                    if (raw.isNotBlank()) templates[id] = raw
                }
            }

            BackupDocument(
                schema = schema,
                name = root.optString("name").ifBlank { "backup" },
                appVersion = root.optString("appVersion").ifBlank { "?" },
                versionCode = root.optInt("versionCode", 0),
                createdAt = root.optLong("createdAt", 0L),
                device = root.optString("device"),
                profileTemplates = templates,
                theme = root.optJSONObject("theme")?.toPrefsMap(THEME_KEYS).orEmpty(),
                settings = root.optJSONObject("settings")?.toPrefsMap(SETTINGS_KEYS).orEmpty(),
                aiLab = root.optJSONObject("aiLab")?.toPrefsMap(aiLabKeys()).orEmpty(),
            ).also { if (it.isEmpty()) throw BackupFormatException("backup has no data") }
        }.onFailure { Log.e(TAG, "parse failed", it) }
    }

    /**
     * Applies the ticked sections of an already parsed document.
     *
     * Templates are written through ksud, which is why this is a suspend function that reports
     * counts instead of a silent boolean: a template id that exists from another source is kept,
     * not overwritten, and the page says so.
     */
    suspend fun apply(
        document: BackupDocument,
        sections: Set<BackupSection>,
    ): Result<ImportSummary> = withContext(Dispatchers.IO) {
        runCatching {
            var added = 0
            var skipped = 0
            val empty = mutableListOf<BackupSection>()

            if (BackupSection.ProfileTemplate in sections) {
                if (document.profileTemplates.isEmpty()) {
                    empty += BackupSection.ProfileTemplate
                } else {
                    val existing = runCatching { listAppProfileTemplates() }
                        .getOrDefault(emptyList()).toSet()
                    document.profileTemplates.forEach { (id, raw) ->
                        if (id in existing) {
                            skipped++
                        } else if (runCatching { setAppProfileTemplate(id, raw) }.getOrDefault(false)) {
                            added++
                        } else {
                            skipped++
                        }
                    }
                }
            }

            val editor = prefs().edit()
            var written = 0
            fun write(map: Map<String, Any>, section: BackupSection) {
                if (section !in sections) return
                if (map.isEmpty()) {
                    empty += section
                    return
                }
                map.forEach { (key, value) ->
                    when (value) {
                        is Boolean -> editor.putBoolean(key, value)
                        is Int -> editor.putInt(key, value)
                        is Long -> editor.putLong(key, value)
                        is Float -> editor.putFloat(key, value)
                        is String -> editor.putString(key, value)
                        is Set<*> -> editor.putStringSet(key, value.mapNotNull { it as? String }.toSet())
                        else -> return@forEach
                    }
                    written++
                }
            }
            write(document.theme, BackupSection.Theme)
            write(document.settings, BackupSection.Settings)
            // The AI lab lives in its own file, so it commits separately; the two never need to be
            // atomic with respect to each other because nothing reads them together.
            if (BackupSection.AiLab in sections) {
                if (document.aiLab.isEmpty()) {
                    empty += BackupSection.AiLab
                } else {
                    val aiEditor = aiPrefs().edit()
                    var aiWritten = 0
                    document.aiLab.forEach { (key, value) ->
                        when (value) {
                            is Boolean -> aiEditor.putBoolean(key, value)
                            is Int -> aiEditor.putInt(key, value)
                            is Long -> aiEditor.putLong(key, value)
                            is Float -> aiEditor.putFloat(key, value)
                            is String -> aiEditor.putString(key, value)
                            is Set<*> -> aiEditor.putStringSet(key, value.mapNotNull { it as? String }.toSet())
                            else -> return@forEach
                        }
                        aiWritten++
                    }
                    aiEditor.commit()
                    written += aiWritten
                }
            }
            // One commit for both groups: a half-applied clipboard-style restore would leave the
            // app in a mix of two configurations that matches neither file.
            editor.commit()

            ImportSummary(
                templatesAdded = added,
                templatesSkipped = skipped,
                preferencesWritten = written,
                emptySections = empty.distinct(),
            )
        }.onFailure { Log.e(TAG, "apply failed", it) }
    }

    /** Drops every app profile template the app can see. Used by the "clear" action. */
    suspend fun clearTemplates(): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            var removed = 0
            listAppProfileTemplates().forEach { id ->
                if (runCatching { deleteAppProfileTemplate(id) }.getOrDefault(false)) removed++
            }
            removed
        }.onFailure { Log.e(TAG, "clear failed", it) }
    }

    /**
     * Reads only keys that are actually present.
     *
     * A key the user never changed has no stored value, and SharedPreferences would invent the
     * default for it; writing that default back on import is harmless but it makes the file look
     * like it carries settings it does not.
     */
    private fun readStoredPoints(
        prefs: android.content.SharedPreferences,
        types: Map<String, PrefType>,
    ): Map<String, Any> {
        val out = LinkedHashMap<String, Any>()
        for ((key, type) in types) {
            if (!prefs.contains(key)) continue
            runCatching {
                when (type) {
                    PrefType.Bool -> prefs.getBoolean(key, false).let { out[key] = it }
                    PrefType.Int -> prefs.getInt(key, 0).let { out[key] = it }
                    PrefType.Long -> prefs.getLong(key, 0L).let { out[key] = it }
                    PrefType.Float -> prefs.getFloat(key, 0f).let { out[key] = it }
                    PrefType.String -> prefs.getString(key, null)?.let { out[key] = it }
                    PrefType.StringSet -> prefs.getStringSet(key, null)?.let { out[key] = it.toSet() }
                }
            }
        }
        return out
    }
}
