package me.weishu.kernelsu.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults.flingBehavior
import androidx.compose.foundation.pager.PagerDefaults.pageNestedScrollConnection
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.bottombar.BottomBar
import me.weishu.kernelsu.ui.component.bottombar.MainPagerState
import me.weishu.kernelsu.ui.component.bottombar.NavigationBadgeState
import me.weishu.kernelsu.ui.component.bottombar.SideRail
import me.weishu.kernelsu.ui.component.bottombar.rememberMainPagerState
import me.weishu.kernelsu.ui.component.bottombar.useNavigationRail
import me.weishu.kernelsu.ui.navigation3.IntentDispatcher
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.navigation3.Navigator
import me.weishu.kernelsu.ui.navigation3.Route
import me.weishu.kernelsu.ui.navigation3.rememberNavigator
import me.weishu.kernelsu.ui.screen.about.AboutScreen
import me.weishu.kernelsu.ui.screen.appprofile.AppProfileScreen
import me.weishu.kernelsu.ui.screen.colorpalette.ColorPaletteScreen
import me.weishu.kernelsu.ui.screen.executemoduleaction.ExecuteModuleActionScreen
import me.weishu.kernelsu.ui.screen.flash.FlashScreen
import me.weishu.kernelsu.ui.screen.home.HomePager
import me.weishu.kernelsu.ui.screen.install.InstallScreen
import me.weishu.kernelsu.ui.screen.module.ModulePager
import me.weishu.kernelsu.ui.screen.modulerepo.ModuleRepoDetailScreen
import me.weishu.kernelsu.ui.screen.modulerepo.ModuleRepoScreen
import me.weishu.kernelsu.ui.screen.scriptrun.ScriptRunScreen
import me.weishu.kernelsu.ui.screen.settings.SettingPager
import me.weishu.kernelsu.ui.screen.hiddenapps.HiddenAppsScreen
import me.weishu.kernelsu.ui.screen.stealth.StealthScreen
import me.weishu.kernelsu.ui.screen.home.CustomCardEditorScreen
import me.weishu.kernelsu.ui.screen.sulog.SulogScreen
import me.weishu.kernelsu.ui.screen.superuser.SuperUserPager
import me.weishu.kernelsu.ui.screen.template.AppProfileTemplateScreen
import me.weishu.kernelsu.ui.screen.templateeditor.TemplateEditorScreen
import me.weishu.kernelsu.ui.screen.lab.LabScreen
import me.weishu.kernelsu.ui.screen.lab.LabSettingsScreen
import me.weishu.kernelsu.ui.screen.lab.LabConflictScreen
import me.weishu.kernelsu.ui.screen.lab.LabExplainScreen
import me.weishu.kernelsu.ui.screen.lab.LabExplainDetailScreen
import me.weishu.kernelsu.ui.screen.lab.LabZipAuditScreen
import me.weishu.kernelsu.ui.screen.backup.BackupScreen
import me.weishu.kernelsu.ui.screen.backup.PartitionBackupScreen
import me.weishu.kernelsu.data.repository.LauncherIcon
import me.weishu.kernelsu.data.repository.SettingsRepositoryImpl
import me.weishu.kernelsu.data.repository.syncLauncherIcon
import me.weishu.kernelsu.ui.theme.ColorMode
import me.weishu.kernelsu.ui.theme.KernelSUTheme
import me.weishu.kernelsu.ui.theme.LocalColorMode
import me.weishu.kernelsu.ui.theme.LocalIconAccent
import me.weishu.kernelsu.ui.theme.LocalEnableBlur
import me.weishu.kernelsu.ui.theme.LocalEnableFloatingBottomBar
import me.weishu.kernelsu.ui.theme.LocalEnableFloatingBottomBarBlur
import me.weishu.kernelsu.ui.theme.LocalEnableNavigationBadge
import me.weishu.kernelsu.ui.theme.LocalModuleDescriptionMaxLines
import me.weishu.kernelsu.ui.util.getSuperuserCount
import me.weishu.kernelsu.ui.util.install
import me.weishu.kernelsu.ui.util.CustomBackgroundHost
import me.weishu.kernelsu.ui.util.CustomBackgroundLayer
import me.weishu.kernelsu.ui.util.LocalCustomBgActive
import me.weishu.kernelsu.ui.util.LocalCustomBgCardBlur
import me.weishu.kernelsu.ui.util.LocalCustomBgLivePreview
import me.weishu.kernelsu.ui.util.LocalCustomBgState
import me.weishu.kernelsu.ui.util.drawCustomBackground
import me.weishu.kernelsu.ui.util.pageContainerColor
import me.weishu.kernelsu.ui.util.rememberBlurBackdrop
import me.weishu.kernelsu.ui.util.rememberPopupMaterialBlurProvider
import me.weishu.kernelsu.ui.util.rememberMaterialBackdropProvider
import io.github.suqi8.coui.kmp.effect.LocalPopupMaterialBlur
import io.github.suqi8.coui.kmp.effect.LocalMaterialBackdrop
import me.weishu.kernelsu.ui.util.rememberContentReady
import me.weishu.kernelsu.ui.viewmodel.MainActivityViewModel
import me.weishu.kernelsu.ui.viewmodel.MainPagerConfig
import me.weishu.kernelsu.ui.viewmodel.ModuleViewModel
import me.weishu.kernelsu.ui.viewmodel.SuperUserViewModel
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.blur.rememberLayerBackdrop
import io.github.suqi8.coui.kmp.nav.core.NavDisplay
import io.github.suqi8.coui.kmp.nav.core.NavDisplayEffects
import io.github.suqi8.coui.kmp.nav.core.rememberNavSystemCornerRadius
import io.github.suqi8.coui.kmp.nav.transition.NavSwipeDirection
import io.github.suqi8.coui.kmp.theme.COUITheme
import me.weishu.kernelsu.ui.component.coui.pager.PagerGestureNestedScrollConnection
import me.weishu.kernelsu.ui.component.coui.pager.PagerInterceptionMode
import me.weishu.kernelsu.ui.component.coui.pager.PagerNavigationSpringSpec
import me.weishu.kernelsu.ui.component.coui.pager.pagerGestureOverride
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import me.weishu.kernelsu.ui.component.bottombar.BottomBarCouiKit
import me.weishu.kernelsu.ui.component.bottombar.LocalCouiKitBackdrop
import androidx.compose.foundation.layout.fillMaxSize

