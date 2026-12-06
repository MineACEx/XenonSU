package me.weishu.kernelsu.ui.screen.plugin

import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.TagView
import io.github.suqi8.coui.kmp.basic.TagViewDefaults
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.squircle.SquircleShape
import io.github.suqi8.coui.kmp.theme.COUIRoundCorner
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.data.plugin.InstalledXenonPlugin
import me.weishu.kernelsu.data.plugin.PluginUiSlotSpec
import me.weishu.kernelsu.data.plugin.XenonDexRuntime
import me.weishu.kernelsu.data.plugin.XenonPluginExecutor
import me.weishu.kernelsu.data.plugin.XenonPluginStore
import me.weishu.kernelsu.ksuApp
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.navigation3.Route
import me.weishu.kernelsu.ui.util.glassCardColors
import me.weishu.kernelsu.ui.util.glassCardModifier
import java.io.File

@Immutable
data class ResolvedPluginIcon(
    val bitmap: ImageBitmap,
    val tintable: Boolean,
)

@Immutable
data class PluginRuntimeSnapshot(
    val icons: Map<String, ResolvedPluginIcon> = emptyMap(),
    val strings: Map<String, String> = emptyMap(),
    val fontFamily: FontFamily? = null,
    val slots: Map<String, List<Pair<InstalledXenonPlugin, PluginUiSlotSpec>>> = emptyMap(),
)

val LocalPluginRuntime = compositionLocalOf { PluginRuntimeSnapshot() }

/**
 * Builds the live [PluginRuntimeSnapshot] from enabled declarative plugins + loaded DEX plugins.
 */
fun buildPluginRuntimeSnapshot(plugins: List<InstalledXenonPlugin>): PluginRuntimeSnapshot {
    val enabled = plugins.filter { it.enabled }
    val icons = mutableMapOf<String, ResolvedPluginIcon>()
    val strings = mutableMapOf<String, String>()
    var fontFamily: FontFamily? = null
    val slots = mutableMapOf<String, MutableList<Pair<InstalledXenonPlugin, PluginUiSlotSpec>>>()

    for (plugin in enabled) {
        plugin.manifest.iconPack?.let { pack ->
            for ((slotId, relPath) in pack.icons) {
                val file = File(plugin.installDirPath, relPath)
                if (file.exists() && file.isFile) {
                    runCatching {
                        BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()?.let { img ->
                            icons[slotId] = ResolvedPluginIcon(img, pack.tintable)
                        }
                    }
                }
            }
        }
        plugin.manifest.stringPack?.let { pack ->
            strings.putAll(pack.overrides)
        }
        if (fontFamily == null) {
            plugin.manifest.fontPack?.fontPath?.takeIf { it.isNotBlank() }?.let { relPath ->
                val fontFile = File(plugin.installDirPath, relPath)
                if (fontFile.exists() && fontFile.isFile) {
                    runCatching {
                        val tf = Typeface.createFromFile(fontFile)
                        fontFamily = FontFamily(tf)
                    }
                }
            }
        }
        for (slotSpec in plugin.manifest.uiSlots) {
            slots.getOrPut(slotSpec.slot) { mutableListOf() }.add(plugin to slotSpec)
        }
    }

    // Merge runtime overrides registered by DEX plugins (higher priority than declarative packs)
    for ((slotId, dexIcon) in XenonDexRuntime.getIconOverrides()) {
        icons[slotId] = ResolvedPluginIcon(dexIcon.bitmap.asImageBitmap(), dexIcon.tintable)
    }
    strings.putAll(XenonDexRuntime.getStringOverrides())

    return PluginRuntimeSnapshot(
        icons = icons,
        strings = strings,
        fontFamily = fontFamily,
        slots = slots,
    )
}

/**
 * Resolves a string with live plugin `STRING_PACK` / DEX overrides, falling back to Android resources.
 */
@Composable
fun pluginString(key: String, fallbackResId: Int): String {
    val overrides = LocalPluginRuntime.current.strings
    return overrides[key]?.takeIf { it.isNotBlank() } ?: stringResource(fallbackResId)
}

/**
 * Renders either the active `ICON_PACK` / DEX bitmap icon for [slotId], or the native fallback [ImageVector].
 */
