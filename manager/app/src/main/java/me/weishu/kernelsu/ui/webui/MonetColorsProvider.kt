package me.weishu.kernelsu.ui.webui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import io.github.suqi8.coui.kmp.theme.COUITheme
import java.util.concurrent.atomic.AtomicReference

/**
 * @author rifsxd
 * @date 2025/6/2.
 */
object MonetColorsProvider {

    private val colorsCss: AtomicReference<String?> = AtomicReference(null)

    fun getColorsCss(): String {
        return colorsCss.get() ?: ""
    }

    @Composable
    fun UpdateCss(materialColorScheme: ColorScheme? = null) {
        when (LocalUiMode.current) {
            UiMode.Coui -> UpdateCssCoui()
            UiMode.Material -> UpdateCssMaterial(materialColorScheme ?: MaterialTheme.colorScheme)
        }
    }

    @Composable
    private fun UpdateCssCoui() {
        val c = COUITheme.colorScheme

        LaunchedEffect(c) {
            // COUI colour slots -> the CSS variable names the module WebUI already consumes.
            val monetColors = mapOf(
                "primary" to c.primary.toCssValue(),
                "onPrimary" to c.onPrimary.toCssValue(),
                "primaryContainer" to c.containerTheme.toCssValue(),
                "onPrimaryContainer" to c.labelOnColor.toCssValue(),
                "inversePrimary" to c.primaryText.toCssValue(),
                "secondary" to c.secondary.toCssValue(),
                "onSecondary" to c.labelOnColor.toCssValue(),
                "secondaryContainer" to c.secondaryContainer.toCssValue(),
                "onSecondaryContainer" to c.labelPrimary.toCssValue(),
                "tertiary" to c.secondaryVariant.toCssValue(),
                "onTertiary" to c.labelOnColor.toCssValue(),
                "tertiaryContainer" to c.secondaryContainer.toCssValue(),
                "onTertiaryContainer" to c.labelPrimary.toCssValue(),
                "background" to c.background.toCssValue(),
                "onBackground" to c.labelPrimary.toCssValue(),
                "surface" to c.surface.toCssValue(),
                "tonalSurface" to c.cardBackground.toCssValue(),
                "onSurface" to c.labelPrimary.toCssValue(),
                "surfaceVariant" to c.card.toCssValue(),
                "onSurfaceVariant" to c.labelSecondaryVariant.toCssValue(),
                "surfaceTint" to c.primary.toCssValue(),
                "inverseSurface" to c.cardBackground.toCssValue(),
                "inverseOnSurface" to c.labelPrimary.toCssValue(),
                "error" to c.error.toCssValue(),
                "onError" to c.onError.toCssValue(),
                "errorContainer" to c.errorTextBg.toCssValue(),
                "onErrorContainer" to c.labelPrimary.toCssValue(),
                "outline" to c.outline.toCssValue(),
                "outlineVariant" to c.divider.toCssValue(),
                "scrim" to c.mask.toCssValue(),
                "surfaceBright" to c.surface.toCssValue(),
                "surfaceDim" to c.surface.toCssValue(),
                "surfaceContainer" to c.cardBackground.toCssValue(),
                "surfaceContainerHigh" to c.cardPressed.toCssValue(),
                "surfaceContainerHighest" to c.surfaceContainerHighest.toCssValue(),
                "surfaceContainerLow" to c.cardBackground.toCssValue(),
                "surfaceContainerLowest" to c.background.toCssValue(),
                "filledTonalButtonContentColor" to c.labelOnColor.toCssValue(),
                "filledTonalButtonContainerColor" to c.secondaryContainer.toCssValue(),
                "filledTonalButtonDisabledContentColor" to c.disabledNeutral.toCssValue(),
                "filledTonalButtonDisabledContainerColor" to c.card.toCssValue(),
                "filledCardContentColor" to c.labelOnColor.toCssValue(),
                "filledCardContainerColor" to c.containerTheme.toCssValue(),
                "filledCardDisabledContentColor" to c.disabledNeutral.toCssValue(),
                "filledCardDisabledContainerColor" to c.card.toCssValue()
            )

            colorsCss.set(monetColors.toCssVars())
        }
    }

