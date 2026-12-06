package me.weishu.kernelsu.ui.screen.plugin

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import kotlinx.coroutines.runBlocking
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.plugin.InstalledXenonPlugin
import me.weishu.kernelsu.data.plugin.XenonPluginExecutor
import me.weishu.kernelsu.data.plugin.XenonPluginStore
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.util.pageContainerColor
import java.io.File
import java.io.FileInputStream
import java.net.URLConnection

/**
 * Isolated WebView host for XenonSU WebUI plugins with automatic Monet CSS theme injection
 * and a permission-gated `window.xenon` JavaScript bridge.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PluginWebUiScreen(pluginId: String) {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val plugin = remember(pluginId) { XenonPluginStore.findById(pluginId, context) }
    val webSpec = plugin?.manifest?.webui
    val scrollBehavior = COUIScrollBehavior()

    val primaryHex = colorScheme.primary.toCssHex()
    val surfaceHex = colorScheme.backgroundWithCard.toCssHex()
    val cardHex = colorScheme.surface.toCssHex()
    val onSurfaceHex = colorScheme.labelPrimary.toCssHex()
    val onSurfaceVarHex = colorScheme.labelSecondary.toCssHex()

    Scaffold(
        containerColor = pageContainerColor(),
        topBar = {
            TopAppBar(
                color = colorScheme.surface,
                title = webSpec?.title?.ifBlank { plugin?.manifest?.name ?: "" }
                    ?: stringResource(R.string.plugin_center_title),
                navigationIcon = {
                    IconButton(onClick = { navigator.pop() }) {
                        Icon(
                            imageVector = COUIIcons.Back,
                            contentDescription = stringResource(android.R.string.cancel),
                            tint = colorScheme.labelPrimary,
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
                showDivider = false,
            )
        },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal),
    ) { innerPadding ->
        if (plugin == null || webSpec == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.plugin_not_found),
                    style = COUITheme.textStyles.bodyM,
                    color = colorScheme.labelSecondary,
                )
            }
            return@Scaffold
        }

        val pluginRoot = remember(plugin.installDirPath) { File(plugin.installDirPath).canonicalFile }
        val entryRel = webSpec.entry.trimStart('/').ifBlank { "webui/index.html" }
        val themeCssJs = remember(primaryHex, surfaceHex, cardHex, onSurfaceHex, onSurfaceVarHex) {
            """
            (function(){
              var r = document.documentElement.style;
              r.setProperty('--xenon-primary', '$primaryHex');
              r.setProperty('--xenon-surface', '$surfaceHex');
              r.setProperty('--xenon-card', '$cardHex');
              r.setProperty('--xenon-on-surface', '$onSurfaceHex');
              r.setProperty('--xenon-on-surface-variant', '$onSurfaceVarHex');
            })();
            """.trimIndent()
        }

        AndroidView(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    addJavascriptInterface(
                        XenonPluginJsBridge(ctx.applicationContext, plugin),
                        "xenon",
                    )
                    webViewClient = object : WebViewClient() {
                        override fun shouldInterceptRequest(
                            view: WebView?,
                            request: WebResourceRequest?,
                        ): WebResourceResponse? {
                            val url = request?.url ?: return null
                            if (url.host != "plugin.xenonsu.local") return null
                            val relPath = url.path?.trimStart('/') ?: return null
                            val target = File(pluginRoot, relPath).canonicalFile
                            if (!target.path.startsWith(pluginRoot.path + File.separator) || !target.isFile) {
                                return WebResourceResponse("text/plain", "utf-8", 404, "Not Found", emptyMap(), null)
                            }
                            val mime = URLConnection.guessContentTypeFromName(target.name)
                                ?: if (target.name.endsWith(".js")) "application/javascript"
                                else if (target.name.endsWith(".css")) "text/css"
                                else "text/html"
                            return WebResourceResponse(mime, "utf-8", FileInputStream(target))
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            view?.evaluateJavascript(themeCssJs, null)
                        }
                    }
                    loadUrl("https://plugin.xenonsu.local/$entryRel")
                }
            },
        )
    }
}

private class XenonPluginJsBridge(
    private val appContext: android.content.Context,
    private val plugin: InstalledXenonPlugin,
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun exec(command: String, requireRoot: Boolean): String {
        val res = runBlocking {
            XenonPluginExecutor.runCommand(plugin, command, requireRoot)
        }
        return res.deniedReason ?: res.output
    }

    @JavascriptInterface
    fun readFile(path: String, requireRoot: Boolean): String {
        val safePath = path.replace("'", "'\\''")
        return exec("cat '$safePath'", requireRoot)
    }

    @JavascriptInterface
    fun writeFile(path: String, content: String, requireRoot: Boolean): String {
        val safePath = path.replace("'", "'\\''")
        val safeContent = content.replace("'", "'\\''")
        return exec("printf '%s' '$safeContent' > '$safePath'", requireRoot)
    }

    @JavascriptInterface
    fun getProp(key: String): String {
        val safeKey = key.replace("'", "'\\''")
        return exec("getprop '$safeKey'", false)
    }

    @JavascriptInterface
    fun setProp(key: String, value: String): String {
        val safeKey = key.replace("'", "'\\''")
        val safeVal = value.replace("'", "'\\''")
        return exec("resetprop '$safeKey' '$safeVal'", true)
    }

    @JavascriptInterface
    fun listModules(): String = exec("ls -1 /data/adb/modules 2>/dev/null", true)

    @JavascriptInterface
    fun applyUiOverride(json: String): Boolean {
        if (!plugin.manifest.hasPermission(me.weishu.kernelsu.data.plugin.PluginPermission.THEME_WRITE)) {
            return false
        }
        return runCatching {
            val parsed = me.weishu.kernelsu.data.plugin.PluginJson.decodeFromString(
                me.weishu.kernelsu.data.plugin.PluginUiOverride.serializer(),
                json,
            ).copy(ownerPluginId = plugin.id)
            XenonPluginStore.setUiOverride(parsed, appContext)
            true
        }.getOrDefault(false)
    }

    @JavascriptInterface
    fun resetUiOverride(): Boolean {
        XenonPluginStore.clearUiOverride(appContext)
        return true
    }

    @JavascriptInterface
    fun toast(message: String) {
        mainHandler.post {
            Toast.makeText(appContext, message.take(120), Toast.LENGTH_SHORT).show()
        }
    }

    @JavascriptInterface
    fun getPluginId(): String = plugin.id
}

private fun Color.toCssHex(): String {
    val rgb = toArgb() and 0xFFFFFF
    return "#%06x".format(rgb)
}
