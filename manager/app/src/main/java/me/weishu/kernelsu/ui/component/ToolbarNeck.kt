package me.weishu.kernelsu.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.graphics.Color
import io.github.suqi8.coui.kmp.basic.SearchBarMetaballShader
import io.github.suqi8.coui.kmp.shader.RuntimeShader
import io.github.suqi8.coui.kmp.shader.isRuntimeShaderSupported

/**
 * Water-drop necks between adjacent round toolbar buttons.
 *
 * COUI already draws this for its search bar, its floating navigation bar and its accessory bar;
 * all three call [SearchBarMetaballShader.drawNeck], which blends two rounded-rect distance fields
 * with a polynomial smooth minimum and paints only the neck the merge adds outside both shapes. A
 * circular button is a capsule whose corner radius is its half-height, so the same shader serves
 * both without modification.
 *
 * Nothing is merged and no gesture is taken. The buttons keep the pointer stream they already have
 * (COUI's SmallTopAppBar forwards it, which is what makes them draggable in the first place); this
 * only watches where each one ended up and paints the bridge between neighbours that are close.
 */
object ToolbarNeck {

    private const val NeckStartFactor = 3.4f
    private const val NeckEndFactor = 2.05f

    /**
     * How strong a neck should be for two discs of [radiusPx] whose centres are [distancePx] apart.
     *
     * Zero until they are close enough to obviously belong together, rising to full as they nearly
     * touch, so the effect appears while the user is still dragging rather than snapping on at
     * contact.
     */
    fun strength(distancePx: Float, radiusPx: Float): Float {
        if (radiusPx <= 0f) return 0f
        val start = radiusPx * NeckStartFactor
        val end = radiusPx * NeckEndFactor
        val raw = when {
            distancePx >= start -> 0f
            distancePx <= end -> 1f
            else -> (start - distancePx) / (start - end)
        }
        return raw.coerceIn(0f, 1f)
    }
}

/**
 * Holds where each toolbar button sits and draws a neck between every pair whose circles are close.
 *
 * Call [register] from each button's own onGloballyPositioned, passing coordinates measured with
 * boundsInParent relative to the box this [modifier] is applied to.
 */
class ToolbarNeckState internal constructor(
    private val fill: Color,
    private val ids: List<String>,
    private val shaders: List<RuntimeShader>,
) {
    internal val discs = mutableStateMapOf<String, Rect>()

    /** Where this state's neck box sits, so children can report positions in its space. */
    internal var rootCoordinates: LayoutCoordinates? = null

    /**
     * Records where one button sits.
     *
     * Pass a rect measured in the coordinate space of the box the [modifier] is attached to.
     * [androidx.compose.ui.layout.LayoutCoordinates.boundsInParent] is **not** that space: it is
     * relative to the button's immediate parent, which inside a TopAppBar is the bar's own layout,
     * not this box. Registering those rectangles put the neck at the bar's top-left corner, which
     * is the stray white arc that appeared above the title while the list scrolled.
     */
    fun register(id: String, disc: Rect) {
        discs[id] = disc
    }

    /**
     * Draws the necks.
     *
     * Reads the recorded discs in the draw phase, so moving a button repaints the bridge without
     * recomposing the toolbar or rebuilding the shaders.
     */
    val modifier: Modifier
        get() = Modifier
            // The anchor space every [register] call is measured against. Captured here, on the
            // very box that draws the necks, so child coordinates converted through it land in the
            // same pixels the shader receives.
            .onGloballyPositioned { rootCoordinates = it }
            .drawWithContent {
            drawContent()
            if (shaders.isEmpty()) return@drawWithContent
            with(SearchBarMetaballShader) {
                for (i in 0 until ids.size - 1) {
                    val a = discs[ids[i]] ?: continue
                    val b = discs[ids[i + 1]] ?: continue
                    val radius = (a.width + a.height) / 4f
                    val strength = ToolbarNeck.strength(
                        distancePx = (a.center - b.center).getDistance(),
                        radiusPx = radius,
                    )
                    if (strength <= 0f) continue
                    drawNeck(
                        shaders = listOf(shaders[i]),
                        capsule = a,
                        action = b,
                        alpha = strength,
                        filters = null,
                        fallback = fill,
                    )
                }
            }
        }
}

/** Builds a [ToolbarNeckState] for [ids], in the order the buttons appear on the bar. */
@Composable
fun rememberToolbarNeck(fill: Color, ids: List<String>): ToolbarNeckState {
    val supported = remember { isRuntimeShaderSupported() }
    // One shader per adjacent pair, compiled once: building a RuntimeShader compiles the AGSL
    // source, which must not happen per frame.
    val shaders = remember(supported, ids.size) {
        if (supported && ids.size >= 2) {
            List(ids.size - 1) { RuntimeShader(SearchBarMetaballShader.Source) }
        } else {
            emptyList()
        }
    }
    return remember(ids, fill, shaders) { ToolbarNeckState(fill, ids, shaders) }
}

/**
 * Reports a child's bounds in [root]'s own coordinate space, for [ToolbarNeckState.register].
 *
 * Use this instead of [androidx.compose.ui.layout.LayoutCoordinates.boundsInParent]: the parent of
 * a toolbar button is the bar's internal layout, so parent bounds are offset by the bar's padding
 * and the neck lands somewhere else entirely.
 */
fun Modifier.toolbarNeckAnchor(
    neck: ToolbarNeckState,
    id: String,
): Modifier = this.onGloballyPositioned { child ->
    val parent = neck.rootCoordinates ?: return@onGloballyPositioned
    val topLeft = parent.localPositionOf(child, Offset.Zero)
    neck.register(
        id,
        Rect(
            left = topLeft.x,
            top = topLeft.y,
            right = topLeft.x + child.size.width,
            bottom = topLeft.y + child.size.height,
        ),
    )
}
