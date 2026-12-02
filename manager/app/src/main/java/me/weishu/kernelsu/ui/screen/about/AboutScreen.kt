package me.weishu.kernelsu.ui.screen.about

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.dropUnlessResumed
import me.weishu.kernelsu.BuildConfig
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.navigation3.LocalNavigator

@Composable
fun AboutScreen() {
    val navigator = LocalNavigator.current
    val uriHandler = LocalUriHandler.current

    // The site and project rows share AboutEntry; a null url renders the row inert.
    val sites = listOf(
        AboutEntry(
            title = stringResource(R.string.about_site_website),
            iconRes = R.drawable.ic_thanks_globe,
            url = "https://mineacex.github.io/XenonSU/",
        ),
        AboutEntry(
            title = stringResource(R.string.about_site_telegram),
            iconRes = R.drawable.ic_thanks_telegram,
            url = "https://t.me/XenonSU_Chat",
        ),
        AboutEntry(
            title = stringResource(R.string.about_site_qq),
            iconRes = R.drawable.ic_thanks_qq,
            url = "https://pd.qq.com/s/evpofs2dgn?b=9",
        ),
    )
    val projects = listOf(
        AboutEntry(
            title = stringResource(R.string.about_repo),
            iconRes = R.drawable.ic_thanks_github,
            url = "https://github.com/MineACEx/XenonSU",
        ),
        AboutEntry(
            title = stringResource(R.string.about_license),
            iconRes = R.drawable.ic_thanks_license,
            url = "https://github.com/MineACEx/XenonSU/blob/main/LICENSE",
        ),
    )
    val thanks = listOf(
        AboutEntry(
            title = "KernelSU",
            description = stringResource(R.string.about_thanks_kernelsu),
            iconRes = R.drawable.ic_brand_kernelsu,
            tintIcon = false,
            managerIcon = true,
            url = "https://github.com/tiann/KernelSU",
        ),
        AboutEntry(
            title = "COUI",
            description = stringResource(R.string.about_thanks_coui),
            iconRes = R.drawable.ic_thanks_coui,
            tintIcon = false,
            url = "https://github.com/suqi8/coui",
        ),
        AboutEntry(
            title = "SukiSU Nova",
            description = stringResource(R.string.about_thanks_sukisu_nova),
            iconRes = R.drawable.ic_brand_sukisu_nova,
            tintIcon = false,
            managerIcon = true,
            url = "https://github.com/SukiSU-Nova/SukiSU-Nova",
        ),
        // One more row in the credits, not a card of its own: it is another library this
        // build sits on, exactly like the three above.
        AboutEntry(
            title = "COUI-Kit",
            description = stringResource(R.string.about_thanks_coui_kit),
            iconRes = R.drawable.ic_thanks_coui_kit,
            tintIcon = false,
            url = "https://github.com/ItosEO/COUI-Kit",
        ),
    )

    val state = AboutUiState(
        title = stringResource(R.string.about),
        appName = stringResource(R.string.app_name),
        versionName = BuildConfig.VERSION_NAME,
        sites = sites,
        projects = projects,
        thanks = thanks,
    )
    val actions = AboutScreenActions(
        onBack = dropUnlessResumed { navigator.pop() },
        onOpenLink = uriHandler::openUri,
    )

    when (LocalUiMode.current) {
        UiMode.Coui -> AboutScreenCoui(state, actions)
        UiMode.Material -> AboutScreenMaterial(state, actions)
    }
}