@Composable
fun PluginSlotIcon(
    slotId: String,
    fallbackVector: ImageVector,
    contentDescription: String?,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val override = LocalPluginRuntime.current.icons[slotId]
    if (override != null) {
        Image(
            bitmap = override.bitmap,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Fit,
            colorFilter = if (override.tintable) ColorFilter.tint(tint) else null,
        )
    } else {
        Icon(
            imageVector = fallbackVector,
            contentDescription = contentDescription,
            tint = tint,
            modifier = modifier,
        )
    }
}

/**
 * Cross-page UI slot host (`home.top`, `home.bottom`, `superuser.top`, `extensions.top`, `settings.top`, `settings.bottom`).
 * Renders both declarative `UI_SLOTS` COUI cards and native Android Views registered by `DEX_CODE` plugins.
 */
@Composable
fun PluginSlotHost(
    slotId: String,
    modifier: Modifier = Modifier,
) {
    val runtime = LocalPluginRuntime.current
    val dexVersion by XenonDexRuntime.runtimeVersion.collectAsStateWithLifecycle()
    val declarativeItems = runtime.slots[slotId].orEmpty()
    val dexFactories = remember(slotId, dexVersion) { XenonDexRuntime.getSlotViewFactories(slotId) }

    if (declarativeItems.isEmpty() && dexFactories.isEmpty()) return

    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        for ((plugin, spec) in declarativeItems) {
            var dynamicSubtitle by remember(plugin.id, spec.slot, spec.readCommand) {
                mutableStateOf(spec.subtitle)
            }
            LaunchedEffect(plugin.id, spec.readCommand) {
                if (spec.readCommand.isNotBlank()) {
                    val res = XenonPluginExecutor.runCommand(plugin, spec.readCommand, spec.requireRoot)
                    if (res.isSuccess && res.output.isNotBlank()) {
                        dynamicSubtitle = res.output.lineSequence().first().trim()
                    }
                }
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassCardModifier()
                    .clickable(enabled = spec.tapAction != "none") {
                        when (spec.tapAction) {
                            "open_page" -> navigator.push(Route.PluginCouiPage(plugin.id))
                            "open_webui" -> navigator.push(Route.PluginWebUi(plugin.id))
                            "open_dex" -> navigator.push(Route.PluginDexView(plugin.id, spec.dexRoute))
                            "run_command" -> scope.launch {
                                val res = XenonPluginExecutor.runCommand(plugin, spec.tapCommand, spec.requireRoot)
                                val msg = res.deniedReason ?: res.output.ifBlank { "OK" }
                                Toast.makeText(context, msg.take(80), Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                colors = glassCardColors(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = spec.title,
                            style = COUITheme.textStyles.bodyM,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.labelPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (dynamicSubtitle.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = dynamicSubtitle,
                                fontSize = 12.sp,
                                color = colorScheme.labelSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (spec.badge.isNotBlank()) {
                        TagView(
                            text = spec.badge,
                            shape = SquircleShape(6.dp, COUIRoundCorner.UnspecifiedWeight),
                            colors = TagViewDefaults.tagViewColors(
                                containerColor = colorScheme.primary.copy(alpha = 0.14f),
                                contentColor = colorScheme.primary,
                            ),
                            textSize = 10.dp,
                            insideMargin = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }

        for ((pluginId, factory) in dexFactories) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassCardModifier(),
                colors = glassCardColors(),
            ) {
                AndroidView(
                    factory = { ctx ->
                        runCatching { factory(ctx) }.getOrElse {
                            android.widget.TextView(ctx).apply {
                                text = "DEX slot error ($pluginId): ${it.message}"
                                setPadding(24, 24, 24, 24)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/**
 * Dispatches manager lifecycle/domain events to both declarative `AUTOMATION_HOOKS` plugins
 * and loaded `DEX_CODE` plugins.
 */
object XenonPluginHooks {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun dispatch(event: String, extras: Map<String, String> = emptyMap()) {
        XenonDexRuntime.dispatchEvent(event, extras)
        val plugins = XenonPluginStore.pluginsFlow.value.filter { it.enabled }
        for (plugin in plugins) {
            val hooks = plugin.manifest.automationHooks.filter { it.event.equals(event, ignoreCase = true) }
            for (hook in hooks) {
                scope.launch {
                    if (hook.command.isNotBlank()) {
                        var cmd = hook.command
                        for ((k, v) in extras) {
                            cmd = cmd.replace("{{$k}}", v)
                        }
                        XenonPluginExecutor.runCommand(plugin, cmd, hook.requireRoot)
                    }
                    if (hook.toastMessage.isNotBlank()) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(ksuApp, hook.toastMessage, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }
}
