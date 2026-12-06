package me.weishu.kernelsu.plugin.api

import android.content.Context
import android.graphics.Bitmap
import android.view.View

/**
 * Result of a shell command executed through [XenonHostApi.runShell].
 * Kept un-obfuscated via ProGuard so compiled DEX plugins can call it stably.
 */
data class XenonShellResult(
    val exitCode: Int,
    val output: String,
    val deniedReason: String? = null,
) {
    val isSuccess: Boolean get() = deniedReason == null && exitCode == 0
}

/**
 * Host API surface exposed to dynamic DEX plugins ([XenonCodePlugin]).
 *
 * Every method is kept un-obfuscated in `proguard-rules.pro` (`-keep class me.weishu.kernelsu.plugin.api.** { *; }`)
 * so third-party Kotlin/Java plugins compiled to `classes.dex` link cleanly against XenonSU releases.
 */
interface XenonHostApi {
    /** Application context of XenonSU Manager. */
    val appContext: Context

    /** Absolute path to this plugin's extracted installation directory. */
    val pluginDirPath: String

    /** Unique plugin id from `plugin.json`. */
    val pluginId: String

    /** XenonSU Manager versionCode (e.g. 10200). */
    val managerVersionCode: Int

    /** Execute a shell command (subject to `shell.readonly` / `shell.root` permissions). */
    fun runShell(command: String, requireRoot: Boolean = false): XenonShellResult

    /** Show a short toast on the main thread. */
    fun showToast(message: String)

    /**
     * Register a custom Android [View] (including `ComposeView` or arbitrary native View hierarchy)
     * for a named route inside XenonSU's navigation stack (`Route.PluginDexView(pluginId, routeKey)`).
     */
    fun registerCustomView(routeKey: String, factory: (Context) -> View)

    /**
     * Inject a custom native Android [View] into any cross-page UI slot
     * (`home.top`, `home.bottom`, `superuser.top`, `extensions.top`, `settings.top`, `settings.bottom`).
     */
    fun registerSlotView(slotId: String, factory: (Context) -> View)

    /** Override any manager UI string key at runtime (e.g. `nav_home`, `nav_extensions`, `home_title`). */
    fun overrideString(key: String, value: String)

    /** Override any manager icon slot with a runtime [Bitmap] (e.g. `nav_home`, `action_sort`). */
    fun setIconBitmap(slotId: String, bitmap: Bitmap, tintable: Boolean = false)

    /** Subscribe to manager lifecycle/domain events (`on_app_start`, `on_module_install`, `on_module_toggle`, `on_stealth_apply`). */
    fun registerEventListener(event: String, listener: (Map<String, String>) -> Unit)

    /** Read a persisted plugin key-value preference scoped to this plugin. */
    fun getPluginPref(key: String, defaultValue: String = ""): String

    /** Write a persisted plugin key-value preference scoped to this plugin. */
    fun putPluginPref(key: String, value: String)
}

/**
 * Entry-point interface implemented by dynamic `classes.dex` plugins.
 * Must provide a public no-arg constructor.
 */
interface XenonCodePlugin {
    /** Called when the plugin is loaded on startup or immediately after enable/install. */
    fun onLoad(host: XenonHostApi)

    /** Called before the plugin is disabled, uninstalled, or reloaded. Clean up resources here. */
    fun onUnload() {}
}
