package me.weishu.kernelsu.ui.screen.plugin

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.Slider
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.preference.OverlayDropdownPreference
import io.github.suqi8.coui.kmp.preference.SwitchPreference
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic
import kotlinx.coroutines.launch
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.plugin.PluginCouiItem
import me.weishu.kernelsu.data.plugin.XenonPluginExecutor
import me.weishu.kernelsu.data.plugin.XenonPluginStore
import me.weishu.kernelsu.ui.component.coui.CardRowDivider
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.theme.LocalEnableBlur
import me.weishu.kernelsu.ui.util.BlurredBar
import me.weishu.kernelsu.ui.util.LocalCustomBgActive
import me.weishu.kernelsu.ui.util.glassCardColors
import me.weishu.kernelsu.ui.util.glassCardModifier
import me.weishu.kernelsu.ui.util.pageContainerColor
import me.weishu.kernelsu.ui.util.rememberBlurBackdrop
import kotlin.math.roundToInt

/**
 * Renders a plugin's declarative JSON `couiPage` schema using 100% native COUI components.
 */
@Composable
fun PluginCouiPageScreen(pluginId: String) {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val plugin = remember(pluginId) { XenonPluginStore.findById(pluginId, context) }
    val spec = plugin?.manifest?.couiPage

    val scrollBehavior = COUIScrollBehavior()
    val enableBlur = LocalEnableBlur.current
    val backdrop = rememberBlurBackdrop(enableBlur)
    val blurActive = backdrop != null
    val customBgActive = LocalCustomBgActive.current
    val barColor = if (blurActive || customBgActive) Color.Transparent else colorScheme.surface

    val itemValues = remember { mutableStateMapOf<String, String>() }
    var lastOutput by remember { mutableStateOf<String?>(null) }
    var refreshNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(pluginId, refreshNonce) {
        if (plugin == null || spec == null) return@LaunchedEffect
        for (section in spec.sections) {
            for (item in section.items) {
                if (item.readCommand.isNotBlank()) {
                    val res = XenonPluginExecutor.runCommand(plugin, item.readCommand, item.requireRoot)
                    itemValues[item.id] = res.deniedReason ?: res.output.ifBlank { "--" }
                }
            }
        }
    }

    Scaffold(
        containerColor = pageContainerColor(),
        topBar = {
            BlurredBar(backdrop = backdrop, scrollBehavior = scrollBehavior) {
                TopAppBar(
                    color = barColor,
                    title = spec?.title?.ifBlank { plugin?.manifest?.name ?: "" }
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
                    actions = {
                        IconButton(onClick = { refreshNonce++ }) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = colorScheme.labelPrimary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior,
                    showDivider = false,
                )
            }
        },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal),
    ) { innerPadding ->
        val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val contentMod = if (backdrop != null) {
            Modifier.fillMaxSize().layerBackdrop(backdrop)
        } else {
            Modifier.fillMaxSize()
        }

        if (plugin == null || spec == null) {
            Column(
                modifier = contentMod.padding(innerPadding).padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.plugin_not_found),
                    style = COUITheme.textStyles.bodyM,
                    color = colorScheme.labelSecondary,
                )
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = contentMod
                .scrollEndHaptic()
                .overScrollVertical()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(
                start = 12.dp,
                end = 12.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = navBottom + 28.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (spec.subtitle.isNotBlank()) {
                item(key = "subtitle") {
                    Text(
                        text = spec.subtitle,
                        style = COUITheme.textStyles.bodyS,
                        color = colorScheme.labelSecondary,
                        modifier = Modifier.padding(horizontal = 6.dp),
                    )
                }
            }

            if (!lastOutput.isNullOrBlank()) {
                item(key = "last_output") {
                    Card(
                        modifier = Modifier.fillMaxWidth().glassCardModifier(),
                        colors = glassCardColors(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = stringResource(R.string.plugin_exec_output),
                                style = COUITheme.textStyles.bodyS,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.primary,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = lastOutput.orEmpty(),
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                color = colorScheme.labelPrimary,
                            )
                        }
                    }
                }
            }

            items(spec.sections, key = { it.title + "_" + it.items.size }) { section ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (section.title.isNotBlank()) {
                        Text(
                            text = section.title,
                            style = COUITheme.textStyles.bodyS,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.labelSecondary,
                            modifier = Modifier.padding(start = 6.dp, bottom = 6.dp),
                        )
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth().glassCardModifier(),
                        colors = glassCardColors(),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            section.items.forEachIndexed { idx, item ->
                                if (idx > 0) CardRowDivider()
                                RenderDeclarativeItem(
                                    item = item,
                                    currentValue = itemValues[item.id] ?: "",
                                    onWrite = { newVal ->
                                        val cmd = item.writeCommand.replace("{{value}}", newVal)
                                        scope.launch {
                                            val res = XenonPluginExecutor.runCommand(plugin, cmd, item.requireRoot)
                                            val msg = res.deniedReason ?: res.output.ifBlank {
                                                if (res.isSuccess) "OK" else "Exit ${res.exitCode}"
                                            }
                                            lastOutput = msg
                                            if (item.readCommand.isNotBlank()) {
                                                val reread = XenonPluginExecutor.runCommand(plugin, item.readCommand, item.requireRoot)
                                                itemValues[item.id] = reread.deniedReason ?: reread.output
                                            } else {
                                                itemValues[item.id] = newVal
                                            }
                                            Toast.makeText(context, msg.take(60), Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RenderDeclarativeItem(
    item: PluginCouiItem,
    currentValue: String,
    onWrite: (String) -> Unit,
) {
    when (item.type.lowercase()) {
        "switch" -> {
            val checked = currentValue.trim().equals(item.onValue, ignoreCase = true) ||
                currentValue.trim().equals("true", ignoreCase = true)
            SwitchPreference(
                title = item.title,
                summary = item.summary.ifBlank { null },
                checked = checked,
                onCheckedChange = { next ->
                    onWrite(if (next) item.onValue else "0")
                },
            )
        }

        "slider" -> {
            val parsed = currentValue.trim().toFloatOrNull() ?: item.min.toFloat()
            var sliderVal by remember(currentValue) { mutableStateOf(parsed.coerceIn(item.min.toFloat(), item.max.toFloat())) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.title,
                        style = COUITheme.textStyles.bodyM,
                        color = colorScheme.labelPrimary,
                    )
                    Text(
                        text = "${sliderVal.roundToInt()}${item.unit}",
                        style = COUITheme.textStyles.bodyS,
                        color = colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                if (item.summary.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = item.summary,
                        style = COUITheme.textStyles.bodyS,
                        color = colorScheme.labelSecondary,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Slider(
                    value = sliderVal,
                    onValueChange = { sliderVal = it },
                    onValueChangeFinished = { onWrite(sliderVal.roundToInt().toString()) },
                    valueRange = item.min.toFloat()..item.max.toFloat(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        "dropdown" -> {
            val idx = item.options.indexOfFirst { it.equals(currentValue.trim(), ignoreCase = true) }
                .coerceAtLeast(0)
            if (item.options.isNotEmpty()) {
                OverlayDropdownPreference(
                    title = item.title,
                    summary = item.summary.ifBlank { null },
                    items = item.options,
                    selectedIndex = idx,
                    onSelectedIndexChange = { newIdx ->
                        item.options.getOrNull(newIdx)?.let(onWrite)
                    },
                )
            }
        }

        "button" -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Text(
                    text = item.title,
                    style = COUITheme.textStyles.bodyM,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.labelPrimary,
                )
                if (item.summary.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = item.summary,
                        style = COUITheme.textStyles.bodyS,
                        color = colorScheme.labelSecondary,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { onWrite("1") },
                    colors = ButtonDefaults.buttonColorsPrimary(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(item.title)
                }
            }
        }

        else -> {
            // "metric" or "text": stack vertically when the value is long/multi-line so the title
            // never gets squished into single-character vertical columns or overlaps the value.
            val displayValue = currentValue.ifBlank { "--" } + item.unit
            val isLongValue = displayValue.length > 16 || displayValue.contains('\n')
            if (isLongValue) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = item.title,
                        style = COUITheme.textStyles.bodyM,
                        color = colorScheme.labelPrimary,
                    )
                    if (item.summary.isNotBlank()) {
                        Text(
                            text = item.summary,
                            style = COUITheme.textStyles.bodyS,
                            color = colorScheme.labelSecondary,
                        )
                    }
                    Text(
                        text = displayValue,
                        style = COUITheme.textStyles.bodyS,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.primary,
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = COUITheme.textStyles.bodyM,
                            color = colorScheme.labelPrimary,
                        )
                        if (item.summary.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = item.summary,
                                style = COUITheme.textStyles.bodyS,
                                color = colorScheme.labelSecondary,
                            )
                        }
                    }
                    Text(
                        text = displayValue,
                        style = COUITheme.textStyles.bodyM,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.primary,
                    )
                }
            }
        }
    }
}
