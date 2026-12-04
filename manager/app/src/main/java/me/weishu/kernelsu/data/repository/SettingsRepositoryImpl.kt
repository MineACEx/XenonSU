package me.weishu.kernelsu.data.repository

import android.content.ComponentName
import android.content.Intent
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.annotation.StringRes
import androidx.core.content.edit
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.topjohnwu.superuser.ShellUtils
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ksuApp
import me.weishu.kernelsu.magica.BootCompletedReceiver
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.screen.modulerepo.RepoSort
import me.weishu.kernelsu.ui.MainActivity
import me.weishu.kernelsu.ui.theme.ColorMode
import me.weishu.kernelsu.ui.util.execKsud
import me.weishu.kernelsu.ui.util.getFeaturePersistValue
import me.weishu.kernelsu.ui.util.getFeatureValue
import me.weishu.kernelsu.ui.util.getFeatureStatus
import java.security.SecureRandom

private const val SETTINGS_PREFS = "settings"
private const val KEY_USE_SOFT_REBOOT = "soft_reboot"
private const val KEY_LAUNCHER_ICON = "launcher_icon"
private const val KEY_HIDDEN_APPS = "hidden_apps"

/**
 * The launcher icon colours the user can pick from.
 *
 * Each colour owns two activity-aliases, [alias] for light and [darkAlias] for dark. Swapping the
 * alias is what makes a launcher reload the entry: a launcher resolves resource qualifiers against
 * its own uiMode and caches what it resolved, so the -night drawables alone never refresh an icon
 * the app changed while the system stayed in light mode.
 */
enum class LauncherIcon(
    val key: String,
    val alias: String,
    val darkAlias: String,
    @param:StringRes val labelRes: Int,
    /**
     * The mark's brand colour, used as the app accent when the user turns on "follow icon".
     *
     * 0 for Xenon on purpose: that plate is a three-stop spectrum gradient with no single colour
     * to pick, so there is nothing honest to follow. The settings row is hidden for it.
     * The other three take their gradient's centre stop, which is the tone the plate reads as.
     */
    val accentColor: Int,
) {
    Xenon("xenon", "LauncherXenon", "LauncherXenonDark", R.string.launcher_icon_xenon, 0),
    Warm("warm", "LauncherWarm", "LauncherWarmDark", R.string.launcher_icon_warm, 0xFFFF7A9C.toInt()),
    Muted("muted", "LauncherMuted", "LauncherMutedDark", R.string.launcher_icon_muted, 0xFF94A3C4.toInt()),
    Mono("mono", "LauncherMono", "LauncherMonoDark", R.string.launcher_icon_mono, 0xFF2A2A2E.toInt());

    /** The alias to enable for a dark theme. */
    fun aliasFor(dark: Boolean): String = if (dark) darkAlias else alias

    companion object {
        fun fromKey(key: String?): LauncherIcon = entries.firstOrNull { it.key == key } ?: Xenon

        /** Every alias, light and dark, so switching can disable all the others. */
        fun allAliases(): List<String> = entries.flatMap { listOf(it.alias, it.darkAlias) }
    }
}

/**
 * Show a launcher entry with the requested colours.
 *
 * A mode that forces dark switches to [LauncherIcon.Dark] and a mode that follows the system goes
 * back to the chosen colour. The colour aliases each carry a -night plate variant, so they already
 * darken with the system on their own; only a forced in-app dark theme needs its own alias, because
 * a launcher resolves resource qualifiers against its own uiMode, not the app's.
 *
 * Enabling comes before disabling: if a call fails halfway, the app keeps a launcher entry instead
 * of losing it. Exactly one alias may stay enabled or the home screen shows the app several times.
 */
/**
 * @param goHome whether to leave the app after a successful switch. A launcher only redraws an
 *   entry it considers changed, so dropping to the home screen is what makes the new icon show up.
 *   It must stay off for a call made during startup, otherwise the app bounces to the launcher
 *   the moment it opens, which reads as a crash.
 */
