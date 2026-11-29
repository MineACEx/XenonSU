package me.weishu.kernelsu.ui.screen.about

import androidx.compose.runtime.Immutable

/**
 * One row of the about page: a label, its leading artwork and the link it opens.
 *
 * @param title The row label.
 * @param description An optional second line.
 * @param iconRes The leading drawable.
 * @param tintIcon Whether the drawable is a single-colour mark the row recolours white. Brand art
 *   with its own palette keeps its colours.
 * @param url The link the row opens; null renders the row as an inert placeholder.
 */
@Immutable
data class AboutEntry(
    val title: String,
    val description: String? = null,
    val iconRes: Int,
    val tintIcon: Boolean = true,
    val url: String? = null,
    /** Brand art whose 89%-fill raster needs the 1.1x correction to match the other rows. */
    val managerIcon: Boolean = false,
)

@Immutable
data class AboutUiState(
    val title: String,
    val appName: String,
    val versionName: String,
    val sites: List<AboutEntry>,
    val projects: List<AboutEntry>,
    val thanks: List<AboutEntry>,
)

@Immutable
data class AboutScreenActions(
    val onBack: () -> Unit,
    val onOpenLink: (String) -> Unit,
)
