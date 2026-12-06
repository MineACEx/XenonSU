package me.weishu.kernelsu.data.plugin

import android.content.Context
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Toast
import dalvik.system.DexClassLoader
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking
import me.weishu.kernelsu.BuildConfig
import me.weishu.kernelsu.ksuApp
import me.weishu.kernelsu.plugin.api.XenonCodePlugin
import me.weishu.kernelsu.plugin.api.XenonHostApi
import me.weishu.kernelsu.plugin.api.XenonShellResult
import java.io.File
import java.util.concurrent.ConcurrentHashMap

data class DexIconOverride(
    val bitmap: Bitmap,
    val tintable: Boolean,
)

/**
 * Controlled `DexClassLoader` runtime for `DEX_CODE` plugins with:
 * - Android 14+ DCL security compliance (`setReadOnly()` before loading DEX)
 * - Crash-safe circuit breaker (if a DEX plugin crashes the process during `onLoad`,
 *   it is automatically disabled on next launch so XenonSU can never boot-loop)
 * - Full dynamic View route registry, cross-page View slot registry, string/icon overrides,
 *   and event listeners exposed via [XenonHostApi].
 */
object XenonDexRuntime {
    private const val TAG = "XenonDexRuntime"
    private const val GUARD_PREFS = "xenon_dex_crash_guard"
    private const val KEY_PENDING_PLUGIN = "pending_dex_plugin_id"
    private const val KEY_CRASHED_PLUGINS = "crashed_dex_plugin_ids"

    private val mainHandler = Handler(Looper.getMainLooper())

    private val loadedPlugins = ConcurrentHashMap<String, XenonCodePlugin>()
    private val customViews = ConcurrentHashMap<String, (Context) -> View>() // "$pluginId:$routeKey"
    private val slotViews = ConcurrentHashMap<String, MutableList<Pair<String, (Context) -> View>>>() // slotId -> [(pluginId, factory)]
    private val stringOverrides = ConcurrentHashMap<String, Pair<String, String>>() // key -> (pluginId, value)
    private val iconOverrides = ConcurrentHashMap<String, Pair<String, DexIconOverride>>() // slotId -> (pluginId, override)
    private val eventListeners = ConcurrentHashMap<String, MutableList<Pair<String, (Map<String, String>) -> Unit>>>()

    private val _runtimeVersion = MutableStateFlow(0L)
    val runtimeVersion: StateFlow<Long> = _runtimeVersion.asStateFlow()

    private val _lastDisabledByGuard = MutableStateFlow<String?>(null)
    val lastDisabledByGuard: StateFlow<String?> = _lastDisabledByGuard.asStateFlow()

    private fun bumpVersion() {
        _runtimeVersion.value = _runtimeVersion.value + 1L
    }

    /**
     * Checks whether the previous process crashed while loading a DEX plugin.
     * If so, auto-disables that plugin immediately before reloading enabled DEX plugins.
     */
    fun initializeAndSync(context: Context = ksuApp, plugins: List<InstalledXenonPlugin>) {
        val guardPrefs = context.getSharedPreferences(GUARD_PREFS, Context.MODE_PRIVATE)
        val crashedId = guardPrefs.getString(KEY_PENDING_PLUGIN, null)
        if (!crashedId.isNullOrBlank()) {
            Log.e(TAG, "Crash circuit breaker triggered for DEX plugin: $crashedId")
            guardPrefs.edit().remove(KEY_PENDING_PLUGIN).apply()
            val set = guardPrefs.getStringSet(KEY_CRASHED_PLUGINS, emptySet()).orEmpty().toMutableSet()
            set.add(crashedId)
            guardPrefs.edit().putStringSet(KEY_CRASHED_PLUGINS, set).apply()
            _lastDisabledByGuard.value = crashedId
            XenonPluginStore.setEnabled(crashedId, false, context)
            mainHandler.post {
                Toast.makeText(
                    context,
                    "安全模式：插件 $crashedId 上次加载崩溃，已自动停用",
                    Toast.LENGTH_LONG,
                ).show()
            }
            return
        }
        syncPlugins(context, plugins)
    }

    fun syncPlugins(context: Context = ksuApp, plugins: List<InstalledXenonPlugin>) {
        val enabledDexIds = plugins
            .filter { it.enabled && it.manifest.dexCode != null && it.manifest.hasPermission(PluginPermission.CODE_DEX) }
            .map { it.id }
            .toSet()

        // Unload removed or disabled DEX plugins
        for (loadedId in loadedPlugins.keys.toList()) {
            if (loadedId !in enabledDexIds) {
                unloadPlugin(loadedId)
            }
        }

        // Load newly enabled DEX plugins
        for (plugin in plugins) {
            if (plugin.id in enabledDexIds && !loadedPlugins.containsKey(plugin.id)) {
                loadPlugin(context, plugin)
            }
        }
        bumpVersion()
    }