internal fun syncLauncherIcon(colorKey: String, modeValue: Int, goHome: Boolean = true) {
    // The colour the user picked, plus whether the theme is dark. Both pick which alias is shown,
    // because a launcher caches what it resolved and only reloads the entry when the component
    // changes; relying on -night qualifiers alone left the light icon on screen after a switch.
    val chosen = LauncherIcon.fromKey(colorKey)
    val dark = ColorMode.fromValue(modeValue).isDark
    val alias = chosen.aliasFor(dark)
    // Nothing to do when that alias is already the only enabled one. This is the common case at
    // startup and for every recomposition that only re-reads the same theme.
    if (!needsSwitch(alias)) return
    val pm = ksuApp.packageManager
    // The activity classes live under the source namespace (me.weishu.kernelsu), which is not the
    // applicationId (com.spectrum.xenon). Building the name from packageName produced
    // com.spectrum.xenon.ui.LauncherXenon, a component that does not exist, so every call failed
    // silently and the icon never changed.
    val mainActivity = MainActivity::class.java.name
    fun componentOf(aliasName: String) = ComponentName(ksuApp, mainActivity + aliasName)
    val results = mutableListOf<Boolean>()
    results += runCatching {
        pm.setComponentEnabledSetting(
            componentOf(alias),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP,
        )
    }.onFailure {
        Log.e("Settings", "failed to enable launcher icon $alias", it)
    }.isSuccess
    LauncherIcon.allAliases().filter { it != alias }.forEach { other ->
        results += runCatching {
            pm.setComponentEnabledSetting(
                componentOf(other),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP,
            )
        }.onFailure {
            Log.e("Settings", "failed to disable launcher icon $other", it)
        }.isSuccess
    }
    if (goHome && results.all { it }) {
        // A launcher caches the icon of a component it has already resolved, so the app steps aside
        // and lets the home screen redraw the entry with the icon that is now enabled.
        runCatching {
            ksuApp.startActivity(
                Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_HOME)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }.onFailure {
            Log.w("Settings", "could not return to the home screen after an icon change", it)
        }
    }
}

/** True unless [alias] is the only enabled launcher alias already. */
private fun needsSwitch(alias: String): Boolean {
    val pm = ksuApp.packageManager
    val mainActivity = MainActivity::class.java.name
    fun enabled(aliasName: String): Boolean {
        val component = ComponentName(ksuApp, mainActivity + aliasName)
        return when (pm.getComponentEnabledSetting(component)) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
            PackageManager.COMPONENT_ENABLED_STATE_DEFAULT ->
                runCatching { pm.getActivityInfo(component, 0).enabled }.getOrDefault(false)
            else -> false
        }
    }
    return !enabled(alias) || LauncherIcon.allAliases().any { it != alias && enabled(it) }
}

/** Prefer soft reboot: always in jailbreak mode, or when the setting is enabled. */
fun isSoftRebootPreferred(): Boolean =
    Natives.isLateLoadMode || ksuApp.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE)
        .getBoolean(KEY_USE_SOFT_REBOOT, false)

class SettingsRepositoryImpl : SettingsRepository {

    private companion object {
        private const val INTENT_TOKEN_KEY = "intent_token"
        private val secureRandom = SecureRandom()
    }

