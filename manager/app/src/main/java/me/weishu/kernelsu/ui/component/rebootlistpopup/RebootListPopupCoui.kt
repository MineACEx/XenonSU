package me.weishu.kernelsu.ui.component.rebootlistpopup

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.KsuIsValid
import me.weishu.kernelsu.ui.component.ListPopupDefaults
import me.weishu.kernelsu.ui.component.miuix.DropdownItem
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.ListPopupColumn
import io.github.suqi8.coui.kmp.basic.PopupPositionProvider
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Close2
import io.github.suqi8.coui.kmp.overlay.OverlayListPopup
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme

@Composable
fun RebootListPopupCoui(
    modifier: Modifier = Modifier,
    alignment: PopupPositionProvider.Align = PopupPositionProvider.Align.TopEnd
) {
    val showTopPopup = remember { mutableStateOf(false) }
    KsuIsValid {
        val onReboot = rememberRebootAction()
        // The button and its popup share one Box. As two siblings in the toolbar Row the popup,
        // whose host reserves layout space while it expands, became a second cell and pushed the
        // button away from the bar's edge.
        Box {
            IconButton(
                modifier = modifier,
                onClick = { showTopPopup.value = true },
                holdDownState = showTopPopup.value
            ) {
                Icon(
                    imageVector = COUIIcons.Close2,
                    contentDescription = stringResource(id = R.string.reboot),
                    tint = colorScheme.labelPrimary
                )
            }
            OverlayListPopup(
                show = showTopPopup.value,
                popupPositionProvider = ListPopupDefaults.MenuPositionProvider,
                alignment = alignment,
                onDismissRequest = {
                    showTopPopup.value = false
                },
                content = {
                    val rebootOptions = getRebootListOption()
                    ListPopupColumn {
                        rebootOptions.forEachIndexed { idx, option ->
                            RebootDropdownItem(
                                option = option,
                                showTopPopup = showTopPopup,
                                optionSize = rebootOptions.size,
                                index = idx,
                                onReboot = onReboot
                            )
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun RebootDropdownItem(
    option: RebootListOption,
    showTopPopup: MutableState<Boolean>,
    optionSize: Int,
    index: Int,
    onReboot: (String) -> Unit,
) {
    DropdownItem(
        text = stringResource(option.labelRes),
        optionSize = optionSize,
        // A reboot entry runs once and closes the menu; nothing stays selected afterwards, so the
        // row only shows COUI's press feedback rather than a check mark.
        isSelected = false,
        index = index,
        onSelectedIndexChange = {
            showTopPopup.value = false
            onReboot(option.reason)
        },
    )
}
