package me.weishu.kernelsu.ui.screen.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.core.view.WindowCompat
import android.app.Activity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.suqi8.coui.kmp.basic.BasicComponentDefaults
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.FloatingActionButton
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.blur.MaterialBlurDefaults
import io.github.suqi8.coui.kmp.blur.couiMaterialBlur
import io.github.suqi8.coui.kmp.blur.isRuntimeShaderSupported
import io.github.suqi8.coui.kmp.blur.rememberLayerBackdrop
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.basic.SmallTopAppBar
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.squircle.SquircleShape
import io.github.suqi8.coui.kmp.theme.COUIRoundCorner
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.darkColorScheme
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.theme.LocalEnableBlur
import me.weishu.kernelsu.ui.util.BlurredBar
import me.weishu.kernelsu.ui.util.rememberBlurBackdrop
import me.weishu.kernelsu.data.repository.LauncherIcon

/** The popup-menu corner (`RoundFrameLayout`: 28dp at `weight_16_1_normal` 2.5). */
private val MenuCornerRadius = 28.dp
private val MenuCornerWeight = COUIRoundCorner.Normal.Weight

/** The edge-light width of a dark COUI menu (`coui_panel_shadow_edge_width_dark`, 2dp). */
private val MenuEdgeWidth = 0.8.dp

/**
 * The row artwork box. The brand marks are 150dp rasters whose art fills 89% of the square, while
 * the COUI mark fills 100%; drawing all three at one box size made COUI look larger. The box is the
 * target visual size, so the marks are scaled by their own fill ratio when drawn.
 */
// Three size tiers, because the artwork's own fill ratio differs:
//  - outline vectors (globe, Telegram, QQ, GitHub, license) fill their 24dp viewport: 28dp box
//  - the COUI mark is a 100%-fill raster: 28dp reads the same as the vectors
//  - KernelSU and SukiSU Nova are 150dp rasters whose art fills 89%, so they need 1.1x (31dp) to
//    reach the same optical size — that is the correction the user asked for.
private val RowIconSize = 28.dp
private val RowIconBox = 28.dp
private val ManagerIconSize = 31.dp

/**
 * The dark-scheme drawable of a launcher colour. A launcher alias resolves its `-night` variant
 * against the system uiMode, which is wrong for this always-dark page: a device in the light scheme
 * would put the light mark on the dark wallpaper.
 */
@androidx.annotation.DrawableRes
private fun LauncherIcon.darkMarkRes(): Int = when (this) {
    LauncherIcon.Xenon -> R.drawable.ic_mark_xenon_dark
    LauncherIcon.Warm -> R.drawable.ic_mark_warm_dark
    LauncherIcon.Muted -> R.drawable.ic_mark_muted_dark
    LauncherIcon.Mono -> R.drawable.ic_mark_mono_dark
}

@Composable
fun AboutScreenCoui(
    state: AboutUiState,
    actions: AboutScreenActions,
) {
    // The page is always dark, so the status bar icons must be the light variant no matter what the
    // app theme says: with the system-following default, a light system theme drew dark icons on the
    // dark wallpaper and they disappeared. Force light icons for as long as this page is composed
    // and hand the previous appearance back on the way out.
    val activity = LocalContext.current as? Activity
    DisposableEffect(Unit) {
        val window = activity?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        val previous = controller?.isAppearanceLightStatusBars
        controller?.isAppearanceLightStatusBars = false
        onDispose {
            if (previous != null) controller.isAppearanceLightStatusBars = previous
        }
    }
    // The page stays dark whatever the app theme is, so the wallpaper reads the same in both
    // schemes. A fixed dark scheme is used rather than a hardcoded palette: every COUI component
    // inside (rows, top bar, arrows) then resolves its own colours for a dark surface.
    COUITheme(colors = darkColorScheme()) {
        AboutScaffoldDark(state, actions)
    }
}

