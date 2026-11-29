package me.weishu.kernelsu.ui.util

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * The collapse progress a large top bar publishes for its blur band.
 *
 * Ported from SukiSU Nova (`TopBarBandProgressState`): the bar writes its collapse fraction here
 * and [BlurredBar] reads it in the draw phase, so the frost fades in while content scrolls under
 * the bar and fades out again at the top. A bar that never writes keeps it at 1, which is the
 * always-visible behaviour of a pinned bar.
 */
@Stable
class TopBarBandProgressState {
    var fraction by mutableFloatStateOf(1f)
}

val LocalTopBarBandProgress = staticCompositionLocalOf { TopBarBandProgressState() }
