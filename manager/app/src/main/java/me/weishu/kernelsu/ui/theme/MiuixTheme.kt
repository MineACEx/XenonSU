package me.weishu.kernelsu.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowInsetsControllerCompat
import com.materialkolor.dynamiccolor.ColorSpec
import me.weishu.kernelsu.ui.webui.MonetColorsProvider
import io.github.suqi8.coui.kmp.theme.ColorSchemeMode
import io.github.suqi8.coui.kmp.theme.LocalContentColor
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.ThemeColorSpec
import io.github.suqi8.coui.kmp.theme.ThemeController
import io.github.suqi8.coui.kmp.theme.ThemePaletteStyle
import io.github.suqi8.coui.kmp.theme.darkColorScheme
import io.github.suqi8.coui.kmp.theme.lightColorScheme

/** Whether the app is currently dark, resolved from the user's colour mode. */
val LocalAppDarkTheme = staticCompositionLocalOf { false }

@Composable
fun CouiKernelSUTheme(
    appSettings: AppSettings,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDarkTheme = isSystemInDarkTheme()
    val darkTheme = appSettings.colorMode.isDark || (appSettings.colorMode.isSystem && systemDarkTheme)

    val colorStyle = appSettings.paletteStyle
    val colorSpec = appSettings.colorSpec

    val miuixPaletteStyle = try {
        ThemePaletteStyle.valueOf(colorStyle.name)
    } catch (_: Exception) {
        ThemePaletteStyle.TonalSpot
    }

    val miuixColorSpec = if (colorSpec.effectiveFor(colorStyle) == ColorSpec.SpecVersion.SPEC_2025) {
        ThemeColorSpec.Spec2025
    } else {
        ThemeColorSpec.Spec2021
    }

    val resolvedKeyColor: Color? = when {
        appSettings.keyColor != 0 -> Color(appSettings.keyColor)
        appSettings.colorMode.isMonet ->
            if (darkTheme) dynamicDarkColorScheme(context).primary
            else dynamicLightColorScheme(context).primary

        else -> null
    }

    // "Accent follows the icon" replaces exactly three tokens on the plain light/dark schemes.
    // COUI keeps the per-token setters internal but `Colors.copy` is public and takes named
    // arguments, so everything not passed here keeps the value the theme built — cards, surfaces,
    // text, dividers and the whole light/dark ladder stay untouched. Monet modes are left alone:
    // they already derive their palette from the wallpaper.
    val iconAccent = appSettings.accentIcon
    // The disabled fills are part of the same replacement, not an afterthought.
    //
    // buttonColorsPrimary() derives its disabled state from Colors.disable, which COUI fixes to a
    // neutral tint. Leaving it alone meant a warm accent switched every enabled button to orange
    // while the disabled ones stayed the same blue-grey they had always been - the one place the
    // accent visibly did not reach.
    val lightColors = iconAccent?.accentPalette(isDark = false)?.let { palette ->
        lightColorScheme().copy(
            primary = palette.primary,
            onPrimary = palette.onPrimary,
            sliderBackground = palette.sliderBackground,
            disable = palette.primary.copy(alpha = 0.32f),
            disabledOnPrimaryButton = palette.onPrimary.copy(alpha = 0.85f),
        )
    }
    val darkColors = iconAccent?.accentPalette(isDark = true)?.let { palette ->
        darkColorScheme().copy(
            primary = palette.primary,
            onPrimary = palette.onPrimary,
            sliderBackground = palette.sliderBackground,
            disable = palette.primary.copy(alpha = 0.32f),
            disabledOnPrimaryButton = palette.onPrimary.copy(alpha = 0.85f),
        )
    }

    val controller = ThemeController(
        when (appSettings.colorMode) {
            ColorMode.SYSTEM -> ColorSchemeMode.System
            ColorMode.LIGHT -> ColorSchemeMode.Light
            ColorMode.DARK -> ColorSchemeMode.Dark
            ColorMode.MONET_SYSTEM -> ColorSchemeMode.MonetSystem
            ColorMode.MONET_LIGHT -> ColorSchemeMode.MonetLight
            ColorMode.MONET_DARK, ColorMode.DARK_AMOLED -> ColorSchemeMode.MonetDark
        },
        lightColors = lightColors ?: lightColorScheme(),
        darkColors = darkColors ?: darkColorScheme(),
        keyColor = resolvedKeyColor,
        isDark = darkTheme,
        paletteStyle = miuixPaletteStyle,
        colorSpec = miuixColorSpec,
    )

    COUITheme(
        controller = controller,
        content = {
            LaunchedEffect(darkTheme) {
                val window = (context as? Activity)?.window ?: return@LaunchedEffect
                WindowInsetsControllerCompat(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
            MonetColorsProvider.UpdateCss()
            // The hero card reads this directly so it keeps following the accent even where the
            // theme already carries it; null when the feature is off, and callers then fall back
            // to COUITheme.colorScheme.primary.
            CompositionLocalProvider(
                LocalContentColor provides COUITheme.colorScheme.labelPrimary,
                LocalIconAccent provides appSettings.accentIcon?.accentPalette(darkTheme)?.primary,
        LocalAppDarkTheme provides darkTheme,
            ) {
                content()
            }
        }
    )
}
