package me.weishu.kernelsu.ui.screen.hiddenapps

import android.content.pm.PackageInfo
import androidx.compose.runtime.Immutable

/**
 * One app offered in the hidden list.
 *
 * [packageInfo] is carried so the row can hand it to [me.weishu.kernelsu.ui.component.AppIconImage],
 * which resolves the icon off the main thread, caches it, and shows a placeholder until it lands.
 * Building a Drawable here instead would resolve hundreds of icons at once.
 */
@Immutable
data class HiddenAppEntry(
    val label: String,
    val packageName: String,
    val packageInfo: PackageInfo,
)

@Immutable
data class HiddenAppsUiState(
    val apps: List<HiddenAppEntry> = emptyList(),
    val hidden: Set<String> = emptySet(),
    val query: String = "",
)

@Immutable
data class HiddenAppsActions(
    val onBack: () -> Unit,
    val onToggle: (packageName: String, hidden: Boolean) -> Unit,
    val onQueryChange: (String) -> Unit,
)