    private fun loadPlugin(context: Context, plugin: InstalledXenonPlugin) {
        val spec = plugin.manifest.dexCode ?: return
        if (spec.entryClass.isBlank()) return
        val dexFile = File(plugin.installDirPath, spec.dexPath)
        if (!dexFile.exists() || !dexFile.isFile) {
            Log.w(TAG, "DEX file not found for ${plugin.id}: ${dexFile.absolutePath}")
            return
        }

        val guardPrefs = context.getSharedPreferences(GUARD_PREFS, Context.MODE_PRIVATE)
        // Persist synchronously (commit) BEFORE invoking untrusted bytecode so a native/JVM crash is caught next boot.
        guardPrefs.edit().putString(KEY_PENDING_PLUGIN, plugin.id).commit()

        try {
            // Android 14+ (API 34+) requires dynamically loaded DEX files to be read-only.
            dexFile.setWritable(false, false)
            dexFile.setReadable(true, false)

            val optDir = File(context.codeCacheDir, "xenon_dex_opt/${plugin.id}").apply { mkdirs() }
            val loader = DexClassLoader(
                dexFile.absolutePath,
                optDir.absolutePath,
                null,
                context.classLoader,
            )
            val clazz = loader.loadClass(spec.entryClass)
            val instance = clazz.getDeclaredConstructor().newInstance() as? XenonCodePlugin
                ?: error("${spec.entryClass} does not implement XenonCodePlugin")

            val host = HostApiImpl(context.applicationContext, plugin)
            instance.onLoad(host)
            loadedPlugins[plugin.id] = instance
            Log.i(TAG, "Loaded DEX plugin ${plugin.id} (${spec.entryClass})")
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to load DEX plugin ${plugin.id}", t)
            unloadPlugin(plugin.id)
            mainHandler.post {
                Toast.makeText(
                    context,
                    "DEX 插件 ${plugin.manifest.name} 加载失败：${t.message}",
                    Toast.LENGTH_LONG,
                ).show()
            }
        } finally {
            guardPrefs.edit().remove(KEY_PENDING_PLUGIN).commit()
        }
    }

    fun unloadPlugin(pluginId: String) {
        loadedPlugins.remove(pluginId)?.let { instance ->
            runCatching { instance.onUnload() }
        }
        customViews.keys.removeIf { it.startsWith("$pluginId:") }
        slotViews.values.forEach { list -> list.removeIf { it.first == pluginId } }
        stringOverrides.entries.removeIf { it.value.first == pluginId }
        iconOverrides.entries.removeIf { it.value.first == pluginId }
        eventListeners.values.forEach { list -> list.removeIf { it.first == pluginId } }
        bumpVersion()
    }

    fun getCustomViewFactory(pluginId: String, routeKey: String): ((Context) -> View)? =
        customViews["$pluginId:$routeKey"]

    fun getSlotViewFactories(slotId: String): List<Pair<String, (Context) -> View>> =
        slotViews[slotId]?.toList().orEmpty()

    fun getStringOverrides(): Map<String, String> =
        stringOverrides.mapValues { it.value.second }

    fun getIconOverrides(): Map<String, DexIconOverride> =
        iconOverrides.mapValues { it.value.second }

    fun dispatchEvent(event: String, extras: Map<String, String>) {
        eventListeners[event]?.toList()?.forEach { (pluginId, listener) ->
            runCatching { listener(extras) }
                .onFailure { Log.e(TAG, "DEX event listener error ($pluginId / $event)", it) }
        }
    }

    private class HostApiImpl(
        override val appContext: Context,
        private val plugin: InstalledXenonPlugin,
    ) : XenonHostApi {
        override val pluginDirPath: String get() = plugin.installDirPath
        override val pluginId: String get() = plugin.id
        override val managerVersionCode: Int get() = BuildConfig.VERSION_CODE

        override fun runShell(command: String, requireRoot: Boolean): XenonShellResult {
            val res = runBlocking {
                XenonPluginExecutor.runCommand(plugin, command, requireRoot)
            }
            return XenonShellResult(res.exitCode, res.output, res.deniedReason)
        }

        override fun showToast(message: String) {
            mainHandler.post {
                Toast.makeText(appContext, message, Toast.LENGTH_SHORT).show()
            }
        }

        override fun registerCustomView(routeKey: String, factory: (Context) -> View) {
            customViews["${plugin.id}:$routeKey"] = factory
            bumpVersion()
        }

        override fun registerSlotView(slotId: String, factory: (Context) -> View) {
            val list = slotViews.getOrPut(slotId) { mutableListOf() }
            list.removeIf { it.first == plugin.id }
            list.add(plugin.id to factory)
            bumpVersion()
        }

        override fun overrideString(key: String, value: String) {
            stringOverrides[key] = plugin.id to value
            bumpVersion()
        }

        override fun setIconBitmap(slotId: String, bitmap: Bitmap, tintable: Boolean) {
            iconOverrides[slotId] = plugin.id to DexIconOverride(bitmap, tintable)
            bumpVersion()
        }

        override fun registerEventListener(event: String, listener: (Map<String, String>) -> Unit) {
            val list = eventListeners.getOrPut(event) { mutableListOf() }
            list.add(plugin.id to listener)
        }

        override fun getPluginPref(key: String, defaultValue: String): String {
            val prefs = appContext.getSharedPreferences("xenon_plugin_kv_${plugin.id}", Context.MODE_PRIVATE)
            return prefs.getString(key, defaultValue) ?: defaultValue
        }

        override fun putPluginPref(key: String, value: String) {
            val prefs = appContext.getSharedPreferences("xenon_plugin_kv_${plugin.id}", Context.MODE_PRIVATE)
            prefs.edit().putString(key, value).apply()
        }
    }
}
