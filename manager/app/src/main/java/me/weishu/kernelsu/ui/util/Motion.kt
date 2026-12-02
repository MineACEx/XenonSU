package me.weishu.kernelsu.ui.util

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically

/**
 * One motion language for the whole app.
 *
 * Every reveal used to carry its own timing - `expandVertically()` at the framework default,
 * `slideInHorizontally` hand-tuned with `HighBouncy`, a `fadeIn(tween(150))` somewhere else - so two
 * panels opening on the same screen did not move together, and the same kind of element felt
 * different depending on which page it was on. The values live here and a caller picks the *shape*,
 * not the timing: the shape says what is appearing, the constant says how this app moves.
 *
 * Direction is a shape, not a curve. A panel opening downward and a button sliding in from the
 * right use different directions and the same easing, so they read as the same interface.
 */
object Motion {

    /** Milliseconds for anything appearing. */
    const val EnterMillis = 280

    /** Milliseconds for anything leaving. Shorter on purpose - see the class comment. */
    const val ExitMillis = 200

    /**
     * The one easing curve, every transition, both directions.
     *
     * FastOutSlowIn is what both mobile platforms standardised on: quick enough at the start to feel
     * like a response, slow enough at the end to settle without a visible stop. Mixing curves is what
     * makes a screen feel assembled from parts rather than designed.
     */
    val Easing = FastOutSlowInEasing

    /**
     * The specs, one per animated value type.
     *
     * Expand/shrink animate an [IntSize], slide animates an [IntOffset], and fade/scale animate a
     * Float, so a single spec cannot serve them all - each overload of `tween` is generic in the
     * value it carries. They all take the same duration and easing, which is what keeps them in
     * step; the type parameter is only what the transition needs to compile.
     */
    val enterSizeSpec: FiniteAnimationSpec<IntSize> =
        tween(durationMillis = EnterMillis, easing = Easing)
    val exitSizeSpec: FiniteAnimationSpec<IntSize> =
        tween(durationMillis = ExitMillis, easing = Easing)
    val enterOffsetSpec: FiniteAnimationSpec<IntOffset> =
        tween(durationMillis = EnterMillis, easing = Easing)
    val exitOffsetSpec: FiniteAnimationSpec<IntOffset> =
        tween(durationMillis = ExitMillis, easing = Easing)

    /** Spec for anything appearing: alpha, scale. */
    val enterSpec: FiniteAnimationSpec<Float> = tween(durationMillis = EnterMillis, easing = Easing)

    /** Spec for anything leaving. */
    val exitSpec: FiniteAnimationSpec<Float> = tween(durationMillis = ExitMillis, easing = Easing)

    /**
     * Spring for the floating action button's entrance.
     *
     * This is Compose's SpringAnimation, not a tween: the offset is driven by a damped spring, so
     * the button overshoots its target slightly and settles. A tween cannot bounce at all, which is
     * why every earlier attempt at "add a bounce" that kept a tween in the chain produced a flat,
     * mechanical slide - the overshoot only exists if the spec is a spring.
     *
     * DampingRatioMediumBouncy (0.5) overshoots about 16% - on a 56dp button that is a visible
     * recoil, and it was what made the old version look like it was being shaken.
     * DampingRatioLowBouncy (0.75) overshoots about 5%: one clean bounce, then still. StiffnessMedium
     * (1500) brings it in around 300ms, which is the "moderate to brisk" speed asked for.
     */
    val fabSpring: FiniteAnimationSpec<IntOffset> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        // StiffnessLow, not Medium: Medium reached the target in roughly 200ms and read as a
        // snap. Low stretches the travel to about 350ms, so the button accelerates out of the
        // edge, glides, and then settles - the "缓入 + 先快后慢 + 回弹" shape. LowBouncy keeps the
        // single overshoot at the end.
        stiffness = Spring.StiffnessLow,
    )

    /** The same spring for alpha, so the fade moves with the slide instead of outrunning it. */
    val fabSpringAlpha: FiniteAnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessLow,
    )


    // ---- shape selectors --------------------------------------------------
    //
    // Each pair is one shape in both directions. They all share [Easing] and the two durations, so
    // nothing in the app can drift out of step by choosing its own numbers.

    /** A row, panel or section opening downward. The default for anything in a list. */
    fun verticalEnter(): EnterTransition = expandVertically(animationSpec = enterSizeSpec) +
        fadeIn(animationSpec = enterSpec)

    /** The matching close. */
    fun verticalExit(): ExitTransition = shrinkVertically(animationSpec = exitSizeSpec) +
        fadeOut(animationSpec = exitSpec)

    /** A control appearing beside another, growing left to right. */
    fun horizontalEnter(): EnterTransition = expandHorizontally(animationSpec = enterSizeSpec) +
        fadeIn(animationSpec = enterSpec)

    /** The matching close. */
    fun horizontalExit(): ExitTransition = shrinkHorizontally(animationSpec = exitSizeSpec) +
        fadeOut(animationSpec = exitSpec)

    /**
     * Something arriving from the right edge without changing its own size.
     *
     * Uses the spring rather than the tween: this is the floating action button, and the small
     * overshoot is what separates it from a scrollbar sliding into place.
     */
    fun slideInFromEnd(): EnterTransition = slideInHorizontally(
        initialOffsetX = { it },
        animationSpec = fabSpring,
    ) + fadeIn(animationSpec = fabSpringAlpha)

    /** Leaving to the right edge without shrinking. */
    fun slideOutToEnd(): ExitTransition = slideOutHorizontally(
        targetOffsetX = { it },
        animationSpec = exitOffsetSpec,
    ) + fadeOut(animationSpec = exitSpec)

    /** Something dropping in from above, used by banners that own their full height already. */
    fun slideInFromTop(): EnterTransition = slideInVertically(
        initialOffsetY = { -it },
        animationSpec = enterOffsetSpec,
    ) + fadeIn(animationSpec = enterSpec)

    /** Leaving upward. */
    fun slideOutToTop(): ExitTransition = slideOutVertically(
        targetOffsetY = { -it },
        animationSpec = exitOffsetSpec,
    ) + fadeOut(animationSpec = exitSpec)

    /** A popup or floating surface: it fades and grows from slightly small. */
    fun popEnter(): EnterTransition = scaleIn(initialScale = 0.92f, animationSpec = enterSpec) +
        fadeIn(animationSpec = enterSpec)

    /** The matching close. */
    fun popExit(): ExitTransition = scaleOut(targetScale = 0.92f, animationSpec = exitSpec) +
        fadeOut(animationSpec = exitSpec)

    /** Alpha only, for something whose size and position must not change. */
    fun fadeEnter(): EnterTransition = fadeIn(animationSpec = enterSpec)

    /** The matching close. */
    fun fadeExit(): ExitTransition = fadeOut(animationSpec = exitSpec)
}