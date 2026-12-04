package me.weishu.kernelsu.ui.screen.backup

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Save
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import me.weishu.kernelsu.R
import io.github.suqi8.coui.kmp.basic.IconButton
import me.weishu.kernelsu.data.backup.PartitionBackupRepository
import me.weishu.kernelsu.ui.component.coui.CardRowDivider
import me.weishu.kernelsu.ui.theme.LocalEnableBlur
import me.weishu.kernelsu.ui.util.BlurredBar
import me.weishu.kernelsu.ui.util.LocalCustomBgActive
import me.weishu.kernelsu.ui.util.pageContainerColor
import me.weishu.kernelsu.ui.util.glassCardColors
import me.weishu.kernelsu.ui.util.glassCardModifier
import me.weishu.kernelsu.ui.util.rememberBlurBackdrop
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.preference.CheckboxPreference
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic

/**
 * Images boot-class partitions to /sdcard/Download.
 *
 * Read-only on purpose. Writing a partition back is a fastboot operation, and offering it from
 * inside a running system would be a one-tap way to render the device unbootable. The page
 * exists so the images can be *taken* before flashing anything by hand.
 *
 * The checkboxes pick which partitions; the A/B switch picks which slot's copy to read. On a
 * non-A/B device the switch is hidden and the plain name is used.
 */
@Composable
fun PartitionBackupScreen() {
    val navigator = me.weishu.kernelsu.ui.navigation3.LocalNavigator.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { PartitionBackupRepository() }
    val enableBlur = LocalEnableBlur.current
    val scrollBehavior = COUIScrollBehavior()
    val backdrop = rememberBlurBackdrop(enableBlur)
    val barColor = if (backdrop != null || LocalCustomBgActive.current) Color.Transparent else colorScheme.surface

    // Boot-class partitions only. `super` is 13GB on this class of device and `userdata` is the
    // whole of the user's storage: neither belongs behind a checkbox that starts a copy.
    var selected by remember { mutableStateOf(setOf("boot", "init_boot", "dtbo")) }
    var slot by remember { mutableStateOf("_a") }
    var busy by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf("") }

    fun toast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    fun run() {
        if (busy || selected.isEmpty()) return
        scope.launch {
            busy = true
            progress = ""
            val result = repo.backup(selected, slot) { name -> progress = name }
            busy = false
            progress = ""
            result
                .onSuccess { files ->
                    toast("saved " + files.size + " image(s) to Download")
                }
                .onFailure { error ->
                    toast(error.message ?: error.javaClass.simpleName)
                }
        }
    }

    Scaffold(
        containerColor = pageContainerColor(),
        topBar = {
            BlurredBar(backdrop = backdrop, scrollBehavior = scrollBehavior) {
                TopAppBar(
                    color = barColor,
                    title = stringResource(R.string.partition_backup_title),
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            val layoutDirection = LocalLayoutDirection.current
                            Icon(
                                modifier = Modifier.graphicsLayer {
                                    if (layoutDirection == LayoutDirection.Rtl) scaleX = -1f
                                },
                                imageVector = COUIIcons.Back,
                                contentDescription = null,
                                tint = colorScheme.labelPrimary,
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior,
                    showDivider = false,
                )
            }
        },
        popupHost = { },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal),
    ) { innerPadding ->
        Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxHeight()
                    .scrollEndHaptic()
                    .overScrollVertical()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .padding(horizontal = 12.dp),
                contentPadding = innerPadding,
                overscrollEffect = null,
            ) {
                item {
                    Text(
                        text = stringResource(R.string.partition_backup_hint),
                        fontSize = 13.sp,
                        color = colorScheme.labelSecondaryVariant,
                        modifier = Modifier.padding(start = 4.dp, top = 14.dp, bottom = 8.dp),
                    )
                }

                if (repo.isAbDevice) {
                    item {
                        Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth().glassCardModifier(), colors = glassCardColors()) {
                            Text(
                                text = stringResource(R.string.partition_backup_slot),
                                fontSize = 13.sp,
                                color = colorScheme.labelSecondaryVariant,
                                modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp),
                            )
                            // One full-width row per slot. A CheckboxPreference is a whole row -
                            // title, summary and its own 16dp lead-in - so two of them inside a
                            // Row collapsed the title to a vertical strip and pushed the boxes to
                            // the edge. Two rows instead, with the chosen one ticked.
                            listOf("_a", "_b").forEachIndexed { index, candidate ->
                                if (index > 0) CardRowDivider()
                                CheckboxPreference(
                                    title = stringResource(
                                        R.string.partition_backup_slot_value,
                                        candidate.removePrefix("_").uppercase(),
                                    ),
                                    summary = if (slot == candidate) {
                                        stringResource(R.string.partition_backup_slot_current)
                                    } else {
                                        null
                                    },
                                    checked = slot == candidate,
                                    onCheckedChange = { slot = candidate },
                                )
                            }
                        }
                    }
                }

                item {
                    Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth().glassCardModifier(), colors = glassCardColors()) {
                        repo.partitions.forEachIndexed { index, partition ->
                            if (index > 0) CardRowDivider()
                            CheckboxPreference(
                                title = partition.label,
                                summary = if (partition.slotted && repo.isAbDevice) {
                                    stringResource(R.string.partition_backup_slotted)
                                } else {
                                    stringResource(R.string.partition_backup_shared)
                                },
                                startAction = {
                                    Icon(
                                        imageVector = Icons.Rounded.Memory,
                                        modifier = Modifier.padding(end = 6.dp),
                                        contentDescription = null,
                                        tint = colorScheme.labelPrimary,
                                    )
                                },
                                checked = partition.name in selected,
                                onCheckedChange = { checked ->
                                    selected = if (checked) selected + partition.name
                                    else selected - partition.name
                                },
                            )
                        }
                    }
                }

                item {
                    Card(modifier = Modifier.padding(top = 12.dp).fillMaxWidth().glassCardModifier(), colors = glassCardColors()) {
                        ArrowPreference(
                            title = if (busy) {
                                stringResource(R.string.partition_backup_running, progress)
                            } else {
                                stringResource(R.string.partition_backup_action)
                            },
                            summary = stringResource(R.string.partition_backup_summary),
                            startAction = {
                                Icon(
                                    Icons.Rounded.Save,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = null,
                                    tint = colorScheme.labelPrimary,
                                )
                            },
                            onClick = { run() },
                            enabled = !busy && selected.isNotEmpty(),
                        )
                    }
                }

                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}
