package me.weishu.kernelsu.ui.component.coui

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.DividerDefaults
import io.github.suqi8.coui.kmp.basic.HorizontalDivider

/**
 * The one card-row divider used by every card list in the manager.
 *
 * The values are ColorOS 17's own, read from COUI `COUIDividerItemDecoration` and
 * `CardListGroup.cardListRowDivider` rather than picked by eye:
 * - colour is `DividerDefaults.DividerColor` untouched (`coui_list_divider_color`); tinting it
 *   with an alpha is what made the rule look like a drawn line instead of a hairline;
 * - thickness is `DividerDefaults.Thickness`, 0.33dp (`coui_list_divider_height`);
 * - the right end stops `DividerDefaults.CardInset` (16dp, `coui_preference_divider_default_horizontal_padding`
 *   minus the card margin) before the card edge;
 * - the left end starts after the leading icon: [startInset] is the icon column plus its gap.
 *
 * Only the rows *between* entries get a rule, so the first and last row of a card keep their
 * clean edges.
 */
@Composable
fun CardRowDivider(
    modifier: Modifier = Modifier,
    startInset: Int = 40,
) {
    HorizontalDivider(
        modifier = modifier.padding(start = startInset.dp, end = DividerDefaults.CardInset),
        thickness = DividerDefaults.Thickness,
        color = DividerDefaults.DividerColor,
    )
}
