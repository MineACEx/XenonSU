package me.weishu.kernelsu.ui.screen.hiddenapps

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import me.weishu.kernelsu.data.repository.SettingsRepositoryImpl
import me.weishu.kernelsu.ui.navigation3.Navigator
import me.weishu.kernelsu.ui.viewmodel.SuperUserViewModel

/**
 * Lists the installed apps so the user can keep some of them out of the superuser list.
 *
 * Reuses the scan the superuser screen already performed. That scan runs once per process, so a
 * cold start that goes straight here would otherwise show nothing: when the cache is empty this
 * page asks for one itself and rebuilds as soon as it arrives.
 *
 * Icons come from the same `AppInfo` the scan already resolved, so no extra `PackageManager`
 * round trip happens here.
 */
@Composable
fun HiddenAppsScreen(navigator: Navigator) {
    val superUserViewModel = viewModel<SuperUserViewModel>()
    val settings = remember { SettingsRepositoryImpl() }
    var hidden by remember { mutableStateOf(settings.hiddenApps) }
    var query by remember { mutableStateOf("") }
    // Same source of truth as the superuser screen: its process-wide app cache. Nothing is
    // scanned or loaded here. An earlier version resolved a Drawable for every package during
    // composition, which meant hundreds of PackageManager calls on the main thread and made both
    // opening this page and scrolling it stutter.
    val entries = remember(SuperUserViewModel.apps) {
        SuperUserViewModel.apps
            .distinctBy { it.packageName }
            .sortedBy { it.label }
            .map { HiddenAppEntry(it.label, it.packageName, it.packageInfo) }
    }

    val state = HiddenAppsUiState(apps = entries, hidden = hidden, query = query)
    val actions = HiddenAppsActions(
        onBack = { navigator.pop() },
        onToggle = { packageName, isHidden ->
            hidden = if (isHidden) hidden + packageName else hidden - packageName
            settings.hiddenApps = hidden
            // Changing the set only touches a preference. The superuser screen re-runs its filter
            // pass on resume when this flag is set, so without it the list would look unchanged
            // after going back.
            superUserViewModel.markNeedRefresh()
        },
        onQueryChange = { query = it },
    )
    HiddenAppsScreenCoui(state = state, actions = actions)
}
