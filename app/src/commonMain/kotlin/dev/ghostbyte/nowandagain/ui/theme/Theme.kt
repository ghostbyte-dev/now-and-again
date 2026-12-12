package dev.ghostbyte.nowandagain.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import dev.ghostbyte.nowandagain.data.ThemeMode

val LightColorScheme = lightColorScheme(
    primary = Ink,
    onPrimary = Paper,
    primaryContainer = LightHighest,
    onPrimaryContainer = Ink,
    secondary = LightVariantText,
    onSecondary = Paper,
    secondaryContainer = LightHighest,
    onSecondaryContainer = Ink,
    tertiary = LightVariantText,
    onTertiary = Paper,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = LightHigh,
    onSurfaceVariant = LightVariantText,
    surfaceContainerLowest = LightLowest,
    surfaceContainerLow = LightLow,
    surfaceContainer = LightContainer,
    surfaceContainerHigh = LightHigh,
    surfaceContainerHighest = LightHighest,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = Red40,
    onError = Paper,
    onErrorContainer = Ink,
    inverseSurface = Ink,
    inverseOnSurface = Paper,
    inversePrimary = Paper,
)

val DarkColorScheme = darkColorScheme(
    primary = SoftWhite,
    onPrimary = Charcoal,
    primaryContainer = DarkHighest,
    onPrimaryContainer = SoftWhite,
    secondary = DarkVariantText,
    onSecondary = Charcoal,
    secondaryContainer = DarkHighest,
    onSecondaryContainer = SoftWhite,
    tertiary = DarkVariantText,
    onTertiary = Charcoal,
    background = Charcoal,
    onBackground = SoftWhite,
    surface = Charcoal,
    onSurface = SoftWhite,
    surfaceVariant = DarkHigh,
    onSurfaceVariant = DarkVariantText,
    surfaceContainerLowest = DarkLowest,
    surfaceContainerLow = DarkLow,
    surfaceContainer = DarkContainer,
    surfaceContainerHigh = DarkHigh,
    surfaceContainerHighest = DarkHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = Red80,
    onError = Charcoal,
    onErrorContainer = SoftWhite,
    inverseSurface = SoftWhite,
    inverseOnSurface = Charcoal,
    inversePrimary = Charcoal,
)

val PinkColorScheme = lightColorScheme(
    primary = PinkInk,
    onPrimary = PinkPaper,
    primaryContainer = PinkHighest,
    onPrimaryContainer = PinkInk,
    secondary = PinkVariantText,
    onSecondary = PinkPaper,
    secondaryContainer = PinkHighest,
    onSecondaryContainer = PinkInk,
    tertiary = PinkVariantText,
    onTertiary = PinkPaper,
    background = PinkPaper,
    onBackground = PinkInk,
    surface = PinkPaper,
    onSurface = PinkInk,
    surfaceVariant = PinkHigh,
    onSurfaceVariant = PinkVariantText,
    surfaceContainerLowest = PinkLowest,
    surfaceContainerLow = PinkLow,
    surfaceContainer = PinkContainer,
    surfaceContainerHigh = PinkHigh,
    surfaceContainerHighest = PinkHighest,
    outline = PinkOutline,
    outlineVariant = PinkOutlineVariant,
    error = Red40,
    onError = PinkPaper,
    onErrorContainer = PinkInk,
    inverseSurface = PinkInk,
    inverseOnSurface = PinkPaper,
    inversePrimary = PinkPaper,
)

@Composable
fun NowAndAgainTheme(
    themeMode: ThemeMode = ThemeMode.System,
    darkTheme: Boolean = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
        ThemeMode.Pink -> false
    },
    content: @Composable () -> Unit,
) {
    val colorScheme = when (themeMode) {
        ThemeMode.System -> if (darkTheme) DarkColorScheme else LightColorScheme
        ThemeMode.Light -> LightColorScheme
        ThemeMode.Dark -> DarkColorScheme
        ThemeMode.Pink -> PinkColorScheme
    }

    CompositionLocalProvider(
        LocalStatusColors provides if (darkTheme) DarkStatus else LightStatus
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = appTypography(),
            shapes = AppShapes,
            content = content,
        )
    }
}
