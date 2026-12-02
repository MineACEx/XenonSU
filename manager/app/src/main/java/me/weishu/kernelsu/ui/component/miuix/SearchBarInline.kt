package me.weishu.kernelsu.ui.component.miuix

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.InputField
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.basic.Search
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme

/**
 * A search field that filters the page it sits on, rather than opening a search page.
 *
 * [SearchBarFake] looks identical but is inert: tapping it pushes the full-screen search and
 * the list underneath keeps showing everything. That is the right shape for a list you search
 * rarely and at length, and the wrong one for these three pages, where the field is already on
 * screen above the list and the user is filtering what they can see.
 *
 * Same capsule, same leading magnifier and same insets as [SearchBarFake]; the difference is
 * that this one carries the query.
 */
@Composable
fun SearchBarInline(
    query: String,
    onQueryChange: (String) -> Unit,
    label: String = stringResource(R.string.search_fields),
    searchBarTopPadding: Dp = 12.dp,
) {
    InputField(
        query = query,
        onQueryChange = onQueryChange,
        label = label,
        leadingIcon = {
            Icon(
                imageVector = COUIIcons.Basic.Search,
                contentDescription = null,
                modifier = Modifier
                    .size(44.dp)
                    .padding(start = 16.dp, end = 8.dp),
                // labelSecondary, not labelTertiary: the palest role nearly vanished on the
                // light capsule, which is the same call the hidden-apps field made.
                tint = colorScheme.labelSecondary,
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(top = searchBarTopPadding, bottom = 6.dp),
        onSearch = { },
        expanded = false,
        onExpandedChange = { },
    )
}
