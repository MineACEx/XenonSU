package me.weishu.kernelsu.ui.component.bottombar

import android.os.Build
import android.util.Log
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
import com.itos.coui.backdrop.CouiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import com.itos.coui.effect.CouiFloatingRenderer
import com.itos.coui.effect.CouiFloatingSurface
import com.itos.coui.effect.LocalCouiContourGlowEnabled
import com.itos.coui.effect.SpotlightPreset
import com.itos.coui.effect.couiFloatingSurface
import com.itos.coui.effect.couiNavigationFeedback
import com.itos.coui.effect.rememberCouiSpotlight
import com.itos.coui.motion.couiPressMotion
import com.itos.coui.motion.couiTouchMotion
import com.itos.coui.motion.rememberCouiPressMotion
import com.itos.coui.motion.rememberCouiTouchMotion
import com.itos.coui.navigation.CouiNavigationBarDefaults
import com.itos.coui.shape.CouiCapsuleShape
import com.itos.coui.theme.CouiTheme
import me.weishu.kernelsu.ui.LocalMainPagerState
import me.weishu.kernelsu.ui.theme.LocalAppDarkTheme
import me.weishu.kernelsu.ui.util.LocalCustomBgLivePreview
import me.weishu.kernelsu.ui.util.LocalCustomBgState

/**
 * The bottom navigation as a COUI-Kit floating surface.
 *
 * Built from the renderer's own primitives rather than the library's NavigationBar: that
 * component is a different composition and does not produce this capsule. What the capsule is
 * made of, in order:
 *
 *  - couiFloatingSurface: the glass body. It reads a real backdrop of the page and draws the
 *    material with a runtime shader, so it refracts content instead of tinting a flat colour.
 *  - CouiFloatingSurface: the geometry handed to that shader each frame, which is what lets the
 *    body follow the finger.
 *  - couiTouchMotion / couiPressMotion: the rubber-band drag and the press scale.
 *  - rememberCouiSpotlight: the light that follows a press across the surface.
 *  - contentLayer: the body is recorded so the light can be clipped to it.
 *
 * Icons, labels and the order of the tabs stay the app's own.
 */
@Composable
internal fun BottomBarCouiKit(
    navigationBadge: NavigationBadgeState,
    modifier: Modifier = Modifier,
): Boolean {
    if (Build.VERSION.SDK_INT < 34) return false

    val pager = LocalMainPagerState.current
    val renderer = remember {
        runCatching { CouiFloatingRenderer.standalone() }.getOrElse { error ->
            Log.w("BottomBarCouiKit", "renderer unavailable", error)
            null
        }
    } ?: return false

    // The recording attached to the page by MainActivity. Creating one here instead produced an
    // object nothing had drawn into, and the shader rendered that empty sample as a black slab.
    val backdrop: CouiBackdrop = LocalCouiKitBackdrop.current ?: return false

    // The app's own dark resolve, not the library's: forcing dark while the system is light
    // used to leave this bar light.
    val dark = LocalAppDarkTheme.current
    CouiTheme(darkTheme = dark) {
        CouiNavigationCapsule(
            selectedIndex = pager.selectedPage.coerceIn(BottomBarDestination.entries.indices),
            onSelection = { index -> pager.animateToPage(index) },
            badges = navigationBadge,
            backdrop = backdrop,
            renderer = renderer,
            modifier = modifier,
        )
    }
    return true
}

