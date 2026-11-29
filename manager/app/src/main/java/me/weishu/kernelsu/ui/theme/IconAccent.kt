package me.weishu.kernelsu.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

/**
 * The accent that colour-bearing controls should paint with.
 *
 * Returns the launcher-icon colour when "follow the icon" is on, and the theme's own primary
 * otherwise — so a caller never has to branch. Only the components the user asked to change read
 * this; cards, backgrounds and text keep the normal theme.
 */
@Composable
@ReadOnlyComposable
fun accentColor(): Color = LocalIconAccent.current ?: io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme.primary
