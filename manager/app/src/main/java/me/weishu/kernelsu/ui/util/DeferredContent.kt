package me.weishu.kernelsu.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos

/**
 * Returns true only after the initial composition has settled and one extra frame has passed.
 *
 * Timeline:
 * - First frames: returns false -> the page shows a lightweight placeholder so the navigation
 *   transition runs without jank.
 * - After the buffer frame: returns true -> the heavy content composes
 *   (the stutter is invisible because the page is already static).
 *
 * The value is sticky: once true it never reverts, so content stays visible during exit
 * transitions. coui-nav does not expose the transition scope as a CompositionLocal, so readiness
 * is derived from frame timing instead of an isRunning flag.
 */
@Composable
fun rememberContentReady(): Boolean {
    val ready = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!ready.value) {
            // Two frames: one for the transition to start, one for its first animated step.
            withFrameNanos { }
            withFrameNanos { }
            ready.value = true
        }
    }

    return ready.value
}
