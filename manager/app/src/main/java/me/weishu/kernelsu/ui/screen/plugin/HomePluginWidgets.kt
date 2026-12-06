package me.weishu.kernelsu.ui.screen.plugin

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import me.weishu.kernelsu.data.plugin.InstalledXenonPlugin
import me.weishu.kernelsu.data.plugin.PluginCapability
import me.weishu.kernelsu.data.plugin.XenonPluginExecutor
import me.weishu.kernelsu.data.plugin.XenonPluginStore
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.navigation3.Route
import me.weishu.kernelsu.ui.util.glassCardColors
import me.weishu.kernelsu.ui.util.glassCardModifier

/**
 * Renders pinned `HOME_WIDGET` plugins in a 2-column Bento layout on the Home dashboard.
 */
@Composable
fun HomePluginWidgetsSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        XenonPluginStore.ensureInitialized(context)
    }
    val plugins by XenonPluginStore.pluginsFlow.collectAsStateWithLifecycle()
    val pinnedWidgets = remember(plugins) {
        plugins.filter {
            it.enabled &&
                it.pinnedToHome &&
                PluginCapability.HOME_WIDGET in it.manifest.capabilities &&
                it.manifest.homeWidget != null
        }
    }
    val hasHomeSlots = LocalPluginRuntime.current.slots["home.top"].orEmpty().isNotEmpty() ||
        LocalPluginRuntime.current.slots["home.bottom"].orEmpty().isNotEmpty() ||
        me.weishu.kernelsu.data.plugin.XenonDexRuntime.getSlotViewFactories("home.top").isNotEmpty() ||
        me.weishu.kernelsu.data.plugin.XenonDexRuntime.getSlotViewFactories("home.bottom").isNotEmpty()
    if (pinnedWidgets.isEmpty() && !hasHomeSlots) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PluginSlotHost(slotId = "home.top")
        var idx = 0
        while (idx < pinnedWidgets.size) {
            val current = pinnedWidgets[idx]
            val isWide = current.manifest.homeWidget?.size.equals("wide", ignoreCase = true)
            if (isWide) {
                HomePluginWidgetCard(plugin = current, modifier = Modifier.fillMaxWidth())
                idx++
            } else {
                val next = pinnedWidgets.getOrNull(idx + 1)
                val nextIsCompact = next != null && !next.manifest.homeWidget?.size.equals("wide", ignoreCase = true)
                if (nextIsCompact && next != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        HomePluginWidgetCard(plugin = current, modifier = Modifier.weight(1f))
                        HomePluginWidgetCard(plugin = next, modifier = Modifier.weight(1f))
                    }
                    idx += 2
                } else {
                    HomePluginWidgetCard(plugin = current, modifier = Modifier.fillMaxWidth())
                    idx++
                }
            }
        }
    }
}

@Composable
private fun HomePluginWidgetCard(
    plugin: InstalledXenonPlugin,
    modifier: Modifier = Modifier,
) {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val spec = plugin.manifest.homeWidget ?: return
    var valueText by remember(plugin.id) { mutableStateOf("--") }
    var refreshNonce by remember(plugin.id) { mutableIntStateOf(0) }

    LaunchedEffect(plugin.id, spec.readCommand, spec.refreshSeconds, refreshNonce) {
        if (spec.readCommand.isBlank()) return@LaunchedEffect
        val intervalMs = (spec.refreshSeconds.coerceIn(2, 300)) * 1000L
        while (true) {
            val res = XenonPluginExecutor.runCommand(plugin, spec.readCommand, requireRoot = false)
            valueText = if (res.deniedReason != null) {
                "Denied"
            } else {
                res.output.lineSequence().firstOrNull()?.trim().orEmpty().ifBlank { "--" } + spec.unit
            }
            delay(intervalMs)
        }
    }

    val icon = when (spec.icon.lowercase()) {
        "bolt" -> Icons.Rounded.Bolt
        "battery" -> Icons.Rounded.BatteryChargingFull
        "memory" -> Icons.Rounded.Memory
        "speed" -> Icons.Rounded.Speed
        "shield" -> Icons.Rounded.Shield
        "terminal" -> Icons.Rounded.Terminal
        "wifi" -> Icons.Rounded.Wifi
        else -> Icons.Rounded.Tune
    }

    Card(
        modifier = modifier.glassCardModifier(),
        colors = glassCardColors(),
        showIndication = true,
        onClick = {
            when (spec.tapAction.lowercase()) {
                "open_page" -> if (plugin.manifest.couiPage != null) {
                    navigator.push(Route.PluginCouiPage(plugin.id))
                } else {
                    navigator.push(Route.Plugins)
                }
                "open_webui" -> if (plugin.manifest.webui != null) {
                    navigator.push(Route.PluginWebUi(plugin.id))
                } else {
                    navigator.push(Route.Plugins)
                }
                "run_command" -> if (spec.tapCommand.isNotBlank()) {
                    scope.launch {
                        val res = XenonPluginExecutor.runCommand(plugin, spec.tapCommand, requireRoot = false)
                        val msg = res.deniedReason ?: res.output.ifBlank { "Done" }
                        Toast.makeText(context, msg.take(80), Toast.LENGTH_SHORT).show()
                        refreshNonce++
                    }
                }
                else -> refreshNonce++
            }
        },
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = spec.title.ifBlank { plugin.manifest.name },
                    style = COUITheme.textStyles.bodyM,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.labelPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = valueText,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (spec.subtitle.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = spec.subtitle,
                    style = COUITheme.textStyles.bodyS,
                    color = colorScheme.labelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