    private val prefs by lazy {
        ksuApp.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE)
    }

    override var uiMode: String
        get() = prefs.getString("ui_mode", UiMode.DEFAULT_VALUE) ?: UiMode.DEFAULT_VALUE
        set(value) = prefs.edit { putString("ui_mode", value) }

    override var checkUpdate: Boolean
        get() = prefs.getBoolean("check_update", true)
        set(value) = prefs.edit { putBoolean("check_update", value) }

    override var checkModuleUpdate: Boolean
        get() = prefs.getBoolean("module_check_update", true)
        set(value) = prefs.edit { putBoolean("module_check_update", value) }

    override var themeMode: Int
        get() = prefs.getInt("color_mode", 0)
        set(value) {
            prefs.edit { putInt("color_mode", value) }
            syncLauncherIcon(launcherIcon, value)
        }

    override var launcherIcon: String
        get() = prefs.getString(KEY_LAUNCHER_ICON, LauncherIcon.Xenon.key) ?: LauncherIcon.Xenon.key
        set(value) {
            prefs.edit { putString(KEY_LAUNCHER_ICON, value) }
            syncLauncherIcon(value, themeMode)
        }

    override var hiddenApps: Set<String>
        get() = prefs.getStringSet(KEY_HIDDEN_APPS, emptySet())?.toSet() ?: emptySet()
        set(value) = prefs.edit { putStringSet(KEY_HIDDEN_APPS, value) }

    override var miuixMonet: Boolean
        get() = prefs.getBoolean("miuix_monet", false)
        set(value) = prefs.edit { putBoolean("miuix_monet", value) }

    override var keyColor: Int
        get() = prefs.getInt("key_color", 0)
        set(value) = prefs.edit { putInt("key_color", value) }

    override var colorStyle: String
        get() = prefs.getString("color_style", PaletteStyle.TonalSpot.name) ?: PaletteStyle.TonalSpot.name
        set(value) = prefs.edit { putString("color_style", value) }

    override var colorSpec: String
        get() = prefs.getString("color_spec", ColorSpec.SpecVersion.SPEC_2025.name) ?: ColorSpec.SpecVersion.SPEC_2025.name
        set(value) = prefs.edit { putString("color_spec", value) }

    override var enablePredictiveBack: Boolean
        get() = prefs.getBoolean("enable_predictive_back", false)
        set(value) = prefs.edit { putBoolean("enable_predictive_back", value) }

    override var enableSwipeDismiss: Boolean
        get() = prefs.getBoolean("enable_swipe_dismiss", true)
        set(value) = prefs.edit { putBoolean("enable_swipe_dismiss", value) }

    override var pagerInterceptionMode: Int
        get() = prefs.getInt("pager_interception_mode", 1)
        set(value) = prefs.edit { putInt("pager_interception_mode", value.coerceIn(0, 2)) }

    override var enableBlur: Boolean
        get() = prefs.getBoolean("enable_blur", false)
        set(value) = prefs.edit { putBoolean("enable_blur", value) }

    override var enableFloatingBottomBar: Boolean
        // Always on: the theme page no longer offers a switch, and the floating bar is the COUI
        // shape every ColorOS 17 build ships.
        get() = prefs.getBoolean("enable_floating_bottom_bar", true)
        set(value) = prefs.edit { putBoolean("enable_floating_bottom_bar", value) }

    override var enableFloatingBottomBarBlur: Boolean
        get() = prefs.getBoolean("enable_floating_bottom_bar_blur", false)
        set(value) = prefs.edit { putBoolean("enable_floating_bottom_bar_blur", value) }

    override var enableNavigationBadge: Boolean
        get() = prefs.getBoolean("enable_navigation_badge", true)
        set(value) = prefs.edit { putBoolean("enable_navigation_badge", value) }

    override var navigationRailExpanded: Boolean
        get() = prefs.getBoolean("nav_rail_expanded", false)
        set(value) = prefs.edit { putBoolean("nav_rail_expanded", value) }

    override var pageScale: Float
        get() = prefs.getFloat("page_scale", 1.0f)
        set(value) = prefs.edit { putFloat("page_scale", value) }

    override var hideFingerprint: Boolean
        get() = prefs.getBoolean("hide_fingerprint", false)
        set(value) = prefs.edit { putBoolean("hide_fingerprint", value) }

    override var accentFollowsIcon: Boolean
        get() = prefs.getBoolean("accent_follows_icon", false)
        set(value) = prefs.edit { putBoolean("accent_follows_icon", value) }

    override var moduleDescriptionMaxLines: Int
        get() = prefs.getInt("module_description_max_lines", 4)
        set(value) = prefs.edit { putInt("module_description_max_lines", value) }

    override var enableWebDebugging: Boolean
        get() = prefs.getBoolean("enable_web_debugging", false)
        set(value) = prefs.edit { putBoolean("enable_web_debugging", value) }

    override var githubMirror: Boolean
        get() = prefs.getBoolean("github_mirror", false)
        set(value) = prefs.edit { putBoolean("github_mirror", value) }

    override var homeCardsLayout: String?
        get() = prefs.getString(me.weishu.kernelsu.data.home.HomeCardLayout.PREF_KEY, null)
        set(value) = prefs.edit {
            if (value == null) remove(me.weishu.kernelsu.data.home.HomeCardLayout.PREF_KEY)
            else putString(me.weishu.kernelsu.data.home.HomeCardLayout.PREF_KEY, value)
        }

    override var homeCustomCardsJson: String?
        get() = prefs.getString(me.weishu.kernelsu.data.home.CustomHomeCardsCodec.PREF_KEY, null)
        set(value) = prefs.edit {
            if (value == null) remove(me.weishu.kernelsu.data.home.CustomHomeCardsCodec.PREF_KEY)
            else putString(me.weishu.kernelsu.data.home.CustomHomeCardsCodec.PREF_KEY, value)
        }

    override var customBackgroundEnabled: Boolean
        get() = prefs.getBoolean("custom_bg_enabled", false)
        set(value) = prefs.edit { putBoolean("custom_bg_enabled", value) }

    override var customBackgroundCardBlur: Boolean
        get() = prefs.getBoolean("custom_bg_card_blur", false)
        set(value) = prefs.edit { putBoolean("custom_bg_card_blur", value) }

    override var customBackgroundDim: Float
        get() = prefs.getFloat("custom_bg_dim", 0.25f).coerceIn(0f, 0.75f)
        set(value) = prefs.edit { putFloat("custom_bg_dim", value.coerceIn(0f, 0.75f)) }

    override var customBackgroundCardOpacity: Float
        get() = prefs.getFloat("custom_bg_card_opacity", 0.62f).coerceIn(0.10f, 0.95f)
        set(value) = prefs.edit { putFloat("custom_bg_card_opacity", value.coerceIn(0.10f, 0.95f)) }

    override var customBackgroundCardBlurRadius: Float
        get() = prefs.getFloat("custom_bg_card_blur_radius", 44f).coerceIn(10f, 90f)
        set(value) = prefs.edit { putFloat("custom_bg_card_blur_radius", value.coerceIn(10f, 90f)) }

    override var customBackgroundCardBorder: Boolean
        get() = prefs.getBoolean("custom_bg_card_border", true)
        set(value) = prefs.edit { putBoolean("custom_bg_card_border", value) }

    override var tabBarOpacity: Float
        get() = prefs.getFloat("tab_bar_opacity", 0.72f).coerceIn(0.10f, 1.0f)
        set(value) = prefs.edit { putFloat("tab_bar_opacity", value.coerceIn(0.10f, 1.0f)) }

    override var tabBarBlurRadius: Float
        get() = prefs.getFloat("tab_bar_blur_radius", 36f).coerceIn(0f, 80f)
        set(value) = prefs.edit { putFloat("tab_bar_blur_radius", value.coerceIn(0f, 80f)) }

    override var customBackgroundVersion: Long
        get() = prefs.getLong("custom_bg_version", 0L)
        set(value) = prefs.edit { putLong("custom_bg_version", value) }

    override var heroBgEnabled: Boolean
        get() = prefs.getBoolean("hero_bg_enabled", false)
        set(value) = prefs.edit { putBoolean("hero_bg_enabled", value) }

    override var heroBgDim: Float
        get() = prefs.getFloat("hero_bg_dim", 0.32f).coerceIn(0f, 0.75f)
        set(value) = prefs.edit { putFloat("hero_bg_dim", value.coerceIn(0f, 0.75f)) }

    override var heroBgVersion: Long
        get() = prefs.getLong("hero_bg_version", 0L)
        set(value) = prefs.edit { putLong("hero_bg_version", value) }

    override var moduleSortEnabledFirst: Boolean
        get() = prefs.getBoolean("module_sort_enabled_first", false)
        set(value) = prefs.edit { putBoolean("module_sort_enabled_first", value) }

    override var moduleSortActionFirst: Boolean
        get() = prefs.getBoolean("module_sort_action_first", false)
        set(value) = prefs.edit { putBoolean("module_sort_action_first", value) }

    override var moduleRepoSortOrder: String
        get() = RepoSort.fromStored(
            name = prefs.getString("module_repo_sort", null),
            legacyOrdinal = if (prefs.contains("module_repo_sort_order")) prefs.getInt("module_repo_sort_order", 0) else null,
        ).name
        set(value) = prefs.edit {
            putString("module_repo_sort", value)
            remove("module_repo_sort_order")
        }

    override var superuserShowSystemApps: Boolean
        get() = prefs.getBoolean("show_system_apps", false)
        set(value) = prefs.edit { putBoolean("show_system_apps", value) }

    override var superuserShowOnlyPrimaryUserApps: Boolean
        get() = prefs.getBoolean("show_only_primary_user_apps", false)
        set(value) = prefs.edit { putBoolean("show_only_primary_user_apps", value) }

    override var superuserSortOption: Int
        get() = prefs.getInt("superuser_sort_option", 0)
        set(value) = prefs.edit { putInt("superuser_sort_option", value) }

    override var suLogFilters: Set<String>?
        get() = prefs.getStringSet("sulog_filters", null)?.toSet()
        set(filters) = prefs.edit { putStringSet("sulog_filters", filters) }

    override var autoJailbreak: Boolean
        get() = prefs.getBoolean("auto_jailbreak", false)
        set(value) {
            runCatching {
                ksuApp.packageManager.setComponentEnabledSetting(
                    ComponentName(ksuApp, BootCompletedReceiver::class.java),
                    if (value) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )
            }.onFailure {
                Log.e("Settings", "failed to change boot receiver state to $value", it)
            }
            prefs.edit {
                putBoolean("auto_jailbreak", value)
            }
        }

    override var useSoftReboot: Boolean
        get() = prefs.getBoolean(KEY_USE_SOFT_REBOOT, false)
        set(value) = prefs.edit { putBoolean(KEY_USE_SOFT_REBOOT, value) }

    override val intentToken: String
        get() {
        val existing = prefs.getString(INTENT_TOKEN_KEY, null)
        if (!existing.isNullOrBlank()) return existing
        val token = ByteArray(32).also(secureRandom::nextBytes)
            .joinToString(separator = "") { "%02x".format(it) }
        prefs.edit { putString(INTENT_TOKEN_KEY, token) }
        return token
    }

    override suspend fun getSuCompatStatus(): String = getFeatureStatus("su_compat")

    override suspend fun getSuCompatPersistValue(): Long? = getFeaturePersistValue("su_compat")

    override fun isSuEnabled(): Boolean = Natives.isSuEnabled()

    override fun setSuEnabled(enabled: Boolean): Boolean = Natives.setSuEnabled(enabled)

    override fun setSuCompatModePref(mode: Int) = prefs.edit { putInt("su_compat_mode", mode) }

    override fun getSuCompatModePref(): Int = prefs.getInt("su_compat_mode", 0)

    override suspend fun getKernelUmountStatus(): String = getFeatureStatus("kernel_umount")

    override fun isKernelUmountEnabled(): Boolean = Natives.isKernelUmountEnabled()

    override fun setKernelUmountEnabled(enabled: Boolean): Boolean = Natives.setKernelUmountEnabled(enabled)

    override suspend fun getSelinuxHideStatus(): String = getFeatureStatus("selinux_hide")

    override fun isSelinuxHideEnabled(): Boolean = Natives.isSelinuxHideEnabled()

    override fun setSelinuxHideEnabled(enabled: Boolean): Int = Natives.setSelinuxHideEnabled(enabled)

    override suspend fun getSulogStatus(): String = getFeatureStatus("sulog")

    override suspend fun getSulogPersistValue(): Long? = getFeaturePersistValue("sulog")

    override suspend fun getSulogValue(): Long? = getFeatureValue("sulog")

    override fun setSulogEnabled(enabled: Boolean): Boolean = execKsud("feature set sulog ${if (enabled) 1 else 0}", true)

    override suspend fun getAdbRootStatus(): String = getFeatureStatus("adb_root")

    override suspend fun getAdbRootPersistValue(): Long? = getFeaturePersistValue("adb_root")

    override suspend fun getAdbRootValue(): Long? = getFeatureValue("adb_root")

    override fun setAdbRootEnabled(enabled: Boolean): Boolean =
        if (execKsud("feature set adb_root ${if (enabled) 1 else 0}", true)) {
            ShellUtils.fastCmd("setprop ctl.restart adbd")
            true
        } else {
            false
        }

    override suspend fun getShellSuAdbOnlyStatus(): String = getFeatureStatus("shell_su_adb_only")

    override suspend fun getShellSuAdbOnlyPersistValue(): Long? = getFeaturePersistValue("shell_su_adb_only")

    override suspend fun getShellSuAdbOnlyValue(): Long? = getFeatureValue("shell_su_adb_only")

    override fun setShellSuAdbOnlyEnabled(enabled: Boolean): Boolean =
        execKsud("feature set shell_su_adb_only ${if (enabled) 1 else 0}", true)

    override fun isDefaultUmountModules(): Boolean = Natives.isDefaultUmountModules()

    override fun setDefaultUmountModules(enabled: Boolean): Boolean = Natives.setDefaultUmountModules(enabled)

    override fun isLkmMode(): Boolean = Natives.isLkmMode

    override fun execKsudFeatureSave() {
        execKsud("feature save", true)
    }
}
