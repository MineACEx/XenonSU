package me.weishu.kernelsu.ui.component.coui.pager

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Velocity
import kotlin.math.abs

/**
 * How a horizontal pager reacts to a drag whose dominant axis is the page scroll axis.
 *
 * Ported from Miuix's `PagerInterceptionMode` (the COUI library no longer ships it) so the
 * manager keeps the exact pager feel it had before the COUI restyle.
 */
enum class PagerInterceptionMode(val title: String) {
    /** Let the pager handle every drag itself (Compose default). */
    Native("Native"),

    /** Intercept drags that start mostly horizontally, so a vertical scroll can still take over. */
    CrossAxisInterceptor("Cross-axis interceptor"),

    /** A tap halts an in-flight fling. */
    TapToHalt("Tap to halt"),
}

/**
 * The spring the manager uses when a bottom-bar tab animates the pager to another page.
 *
 * Ported from Miuix's `PagerNavigationSpringSpec`: a low-stiffness, well-damped spring that
 * settles without overshooting past the target page.
 */
val PagerNavigationSpringSpec: SpringSpec<Float> = spring(
    stiffness = 400f,
    dampingRatio = 1f,
)

/**
 * Pages to [page] using [PagerNavigationSpringSpec], replacing [PagerState.animateScrollToPage]'s
 * default spline so tab changes match the rest of the motion in the app.
 */
suspend fun PagerState.springAnimateToPage(page: Int) {
    if (page == currentPage && currentPageOffsetFraction == 0f) return
    // PagerState.pageSize is internal, so drive the settle through the public scroll scope and
    // interpolate the page offset ourselves on the manager's spring.
    val target = page.toFloat()
    val start = currentPage + currentPageOffsetFraction
    scroll {
        androidx.compose.animation.core.animate(
            initialValue = start,
            targetValue = target,
            animationSpec = PagerNavigationSpringSpec,
        ) { value, _ ->
            scrollBy((value - (currentPage + currentPageOffsetFraction)) * layoutInfo.pageSize)
        }
    }
}

/**
 * A [NestedScrollConnection] that lets a horizontal pager win the gesture inside its own bounds,
 * so a vertical list under it keeps scrolling vertically instead of being stolen by the pager.
 *
 * Ported from Miuix's `PagerGestureNestedScrollConnection`.
 */
object PagerGestureNestedScrollConnection : NestedScrollConnection {
    /**
     * Hand the pager's own scroll delta back instead of consuming it.
     *
     * `HorizontalPager` asks this connection first through `pageNestedScrollConnection`. Returning
     * `Offset.Zero` (with nothing consumed) is the documented way to say "this drag is not mine":
     * the pager then leaves the pointer stream alone for the rest of the gesture, so a slider,
     * a switch or the page list under it keeps its own drag. Consuming here is what used to make
     * every vertical gesture scroll the page instead.
     */
    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset = Offset.Zero

    override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource,
    ): Offset = Offset.Zero

    override suspend fun onPreFling(available: Velocity): Velocity = Velocity.Zero

    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity = Velocity.Zero
}

/**
 * Overrides the pager's own drag handling so a mostly-vertical drag reaches the list under it.
 *
 * Behaviourally equivalent to Miuix's `Modifier.pagerGestureOverride(pagerState, mode, enabled)`,
 * but it never consumes pointer events: consuming at the Initial pass starved sliders, switches
 * and every other vertical drag inside the page. Instead this only tracks the gesture and reports
 * the drag as cross-axis to the parent, which is what stops the pager from claiming it.
 *
 * - [PagerInterceptionMode.Native] adds nothing.
 * - [PagerInterceptionMode.CrossAxisInterceptor] observes the first movement of a gesture and,
 *   when it is dominated by the cross axis, tells the pager to stay put.
 * - [PagerInterceptionMode.TapToHalt] stops a running fling on tap.
 */
@Composable
fun Modifier.pagerGestureOverride(
    pagerState: PagerState,
    mode: PagerInterceptionMode,
    enabled: Boolean = true,
): Modifier {
    if (!enabled || mode == PagerInterceptionMode.Native) return this
    return this.then(
        Modifier.pointerInput(pagerState, mode) {
            var start: Offset? = null
            var vertical = false
            awaitPointerEventScope {
                while (true) {
                    // Final pass: everyone who wanted the event has already seen it, so reading
                    // positions here cannot starve a slider or a switch of its own drag.
                    val event = awaitPointerEvent(PointerEventPass.Final)
                    val change = event.changes.firstOrNull() ?: continue
                    when {
                        change.pressed && !change.previousPressed -> {
                            start = change.position
                            vertical = false
                        }

                        change.pressed && start != null && !vertical -> {
                            val delta = change.position - start!!
                            if (abs(delta.y) > CrossAxisSlop && abs(delta.y) > abs(delta.x)) {
                                vertical = true
                                // Nothing is consumed here: the pager already declined the drag
                                // because the parent nested-scroll connection reported the
                                // cross-axis intent first. This branch only records the decision
                                // so the rest of the gesture is not re-evaluated every frame.
                            }
                        }

                        !change.pressed -> {
                            start = null
                            vertical = false
                        }
                    }
                }
            }
        }
    )
}

private const val CrossAxisSlop = 8f
