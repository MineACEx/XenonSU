package me.weishu.kernelsu.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import io.github.suqi8.coui.kmp.blur.BlendColorEntry
import io.github.suqi8.coui.kmp.blur.BlurColors
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.blur.isRuntimeShaderSupported
import io.github.suqi8.coui.kmp.blur.progressiveTextureBlur
import io.github.suqi8.coui.kmp.squircle.SquircleShape
import io.github.suqi8.coui.kmp.theme.COUIRoundCorner
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * The frosted backing for a round toolbar button.
 *
 * Pass the result as [io.github.suqi8.coui.kmp.basic.IconButton]'s `modifier`. Modifier order is
 * draw order, and a modifier reaches the button's own Box from the outside, so the blur is painted
 * **below** the COUI material panel that the button applies internally. That order matters:
 * `COUIMaterialEffect.materialPanel` paints FilterLight1 (#66333333, ColorDodge) and FilterLight2
 * (#99F5F5F5, Luminosity) over whatever is beneath the icon, and those two layers are ~76% opaque
 * together. A blur drawn on top of them would be invisible; underneath them it is exactly what
 * those blends need to read as glass instead of as a flat white disc.
 *
 * `progressiveTextureBlur`, not `couiViewBlur`: the latter rebuilds its backdrop with
 * `drawBackdrop`, which re-records the layer for every node using it. Inside the page's own
 * `layerBackdrop` block that recurses through RenderNode until the render stack overflows and the
 * process dies with SIGSEGV in RenderThread. The toolbar sits outside the recording, but keeping to
 * the same primitive as [me.weishu.kernelsu.ui.util.BlurredBar] keeps the whole top bar on one code
 * path. Nothing is drawn when the device lacks runtime shaders or the page has no backdrop.
 *
 * @param backdrop The page backdrop from [me.weishu.kernelsu.ui.util.rememberBlurBackdrop].
 * @param size The button's edge length; a square button's corner radius is half of it.
 */
@Composable
fun Modifier.toolbarButtonFrost(backdrop: LayerBackdrop?, size: Dp): Modifier {
    if (backdrop == null) return this
    if (!remember { isRuntimeShaderSupported() }) return this
    val shape: Shape = remember(size) { SquircleShape(size / 2, COUIRoundCorner.CircularWeight) }
    val surface = COUITheme.colorScheme.backgroundWithCard
    // A single flat colour layer at low alpha: the bar behind a toolbar button is a uniform band, so
    // a directional ramp would make neighbouring buttons look different. This is what keeps the
    // disc reading as smoked glass rather than as a hole punched in the bar.
    val colors = remember(surface) {
        BlurColors(blendColors = listOf(BlendColorEntry(color = surface.copy(alpha = 0.16f))))
    }
    return remember(backdrop, shape, colors, size) {
        Modifier.progressiveTextureBlur(
            backdrop = backdrop,
            shape = shape,
            blurRadius = ToolbarButtonBlurRadius,
            gradient = io.github.suqi8.coui.kmp.blur.ProgressiveBlur(
                angle = 90f,
                startFraction = 0f,
                endFraction = 1f,
                curve = 1f,
            ),
            colors = colors,
        )
    }
}

/**
 * A 40dp disc needs far less blur than the full-width bar it sits in. COUI's immersive toolbar tier
 * is 25px across the whole band; at this size that washes the button out completely.
 */
private const val ToolbarButtonBlurRadius = 14f
