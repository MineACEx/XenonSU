package me.weishu.kernelsu.ui.screen.hiddenapps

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
 * The search field of the other list pages.
 *
 * This is COUI's own [InputField], composed exactly as [me.weishu.kernelsu.ui.component.miuix.SearchBarFake]
 * does for the superuser and module screens: same capsule, same leading magnifier, same insets.
 * The only difference is that this one is live, so it carries the query and its change callback.
 *
 * The magnifier uses `labelSecondary`: `labelTertiary` is the palest text role and the icon
 * nearly vanished on the light capsule.
 */
@Composable
fun HiddenAppsSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    topPadding: Dp = 12.dp,
) {
    InputField(
        query = query,
        onQueryChange = onQueryChange,
        label = stringResource(R.string.hidden_apps_search_hint),
        leadingIcon = {
            Icon(
                imageVector = COUIIcons.Basic.Search,
                contentDescription = null,
                modifier = Modifier
                    .size(44.dp)
                    .padding(start = 16.dp, end = 8.dp),
                tint = colorScheme.labelSecondary,
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(top = topPadding, bottom = 6.dp),
        onSearch = { },
        expanded = false,
        onExpandedChange = { },
    )
}
