package dev.ghostbyte.nowandagain.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import dev.ghostbyte.nowandagain.data.ColorTheme

// iOS has no wallpaper based colors, so Material is not offered here.
actual val availableColorThemes: List<ColorTheme> = ColorTheme.entries - ColorTheme.Material

// Only a fallback, since Material can't be selected on iOS.
@Composable
actual fun materialColorScheme(dark: Boolean): ColorScheme =
    if (dark) darkColorScheme() else lightColorScheme()