/**
 * Wraps a pushed page so its dropdown menus can blur.
 *
 * The menus read `LocalPopupMaterialBlur` where they are opened, and they sample the backdrop that
 * provider paints — so the provider needs a recording of THIS page, not a sibling one. A single
 * backdrop recorded around `NavDisplay` is empty (nothing is drawn into it), which left every
 * sub-page menu with only its edge light and its text.
 */
@Composable
private fun PopupBlurEntry(content: @Composable () -> Unit) {
    val enableBlur = LocalEnableBlur.current || LocalCustomBgCardBlur.current
    val backdrop = rememberBlurBackdrop(enableBlur)
    val uiMode = LocalUiMode.current
    val fallbackColor = when (uiMode) {
        UiMode.Material -> MaterialTheme.colorScheme.surfaceContainer
        UiMode.Coui -> COUITheme.colorScheme.backgroundWithCard
    }
    CompositionLocalProvider(
        LocalPopupMaterialBlur provides rememberPopupMaterialBlurProvider(backdrop),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier),
        ) {
            // Paint an opaque route-local base (custom wallpaper when active, theme surface
            // otherwise) so pushed sub-pages completely occlude MainScreen underneath in NavDisplay.
            CustomBackgroundLayer(fallbackColor = fallbackColor)
            content()
        }
    }
}

class MainActivity : ComponentActivity() {

    private val intentChannel = Channel<Intent>(capacity = Channel.BUFFERED)
    private var contentReady = false


    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        // installSplashScreen() is intentionally NOT called: without it the androidx.core.splashscreen
        // library never takes the launch theme over, so Android shows the plain window background
        // and the Compose UI appears directly. That removes the icon fade-through entirely.
        super.onCreate(savedInstanceState)

        val isManager = Natives.isManager
        if (isManager && Natives.kernelUAPIVersion == Natives.managerUAPIVersion) install()

        if (savedInstanceState == null) intent?.let { intentChannel.trySend(it) }

