package me.weishu.kernelsu.ui.util

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import io.github.suqi8.coui.kmp.basic.ScrollBehavior
import io.github.suqi8.coui.kmp.blur.BlendColorEntry
import io.github.suqi8.coui.kmp.blur.BlurColors
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.blur.ProgressiveBlur
import io.github.suqi8.coui.kmp.blur.isRuntimeShaderSupported
import io.github.suqi8.coui.kmp.blur.progressiveTextureBlur
import io.github.suqi8.coui.kmp.blur.rememberLayerBackdrop
import io.github.suqi8.coui.kmp.shader.isRenderEffectSupported
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun rememberBlurBackdrop(enableBlur: Boolean): LayerBackdrop? {
    if (!enableBlur || !isRenderEffectSupported()) return null
    val bgState = LocalCustomBgState.current
    val livePreview = LocalCustomBgLivePreview.current
    val surfaceColor = COUITheme.colorScheme.backgroundWithCard
    return rememberLayerBackdrop {
        // Always paint an opaque base into the backdrop recording (custom wallpaper when active,
        // theme surface otherwise). Leaving transparent pixels causes top-bar ghosting and dark
        // halos when cards scroll under BlurredBar.
        if (bgState.active && bgState.bitmap != null) {
            drawCustomBackground(bgState, dimOverride = livePreview?.dimOverride)
        } else {
            drawRect(surfaceColor)
        }
        drawContent()
    }
}

/**
 * The progressive edge blur behind a bar, strongest at the screen edge and clear at its far side.
 *
 * This is the effect SukiSU Nova calls `rememberProgressiveBarBlurModifier`: the content scrolls
 * out of blur instead of meeting a hard line, which is what makes the top bar read as immersive
 * rather than as an opaque slab. COUI ships the same primitives, so the manager gets the identical
 * treatment from `coui-blur` without a local port.
 *
 * @param tint the bar's own surface colour, mixed over the frost so text stays readable.
 * @param tintAlpha how strongly [tint] covers the frost; lower values show more of the page.
 */
@Composable
fun rememberProgressiveBarBlurModifier(
    backdrop: LayerBackdrop?,
    tint: Color = COUITheme.colorScheme.backgroundWithCard,
    tintAlpha: Float = 0.16f,
    blurRadius: Float = BarBlurRadius,
    // The ramp ends short of the bar's bottom edge. COUI's own bars sit over a page that already
    // continues past them, so "fade to zero at 100%" is invisible there; in this shell the blur
    // layer ends exactly at the bar, so a ramp that reached 100% was still at full strength on the
    // last row and stopped dead. Finishing at 85% leaves a clear margin before the edge.
    gradient: ProgressiveBlur = BarGradient,
): Modifier {
    if (backdrop == null || !isRuntimeShaderSupported()) return Modifier
    // Remembered: building the shader modifier on every recomposition reallocates the render
    // effect and the layer, which showed up as a flicker while the bar tracked the scroll.
    // Both the colour list and the resulting modifier are remembered: a fresh BlurColors instance
    // per recomposition failed the modifier's equality check, so the draw node rebuilt its shader
    // and render effects on every scroll frame. That rebuild is the flicker.
    val blurColors = remember(tint, tintAlpha) {
        BlurColors(
            blendColors = listOf(BlendColorEntry(color = tint.copy(alpha = tintAlpha))),
        )
    }
    return remember(backdrop, blurRadius, gradient, blurColors) {
        Modifier.progressiveTextureBlur(
            backdrop = backdrop,
            shape = RectangleShape,
            blurRadius = blurRadius,
            gradient = gradient,
            colors = blurColors,
        )
    }
}

/** COUI `coui_navigation_bar_blur_radius` / SukiSU `BarBlurRadius`. */
const val BarBlurRadius = 25f

/**
 * Top-edge ramp that reaches zero before the bar's bottom edge, so the frost cannot end on a
 * visible horizontal step.
 */
val BarGradient: ProgressiveBlur = ProgressiveBlur(
    angle = 90f,
    startFraction = 0f,
    endFraction = 0.85f,
    curve = 1.4f,
)

/** A softer frost for the floating capsule, which must stay translucent. */
const val FloatingBarBlurRadius = 12f

/**
 * The bar's backdrop, using the progressive edge blur when the runtime shader is available and
 * falling back to a flat translucent tint when it is not.
 */
@Composable
fun BlurredBar(
    backdrop: LayerBackdrop?,
    blurActive: Boolean = true,
    tint: Color = Color.Transparent,
    tintAlpha: Float = 0f,
    scrollBehavior: ScrollBehavior? = null,
    content: @Composable () -> Unit,
) {
    val surfaceColor = COUITheme.colorScheme.backgroundWithCard
    val blurModifier = if (blurActive && backdrop != null) {
        rememberProgressiveBarBlurModifier(
            backdrop = backdrop,
            tint = tint,
            tintAlpha = tintAlpha,
        )
    } else {
        Modifier
    }

    // Ported from SukiSU Nova's BlurredBar: the frost is faded in with the collapse instead of
    // being drawn at full strength all the time. That is what hides the residual shimmer — at rest
    // the band is invisible, so there is nothing to flicker against, and it only appears once
    // content is actually scrolling underneath. A bar without a scroll behavior keeps the band at
    // full alpha, which is the pinned-bar behaviour.
    val bandProgress = LocalTopBarBandProgress.current
    val bandAlpha: () -> Float = remember(scrollBehavior, bandProgress) {
        {
            val state = scrollBehavior?.state
            when {
                state == null -> bandProgress.fraction.coerceIn(0f, 1f)
                state.heightOffsetLimit == 0f -> 1f
                else -> (state.collapsedFraction * 3f).coerceIn(0f, 1f)
            }
        }
    }
    val bandVisible = blurActive && backdrop != null
    val customBgActive = LocalCustomBgActive.current

    Box(modifier = Modifier) {
        // A separate full-size layer: the fade must only affect the band, never the bar content
        // drawn on top of it.
        Box(
            modifier = Modifier
                .matchParentSize()
                // The layer has to wrap the blur modifier (outermost) for its alpha to apply.
                .graphicsLayer { alpha = if (bandVisible) bandAlpha() else 1f }
                .then(blurModifier),
        )
        // The soft gradient over the frost, ported from Nova's TopBarVeil: a weak surface tint at
        // the very top that clears towards the bottom of the bar. Skip it when a custom wallpaper
        // is active so the top bar stays pure without a white/black semi-transparent gradient band.
        if (bandVisible && !customBgActive) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = bandAlpha() }
                    .background(
                        Brush.verticalGradient(
                            0f to surfaceColor.copy(alpha = 0.55f),
                            0.45f to surfaceColor.copy(alpha = 0.18f),
                            1f to Color.Transparent,
                        )
                    ),
            )
        }
        content()
    }
}