@Composable
private fun CouiNavigationCapsule(
    selectedIndex: Int,
    onSelection: (Int) -> Unit,
    badges: NavigationBadgeState,
    backdrop: CouiBackdrop,
    renderer: CouiFloatingRenderer,
    modifier: Modifier = Modifier,
) {
    val dark = CouiTheme.isDark
    val density = LocalDensity.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val contour = LocalCouiContourGlowEnabled.current
    val style = CouiNavigationBarDefaults.transparentActionStyle(dark)
    val bgState = LocalCustomBgState.current
    val livePreview = LocalCustomBgLivePreview.current
    val tabOpacity = (livePreview?.tabBarOpacityOverride ?: bgState.tabBarOpacity).coerceIn(0.10f, 1.0f)
    val tabBlurRadius = (livePreview?.tabBarBlurRadiusOverride ?: bgState.tabBarBlurRadius).coerceIn(0f, 80f)
    val opacityScale = tabOpacity / 0.72f
    // `extension` grows the shader's sampling area past the capsule so the refraction at the
    // edge has pixels to bend; 4dp is what the library's own navigation bar uses.
    val material = style.material.copy(
        index = 1,
        extension = with(density) { 4.dp.roundToPx() },
        firstColor = style.material.firstColor.copy(
            alpha = (style.material.firstColor.alpha * opacityScale).coerceIn(0.05f, 1f),
        ),
        secondColor = style.material.secondColor.copy(
            alpha = (style.material.secondColor.alpha * opacityScale).coerceIn(0.02f, 1f),
        ),
        blurRadius = tabBlurRadius,
    )
    val shadow = style.shadow.copy(smoothCorner = true)
    val contentLayer = rememberGraphicsLayer()
    val motion = rememberCouiTouchMotion(expanded = true)
    val press = rememberCouiPressMotion()
    val (lightInput, drawLight) = rememberCouiSpotlight(
        interactive = true,
        preset = SpotlightPreset.OpaqueSmall2,
        dark = dark,
        color = material.lightColor,
    )
    var capsuleSize by remember { mutableStateOf(IntSize.Zero) }
    var preview by remember { mutableIntStateOf(-1) }
    val select by rememberUpdatedState(onSelection)
    // The gesture bar already reserves the bottom; adding the capsule margin on top of it
    // pushed the bar up the screen on devices that have one.
    val bottomMargin = if (WindowInsets.tappableElement.getBottom(density) > 0) 0.dp else 8.dp

    Box(
        modifier = modifier.fillMaxWidth()
            .windowInsetsPadding(WindowInsets.tappableElement.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            // The same margin on the three sides that touch the screen edge. The sides used to
            // be 16dp while the bottom carried the extra inset, so the capsule sat wider than it
            // was tall off the edge and read as off-centre.
            .padding(start = 16.dp + bottomMargin, end = 16.dp + bottomMargin, top = 16.dp, bottom = 16.dp + bottomMargin),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.widthIn(max = 400.dp).fillMaxWidth().height(56.dp)
                .onSizeChanged { capsuleSize = it }
                .couiFloatingSurface(backdrop, renderer, material, shadow, CouiCapsuleShape, contentLayer, contour) {
                    CouiFloatingSurface(
                        bounds = Rect(
                            Offset(motion.translationX.value, motion.translationY.value),
                            capsuleSize.toSize(),
                        ),
                        scaleX = motion.scaleX.value + press.scale.value - 1f,
                        scaleY = motion.scaleY.value + press.scale.value - 1f,
                    )
                },
        ) {
            // COUI's navigation content is pure black on the light surface and pure white on
            // the dark one; the alpha difference is what reads as selected.
            val foreground = if (dark) Color.White else Color.Black
            Row(
                Modifier.fillMaxSize()
                    .graphicsLayer {
                        translationX = motion.translationX.value
                        translationY = motion.translationY.value
                        scaleX = motion.scaleX.value + press.scale.value - 1f
                        scaleY = motion.scaleY.value + press.scale.value - 1f
                    }
                    .couiTouchMotion(motion, expanded = true)
                    .couiPressMotion(press)
                    .then(lightInput)
                    .drawWithContent { contentLayer.record { this@drawWithContent.drawContent() } }
                    .drawBehind { drawLight?.invoke(this) }
                    .padding(horizontal = 12.dp)
                    .pointerInput(BottomBarDestination.entries.size, rtl) {
                        fun hit(x: Float): Int {
                            val count = BottomBarDestination.entries.size
                            val index = (x / size.width * count).toInt().coerceIn(0, count - 1)
                            return if (rtl) count - 1 - index else index
                        }
                        detectHorizontalDragGestures(
                            onDragStart = { preview = hit(it.x) },
                            onDragEnd = {
                                if (preview >= 0) select(preview)
                                preview = -1
                            },
                            onDragCancel = { preview = -1 },
                            onHorizontalDrag = { change, _ -> preview = hit(change.position.x) },
                        )
                    }
                    .selectableGroup(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BottomBarDestination.entries.forEachIndexed { index, destination ->
                    val selected = (if (preview >= 0) preview else selectedIndex) == index
                    val color = foreground.copy(alpha = if (selected) 230f / 255f else 184f / 255f)
                    val interaction = remember { MutableInteractionSource() }
                    Column(
                        Modifier.weight(1f).height(48.dp)
                            .couiNavigationFeedback(dark, interaction)
                            .selectable(selected, interaction, null, role = Role.Tab) { select(index) }
                            .padding(top = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        CompositionLocalProvider(
                            androidx.compose.material3.LocalContentColor provides color,
                        ) {
                            val icon = if (selected) destination.icon else destination.iconUnselected
                            val slotId = bottomNavSlotId(index)
                            if (Build.VERSION.SDK_INT >= 34) {
                                CouiNavIcon(slotId, icon, color, navigationBadgeCountFor(index, badges))
                            } else {
                                me.weishu.kernelsu.ui.screen.plugin.PluginSlotIcon(
                                    slotId = slotId,
                                    fallbackVector = icon,
                                    contentDescription = null,
                                    tint = color,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        androidx.compose.material3.Text(
                            text = me.weishu.kernelsu.ui.screen.plugin.pluginString(bottomNavSlotId(index), destination.label),
                            color = color,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun bottomNavSlotId(index: Int): String = when (index) {
    0 -> "nav_home"
    1 -> "nav_superuser"
    2 -> "nav_extensions"
    3 -> "nav_settings"
    else -> "nav_tab_$index"
}

/** The tab icon with COUI's own badge, when there is a count to show. */
@Composable
private fun CouiNavIcon(
    slotId: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    badge: Int?,
) {
    if (badge == null) {
        me.weishu.kernelsu.ui.screen.plugin.PluginSlotIcon(
            slotId = slotId,
            fallbackVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(24.dp),
        )
        return
    }
    androidx.compose.material3.BadgedBox(
        badge = {
            androidx.compose.material3.Badge {
                androidx.compose.material3.Text(badge.toString())
            }
        },
    ) {
        me.weishu.kernelsu.ui.screen.plugin.PluginSlotIcon(
            slotId = slotId,
            fallbackVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(24.dp),
        )
    }
}
