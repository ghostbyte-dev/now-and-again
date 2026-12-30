package dev.ghostbyte.nowandagain.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import dev.ghostbyte.nowandagain.data.ColorTheme
import dev.ghostbyte.nowandagain.data.ThemeMode

val LightColorScheme = lightColorScheme(
    primary = LightText,
    onPrimary = LightBackground,
    primaryContainer = LightHighest,
    onPrimaryContainer = LightText,
    secondary = LightVariantText,
    onSecondary = LightBackground,
    secondaryContainer = LightHighest,
    onSecondaryContainer = LightText,
    tertiary = LightVariantText,
    onTertiary = LightBackground,
    background = LightBackground,
    onBackground = LightText,
    surface = LightBackground,
    onSurface = LightText,
    surfaceVariant = LightHigh,
    onSurfaceVariant = LightVariantText,
    surfaceContainerLowest = LightLowest,
    surfaceContainerLow = LightLow,
    surfaceContainer = LightContainer,
    surfaceContainerHigh = LightHigh,
    surfaceContainerHighest = LightHighest,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = LightRed,
    onError = LightBackground,
    onErrorContainer = LightText,
    inverseSurface = LightText,
    inverseOnSurface = LightBackground,
    inversePrimary = LightBackground,
)

val DarkColorScheme = darkColorScheme(
    primary = DarkText,
    onPrimary = DarkBackground,
    primaryContainer = DarkHighest,
    onPrimaryContainer = DarkText,
    secondary = DarkVariantText,
    onSecondary = DarkBackground,
    secondaryContainer = DarkHighest,
    onSecondaryContainer = DarkText,
    tertiary = DarkVariantText,
    onTertiary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkBackground,
    onSurface = DarkText,
    surfaceVariant = DarkHigh,
    onSurfaceVariant = DarkVariantText,
    surfaceContainerLowest = DarkLowest,
    surfaceContainerLow = DarkLow,
    surfaceContainer = DarkContainer,
    surfaceContainerHigh = DarkHigh,
    surfaceContainerHighest = DarkHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkRed,
    onError = DarkBackground,
    onErrorContainer = DarkText,
    inverseSurface = DarkText,
    inverseOnSurface = DarkBackground,
    inversePrimary = DarkBackground,
)

val PinkColorScheme = lightColorScheme(
    primary = PinkPrimary,
    onPrimary = PinkBackground,
    primaryContainer = PinkHighest,
    onPrimaryContainer = PinkText,
    secondary = PinkVariantText,
    onSecondary = PinkBackground,
    secondaryContainer = PinkHighest,
    onSecondaryContainer = PinkText,
    tertiary = PinkVariantText,
    onTertiary = PinkBackground,
    background = PinkBackground,
    onBackground = PinkText,
    surface = PinkBackground,
    onSurface = PinkText,
    surfaceVariant = PinkHigh,
    onSurfaceVariant = PinkVariantText,
    surfaceContainerLowest = PinkLowest,
    surfaceContainerLow = PinkLow,
    surfaceContainer = PinkContainer,
    surfaceContainerHigh = PinkHigh,
    surfaceContainerHighest = PinkHighest,
    outline = PinkOutline,
    outlineVariant = PinkOutlineVariant,
    error = PinkRed,
    onError = PinkBackground,
    onErrorContainer = PinkText,
    inverseSurface = PinkText,
    inverseOnSurface = PinkBackground,
    inversePrimary = PinkPrimary,
)

val PinkDarkColorScheme = darkColorScheme(
    primary = PinkDarkPrimary,
    onPrimary = PinkDarkBackground,
    primaryContainer = PinkDarkHighest,
    onPrimaryContainer = PinkDarkText,
    secondary = PinkDarkVariantText,
    onSecondary = PinkDarkBackground,
    secondaryContainer = PinkDarkHighest,
    onSecondaryContainer = PinkDarkText,
    tertiary = PinkDarkVariantText,
    onTertiary = PinkDarkBackground,
    background = PinkDarkBackground,
    onBackground = PinkDarkText,
    surface = PinkDarkBackground,
    onSurface = PinkDarkText,
    surfaceVariant = PinkDarkHigh,
    onSurfaceVariant = PinkDarkVariantText,
    surfaceContainerLowest = PinkDarkLowest,
    surfaceContainerLow = PinkDarkLow,
    surfaceContainer = PinkDarkContainer,
    surfaceContainerHigh = PinkDarkHigh,
    surfaceContainerHighest = PinkDarkHighest,
    outline = PinkDarkOutline,
    outlineVariant = PinkDarkOutlineVariant,
    error = DarkRed,
    onError = PinkDarkBackground,
    onErrorContainer = PinkDarkText,
    inverseSurface = PinkDarkText,
    inverseOnSurface = PinkDarkBackground,
    inversePrimary = PinkDarkPrimary,
)

@Immutable
data class AppPalette(
    val colorTheme: ColorTheme,
    val dark: Boolean,
    val colorScheme: ColorScheme,
    val statusColors: StatusColors,
    /** Unfilled part of the orange progress bar for a task that is due today. */
    val dueTodayTrack: Color,
)

val LocalAppPalette = staticCompositionLocalOf {
    AppPalette(ColorTheme.Neutral, dark = false, LightColorScheme, LightStatus, LightOrangeTrack)
}

fun ThemeMode.isDark(systemDark: Boolean): Boolean = when (this) {
    ThemeMode.System -> systemDark
    ThemeMode.Light -> false
    ThemeMode.Dark -> true
}

/** [materialScheme] is only evaluated for [ColorTheme.Material], since it depends on the platform. */
inline fun appPalette(
    colorTheme: ColorTheme,
    dark: Boolean,
    materialScheme: () -> ColorScheme,
): AppPalette {
    val defaultStatus = if (dark) DarkStatus else LightStatus
    val defaultTrack = if (dark) DarkOrangeTrack else LightOrangeTrack
    return when (colorTheme) {
        ColorTheme.Material -> AppPalette(colorTheme, dark, materialScheme(), defaultStatus, defaultTrack)
        ColorTheme.Neutral ->
            AppPalette(
                colorTheme,
                dark,
                if (dark) DarkColorScheme else LightColorScheme,
                defaultStatus,
                defaultTrack,
            )
        ColorTheme.Pink ->
            if (dark) AppPalette(colorTheme, dark, PinkDarkColorScheme, defaultStatus, defaultTrack)
            else AppPalette(colorTheme, dark, PinkColorScheme, PinkStatus, PinkOrangeTrack)
    }
}

/** The color themes that can be picked in the settings on this platform. */
expect val availableColorThemes: List<ColorTheme>

/** Wallpaper based colors where the platform has them, otherwise the Material 3 baseline colors. */
@Composable
expect fun materialColorScheme(dark: Boolean): ColorScheme

@Composable
fun NowAndAgainTheme(
    themeMode: ThemeMode = ThemeMode.System,
    colorTheme: ColorTheme = ColorTheme.Neutral,
    content: @Composable () -> Unit,
) {
    val dark = themeMode.isDark(isSystemInDarkTheme())
    val palette = appPalette(colorTheme, dark) { materialColorScheme(dark) }

    CompositionLocalProvider(
        LocalAppPalette provides palette,
        LocalStatusColors provides palette.statusColors,
    ) {
        MaterialTheme(
            colorScheme = palette.colorScheme,
            typography = appTypography(),
            shapes = AppShapes,
            content = content,
        )
    }
}
