package me.weishu.kernelsu.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import io.github.suqi8.coui.kmp.blur.Backdrop
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.blur.MaterialBlendMode
import io.github.suqi8.coui.kmp.blur.MaterialBlurStyle
import io.github.suqi8.coui.kmp.blur.ViewBlurStyle
import io.github.suqi8.coui.kmp.blur.couiMaterialBlur
import io.github.suqi8.coui.kmp.blur.couiViewBlur
import io.github.suqi8.coui.kmp.blur.isRuntimeShaderSupported
import io.github.suqi8.coui.kmp.blur.rememberLayerBackdrop
import io.github.suqi8.coui.kmp.effect.MaterialBackdropProvider
import io.github.suqi8.coui.kmp.effect.MaterialBackdropSpec
import io.github.suqi8.coui.kmp.effect.MaterialBlurBlendMode
import io.github.suqi8.coui.kmp.effect.MaterialBlurProvider
import io.github.suqi8.coui.kmp.effect.MaterialBlurSpec
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * The COUI 17 material-blur bridges for the manager shell.
 *
 * coui-ui has no backdrop capture of its own: LocalMaterialBackdrop and LocalPopupMaterialBlur are
 * null by default, and every component then keeps its opaque fill. Without these providers the
 * floating bottom bar, the buttons and the dropdown menus never blur.
 */

/** Records the app content into a backdrop the bars and buttons can sample. */
@Composable
fun rememberAppBackdrop(enabled: Boolean): LayerBackdrop? {
    if (!enabled || !isRuntimeShaderSupported()) return null
    val bgState = LocalCustomBgState.current
    val livePreview = LocalCustomBgLivePreview.current
    val background = COUITheme.colorScheme.backgroundWithCard
    return rememberLayerBackdrop {
        if (bgState.active && bgState.bitmap != null) {
            drawCustomBackground(bgState, dimOverride = livePreview?.dimOverride)
        } else {
            drawRect(background)
        }
        drawContent()
    }
}

/** Bridges the page backdrop to coui-ui LocalMaterialBackdrop (bars, FABs, toolbars, buttons). */
@Composable
fun rememberMaterialBackdropProvider(backdrop: Backdrop?): MaterialBackdropProvider? {
    val active = backdrop != null && isRuntimeShaderSupported()
    return remember(backdrop, active) {
        if (active && backdrop != null) {
            MaterialBackdropProvider { spec, shape ->
                Modifier.couiViewBlur(backdrop = backdrop, style = spec.toViewBlurStyle(), shape = shape)
            }
        } else {
            null
        }
    }
}

/** Bridges the page backdrop to coui-ui LocalPopupMaterialBlur (dropdowns, list popups, menus). */
@Composable
fun rememberPopupMaterialBlurProvider(backdrop: Backdrop?): MaterialBlurProvider? {
    val active = backdrop != null && isRuntimeShaderSupported()
    val bgState = LocalCustomBgState.current
    val livePreview = LocalCustomBgLivePreview.current
    val tabOpacity = (livePreview?.tabBarOpacityOverride ?: bgState.tabBarOpacity).coerceIn(0.10f, 1.0f)
    val tabBlurRadius = (livePreview?.tabBarBlurRadiusOverride ?: bgState.tabBarBlurRadius).coerceIn(0f, 80f)
    return remember(backdrop, active, tabOpacity, tabBlurRadius) {
        if (active && backdrop != null) {
            MaterialBlurProvider { spec, shape ->
                Modifier.couiMaterialBlur(
                    backdrop = backdrop,
                    style = spec.toMaterialBlurStyle(
                        opacity = tabOpacity,
                        blurRadiusPxOverride = tabBlurRadius,
                    ),
                    shape = shape,
                )
            }
        } else {
            null
        }
    }
}

private fun MaterialBackdropSpec.toViewBlurStyle(): ViewBlurStyle = ViewBlurStyle(
    blurRadiusPx = blurRadiusPx,
    layer1 = layer1,
    mode1 = mode1,
    layer2 = layer2,
    mode2 = mode2,
)

private fun MaterialBlurSpec.toMaterialBlurStyle(
    opacity: Float = 0.72f,
    blurRadiusPxOverride: Float = 36f,
): MaterialBlurStyle {
    val opacityScale = opacity / 0.72f
    val resolvedBlurPx = if (blurRadiusPxOverride <= 0.5f) {
        0f
    } else {
        (blurRadiusPx * (blurRadiusPxOverride / 36f)).coerceIn(1f, 180f)
    }
    return MaterialBlurStyle(
        blurRadiusPx = resolvedBlurPx,
        mixColor = mixColor.copy(alpha = (mixColor.alpha * opacityScale).coerceIn(0.05f, 1f)),
        blendColor = blendColor.copy(alpha = (blendColor.alpha * opacityScale).coerceIn(0.02f, 1f)),
        blendMode = when (blendMode) {
            MaterialBlurBlendMode.Overlay -> MaterialBlendMode.Overlay
            MaterialBlurBlendMode.ColorDodge -> MaterialBlendMode.ColorDodge
            MaterialBlurBlendMode.GlowOverlay -> MaterialBlendMode.GlowOverlay
            MaterialBlurBlendMode.GlowColorDodge -> MaterialBlendMode.GlowColorDodge
        },
    )
}
