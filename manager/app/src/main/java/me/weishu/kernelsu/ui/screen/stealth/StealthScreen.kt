package me.weishu.kernelsu.ui.screen.stealth

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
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
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.preference.SwitchPreference
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.stealth.StealthAction
import me.weishu.kernelsu.data.stealth.StealthFlags
import me.weishu.kernelsu.data.stealth.StealthRadarEvent
import me.weishu.kernelsu.ui.component.coui.CardRowDivider
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.theme.LocalEnableBlur
import me.weishu.kernelsu.ui.util.BlurredBar
import me.weishu.kernelsu.ui.util.LocalCustomBgActive
import me.weishu.kernelsu.ui.util.glassCardColors
import me.weishu.kernelsu.ui.util.glassCardModifier
import me.weishu.kernelsu.ui.util.pageContainerColor
import me.weishu.kernelsu.ui.util.rememberBlurBackdrop
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StealthScreen() {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val viewModel = viewModel<StealthViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snap = uiState.snapshot

    val enableBlur = LocalEnableBlur.current
    val backdrop = rememberBlurBackdrop(enableBlur)
    val blurActive = backdrop != null
    val barColor = if (blurActive || LocalCustomBgActive.current) Color.Transparent else colorScheme.backgroundWithCard
    val scrollBehavior = COUIScrollBehavior()

    var showAppPicker by remember { mutableStateOf(false) }
    var showAddPathDialog by remember { mutableStateOf(false) }
    var showUnameDialog by remember { mutableStateOf(false) }

    val invalidPathText = stringResource(R.string.stealth_invalid_path)

    Scaffold(
        containerColor = pageContainerColor(),
        topBar = {
            BlurredBar(backdrop = backdrop, scrollBehavior = scrollBehavior) {
                TopAppBar(
                    color = barColor,
                    title = stringResource(R.string.stealth_title),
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
                        IconButton(onClick = { viewModel.refresh(loadApps = false) }) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.stealth_refresh),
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
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal),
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
            if (!uiState.isLoading && !snap.supported) {
                item(key = "unsupported_banner") {
                    Card(
                        modifier = Modifier.fillMaxWidth().glassCardModifier(),
                        colors = glassCardColors(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Security,
                                    contentDescription = null,
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = stringResource(R.string.stealth_kernel_required_title),
                                    style = COUITheme.textStyles.headlineXS,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.labelPrimary,
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.stealth_kernel_required_body),
                                style = COUITheme.textStyles.bodyS,
                                color = colorScheme.labelSecondary,
                            )
                        }
                    }
                }
            }

            // 1. Compact Overview Stats Card
            item(key = "stats_card") {
                Card(
                    modifier = Modifier.fillMaxWidth().glassCardModifier(),
                    colors = glassCardColors(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatPill(
                            label = stringResource(R.string.stealth_stat_apps),
                            value = snap.targetUids.size.toString(),
                            modifier = Modifier.weight(1f),
                        )
                        Box(
                            modifier = Modifier
                                .width(0.5.dp)
                                .height(26.dp)
                                .background(colorScheme.divider),
                        )
                        StatPill(
                            label = stringResource(R.string.stealth_stat_paths),
                            value = snap.customPaths.size.toString(),
                            modifier = Modifier.weight(1f),
                        )
                        Box(
                            modifier = Modifier
                                .width(0.5.dp)
                                .height(26.dp)
                                .background(colorScheme.divider),
                        )
                        StatPill(
                            label = stringResource(R.string.stealth_stat_blocked),
                            value = snap.totalBlocked.toString(),
                            highlight = snap.totalBlocked > 0,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // 2. Master Switch Card
            item(key = "master_card") {
                Card(
                    modifier = Modifier.fillMaxWidth().glassCardModifier(),
                    colors = glassCardColors(),
                ) {
                    SwitchPreference(
                        title = stringResource(R.string.stealth_master_switch),
                        summary = stringResource(R.string.stealth_master_summary),
                        startAction = {
                            Icon(
                                imageVector = Icons.Rounded.VisibilityOff,
                                contentDescription = null,
                                tint = colorScheme.primary,
                                modifier = Modifier.padding(end = 6.dp),
                            )
                        },
                        enabled = snap.supported,
                        checked = snap.enabled,
                        onCheckedChange = { viewModel.setEnabled(it) },
                    )
                }
            }

            // 2. Core Capabilities
            item(key = "capabilities_card") {
                Card(
                    modifier = Modifier.fillMaxWidth().glassCardModifier(),
                    colors = glassCardColors(),
                ) {
                    Column {
                        SwitchPreference(
                            title = stringResource(R.string.stealth_builtin_paths_title),
                            summary = stringResource(R.string.stealth_builtin_paths_summary),
                            startAction = {
                                Icon(
                                    imageVector = Icons.Rounded.FolderOff,
                                    contentDescription = null,
                                    tint = colorScheme.labelPrimary,
                                    modifier = Modifier.padding(end = 6.dp),
                                )
                            },
                            enabled = snap.supported,
                            checked = (snap.flags and StealthFlags.BUILTIN_PATHS) != 0,
                            onCheckedChange = { viewModel.setFlag(StealthFlags.BUILTIN_PATHS, it) },
                        )
                        CardRowDivider()
                        SwitchPreference(
                            title = stringResource(R.string.stealth_hide_manager_title),
                            summary = stringResource(R.string.stealth_hide_manager_summary),
                            startAction = {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = colorScheme.labelPrimary,
                                    modifier = Modifier.padding(end = 6.dp),
                                )
                            },
                            enabled = snap.supported,
                            checked = (snap.flags and StealthFlags.HIDE_MANAGER) != 0,
                            onCheckedChange = { viewModel.setFlag(StealthFlags.HIDE_MANAGER, it) },
                        )
                        CardRowDivider()
                        SwitchPreference(
                            title = stringResource(R.string.stealth_prop_shadow_title),
                            summary = stringResource(R.string.stealth_prop_shadow_summary),
                            startAction = {
                                Icon(
                                    imageVector = Icons.Rounded.Badge,
                                    contentDescription = null,
                                    tint = colorScheme.labelPrimary,
                                    modifier = Modifier.padding(end = 6.dp),
                                )
                            },
                            enabled = snap.supported,
                            checked = (snap.flags and StealthFlags.PROP_SHADOW) != 0,
                            onCheckedChange = { viewModel.setFlag(StealthFlags.PROP_SHADOW, it) },
                        )
                        CardRowDivider()
                        SwitchPreference(
                            title = stringResource(R.string.stealth_statfs_title),
                            summary = stringResource(R.string.stealth_statfs_summary),
                            startAction = {
                                Icon(
                                    imageVector = Icons.Rounded.Storage,
                                    contentDescription = null,
                                    tint = colorScheme.labelPrimary,
                                    modifier = Modifier.padding(end = 6.dp),
                                )
                            },
                            enabled = snap.supported,
                            checked = (snap.flags and StealthFlags.STATFS_SPOOF) != 0,
                            onCheckedChange = { viewModel.setFlag(StealthFlags.STATFS_SPOOF, it) },
                        )
                        CardRowDivider()
                        SwitchPreference(
                            title = stringResource(R.string.stealth_socket_title),
                            summary = stringResource(R.string.stealth_socket_summary),
                            startAction = {
                                Icon(
                                    imageVector = Icons.Rounded.Hub,
                                    contentDescription = null,
                                    tint = colorScheme.labelPrimary,
                                    modifier = Modifier.padding(end = 6.dp),
                                )
                            },
                            enabled = snap.supported,
                            checked = (snap.flags and StealthFlags.SOCKET_HIDE) != 0,
                            onCheckedChange = { viewModel.setFlag(StealthFlags.SOCKET_HIDE, it) },
                        )
                        CardRowDivider()
                        ArrowPreference(
                            title = stringResource(R.string.stealth_uname_title),
                            summary = if (snap.unameRelease.isNotEmpty() && (snap.flags and StealthFlags.UNAME_SPOOF) != 0) {
                                snap.unameRelease
                            } else {
                                stringResource(R.string.stealth_uname_summary_off)
                            },
                            startAction = {
                                Icon(
                                    imageVector = Icons.Rounded.Memory,
                                    contentDescription = null,
                                    tint = colorScheme.labelPrimary,
                                    modifier = Modifier.padding(end = 6.dp),
                                )
                            },
                            enabled = snap.supported,
                            onClick = { showUnameDialog = true },
                        )
                        CardRowDivider()
                        SwitchPreference(
                            title = stringResource(R.string.stealth_radar_switch_title),
                            summary = stringResource(R.string.stealth_radar_switch_summary),
                            startAction = {
                                Icon(
                                    imageVector = Icons.Rounded.Radar,
                                    contentDescription = null,
                                    tint = colorScheme.labelPrimary,
                                    modifier = Modifier.padding(end = 6.dp),
                                )
                            },
                            enabled = snap.supported,
                            checked = (snap.flags and StealthFlags.RADAR) != 0,
                            onCheckedChange = { viewModel.setFlag(StealthFlags.RADAR, it) },
                        )
                    }
                }
            }

            // 3. Protected Apps (per-UID targeting)
            item(key = "target_apps_card") {
                Card(
                    modifier = Modifier.fillMaxWidth().glassCardModifier(),
                    colors = glassCardColors(),
                ) {
                    Column {
                        ArrowPreference(
                            title = stringResource(R.string.stealth_target_apps_title),
                            summary = stringResource(R.string.stealth_target_apps_summary, snap.targetUids.size),
                            startAction = {
                                Icon(
                                    imageVector = Icons.Rounded.Apps,
                                    contentDescription = null,
                                    tint = colorScheme.labelPrimary,
                                    modifier = Modifier.padding(end = 6.dp),
                                )
                            },
                            enabled = snap.supported,
                            onClick = { showAppPicker = true },
                        )
                        if (snap.targetUids.isNotEmpty()) {
                            CardRowDivider()
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                                snap.targetUids.forEachIndexed { idx, uid ->
                                    val app = uiState.uidToApp[uid]
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = app?.label ?: "UID $uid",
                                                style = COUITheme.textStyles.bodyM,
                                                color = colorScheme.labelPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "${app?.packageName ?: "uid:$uid"} · UID $uid",
                                                style = COUITheme.textStyles.bodyS,
                                                color = colorScheme.labelSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        IconButton(onClick = { viewModel.toggleTargetUid(uid, add = false) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = stringResource(R.string.stealth_remove),
                                                tint = colorScheme.labelSecondary,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                    if (idx != snap.targetUids.lastIndex) {
                                        CardRowDivider()
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Custom Hidden Path Prefixes
            item(key = "custom_paths_card") {
                Card(
                    modifier = Modifier.fillMaxWidth().glassCardModifier(),
                    colors = glassCardColors(),
                ) {
                    Column {
                        ArrowPreference(
                            title = stringResource(R.string.stealth_custom_paths_title),
                            summary = stringResource(R.string.stealth_custom_paths_summary),
                            startAction = {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = colorScheme.labelPrimary,
                                    modifier = Modifier.padding(end = 6.dp),
                                )
                            },
                            enabled = snap.supported,
                            onClick = { showAddPathDialog = true },
                        )
                        if (snap.customPaths.isNotEmpty()) {
                            CardRowDivider()
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                                snap.customPaths.forEachIndexed { idx, path ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = path,
                                            style = COUITheme.textStyles.bodyS.copy(fontFamily = FontFamily.Monospace),
                                            color = colorScheme.labelPrimary,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        IconButton(onClick = { viewModel.removeCustomPath(path) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = stringResource(R.string.stealth_remove),
                                                tint = colorScheme.labelSecondary,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                    if (idx != snap.customPaths.lastIndex) {
                                        CardRowDivider()
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Real-time Anti-Detection Probe Radar
            item(key = "radar_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.stealth_radar_section_title),
                        style = COUITheme.textStyles.headlineXS,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.labelPrimary,
                    )
                    if (snap.radarEvents.isNotEmpty() || snap.totalBlocked > 0) {
                        Text(
                            text = stringResource(R.string.stealth_radar_clear),
                            style = COUITheme.textStyles.bodyS,
                            color = colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { viewModel.clearRadar() }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            if (snap.radarEvents.isEmpty()) {
                item(key = "radar_empty") {
                    Card(
                        modifier = Modifier.fillMaxWidth().glassCardModifier(),
                        colors = glassCardColors(),
                    ) {
                        Text(
                            text = stringResource(R.string.stealth_radar_empty),
                            style = COUITheme.textStyles.bodyS,
                            color = colorScheme.labelSecondary,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            } else {
                items(items = snap.radarEvents, key = { it.seq }) { event ->
                    RadarEventCard(
                        event = event,
                        appLabel = uiState.uidToApp[event.uid]?.label,
                    )
                }
            }
        }
    }

    // Dialog 1: App Picker
    OverlayDialog(
        show = showAppPicker,
        title = stringResource(R.string.stealth_target_apps_title),
        onDismissRequest = { showAppPicker = false },
        insideMargin = DpSize(0.dp, 24.dp),
    ) {
        var query by remember { mutableStateOf("") }
        val filtered = remember(uiState.installedApps, query) {
            val q = query.trim()
            if (q.isEmpty()) uiState.installedApps
            else uiState.installedApps.filter {
                it.label.contains(q, ignoreCase = true) ||
                    it.packageName.contains(q, ignoreCase = true) ||
                    it.uid.toString().contains(q)
            }
        }
        val selectedSet = remember(snap.targetUids) { snap.targetUids.toSet() }

        Column(modifier = Modifier.fillMaxWidth()) {
            TextField(
                value = query,
                onValueChange = { query = it },
                label = stringResource(R.string.stealth_search_apps),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
            )
            Spacer(Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 340.dp),
            ) {
                items(items = filtered, key = { it.uid }) { app ->
                    val checked = app.uid in selectedSet
                    SwitchPreference(
                        title = app.label,
                        summary = "${app.packageName} · UID ${app.uid}",
                        insideMargin = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                        checked = checked,
                        onCheckedChange = { isChecked ->
                            viewModel.toggleTargetUid(app.uid, add = isChecked)
                        },
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { showAppPicker = false },
                colors = ButtonDefaults.buttonColorsPrimary(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            ) {
                Text(stringResource(R.string.confirm))
            }
        }
    }

    // Dialog 2: Add Custom Hidden Path
    OverlayDialog(
        show = showAddPathDialog,
        title = stringResource(R.string.stealth_add_path_title),
        onDismissRequest = { showAddPathDialog = false },
        insideMargin = DpSize(24.dp, 24.dp),
    ) {
        var input by remember { mutableStateOf("") }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        ) {
            Text(
                text = stringResource(R.string.stealth_add_path_hint),
                style = COUITheme.textStyles.bodyS,
                color = colorScheme.labelSecondary,
            )
            Spacer(Modifier.height(10.dp))
            TextField(
                value = input,
                onValueChange = { input = it },
                label = "/data/local/tmp/example",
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
                    onClick = { showAddPathDialog = false },
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    text = stringResource(R.string.confirm),
                    onClick = {
                        viewModel.addCustomPath(input) {
                            Toast.makeText(context, invalidPathText, Toast.LENGTH_SHORT).show()
                        }
                        showAddPathDialog = false
                    },
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    // Dialog 3: Uname Release Spoof
    OverlayDialog(
        show = showUnameDialog,
        title = stringResource(R.string.stealth_uname_title),
        onDismissRequest = { showUnameDialog = false },
        insideMargin = DpSize(24.dp, 24.dp),
    ) {
        var input by remember(snap.unameRelease) { mutableStateOf(snap.unameRelease) }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        ) {
            Text(
                text = stringResource(R.string.stealth_uname_dialog_hint),
                style = COUITheme.textStyles.bodyS,
                color = colorScheme.labelSecondary,
            )
            Spacer(Modifier.height(10.dp))
            TextField(
                value = input,
                onValueChange = { input = it },
                label = "6.6.30-android15-8-g12345678",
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
                    onClick = { showUnameDialog = false },
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    text = stringResource(R.string.confirm),
                    onClick = {
                        viewModel.setUnameRelease(input)
                        showUnameDialog = false
                    },
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun StatPill(
    label: String,
    value: String,
    highlight: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = if (highlight) colorScheme.primary else colorScheme.labelPrimary,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = COUITheme.textStyles.bodyS,
            color = colorScheme.labelSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun RadarEventCard(
    event: StealthRadarEvent,
    appLabel: String?,
) {
    val timeText = remember(event.timestampNs) {
        val ms = event.timestampNs / 1_000_000L
        if (ms > 0L) SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(ms)) else "--:--:--"
    }
    val badgeText = when (event.action) {
        StealthAction.UNAME_SPOOFED -> stringResource(R.string.stealth_radar_badge_uname)
        StealthAction.STATFS_SPOOFED -> stringResource(R.string.stealth_radar_badge_statfs)
        StealthAction.SOCKET_BLOCKED -> stringResource(R.string.stealth_radar_badge_socket)
        StealthAction.MANAGER_BLOCKED -> stringResource(R.string.stealth_radar_badge_manager)
        StealthAction.PROP_SHADOWED -> stringResource(R.string.stealth_radar_badge_prop)
        else -> stringResource(R.string.stealth_radar_badge_enoent)
    }

    Card(
        modifier = Modifier.fillMaxWidth().glassCardModifier(),
        colors = glassCardColors(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${appLabel ?: "UID ${event.uid}"} (${event.comm})",
                    style = COUITheme.textStyles.bodyM,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.labelPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(colorScheme.primary.copy(alpha = 0.14f))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.primary,
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = event.path.ifEmpty { "(uname)" },
                style = COUITheme.textStyles.bodyS.copy(fontFamily = FontFamily.Monospace),
                color = colorScheme.labelPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "$timeText · ${event.syscallName} · UID ${event.uid} · PID ${event.pid}",
                style = COUITheme.textStyles.bodyS,
                color = colorScheme.labelSecondary,
            )
        }
    }
}
