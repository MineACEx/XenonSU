package me.weishu.kernelsu.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import io.github.suqi8.coui.kmp.theme.COUITheme
import me.weishu.kernelsu.data.repository.LauncherIcon

/**
 * Hand-written accents, one per launcher mark.
 *
 * Each entry replaces ONLY the tokens that drive colour-bearing controls — the switches, sliders,
 * the primary tags, the primary buttons and the hero card. Every other token in the COUI scheme
 * (backgrounds, card surfaces, text, dividers, the whole light/dark ladder) is left exactly as the
 * theme built it, so switching the icon changes the accent and nothing else.
 *
 * The plate gradients each mark is drawn from are two-stop; these are the tones those gradients
 * read as once composited, with a light and a dark variant so contrast holds either way.
 */
data class IconAccentPalette(
    /** Switch track, slider filled track, primary tag fill, primary button fill, hero card icon. */
    val primary: Color,
    /** The glyph/label riding on [primary]. */
    val onPrimary: Color,
    /** Slider thumb and the unfilled part of a slider track sit on this. */
    val sliderBackground: Color,
)

fun LauncherIcon.accentPalette(isDark: Boolean): IconAccentPalette? = when (this) {
    // A spectrum has no single colour to follow.
    LauncherIcon.Xenon -> null

    // 暖阳: #FFB067 → #FF7A9C → #B45CFF
    //
    // The accent is the gradient's ORANGE end. The first version took the pink midpoint,
    // which made every switch and tag magenta - the mark reads as a warm sunrise, and a
    // magenta control under it looks like a different theme. The dark variant is the same
    // orange lifted in value so it still separates from the dark surfaces.
    LauncherIcon.Warm -> if (isDark) {
        IconAccentPalette(Color(0xFFFFA94D), Color(0xFF3A1E00), Color(0xFF4A2A0C))
    } else {
        IconAccentPalette(Color(0xFFE8730C), Color.White, Color(0xFFFFE0C2))
    }

    // 雾霭: #9DB4CE → #94A3C4 → #A79BC4
    LauncherIcon.Muted -> if (isDark) {
        IconAccentPalette(Color(0xFFA9BDD6), Color(0xFF141E2A), Color(0xFF26323F))
    } else {
        IconAccentPalette(Color(0xFF56698A), Color.White, Color(0xFFD9E2F0))
    }

    // 墨黑: #3A3A3E → #2A2A2E → #1E1E22
    LauncherIcon.Mono -> if (isDark) {
        IconAccentPalette(Color(0xFFBFC0C6), Color(0xFF16161A), Color(0xFF2A2A30))
    } else {
        IconAccentPalette(Color(0xFF45454B), Color.White, Color(0xFFE2E2E8))
    }
}

// The palette above is ready; the container side is blocked until the patched COUI build is in
// place. COUI keeps its per-token setters internal, so retuning just primary/onPrimary/
// sliderBackground needs the public helper added to coui-ui's Colors.kt (withAccent).
