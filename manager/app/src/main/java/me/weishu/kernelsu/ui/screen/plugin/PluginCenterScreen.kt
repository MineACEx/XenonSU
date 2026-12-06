package me.weishu.kernelsu.ui.screen.plugin

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Web
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.DividerDefaults
import io.github.suqi8.coui.kmp.basic.FloatingActionButton
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.ScrollBehavior
import io.github.suqi8.coui.kmp.basic.Switch
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Add
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.icon.extended.Download
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.plugin.InstalledXenonPlugin
import me.weishu.kernelsu.data.plugin.PluginCapability
import me.weishu.kernelsu.data.plugin.PluginZipInspection
import me.weishu.kernelsu.data.plugin.XenonPluginExecutor
import me.weishu.kernelsu.data.plugin.XenonPluginStore
import me.weishu.kernelsu.ui.component.coui.CardRowDivider
import me.weishu.kernelsu.ui.component.miuix.SearchBarInline
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.navigation3.Route
import me.weishu.kernelsu.ui.theme.LocalEnableBlur
import me.weishu.kernelsu.ui.util.BlurredBar
import me.weishu.kernelsu.ui.util.LocalCustomBgActive
import me.weishu.kernelsu.ui.util.RepoTranslationStore
import me.weishu.kernelsu.ui.util.glassCardColors
import me.weishu.kernelsu.ui.util.glassCardModifier
import me.weishu.kernelsu.ui.util.pageContainerColor
import me.weishu.kernelsu.ui.util.rememberBlurBackdrop

/**
 * Standalone Plugin Center page (pushed from Settings).
 * Layout mirrors ModuleCoui: top-right Download icon opens dedicated PluginStoreScreen,
 * bottom-right FAB imports local .zip plugins.
 */