@Composable
private fun AboutScaffoldDark(
    state: AboutUiState,
    actions: AboutScreenActions,
) {
    val colorScheme = COUITheme.colorScheme
    // The about page is a short settings-style list, not a feed: the title sits in the app bar from
    // the start instead of flying up on scroll, so the bar is permanently in its collapsed state and
    // the band frost it draws is always at full strength.
    val scrollBehavior = COUIScrollBehavior()
    val listState = rememberLazyListState()
    // scrollBehavior is intentionally not attached to the bar (see the TopAppBar call below), so
    // nothing has to be pinned here. It is still needed for nestedScroll wiring on the list.
    val enableBlur = LocalEnableBlur.current
    // Exactly the home page's recipe: one backdrop recording the scrolling content, which the top
    // bar frosts through BlurredBar.
    val backdrop = rememberBlurBackdrop(enableBlur)
    // The cards sample a SECOND recording that holds only the wallpaper.
    //
    // A card inside the layer it samples would sample itself: on ColorOS that re-enters
    // OplusUniBackdropFilterDrawable, which faults natively on RenderThread
    // ("Mode 2 but deviceLayerCache is nullptr") and took the process down. The wallpaper sits below
    // the cards and outside the scrolling content, so recording it is both safe and correct.
    val wallBackdrop = if (enableBlur && isRuntimeShaderSupported()) rememberLayerBackdrop() else null

    // The same bar frost the home page uses: rememberBlurBackdrop records the page content and
    // BlurredBar ramps it in with the collapse. This page records the wallpaper instead, since that
    // is what scrolls underneath.

    // The bar is pinned collapsed, so the title is always in it: no need to wait for a scroll.
    val headerGone by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 300
        }
    }
    val titleVisible = true

    val launcherIcon = LauncherIcon.fromKey(
        me.weishu.kernelsu.data.repository.SettingsRepositoryImpl().launcherIcon,
    )

    Scaffold(
        topBar = {
            BlurredBar(backdrop = backdrop, scrollBehavior = scrollBehavior) {
            // SmallTopAppBar, not TopAppBar, and that is what makes the back button draggable.
            //
            // TopAppBar wraps both slots in CompositionLocalProvider(LocalGestureHold provides
            // gestureHold): every icon it hosts acquires the hold on press, and that hold wins the
            // down event in PointerEventPass.Initial, so a drag started on the button never reaches
            // it. SmallTopAppBar has no such provider — its navigationIcon keeps the full pointer
            // stream, which is what couiTouchMotion needs to stretch and drag the button.
            //
            // It also settles the collapse question for free: SmallTopAppBar keeps
            // heightOffsetLimit at 0, so the bar is permanently in its collapsed state and the title
            // sits right of the back button. That is exactly the wanted behaviour here, and it is the
            // bar this page shipped with before the redesign.
            SmallTopAppBar(
            //
                title = state.title,
                scrollBehavior = scrollBehavior,
                color = Color.Transparent,
                titleColor = colorScheme.labelPrimary.copy(alpha = if (titleVisible) 1f else 0f),
                navigationIcon = {
                    // Plain COUI IconButton. The touch motion is not attached here: couiTouchMotion
                    // is internal to COUI and each component applies it itself. What makes the button
                    // draggable on this page is SmallTopAppBar — it does not inject LocalGestureHold,
                    // so the button keeps the full pointer stream instead of losing the down event to
                    // the bar's hold gesture.
                    val rtl = LocalLayoutDirection.current
                    IconButton(
                        onClick = actions.onBack,
                    ) {
                        Icon(
                            modifier = Modifier.graphicsLayer {
                                if (rtl == LayoutDirection.Rtl) scaleX = -1f
                            },
                            imageVector = COUIIcons.Back,
                            contentDescription = null,
                            tint = colorScheme.labelPrimary,
                        )
                    }
                },
                showDivider = false,
            )
            }
        },
        popupHost = { },
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
    ) { innerPadding ->
        Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
            WallpaperLayer(backdrop = wallBackdrop)

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .scrollEndHaptic()
                    .overScrollVertical()
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = innerPadding.calculateTopPadding(),
                ),
                overscrollEffect = null,
            ) {
                item(key = "header") {
                    AboutHeader(
                        appName = state.appName,
                        versionName = state.versionName,
                        launcherIcon = launcherIcon,
                    )
                }
                item(key = "sites") {
                    AboutSection(entries = state.sites, backdrop = wallBackdrop, onOpenLink = actions.onOpenLink)
                }
                item(key = "projects") {
                    AboutSection(entries = state.projects, backdrop = wallBackdrop, onOpenLink = actions.onOpenLink)
                }
                item(key = "thanks") {
                    AboutSection(entries = state.thanks, backdrop = wallBackdrop, onOpenLink = actions.onOpenLink)
                }
                item(key = "footer") {
                    Spacer(
                        Modifier.height(
                            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                                    WindowInsets.captionBar.asPaddingValues().calculateBottomPadding() +
                                    28.dp,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun WallpaperLayer(backdrop: LayerBackdrop?) {
    Image(
        modifier = if (backdrop != null) {
            Modifier.fillMaxSize().layerBackdrop(backdrop)
        } else {
            Modifier.fillMaxSize()
        },
        painter = painterResource(id = R.drawable.about_wallpaper),
        contentDescription = null,
        contentScale = ContentScale.Crop,
    )
}

@Composable
private fun AboutHeader(
    appName: String,
    versionName: String,
    launcherIcon: LauncherIcon,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // The icon the user picked for the launcher, on its own: no plate behind it. A plate would
        // swallow the transparent margin the adaptive foregrounds already carry. The dark variant is
        // referenced explicitly because this page is always dark, while a -night qualifier would
        // resolve against the system uiMode instead. The mark only fills 35% of its 108dp viewport,
        // so the box is enlarged past the visual size the header needs.
        // The mark only paints 35% of its 108dp viewport, so a 200dp box still leaves a wide
        // transparent band below the art. Negative padding pulls the name up onto the actual glyph.
        Image(
            modifier = Modifier
                .size(200.dp)
                .offset(y = 34.dp),
            painter = painterResource(id = launcherIcon.darkMarkRes()),
            contentDescription = null,
        )
        Text(
            modifier = Modifier.padding(top = 0.dp),
            text = appName,
            // A pale violet a shade above the wallpaper's own tone: the name reads as part of the
            // background rather than as white type stamped on it.
            color = Color(0xFFD9D2F0),
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
        )
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                // Pushes the three cards down together: this is the only gap between the header
                // block and the first card, so one number moves the whole group.
                .padding(bottom = 76.dp),
            text = versionName,
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun AboutSection(
    entries: List<AboutEntry>,
    backdrop: LayerBackdrop?,
    onOpenLink: (String) -> Unit,
) {
    Column(modifier = Modifier.padding(bottom = 16.dp)) {
        MenuMaterialCard(backdrop = backdrop) {
            entries.forEachIndexed { index, entry ->
                ArrowPreference(
                    title = entry.title,
                    summary = entry.description,
                    startAction = { AboutRowIcon(entry) },
                    enabled = entry.url != null,
                    // The manager rows shift their mark 1dp left; their title and summary ride along
                    // with it so the text column stays aligned with the other rows.
                    insideMargin = if (entry.managerIcon) {
                        BasicComponentDefaults.InsideMargin.let { base ->
                            androidx.compose.foundation.layout.PaddingValues(
                                start = base.calculateStartPadding(LocalLayoutDirection.current) - 1.dp,
                                top = base.calculateTopPadding(),
                                end = base.calculateEndPadding(LocalLayoutDirection.current),
                                bottom = base.calculateBottomPadding(),
                            )
                        }
                    } else {
                        BasicComponentDefaults.InsideMargin
                    },
                    onClick = entry.url?.let { url -> { onOpenLink(url) } },
                )
                if (index != entries.lastIndex) {
                    MenuRowDivider()
                }
            }
        }
    }
}

@Composable
private fun AboutRowIcon(entry: AboutEntry) {
    // Every mark is drawn in the same box. Brand rasters are already square and full-bleed;
    // single-colour vectors are tinted so the column reads as one family.
    Image(
        modifier = Modifier
            .size(
                when {
                    entry.managerIcon -> ManagerIconSize
                    entry.tintIcon -> RowIconBox
                    else -> RowIconSize
                },
            )
            // The raster marks carry a little transparent margin on their left, so they start a
            // hair right of the outline icons; this nudges the mark, and the title with it, back onto
            // the same optical column.
            .then(if (entry.managerIcon) Modifier.offset(x = (-1).dp) else Modifier),
        painter = painterResource(id = entry.iconRes),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        // Single-colour vectors (globe, Telegram, QQ, GitHub, license) are tinted white so they read
        // on the dark card. Brand art — KernelSU's supplied PNG and SukiSU Nova's mascot — keeps its
        // own palette; tinting KernelSU's would collapse it into a solid square.
        colorFilter = if (entry.tintIcon) ColorFilter.tint(Color.White) else null,
    )
}

@Composable
private fun MenuRowDivider() {
    // Same inset the settings page uses: the rule starts after the leading artwork and stops at the
    // card's inner padding instead of running into the right edge.
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 58.dp, end = 16.dp)
            .height(0.33.dp)
            .background(Color.White.copy(alpha = 0.12f)),
    )
}

/**
 * The ColorOS 17 popup-menu material as a card: the dark popup blur preset
 * ([MaterialBlurDefaults.popup] with `isDark = true`: 160px Kawase blur, `#99262626` mix and blend
 * colours through the glow-overlay mode) plus the menu's edge lighting, which is what gives the
 * plate its top and bottom highlight.
 */
@Composable
private fun MenuMaterialCard(
    backdrop: LayerBackdrop?,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape: Shape = remember { SquircleShape(MenuCornerRadius, MenuCornerWeight) }
    val style = remember { MaterialBlurDefaults.popup(isDark = true) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            // The plate fill first, then the blur on top of it. couiMaterialBlur paints the blurred
            // backdrop plus the COUI mix/blend colours; on its own that leaves the card reading as
            // bare wallpaper wherever the blur is weak, so the popup fill (@coui_popup_window_
            // background, #99262626 in the dark scheme) goes underneath.
            .background(Color(0x99262626), shape)
            .then(
                if (backdrop != null) {
                    Modifier.couiMaterialBlur(backdrop = backdrop, style = style, shape = shape)
                } else {
                    Modifier
                },
            )
            .clip(shape)
            .menuEdgeHighlight(shape)
            .padding(vertical = 4.dp),
        content = content,
    )
}

/**
 * The menu's edge lighting.
 *
 * ColorOS 17 draws this with `COUIShadowEdgeDrawable` (`EDGE_STYLE_2` / `SHADOW_STYLE_2`, line
 * alpha 0.4 in the dark scheme). Its `GradientStrokeStyleSpec` describes a **white line whose
 * alpha varies along the perimeter** — not a coloured gradient:
 *
 *  - `rectLineAlpha = [0.7, 0.6]`: the line sits at 70% at one end of its run and 60% at the other;
 *  - `rectLineFade = [0.18, 0.35, 0.25, 0.25]`: how far each of the four sides keeps its light
 *    before fading out over the rest of the perimeter.
 *
 * That produces exactly the look asked for: the top edge and the bottom edge are lit, and the two
 * sides only catch the short spill of light where those runs end. There is no broad side glow
 * because the fade lengths are a fraction of the whole perimeter, not of one side.
 *
 * Implemented as a swept alpha gradient (white line, alpha varying by position along the path), so
 * the light is a pure opacity ramp rather than a colour shift.
 */
@Composable
private fun Modifier.menuEdgeHighlight(shape: Shape): Modifier = this.drawWithCache {
    val outline = shape.createOutline(size, layoutDirection, this)
    val path = Path().apply { addOutline(outline) }

    // A hairline: the COUI dark preset is 2dp of line at 40% alpha, which already reads as a thin
    // rim; 0.8dp at the alphas below keeps it from becoming a visible frame.
    val stroke = Stroke(width = MenuEdgeWidth.toPx() * 2f)

    // Vertical alpha ramp — light falling from straight above, not a diagonal or swept light.
    //
    // ColorOS 17's GradientStrokeStyleSpec is a white line whose ALPHA varies along the perimeter
    // (rectLineAlpha [0.7, 0.6], rectLineFade [0.18, 0.35, 0.25, 0.25]); it is not a colour ramp.
    // A plain vertical gradient reproduces that reading: the top edge is lit, the bottom edge is lit
    // a little less, and the two sides only keep whatever the top/bottom runs spill into them — so
    // the sides stay almost dark instead of carrying a broad glow.
    val brush = Brush.verticalGradient(
        0f to Color.White.copy(alpha = 0.50f),
        0.10f to Color.White.copy(alpha = 0.22f),
        0.50f to Color.White.copy(alpha = 0.04f),
        0.90f to Color.White.copy(alpha = 0.18f),
        1f to Color.White.copy(alpha = 0.42f),
    )

    onDrawWithContent {
        drawContent()
        drawPath(path = path, brush = brush, style = stroke)
    }
}