        setContent {
            val viewModel = viewModel<MainActivityViewModel>()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val pluginThemeVersion by me.weishu.kernelsu.data.plugin.XenonPluginStore.themeVersionFlow.collectAsStateWithLifecycle()
            val installedPlugins by me.weishu.kernelsu.data.plugin.XenonPluginStore.pluginsFlow.collectAsStateWithLifecycle()
            val dexRuntimeVersion by me.weishu.kernelsu.data.plugin.XenonDexRuntime.runtimeVersion.collectAsStateWithLifecycle()
            LaunchedEffect(pluginThemeVersion) {
                if (pluginThemeVersion > 0L) {
                    viewModel.refresh()
                }
            }
            val appCtx = LocalContext.current
            LaunchedEffect(Unit) {
                me.weishu.kernelsu.data.plugin.XenonPluginStore.ensureInitialized(appCtx)
                me.weishu.kernelsu.data.plugin.XenonDexRuntime.initializeAndSync(
                    appCtx,
                    me.weishu.kernelsu.data.plugin.XenonPluginStore.pluginsFlow.value,
                )
                me.weishu.kernelsu.ui.screen.plugin.XenonPluginHooks.dispatch("on_app_start")
            }
            LaunchedEffect(installedPlugins) {
                me.weishu.kernelsu.data.plugin.XenonDexRuntime.syncPlugins(appCtx, installedPlugins)
            }
            val pluginRuntime = remember(installedPlugins, dexRuntimeVersion) {
                me.weishu.kernelsu.ui.screen.plugin.buildPluginRuntimeSnapshot(installedPlugins)
            }
            val selectedMainPage by viewModel.selectedMainPage.collectAsStateWithLifecycle()
            val appSettings = uiState.appSettings
            val uiMode = uiState.uiMode
            val darkMode = appSettings.colorMode.isDark || (appSettings.colorMode.isSystem && isSystemInDarkTheme())

            // The launcher resolves the icon's own resource qualifiers against ITS uiMode, not the
            // app's, so a colour alias already darkens with the system. What it cannot express is a
            // theme forced inside this app, and a system switch while the app is not running. Keyed
            // on darkMode so every change, from either side, reconciles the enabled alias.
            LaunchedEffect(darkMode, appSettings.colorMode) {
                syncLauncherIcon(
                    SettingsRepositoryImpl().launcherIcon,
                    if (darkMode) ColorMode.DARK.value else appSettings.colorMode.toNonMonetMode(),
                    // Never leave the app from here: this effect also runs on first composition,
                    // and starting the home intent there bounced the user straight back to the
                    // launcher as soon as the app opened, which reads as a crash.
                    goHome = false,
                )
            }

            DisposableEffect(darkMode) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { darkMode },
                    navigationBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { darkMode },
                )
                window.isNavigationBarContrastEnforced = false
                onDispose { }
            }

            val navigator = rememberNavigator(Route.Main)
            val context = LocalContext.current
            val uriHandler = LocalUriHandler.current
            val systemDensity = LocalDensity.current
            val density = remember(systemDensity, uiState.pageScale) {
                Density(systemDensity.density * uiState.pageScale, systemDensity.fontScale)
            }

            CompositionLocalProvider(
                LocalUriHandler provides object : UriHandler {
                    override fun openUri(uri: String) {
                        try {
                            uriHandler.openUri(uri)
                        } catch (_: IllegalArgumentException) {
                            Toast.makeText(context, R.string.external_link_open_failed, Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                LocalNavigator provides navigator,
                LocalDensity provides density,
                LocalColorMode provides appSettings.colorMode.value,
                LocalEnableBlur provides uiState.enableBlur,
                LocalEnableFloatingBottomBar provides uiState.enableFloatingBottomBar,
                LocalEnableFloatingBottomBarBlur provides uiState.enableFloatingBottomBarBlur,
                LocalEnableNavigationBadge provides uiState.enableNavigationBadge,
                LocalModuleDescriptionMaxLines provides uiState.moduleDescriptionMaxLines,
                LocalUiMode provides uiMode,
                me.weishu.kernelsu.ui.screen.plugin.LocalPluginRuntime provides pluginRuntime,
                // The launcher-icon accent, or null when "follow the icon" is off. Components that
                // are supposed to change colour read this; everything else keeps the theme.
                LocalIconAccent provides (
                    if (uiState.accentFollowsIcon) {
                        LauncherIcon.fromKey(uiState.launcherIcon).accentColor
                            .takeIf { it != 0 }?.let { Color(it) }
                    } else {
                        null
                    }
                ),
            ) {
                KernelSUTheme(appSettings = appSettings, uiMode = uiMode) {
                    IntentDispatcher(intentChannel = intentChannel)
                    val swipeDismiss = if (uiState.enableSwipeDismiss) {
                        if (LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl) {
                            NavSwipeDirection.RightToLeft
                        } else {
                            NavSwipeDirection.LeftToRight
                        }
                    } else {
                        NavSwipeDirection.None
                    }
                    val flashRoute = navigator.current() as? Route.Flash
                    var flashBackEnabled by remember(flashRoute) { mutableStateOf(false) }
                    val scriptRunRoute = navigator.current() as? Route.ScriptRun
                    var scriptRunBackEnabled by remember(scriptRunRoute) { mutableStateOf(true) }
                    // Read here, not inside the NavDisplay builder: NavDisplay only rebuilds its entries
                    // (and their swipeDismiss) when the builder lambda changes, so it must capture the value.
                    val scriptRunSwipeDismiss = if (scriptRunBackEnabled) swipeDismiss else NavSwipeDirection.None
                    val mainScreenEntry = @Composable {
                        MainScreen(
                            initialPage = selectedMainPage,
                            pagerInterceptionMode = uiState.pagerInterceptionMode,
                            onPageChanged = viewModel::setSelectedMainPage,
                        )
                    }

                    val navDisplay = @Composable {
                        NavDisplay(
                            backStack = navigator.backStack,
                            effects = NavDisplayEffects(cornerClipRadius = rememberNavSystemCornerRadius()),
                            onBack = {
                                when (val top = navigator.current()) {
                                    is Route.TemplateEditor -> {
                                        if (!top.readOnly) {
                                            navigator.setResult("template_edit", true)
                                        } else {
                                            navigator.pop()
                                        }
                                    }

                                    else -> navigator.pop()
                                }
                            }) {
                            entry<Route.Main>(swipeDismiss = swipeDismiss) { mainScreenEntry() }
                            entry<Route.About>(swipeDismiss = swipeDismiss) { PopupBlurEntry { AboutScreen() } }
                            entry<Route.Sulog>(swipeDismiss = swipeDismiss) { PopupBlurEntry { SulogScreen() } }
                            entry<Route.HiddenApps>(swipeDismiss = swipeDismiss) { PopupBlurEntry { HiddenAppsScreen(navigator) } }
                            entry<Route.Stealth>(swipeDismiss = swipeDismiss) { PopupBlurEntry { StealthScreen() } }
                            entry<Route.Plugins>(swipeDismiss = swipeDismiss) {
                                PopupBlurEntry { me.weishu.kernelsu.ui.screen.plugin.PluginCenterScreen() }
                            }
                            entry<Route.PluginStore>(swipeDismiss = swipeDismiss) {
                                PopupBlurEntry { me.weishu.kernelsu.ui.screen.plugin.PluginStoreScreen() }
                            }
                            entry<Route.PluginCouiPage>(swipeDismiss = swipeDismiss) { key ->
                                PopupBlurEntry { me.weishu.kernelsu.ui.screen.plugin.PluginCouiPageScreen(key.pluginId) }
                            }
                            entry<Route.PluginWebUi>(swipeDismiss = NavSwipeDirection.None) { key ->
                                PopupBlurEntry { me.weishu.kernelsu.ui.screen.plugin.PluginWebUiScreen(key.pluginId) }
                            }
                            entry<Route.PluginDexView>(swipeDismiss = swipeDismiss) { key ->
                                PopupBlurEntry { me.weishu.kernelsu.ui.screen.plugin.PluginDexViewScreen(key.pluginId, key.routeKey) }
                            }
                            entry<Route.CustomCardEditor>(swipeDismiss = swipeDismiss) { key ->
                                PopupBlurEntry { CustomCardEditorScreen(key.slotId) }
                            }
                            // ColorPalette has multiple full-width horizontal sliders; keeping
                            // NavDisplay's full-screen swipeDismiss off avoids stealing slider
                            // drags or tearing down pointer streams mid-drag (system edge-back
                            // gesture and the top-left Back button continue to work normally).
                            entry<Route.ColorPalette>(swipeDismiss = NavSwipeDirection.None) {
                                PopupBlurEntry { ColorPaletteScreen() }
                            }
                            // Every pushed page goes through PopupBlurEntry. The pages that were
                            // missing it (profile, template, module repo) had dropdowns and overflow
                            // menus that sampled a null backdrop, so those menus came up flat with no
                            // frost and no highlight while the same menus on the about page did not.
                            entry<Route.AppProfileTemplate>(swipeDismiss = swipeDismiss) { PopupBlurEntry { AppProfileTemplateScreen() } }
                            entry<Route.TemplateEditor>(swipeDismiss = swipeDismiss) { key -> PopupBlurEntry { TemplateEditorScreen(key.template, key.readOnly) } }
                            entry<Route.AppProfile>(swipeDismiss = swipeDismiss) { key -> PopupBlurEntry { AppProfileScreen(key.uid) } }
                            entry<Route.ModuleRepo>(swipeDismiss = swipeDismiss) { PopupBlurEntry { ModuleRepoScreen() } }
                            entry<Route.ModuleRepoDetail>(swipeDismiss = swipeDismiss) { key -> PopupBlurEntry { ModuleRepoDetailScreen(key.module) } }
                            entry<Route.Install>(swipeDismiss = swipeDismiss) { PopupBlurEntry { InstallScreen() } }
                            entry<Route.Flash>(swipeDismiss = if (flashBackEnabled) swipeDismiss else NavSwipeDirection.None) { key ->
                                PopupBlurEntry {
                                    FlashScreen(
                                        key.flashIt,
                                        onBackEnabledChange = { enabled ->
                                            if (navigator.current() == key) flashBackEnabled = enabled
                                        },
                                    )
                                }
                            }
                            entry<Route.ExecuteModuleAction>(swipeDismiss = swipeDismiss) { key ->
                                PopupBlurEntry {
                                    ExecuteModuleActionScreen(
                                        key.moduleId,
                                        key.fromShortcut
                                    )
                                }
                            }
                            entry<Route.ScriptRun>(swipeDismiss = scriptRunSwipeDismiss) { key ->
                                PopupBlurEntry {
                                    ScriptRunScreen(
                                        key.arg,
                                        onBackEnabledChange = { enabled ->
                                            if (navigator.current() == key) scriptRunBackEnabled = enabled
                                        },
                                    )
                                }
                            }
                            // The AI lab and the configuration backup pages. They were lost with
                            // everything else the rebase abort discarded, and without these entries
                            // the pages still exist but nothing can navigate to them.
                            // The lab home first, settings second: they are two destinations, and
                            // the settings page is reached from the home page's own top bar.
                            entry<Route.Lab>(swipeDismiss = swipeDismiss) { PopupBlurEntry { LabScreen() } }
                            entry<Route.LabSettings>(swipeDismiss = swipeDismiss) { PopupBlurEntry { LabSettingsScreen() } }
                            entry<Route.LabConflict>(swipeDismiss = swipeDismiss) { PopupBlurEntry { LabConflictScreen() } }
                            entry<Route.LabExplain>(swipeDismiss = swipeDismiss) { PopupBlurEntry { LabExplainScreen() } }
                            entry<Route.LabExplainDetail>(swipeDismiss = swipeDismiss) { key ->
                                PopupBlurEntry { LabExplainDetailScreen(key.moduleId) }
                            }
                            entry<Route.LabZipAudit>(swipeDismiss = swipeDismiss) { PopupBlurEntry { LabZipAuditScreen() } }
                            entry<Route.Backup>(swipeDismiss = swipeDismiss) { PopupBlurEntry { BackupScreen() } }
                            entry<Route.PartitionBackup>(swipeDismiss = swipeDismiss) { PopupBlurEntry { PartitionBackupScreen() } }
                            entry<Route.Home>(swipeDismiss = swipeDismiss) { mainScreenEntry() }
                            entry<Route.SuperUser>(swipeDismiss = swipeDismiss) { mainScreenEntry() }
                            entry<Route.Module>(swipeDismiss = swipeDismiss) { mainScreenEntry() }
                            entry<Route.Settings>(swipeDismiss = swipeDismiss) { mainScreenEntry() }
                        }
                    }

                    CustomBackgroundHost(
                        enabled = uiState.customBackgroundEnabled,
                        bitmapVersion = uiState.customBackgroundVersion,
                        dimAlpha = uiState.customBackgroundDim,
                        cardOpacity = uiState.customBackgroundCardOpacity,
                        cardBlurRadius = uiState.customBackgroundCardBlurRadius,
                        cardBorderEnabled = uiState.customBackgroundCardBorder,
                        tabBarOpacity = uiState.tabBarOpacity,
                        tabBarBlurRadius = uiState.tabBarBlurRadius,
                        cardBlurEnabled = uiState.customBackgroundCardBlur,
                        heroBgEnabled = uiState.heroBgEnabled,
                        heroBgDim = uiState.heroBgDim,
                        heroBgVersion = uiState.heroBgVersion,
                    ) {
                        when (uiMode) {
                            UiMode.Material -> androidx.compose.material3.Scaffold(
                                containerColor = pageContainerColor(MaterialTheme.colorScheme.surfaceContainer)
                            ) { navDisplay() }

                            UiMode.Coui -> Scaffold(
                                containerColor = pageContainerColor()
                            ) { navDisplay() }
                        }
                    }
                    SideEffect { contentReady = true }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intentChannel.trySend(intent)
    }
}

val LocalMainPagerState = staticCompositionLocalOf<MainPagerState> { error("LocalMainPagerState not provided") }

/** Allows child tabs (e.g., Home dashboard edit/drag/resize) to temporarily lock HorizontalPager swipes. */
val LocalMainPagerScrollLock = staticCompositionLocalOf<(Boolean) -> Unit> { {} }

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun MainScreen(
    initialPage: Int = 0,
    pagerInterceptionMode: Int = PagerInterceptionMode.CrossAxisInterceptor.ordinal,
    onPageChanged: (Int) -> Unit = {},
) {
    val navController = LocalNavigator.current
    val enableBlur = LocalEnableBlur.current || LocalCustomBgCardBlur.current
    val enableFloatingBottomBar = LocalEnableFloatingBottomBar.current
    val enableFloatingBottomBarBlur = LocalEnableFloatingBottomBarBlur.current
    val useNavigationRail = useNavigationRail(enableFloatingBottomBar)
    // Hoisted above the NavDisplay definition: the popup blur provider is scoped there so pushed
    // sub-pages get it, and it needs this backdrop.
    val blurBackdrop = rememberBlurBackdrop(enableBlur)
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { MainPagerConfig.PAGE_COUNT })
    val mainPagerState = rememberMainPagerState(
        pagerState = pagerState,
        animatePageChanges = !useNavigationRail,
    )
    val isFullFeatured = Natives.isFullFeatured()
    val pagerMode = PagerInterceptionMode.entries.getOrElse(pagerInterceptionMode) {
        PagerInterceptionMode.Native
    }
    val interceptPagerGestures = pagerMode == PagerInterceptionMode.CrossAxisInterceptor
    var userScrollEnabled by remember(isFullFeatured) { mutableStateOf(isFullFeatured) }
    var pagerScrollLocked by remember { mutableStateOf(false) }
    val effectivePagerScrollEnabled = userScrollEnabled && !pagerScrollLocked

    val enableNavigationBadge = LocalEnableNavigationBadge.current
    val badgeEnabled = enableNavigationBadge && isFullFeatured
    val moduleViewModel = viewModel<ModuleViewModel>()
    val moduleUiState by moduleViewModel.uiState.collectAsStateWithLifecycle()

    val superUserViewModel = viewModel<SuperUserViewModel>()
    val grantedUidCount by remember(superUserViewModel) {
        superUserViewModel.uiState
            .map { state -> state.groupedApps.count { it.anyAllowSu } }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(0)

    var startupPreloadStarted by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(isFullFeatured) {
        if (!isFullFeatured || startupPreloadStarted) {
            return@LaunchedEffect
        }

        moduleViewModel.initializePreferences()
        val moduleState = moduleViewModel.uiState.value
        if (!moduleState.hasLoaded) {
            if (!moduleState.isRefreshing) moduleViewModel.fetchModuleList()
            moduleViewModel.uiState.first { it.hasLoaded }
        }
        moduleViewModel.syncModuleUpdateInfo(moduleViewModel.uiState.value.modules)

        val superUserState = superUserViewModel.uiState.value
        if (!superUserState.hasLoaded) {
            superUserViewModel.initializePreferences()
            if (superUserState.isRefreshing) {
                superUserViewModel.uiState.first { it.hasLoaded }
            } else {
                superUserViewModel.loadAppList().join()
            }
        }

        startupPreloadStarted = true
    }

    // Loading the app list just for a badge is too expensive; read the kernel allowlist instead.
    var superuserCount by remember { mutableIntStateOf(0) }
    LaunchedEffect(badgeEnabled, grantedUidCount) {
        superuserCount = if (badgeEnabled) withContext(Dispatchers.IO) { getSuperuserCount() } else 0
    }

    val navigationBadge = if (badgeEnabled) {
        NavigationBadgeState(
            superuserCount = superuserCount,
            moduleEnabledCount = moduleUiState.modules.count { it.enabled },
            moduleUpdatableCount = moduleUiState.updateInfo.count { it.value.downloadUrl.isNotBlank() },
        )
    } else {
        NavigationBadgeState()
    }
    val uiMode = LocalUiMode.current
    val surfaceColor = when (uiMode) {
        UiMode.Material -> MaterialTheme.colorScheme.surface // Blur is not used in Material, this is just a placeholder
        UiMode.Coui -> COUITheme.colorScheme.backgroundWithCard
    }
    val bgState = LocalCustomBgState.current
    val livePreview = LocalCustomBgLivePreview.current
    val backdrop = rememberLayerBackdrop {
        if (bgState.active && bgState.bitmap != null) {
            drawCustomBackground(bgState, dimOverride = livePreview?.dimOverride)
        } else {
            drawRect(surfaceColor)
        }
        drawContent()
    }

    val settledPage = mainPagerState.pagerState.settledPage
    LaunchedEffect(settledPage) {
        onPageChanged(settledPage)
    }

    val currentPage = mainPagerState.pagerState.currentPage
    LaunchedEffect(currentPage) {
        mainPagerState.syncPage()
    }

    MainScreenBackHandler(mainPagerState, navController)

    // COUI reads these providers for its backdrop blur, but a component must never sample a
    // backdrop that records it: providing them around the pager makes every bar and button sample
    // its own layer, which recurses inside RenderNode::prepareTreeImpl until the stack overflows.
    // The providers are therefore scoped to the Scaffold slots below, which sit outside the
    // recorded pager content.
    CompositionLocalProvider(
        LocalMainPagerState provides mainPagerState,
        LocalMainPagerScrollLock provides { locked -> pagerScrollLocked = locked },
    ) {
        val contentReady = rememberContentReady()
        val pagerContent = @Composable { bottomInnerPadding: Dp ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (blurBackdrop != null) Modifier.layerBackdrop(blurBackdrop) else Modifier),
            ) {
                // Paint the opaque custom wallpaper (or theme surface) DIRECTLY inside
                // `layerBackdrop(blurBackdrop)` (which is itself inside `couiBackdrop`), so BOTH
                // dropdown menus (`LocalPopupMaterialBlur`) AND the COUI-Kit bottom bar always
                // capture the live opaque wallpaper + page cards.
                CustomBackgroundLayer(fallbackColor = surfaceColor)
                HorizontalPager(
                    modifier = Modifier
                        .pagerGestureOverride(
                            pagerState = mainPagerState.pagerState,
                            mode = pagerMode,
                            enabled = effectivePagerScrollEnabled,
                        )
                        // The bottom bar reads LocalMaterialBackdrop, which is bridged from
                        // blurBackdrop above. This second attachment is what the capsule samples for
                        // its frosted glass; without it the bar came up with a flat fill. Restored to
                        // the original single condition — splitting the two recordings across two
                        // nested boxes is what broke the bar's frost.
                        .then(
                            if (enableFloatingBottomBar && enableFloatingBottomBarBlur) {
                                Modifier.layerBackdrop(backdrop)
                            } else {
                                Modifier
                            }
                        ),
                    state = mainPagerState.pagerState,
                    beyondViewportPageCount = if (contentReady) 3 else 0,
                    overscrollEffect = null,
                    userScrollEnabled = effectivePagerScrollEnabled && !interceptPagerGestures,
                    pageNestedScrollConnection = if (interceptPagerGestures) {
                        PagerGestureNestedScrollConnection
                    } else {
                        pageNestedScrollConnection(
                            state = mainPagerState.pagerState,
                            orientation = androidx.compose.foundation.gestures.Orientation.Horizontal,
                        )
                    },
                    flingBehavior = flingBehavior(
                        state = mainPagerState.pagerState,
                        snapAnimationSpec = PagerNavigationSpringSpec,
                    ),
                ) { page ->
                    val isCurrentPage = page == settledPage
                    // The dropdown menus read LocalPopupMaterialBlur where they are called, i.e.
                    // inside the page, not inside the host. Scoping it to the page content puts the
                    // provider in reach of every OverlayDropdownPreference while still leaving the
                    // pager itself outside the recording it samples.
                    CompositionLocalProvider(
                        LocalPopupMaterialBlur provides rememberPopupMaterialBlurProvider(blurBackdrop),
                    ) {
                        when (page) {
                            0 -> if (contentReady || isCurrentPage) HomePager(navController, bottomInnerPadding, isCurrentPage)
                            1 -> if (contentReady || isCurrentPage) SuperUserPager(navController, bottomInnerPadding, isCurrentPage)
                            2 -> if (contentReady || isCurrentPage) ModulePager(bottomInnerPadding, isCurrentPage)
                            3 -> if (contentReady || isCurrentPage) SettingPager(navController, bottomInnerPadding, isCurrentPage)
                        }
                    }
                }
            }
        }

        if (useNavigationRail) {
            val startInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
                .only(WindowInsetsSides.Start)
            val navBarBottomPadding = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding()

            when (uiMode) {
                UiMode.Material -> androidx.compose.material3.Scaffold(
                    containerColor = pageContainerColor(MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Row {
                        SideRail(navigationBadge)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .consumeWindowInsets(startInsets)
                        ) {
                            pagerContent(navBarBottomPadding)
                        }
                    }
                }

                UiMode.Coui -> Scaffold(
                    containerColor = pageContainerColor()
                ) { _ ->
                    Row {
                        SideRail(navigationBadge)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .consumeWindowInsets(startInsets)
                        ) {
                            pagerContent(navBarBottomPadding)
                        }
                    }
                }
            }
        } else {
            // The recording COUI-Kit's floating surfaces sample. It is attached to the page
            // content below and provided to the bar from here, so the bar sits outside the
            // recording it reads. A surface composed inside the recording samples itself, which
            // overflows the HWUI render stack and takes the process down.
            val couiKitBackdrop = rememberCouiBackdrop()
            val bottomBar = @Composable {
                // Scoped here, not around the pager: the bottom bar sits outside the recorded page
                // content, so it can safely sample that recording. Providing the same provider one
                // level up made the bar sample its own layer and blew the HWUI render stack.
                CompositionLocalProvider(
                    LocalMaterialBackdrop provides rememberMaterialBackdropProvider(blurBackdrop),
                    // Read by BottomBarCouiKit. Provided here, outside the recorded content, so
                    // the bar cannot sample its own layer.
                    LocalCouiKitBackdrop provides couiKitBackdrop,
                ) {
                    // COUI-Kit first (only in Coui UI mode): it brings the floating-surface material.
                    // In Material mode, always fall through to BottomBarMaterial.
                    val handled = if (uiMode == UiMode.Coui) {
                        BottomBarCouiKit(
                            navigationBadge = navigationBadge,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        false
                    }
                    if (!handled) {
                        // No extra wrapping Box: the bar already sizes itself and the Scaffold
                        // places the bottomBar slot at the screen edge. The old fillMaxWidth box
                        // added its own height on top of the capsule.
                        BottomBar(
                            blurBackdrop = blurBackdrop,
                            backdrop = backdrop,
                            navigationBadge = navigationBadge,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            when (uiMode) {
                UiMode.Material -> androidx.compose.material3.Scaffold(
                    bottomBar = bottomBar,
                    containerColor = pageContainerColor(MaterialTheme.colorScheme.surfaceContainer)
                ) { innerPadding ->
                    pagerContent(innerPadding.calculateBottomPadding())
                }

                UiMode.Coui -> Scaffold(
                    bottomBar = bottomBar,
                    containerColor = surfaceColor,
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().couiBackdrop(couiKitBackdrop)) {
                        pagerContent(innerPadding.calculateBottomPadding())
                    }
                }
            }
        }
    }
}


@Composable
private fun MainScreenBackHandler(
    mainState: MainPagerState,
    navController: Navigator,
) {
    val isPagerBackHandlerEnabled by remember {
        derivedStateOf {
            navController.current() is Route.Main && navController.backStackSize() == 1 && mainState.selectedPage != 0
        }
    }

    val navEventState = rememberNavigationEventState(NavigationEventInfo.None)

    NavigationBackHandler(
        state = navEventState,
        isBackEnabled = isPagerBackHandlerEnabled,
        onBackCompleted = {
            mainState.animateToPage(0)
        }
    )
}