@Composable
fun PluginCenterScreen() {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var query by remember { mutableStateOf("") }
    var pendingInspection by remember { mutableStateOf<PluginZipInspection?>(null) }

    val zipPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val staged = XenonPluginStore.copyUriToCache(context, uri)
                val inspected = staged.mapCatching { XenonPluginStore.inspectZipFile(it).getOrThrow() }
                withContext(Dispatchers.Main) {
                    inspected.onSuccess { pendingInspection = it }
                        .onFailure { err ->
                            Toast.makeText(context, err.message ?: "Invalid plugin ZIP", Toast.LENGTH_LONG).show()
                        }
                }
            }
        }
    }

    val scrollBehavior = COUIScrollBehavior()
    val enableBlur = LocalEnableBlur.current
    val backdrop = rememberBlurBackdrop(enableBlur)
    val blurActive = backdrop != null
    val customBgActive = LocalCustomBgActive.current
    val barColor = if (blurActive || customBgActive) Color.Transparent else colorScheme.surface

    Scaffold(
        containerColor = pageContainerColor(),
        topBar = {
            BlurredBar(backdrop = backdrop, scrollBehavior = scrollBehavior) {
                TopAppBar(
                    color = barColor,
                    title = stringResource(R.string.plugin_center_title),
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
                        IconButton(onClick = { navigator.push(Route.PluginStore) }) {
                            Icon(
                                imageVector = COUIIcons.Download,
                                contentDescription = stringResource(R.string.plugin_tab_store),
                                tint = colorScheme.labelPrimary,
                            )
                        }
                        IconButton(onClick = { XenonPluginStore.reload(context) }) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = colorScheme.labelPrimary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    },
                    bottomContent = {
                        SearchBarInline(query, { query = it }, searchBarTopPadding = 4.dp)
                    },
                    scrollBehavior = scrollBehavior,
                    showDivider = false,
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                modifier = Modifier.padding(bottom = 16.dp, end = 4.dp),
                onClick = { zipPicker.launch(arrayOf("application/zip", "*/*")) },
            ) {
                Icon(
                    imageVector = COUIIcons.Add,
                    contentDescription = stringResource(R.string.plugin_import_zip),
                    tint = colorScheme.labelOnColor,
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

        InstalledPluginsListContent(
            query = query,
            contentPadding = PaddingValues(
                start = 12.dp,
                end = 12.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = navBottom + 88.dp,
            ),
            scrollBehavior = scrollBehavior,
            onRequestImportZip = { zipPicker.launch(arrayOf("application/zip", "*/*")) },
            modifier = contentMod,
        )
    }

    PluginInstallConfirmDialog(
        inspection = pendingInspection,
        onDismiss = { pendingInspection = null },
        onOpenAiAudit = {
            pendingInspection = null
            navigator.push(Route.LabZipAudit)
        },
        onInstalled = { pendingInspection = null },
    )
}

/**
 * Reusable Installed Plugins list used both in standalone PluginCenterScreen
 * and inside the Extensions page ("管理器插件" tab) with per-card AI translation & One-Tap Restore.
 */
@Composable
fun InstalledPluginsListContent(
    query: String,
    contentPadding: PaddingValues,
    scrollBehavior: ScrollBehavior,
    onRequestImportZip: () -> Unit,
    modifier: Modifier = Modifier,
    listState: androidx.compose.foundation.lazy.LazyListState = androidx.compose.foundation.lazy.rememberLazyListState(),
    sortActionFirst: Boolean = false,
    sortEnabledFirst: Boolean = true,
    headerItem: (@Composable () -> Unit)? = null,
) {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        XenonPluginStore.ensureInitialized(context)
    }

    val installed by XenonPluginStore.pluginsFlow.collectAsStateWithLifecycle()
    val visible = remember(installed, query, sortActionFirst, sortEnabledFirst) {
        val q = query.trim()
        val filtered = if (q.isEmpty()) installed else installed.filter {
            it.manifest.name.contains(q, ignoreCase = true) ||
                it.manifest.description.contains(q, ignoreCase = true) ||
                it.id.contains(q, ignoreCase = true)
        }
        filtered.sortedWith(
            Comparator { a, b ->
                if (sortActionFirst) {
                    val aHas = a.manifest.quickActions.isNotEmpty() || a.manifest.couiPage != null || a.manifest.webui != null
                    val bHas = b.manifest.quickActions.isNotEmpty() || b.manifest.couiPage != null || b.manifest.webui != null
                    if (aHas != bHas) return@Comparator if (aHas) -1 else 1
                }
                if (sortEnabledFirst && a.enabled != b.enabled) {
                    return@Comparator if (a.enabled) -1 else 1
                }
                a.manifest.name.compareTo(b.manifest.name, ignoreCase = true)
            }
        )
    }

    var quickActionPlugin by remember { mutableStateOf<InstalledXenonPlugin?>(null) }
    var actionOutput by remember { mutableStateOf<Pair<String, String>?>(null) }
    var confirmUninstall by remember { mutableStateOf<InstalledXenonPlugin?>(null) }

    var translations by remember { mutableStateOf(emptyMap<String, PluginTranslationState>()) }
    val translationJobs = remember { mutableMapOf<String, Job>() }

    val toggleTranslation: (String, String) -> Unit = { key, source ->
        val current = translations[key]
        when {
            current?.running == true -> {
                translationJobs.remove(key)?.cancel()
                translations = translations - key
            }
            current?.text != null -> {
                translations = translations + (key to PluginTranslationState(text = null))
            }
            else -> {
                translations = translations + (key to PluginTranslationState(running = true))
                translationJobs[key] = scope.launch {
                    RepoTranslationStore.translate(key, source)
                        .onSuccess { translated ->
                            translations = translations + (key to PluginTranslationState(text = translated))
                        }
                        .onFailure {
                            translations = translations - key
                        }
                    translationJobs.remove(key)
                }
            }
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .scrollEndHaptic()
            .overScrollVertical()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (headerItem != null) {
            item(key = "ext_tab_header") {
                headerItem()
            }
        }
        if (visible.isEmpty()) {
            item(key = "empty_installed") {
                Box(
                    modifier = Modifier
                        .fillParentMaxHeight(0.75f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.plugin_empty_title),
                        color = Color.Gray,
                    )
                }
            }
        } else {
            items(visible, key = { it.id }) { plugin ->
                val tKey = "plugin_installed_${plugin.id}"
                val tState = translations[tKey]
                InstalledPluginCard(
                    plugin = plugin,
                    translatedDescription = tState?.text,
                    translating = tState?.running == true,
                    onToggleTranslate = {
                        if (plugin.manifest.description.isNotBlank()) {
                            toggleTranslation(tKey, plugin.manifest.description)
                        }
                    },
                    onToggleEnabled = { XenonPluginStore.setEnabled(plugin.id, it, context) },
                    onTogglePin = { XenonPluginStore.setPinnedToHome(plugin.id, !plugin.pinnedToHome, context) },
                    onOpenCouiPage = { navigator.push(Route.PluginCouiPage(plugin.id)) },
                    onOpenWebUi = { navigator.push(Route.PluginWebUi(plugin.id)) },
                    onApplyStealth = {
                        scope.launch {
                            val res = XenonPluginExecutor.applyStealthPreset(plugin)
                            val msg = res.error
                                ?: context.getString(R.string.plugin_stealth_applied, res.addedPaths)
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        }
                    },
                    onApplyTheme = {
                        val res = XenonPluginExecutor.applyThemePack(plugin)
                        val msg = res.fold(
                            onSuccess = { context.getString(R.string.plugin_theme_applied, it) },
                            onFailure = { it.message ?: "Failed" },
                        )
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    },
                    onOpenQuickActions = { quickActionPlugin = plugin },
                    onRestore = {
                        scope.launch {
                            val summary = XenonPluginExecutor.restorePlugin(plugin)
                            Toast.makeText(context, summary, Toast.LENGTH_LONG).show()
                        }
                    },
                    onUninstall = { confirmUninstall = plugin },
                )
            }
        }
    }

    // Quick Actions Dialog
    val qaPlugin = quickActionPlugin
    OverlayDialog(
        show = qaPlugin != null,
        title = qaPlugin?.manifest?.name ?: "",
        onDismissRequest = { quickActionPlugin = null },
        insideMargin = DpSize(24.dp, 24.dp),
    ) {
        if (qaPlugin != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            ) {
                qaPlugin.manifest.quickActions.forEachIndexed { idx, act ->
                    if (idx > 0) CardRowDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                quickActionPlugin = null
                                scope.launch {
                                    val res = XenonPluginExecutor.runCommand(qaPlugin, act.command, act.requireRoot)
                                    val body = res.deniedReason ?: res.output.ifBlank {
                                        if (res.isSuccess) "Done (exit 0)" else "Exit ${res.exitCode}"
                                    }
                                    actionOutput = act.title to body
                                }
                            }
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = act.title,
                                style = COUITheme.textStyles.bodyM,
                                fontWeight = FontWeight.Medium,
                                color = colorScheme.labelPrimary,
                            )
                            if (act.summary.isNotBlank()) {
                                Text(
                                    text = act.summary,
                                    style = COUITheme.textStyles.bodyS,
                                    color = colorScheme.labelSecondary,
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = colorScheme.primary,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                TextButton(
                    text = stringResource(android.R.string.cancel),
                    onClick = { quickActionPlugin = null },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    // Command Output Dialog
    val outPair = actionOutput
    OverlayDialog(
        show = outPair != null,
        title = outPair?.first ?: "",
        onDismissRequest = { actionOutput = null },
        insideMargin = DpSize(24.dp, 24.dp),
    ) {
        if (outPair != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            ) {
                Text(
                    text = outPair.second,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    color = colorScheme.labelPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                        .verticalScroll(rememberScrollState()),
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { actionOutput = null },
                    colors = ButtonDefaults.buttonColorsPrimary(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.confirm))
                }
            }
        }
    }

    // Uninstall + Auto Restore Confirm Dialog
    val toRemove = confirmUninstall
    OverlayDialog(
        show = toRemove != null,
        title = stringResource(R.string.plugin_uninstall_title),
        onDismissRequest = { confirmUninstall = null },
        insideMargin = DpSize(24.dp, 24.dp),
    ) {
        if (toRemove != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            ) {
                Text(
                    text = stringResource(R.string.plugin_uninstall_body_restore, toRemove.manifest.name),
                    style = COUITheme.textStyles.bodyS,
                    color = colorScheme.labelSecondary,
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TextButton(
                        text = stringResource(android.R.string.cancel),
                        onClick = { confirmUninstall = null },
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        text = stringResource(R.string.confirm),
                        onClick = {
                            val target = toRemove
                            confirmUninstall = null
                            scope.launch {
                                val summary = XenonPluginExecutor.uninstallPluginWithRestore(target)
                                Toast.makeText(context, summary, Toast.LENGTH_LONG).show()
                            }
                        },
                        colors = ButtonDefaults.textButtonColorsPrimary(),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun InstalledPluginCard(
    plugin: InstalledXenonPlugin,
    translatedDescription: String?,
    translating: Boolean,
    onToggleTranslate: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onTogglePin: () -> Unit,
    onOpenCouiPage: () -> Unit,
    onOpenWebUi: () -> Unit,
    onApplyStealth: () -> Unit,
    onApplyTheme: () -> Unit,
    onOpenQuickActions: () -> Unit,
    onRestore: () -> Unit,
    onUninstall: () -> Unit,
) {
    val mf = plugin.manifest
    val actionIconTint = colorScheme.labelPrimary
    val versionLabel = stringResource(id = R.string.module_version)
    val authorLabel = stringResource(id = R.string.module_author)

    // Matches ModuleItem in ModuleCoui.kt: zero insideMargin, 16dp inner padding,
    // 17sp SemiBold title + 12sp version/author + Switch, 14sp description,
    // full-width COUI hairline divider, and transparent IconButton action row.
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .glassCardModifier(),
        colors = glassCardColors(),
        insideMargin = PaddingValues(0.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 4.dp),
                ) {
                    Text(
                        text = mf.name,
                        fontSize = 17.sp,
                        fontWeight = FontWeight(550),
                        color = colorScheme.labelPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "$versionLabel: ${mf.version}",
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 2.dp),
                        fontWeight = FontWeight(550),
                        color = colorScheme.labelSecondaryVariant,
                    )
                    Text(
                        text = "$authorLabel: ${mf.author.ifBlank { mf.id }}",
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 1.dp),
                        fontWeight = FontWeight(550),
                        color = colorScheme.labelSecondaryVariant,
                    )
                }
                Switch(
                    checked = plugin.enabled,
                    onCheckedChange = onToggleEnabled,
                )
            }

            val desc = translatedDescription ?: mf.description
            if (desc.isNotBlank()) {
                Text(
                    text = desc,
                    fontSize = 14.sp,
                    color = colorScheme.labelSecondaryVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                thickness = DividerDefaults.Thickness,
                color = DividerDefaults.DividerColor,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (plugin.enabled) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (PluginCapability.COUI_PAGE in mf.capabilities && mf.couiPage != null) {
                            IconButton(
                                onClick = onOpenCouiPage,
                                backgroundColor = Color.Transparent,
                                minHeight = 35.dp,
                                minWidth = 35.dp,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = stringResource(R.string.plugin_open_page),
                                    tint = actionIconTint,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        if (PluginCapability.WEBUI in mf.capabilities && mf.webui != null) {
                            IconButton(
                                onClick = onOpenWebUi,
                                backgroundColor = Color.Transparent,
                                minHeight = 35.dp,
                                minWidth = 35.dp,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Web,
                                    contentDescription = stringResource(R.string.plugin_open_webui),
                                    tint = actionIconTint,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        if (PluginCapability.HOME_WIDGET in mf.capabilities && mf.homeWidget != null) {
                            IconButton(
                                onClick = onTogglePin,
                                backgroundColor = Color.Transparent,
                                minHeight = 35.dp,
                                minWidth = 35.dp,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PushPin,
                                    contentDescription = stringResource(R.string.plugin_pin_home),
                                    tint = if (plugin.pinnedToHome) colorScheme.primary else actionIconTint,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        if (PluginCapability.STEALTH_PRESET in mf.capabilities && mf.stealthPreset != null) {
                            IconButton(
                                onClick = onApplyStealth,
                                backgroundColor = Color.Transparent,
                                minHeight = 35.dp,
                                minWidth = 35.dp,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Security,
                                    contentDescription = stringResource(R.string.plugin_apply_stealth),
                                    tint = actionIconTint,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        if (PluginCapability.THEME_PACK in mf.capabilities && mf.themePack != null) {
                            IconButton(
                                onClick = onApplyTheme,
                                backgroundColor = Color.Transparent,
                                minHeight = 35.dp,
                                minWidth = 35.dp,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = stringResource(R.string.plugin_apply_theme),
                                    tint = actionIconTint,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        if (PluginCapability.DEX_CODE in mf.capabilities && mf.dexCode != null) {
                            val dexRoute = mf.dexCode.routes.firstOrNull() ?: "main"
                            val nav = LocalNavigator.current
                            IconButton(
                                onClick = { nav.push(Route.PluginDexView(plugin.id, dexRoute)) },
                                backgroundColor = Color.Transparent,
                                minHeight = 35.dp,
                                minWidth = 35.dp,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Extension,
                                    contentDescription = "DEX",
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        if (PluginCapability.QUICK_ACTION in mf.capabilities && mf.quickActions.isNotEmpty()) {
                            IconButton(
                                onClick = onOpenQuickActions,
                                backgroundColor = Color.Transparent,
                                minHeight = 35.dp,
                                minWidth = 35.dp,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = stringResource(R.string.plugin_run_actions),
                                    tint = actionIconTint,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        if (mf.hasRestoreSupport()) {
                            IconButton(
                                onClick = onRestore,
                                backgroundColor = Color.Transparent,
                                minHeight = 35.dp,
                                minWidth = 35.dp,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RestartAlt,
                                    contentDescription = stringResource(R.string.plugin_restore_action),
                                    tint = actionIconTint,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        if (mf.description.isNotBlank()) {
                            PluginTranslateButton(
                                running = translating,
                                translated = translatedDescription != null,
                                onClick = onToggleTranslate,
                            )
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                IconButton(
                    onClick = onUninstall,
                    backgroundColor = Color.Transparent,
                    minHeight = 35.dp,
                    minWidth = 35.dp,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.plugin_uninstall_short),
                        tint = actionIconTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun CapabilityBadge(cap: PluginCapability) {
    val label = when (cap) {
        PluginCapability.HOME_WIDGET -> stringResource(R.string.plugin_cap_widget)
        PluginCapability.COUI_PAGE -> stringResource(R.string.plugin_cap_coui_page)
        PluginCapability.WEBUI -> stringResource(R.string.plugin_cap_webui)
        PluginCapability.STEALTH_PRESET -> stringResource(R.string.plugin_cap_stealth)
        PluginCapability.QUICK_ACTION -> stringResource(R.string.plugin_cap_action)
        PluginCapability.THEME_PACK -> stringResource(R.string.plugin_cap_theme)
        PluginCapability.ICON_PACK -> stringResource(R.string.plugin_cap_icon_pack)
        PluginCapability.FONT_PACK -> stringResource(R.string.plugin_cap_font_pack)
        PluginCapability.STRING_PACK -> stringResource(R.string.plugin_cap_string_pack)
        PluginCapability.UI_SLOTS -> stringResource(R.string.plugin_cap_ui_slots)
        PluginCapability.DEX_CODE -> stringResource(R.string.plugin_cap_dex_code)
        PluginCapability.AUTOMATION_HOOKS -> stringResource(R.string.plugin_cap_hooks)
    }
    val isDex = cap == PluginCapability.DEX_CODE
    val bgColor = if (isDex) colorScheme.error.copy(alpha = 0.14f) else colorScheme.primary.copy(alpha = 0.12f)
    val fgColor = if (isDex) colorScheme.error else colorScheme.primary
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = fgColor,
        )
    }
}

@Composable
private fun ActionChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    highlighted: Boolean = false,
    destructive: Boolean = false,
    onClick: () -> Unit,
) {
    val fg = when {
        destructive -> colorScheme.error
        highlighted -> colorScheme.primary
        else -> colorScheme.labelPrimary
    }
    val bg = when {
        destructive -> colorScheme.error.copy(alpha = 0.10f)
        highlighted -> colorScheme.primary.copy(alpha = 0.14f)
        else -> colorScheme.labelPrimary.copy(alpha = 0.06f)
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(15.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = fg,
        )
    }
}
