package me.weishu.kernelsu.ui.screen.plugin

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CircularProgressIndicator
import io.github.suqi8.coui.kmp.basic.DividerDefaults
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.icon.extended.FileDownloads
import io.github.suqi8.coui.kmp.icon.extended.Translate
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
import me.weishu.kernelsu.data.plugin.PluginPermission
import me.weishu.kernelsu.data.plugin.PluginStoreEntry
import me.weishu.kernelsu.data.plugin.PluginZipInspection
import me.weishu.kernelsu.data.plugin.XenonPluginExecutor
import me.weishu.kernelsu.data.plugin.XenonPluginStore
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
import java.io.File

internal data class PluginTranslationState(
    val running: Boolean = false,
    val text: String? = null,
)

/**
 * Dedicated Online Plugin Store page mirroring ModuleRepoCoui:
 * Back button, inline search, per-card AI translation toggle, compact bottom-right primary install pill.
 */
@Composable
fun PluginStoreScreen() {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        XenonPluginStore.ensureInitialized(context)
    }

    val installed by XenonPluginStore.pluginsFlow.collectAsStateWithLifecycle()
    val storeUrl by XenonPluginStore.storeUrlFlow.collectAsStateWithLifecycle()

    var query by remember { mutableStateOf("") }
    var remoteEntries by remember { mutableStateOf<List<PluginStoreEntry>>(emptyList()) }
    var storeLoading by remember { mutableStateOf(false) }
    var storeError by remember { mutableStateOf<String?>(null) }
    var pendingInspection by remember { mutableStateOf<PluginZipInspection?>(null) }
    var showStoreUrlDialog by remember { mutableStateOf(false) }

    var translations by remember { mutableStateOf(emptyMap<String, PluginTranslationState>()) }
    val translationJobs = remember { mutableMapOf<String, Job>() }

    val toggleTranslation: (String, String) -> Unit = { key, source ->
        val current = translations[key]
        when {
            current?.running == true -> {
                translationJobs.remove(key)?.cancel()
                translations = translations - key
            }
            current?.text != null || (key !in translations && RepoTranslationStore.cached(key, source) != null) -> {
                RepoTranslationStore.clear(key)
                translations = translations + (key to PluginTranslationState(text = null))
            }
            else -> {
                translations = translations + (key to PluginTranslationState(running = true))
                translationJobs[key] = scope.launch {
                    RepoTranslationStore.translate(key, source)
                        .onSuccess { translated ->
                            translations = translations + (key to PluginTranslationState(text = translated))
                        }
                        .onFailure { err ->
                            translations = translations - key
                            Toast.makeText(
                                context,
                                err.message ?: "Translation failed",
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                    translationJobs.remove(key)
                }
            }
        }
    }

    val refreshStore: () -> Unit = {
        scope.launch {
            storeLoading = true
            storeError = null
            XenonPluginExecutor.fetchStoreIndex(storeUrl)
                .onSuccess { idx -> remoteEntries = idx.plugins }
                .onFailure { err -> storeError = err.message ?: "Failed to load store index" }
            storeLoading = false
        }
    }

    LaunchedEffect(storeUrl) {
        refreshStore()
    }

    val installEntry: (PluginStoreEntry) -> Unit = { entry ->
        scope.launch(Dispatchers.IO) {
            val zipRes = if (!entry.builtInDemoId.isNullOrBlank()) {
                XenonPluginStore.materializeBuiltInDemoZip(entry.builtInDemoId, context)
            } else if (entry.downloadUrl.isNotBlank()) {
                val dest = File(context.cacheDir, "plugin_staging/${entry.id}.zip").apply {
                    parentFile?.mkdirs()
                }
                XenonPluginExecutor.downloadZipToFile(entry.downloadUrl, dest)
            } else {
                Result.failure(IllegalStateException("Missing downloadUrl"))
            }
            val inspected = zipRes.mapCatching { XenonPluginStore.inspectZipFile(it).getOrThrow() }
            withContext(Dispatchers.Main) {
                inspected.onSuccess { pendingInspection = it }
                    .onFailure { err ->
                        Toast.makeText(context, err.message ?: "Download failed", Toast.LENGTH_LONG).show()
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

    val q = query.trim()
    val demoCatalog = remember(q) {
        val all = XenonPluginStore.builtInDemoCatalog()
        if (q.isEmpty()) all else all.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.description.contains(q, ignoreCase = true) ||
                it.id.contains(q, ignoreCase = true)
        }
    }
    val filteredRemote = remember(remoteEntries, q) {
        if (q.isEmpty()) remoteEntries else remoteEntries.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.description.contains(q, ignoreCase = true) ||
                it.id.contains(q, ignoreCase = true)
        }
    }
    val installedMap = remember(installed) { installed.associateBy { it.id } }

    Scaffold(
        containerColor = pageContainerColor(),
        topBar = {
            BlurredBar(backdrop = backdrop, scrollBehavior = scrollBehavior) {
                TopAppBar(
                    color = barColor,
                    title = stringResource(R.string.plugin_tab_store),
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
                        IconButton(onClick = { showStoreUrlDialog = true }) {
                            Icon(
                                imageVector = Icons.Rounded.CloudQueue,
                                contentDescription = stringResource(R.string.plugin_store_source),
                                tint = colorScheme.labelPrimary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        IconButton(onClick = { refreshStore() }) {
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
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal),
    ) { innerPadding ->
        val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val contentMod = if (backdrop != null) {
            Modifier.fillMaxSize().layerBackdrop(backdrop)
        } else {
            Modifier.fillMaxSize()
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
            if (demoCatalog.isNotEmpty()) {
                item(key = "demo_header") {
                    Text(
                        text = stringResource(R.string.plugin_official_demos),
                        style = COUITheme.textStyles.bodyS,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.labelSecondary,
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
                items(demoCatalog, key = { "demo_${it.id}" }) { entry ->
                    val tKey = "plugin_demo_${entry.id}"
                    val tState = translations[tKey]
                    val resolvedText = if (tKey in translations) {
                        tState?.text
                    } else {
                        RepoTranslationStore.cached(tKey, entry.description)
                    }
                    StoreRepoStyleCard(
                        entry = entry,
                        isInstalled = entry.id in installedMap,
                        translatedDescription = resolvedText,
                        translating = tState?.running == true,
                        onToggleTranslate = {
                            if (entry.description.isNotBlank()) toggleTranslation(tKey, entry.description)
                        },
                        onInstall = { installEntry(entry) },
                    )
                }
            }

            item(key = "remote_header") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 6.dp, end = 6.dp, top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.plugin_remote_store),
                        style = COUITheme.textStyles.bodyS,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.labelSecondary,
                    )
                    Text(
                        text = if (storeLoading) stringResource(R.string.plugin_store_loading)
                        else "${filteredRemote.size}",
                        style = COUITheme.textStyles.bodyS,
                        color = colorScheme.labelTertiary,
                    )
                }
            }

            if (storeError != null && filteredRemote.isEmpty()) {
                item(key = "remote_error") {
                    Card(
                        modifier = Modifier.fillMaxWidth().glassCardModifier(),
                        colors = glassCardColors(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = stringResource(R.string.plugin_remote_unavailable),
                                style = COUITheme.textStyles.bodyM,
                                color = colorScheme.labelPrimary,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "$storeUrl\n${storeError.orEmpty()}",
                                style = COUITheme.textStyles.bodyS,
                                color = colorScheme.labelSecondary,
                            )
                        }
                    }
                }
            } else {
                items(filteredRemote, key = { "remote_${it.id}" }) { entry ->
                    val tKey = "plugin_remote_${entry.id}"
                    val tState = translations[tKey]
                    val resolvedText = if (tKey in translations) {
                        tState?.text
                    } else {
                        RepoTranslationStore.cached(tKey, entry.description)
                    }
                    StoreRepoStyleCard(
                        entry = entry,
                        isInstalled = entry.id in installedMap,
                        translatedDescription = resolvedText,
                        translating = tState?.running == true,
                        onToggleTranslate = {
                            if (entry.description.isNotBlank()) toggleTranslation(tKey, entry.description)
                        },
                        onInstall = { installEntry(entry) },
                    )
                }
            }
        }
    }

    PluginInstallConfirmDialog(
        inspection = pendingInspection,
        onDismiss = { pendingInspection = null },
        onOpenAiAudit = {
            pendingInspection = null
            navigator.push(Route.LabZipAudit)
        },
        onInstalled = {
            pendingInspection = null
        },
    )

    PluginStoreUrlDialog(
        show = showStoreUrlDialog,
        currentUrl = storeUrl,
        onDismiss = { showStoreUrlDialog = false },
        onSave = { next ->
            XenonPluginStore.setStoreUrl(next, context)
            showStoreUrlDialog = false
            refreshStore()
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StoreRepoStyleCard(
    entry: PluginStoreEntry,
    isInstalled: Boolean,
    translatedDescription: String?,
    translating: Boolean,
    onToggleTranslate: () -> Unit,
    onInstall: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth().glassCardModifier(),
        colors = glassCardColors(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.labelPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "v${entry.version} · ${entry.author.ifBlank { entry.id }}",
                        style = COUITheme.textStyles.bodyS,
                        color = colorScheme.labelSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (entry.description.isNotBlank()) {
                    PluginTranslateButton(
                        running = translating,
                        translated = translatedDescription != null,
                        onClick = onToggleTranslate,
                    )
                }
            }

            val body = translatedDescription ?: entry.description
            if (body.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = body,
                    style = COUITheme.textStyles.bodyS,
                    color = colorScheme.labelSecondary,
                    lineHeight = 19.sp,
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                thickness = DividerDefaults.Thickness,
                color = DividerDefaults.DividerColor,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    entry.capabilities.forEach { cap ->
                        CapabilityBadge(cap)
                    }
                }
                Spacer(Modifier.width(10.dp))
                // Compact primary pill matching ModuleRepoCoui download button
                IconButton(
                    backgroundColor = colorScheme.primary,
                    minHeight = 34.dp,
                    minWidth = 34.dp,
                    onClick = onInstall,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = COUIIcons.FileDownloads,
                            contentDescription = null,
                            tint = colorScheme.labelOnColor,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isInstalled) {
                                stringResource(R.string.plugin_reinstall)
                            } else {
                                stringResource(R.string.plugin_install_action)
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.labelOnColor,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun PluginTranslateButton(
    running: Boolean,
    translated: Boolean,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        backgroundColor = Color.Transparent,
        minHeight = 35.dp,
        minWidth = 35.dp,
    ) {
        if (running) {
            CircularProgressIndicator(progress = null, size = 18.dp, strokeWidth = 2.dp)
        } else {
            Icon(
                imageVector = COUIIcons.Translate,
                contentDescription = stringResource(R.string.module_translate),
                tint = if (translated) colorScheme.primary else colorScheme.labelPrimary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PluginInstallConfirmDialog(
    inspection: PluginZipInspection?,
    onDismiss: () -> Unit,
    onOpenAiAudit: () -> Unit,
    onInstalled: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    OverlayDialog(
        show = inspection != null,
        title = stringResource(R.string.plugin_install_confirm_title),
        onDismissRequest = onDismiss,
        insideMargin = DpSize(24.dp, 24.dp),
    ) {
        if (inspection != null) {
            val mf = inspection.manifest
            val highRisk = mf.hasHighRiskPermissions() || inspection.staticWarnings.isNotEmpty()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Text(
                        text = "${mf.name}  v${mf.version}",
                        style = COUITheme.textStyles.headlineXS,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.labelPrimary,
                    )
                    Text(
                        text = "${mf.id} · ${mf.author.ifBlank { "Unknown" }}",
                        style = COUITheme.textStyles.bodyS,
                        color = colorScheme.labelSecondary,
                    )
                    if (mf.description.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = mf.description,
                            style = COUITheme.textStyles.bodyS,
                            color = colorScheme.labelPrimary,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "SHA-256: ${inspection.sha256.take(16)}… · ${inspection.fileCount} files",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = colorScheme.labelTertiary,
                    )

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.plugin_declared_permissions),
                        style = COUITheme.textStyles.bodyS,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.labelPrimary,
                    )
                    Spacer(Modifier.height(6.dp))
                    if (mf.permissions.isEmpty()) {
                        Text(
                            text = stringResource(R.string.plugin_no_permissions),
                            style = COUITheme.textStyles.bodyS,
                            color = colorScheme.labelSecondary,
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            mf.permissions.forEach { perm ->
                                val parsed = PluginPermission.fromWire(perm)
                                val isRisk = parsed?.isHighRisk == true
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isRisk) colorScheme.error.copy(alpha = 0.14f)
                                            else colorScheme.primary.copy(alpha = 0.12f),
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Text(
                                        text = perm,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isRisk) colorScheme.error else colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }

                    if (highRisk) {
                        Spacer(Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colorScheme.error.copy(alpha = 0.10f))
                                .padding(12.dp),
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.plugin_high_risk_title),
                                    style = COUITheme.textStyles.bodyS,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.error,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (inspection.staticWarnings.isNotEmpty()) {
                                        inspection.staticWarnings.joinToString("\n")
                                    } else {
                                        stringResource(R.string.plugin_high_risk_summary)
                                    },
                                    fontSize = 12.sp,
                                    color = colorScheme.labelPrimary,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                TextButton(
                    text = stringResource(R.string.plugin_ai_audit_first),
                    onClick = onOpenAiAudit,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TextButton(
                        text = stringResource(android.R.string.cancel),
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        text = stringResource(R.string.plugin_install_action),
                        onClick = {
                            val zipFile = File(inspection.sourcePath)
                            scope.launch(Dispatchers.IO) {
                                val res = XenonPluginStore.installFromZipFile(zipFile, context)
                                withContext(Dispatchers.Main) {
                                    res.onSuccess {
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.plugin_installed_toast, it.manifest.name),
                                            Toast.LENGTH_SHORT,
                                        ).show()
                                        onInstalled()
                                    }.onFailure { err ->
                                        Toast.makeText(
                                            context,
                                            err.message ?: "Install failed",
                                            Toast.LENGTH_LONG,
                                        ).show()
                                        onDismiss()
                                    }
                                }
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
internal fun PluginStoreUrlDialog(
    show: Boolean,
    currentUrl: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    OverlayDialog(
        show = show,
        title = stringResource(R.string.plugin_store_source),
        onDismissRequest = onDismiss,
        insideMargin = DpSize(24.dp, 24.dp),
    ) {
        var input by remember(currentUrl) { mutableStateOf(currentUrl) }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        ) {
            Text(
                text = stringResource(R.string.plugin_store_source_hint),
                style = COUITheme.textStyles.bodyS,
                color = colorScheme.labelSecondary,
            )
            Spacer(Modifier.height(10.dp))
            TextField(
                value = input,
                onValueChange = { input = it },
                label = "index.json URL",
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextButton(
                    text = stringResource(android.R.string.cancel),
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    text = stringResource(R.string.confirm),
                    onClick = { onSave(input) },
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