    @Composable
    private fun UpdateCssMaterial(colorScheme: ColorScheme) {
        LaunchedEffect(colorScheme) {
            val monetColors = mapOf(
                "primary" to colorScheme.primary.toCssValue(),
                "onPrimary" to colorScheme.onPrimary.toCssValue(),
                "primaryContainer" to colorScheme.primaryContainer.toCssValue(),
                "onPrimaryContainer" to colorScheme.onPrimary.toCssValue(),
                "inversePrimary" to colorScheme.inversePrimary.toCssValue(),
                "secondary" to colorScheme.secondary.toCssValue(),
                "onSecondary" to colorScheme.onPrimary.toCssValue(),
                "secondaryContainer" to colorScheme.secondaryContainer.toCssValue(),
                "onSecondaryContainer" to colorScheme.onSurface.toCssValue(),
                "tertiary" to colorScheme.tertiary.toCssValue(),
                "onTertiary" to colorScheme.onTertiary.toCssValue(),
                "tertiaryContainer" to colorScheme.secondaryContainer.toCssValue(),
                "onTertiaryContainer" to colorScheme.onSurface.toCssValue(),
                "background" to colorScheme.background.toCssValue(),
                "onBackground" to colorScheme.onSurface.toCssValue(),
                "surface" to colorScheme.surface.toCssValue(),
                "tonalSurface" to colorScheme.surfaceColorAtElevation(1.dp).toCssValue(),
                "onSurface" to colorScheme.onSurface.toCssValue(),
                "surfaceVariant" to colorScheme.surfaceVariant.toCssValue(),
                "onSurfaceVariant" to colorScheme.onSurfaceVariant.toCssValue(),
                "surfaceTint" to colorScheme.surfaceTint.toCssValue(),
                "inverseSurface" to colorScheme.inverseSurface.toCssValue(),
                "inverseOnSurface" to colorScheme.inverseOnSurface.toCssValue(),
                "error" to colorScheme.error.toCssValue(),
                "onError" to colorScheme.onError.toCssValue(),
                "errorContainer" to colorScheme.errorContainer.toCssValue(),
                "onErrorContainer" to colorScheme.onSurface.toCssValue(),
                "outline" to colorScheme.outline.toCssValue(),
                "outlineVariant" to colorScheme.outlineVariant.toCssValue(),
                "scrim" to colorScheme.scrim.toCssValue(),
                "surfaceBright" to colorScheme.surfaceBright.toCssValue(),
                "surfaceDim" to colorScheme.surfaceDim.toCssValue(),
                "surfaceContainer" to colorScheme.surfaceContainerHigh.toCssValue(),
                "surfaceContainerHigh" to colorScheme.surfaceContainerHighest.toCssValue(),
                "surfaceContainerHighest" to colorScheme.surfaceContainerHighest.toCssValue(),
                "surfaceContainerLow" to colorScheme.surfaceContainerLow.toCssValue(),
                "surfaceContainerLowest" to colorScheme.surfaceContainerLowest.toCssValue(),
                "filledTonalButtonContentColor" to colorScheme.onPrimary.toCssValue(),
                "filledTonalButtonContainerColor" to colorScheme.secondaryContainer.toCssValue(),
                "filledTonalButtonDisabledContentColor" to colorScheme.onSurfaceVariant.toCssValue(),
                "filledTonalButtonDisabledContainerColor" to colorScheme.surfaceVariant.toCssValue(),
                "filledCardContentColor" to colorScheme.onPrimary.toCssValue(),
                "filledCardContainerColor" to colorScheme.primaryContainer.toCssValue(),
                "filledCardDisabledContentColor" to colorScheme.onSurfaceVariant.toCssValue(),
                "filledCardDisabledContainerColor" to colorScheme.surfaceVariant.toCssValue()
            )

            colorsCss.set(monetColors.toCssVars())
        }
    }

    private fun Map<String, String>.toCssVars(): String {
        return buildString {
            append(":root {\n")
            for ((k, v) in this@toCssVars) {
                append("  --$k: $v;\n")
            }
            append("}\n")
        }
    }

    private fun Color.toCssValue(): String {
        fun Float.toHex(): String {
            return (this * 255).toInt().coerceIn(0, 255).toString(16).padStart(2, '0')
        }
        return if (alpha == 1f) {
            "#${red.toHex()}${green.toHex()}${blue.toHex()}"
        } else {
            "#${red.toHex()}${green.toHex()}${blue.toHex()}${alpha.toHex()}"
        }
    }
}
