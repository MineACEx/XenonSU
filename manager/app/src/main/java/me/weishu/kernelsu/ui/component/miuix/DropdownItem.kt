package me.weishu.kernelsu.ui.component.miuix

import androidx.compose.runtime.Composable
import io.github.suqi8.coui.kmp.basic.DropdownColors
import io.github.suqi8.coui.kmp.basic.DropdownDefaults
import io.github.suqi8.coui.kmp.basic.DropdownImpl
import io.github.suqi8.coui.kmp.basic.DropdownItem as CouiDropdownItem

/**
 * A menu row for the manager popups, delegating to COUI's own row.
 *
 * This used to be a hand-built `Row` with a `Text`, which by construction could not draw the
 * selected state: the check mark, the highlight fill and the pressed-row lift all live in
 * [DropdownImpl]. Passing [isSelected] through is what brings the selection box back.
 */
@Composable
fun DropdownItem(
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
    text: String,
    optionSize: Int,
    index: Int,
    isSelected: Boolean,
    dropdownColors: DropdownColors = DropdownDefaults.dropdownColors(),
    onSelectedIndexChange: (Int) -> Unit,
) {
    DropdownImpl(
        item = CouiDropdownItem(text = text),
        optionSize = optionSize,
        isSelected = isSelected,
        index = index,
        dropdownColors = dropdownColors,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}
