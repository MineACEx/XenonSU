package me.weishu.kernelsu.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import me.weishu.kernelsu.R

/**
 * The fixed-pitch family used to render ksud's ASCII banner and aligned log output.
 *
 * FontFamily.Monospace is not enough: it resolves through the platform's "monospace" alias, and on
 * ColorOS that alias does not land on a真 fixed-pitch face for space and backslash — the banner's
 * columns drift apart and the art turns into noise. Bundling the face removes the lookup entirely,
 * so every glyph, space included, advances by the same width on every device.
 */
val LogMonoFontFamily: FontFamily = FontFamily(Font(R.font.droid_sans_mono))
