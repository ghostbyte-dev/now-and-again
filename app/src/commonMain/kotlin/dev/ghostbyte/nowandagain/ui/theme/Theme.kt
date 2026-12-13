package dev.ghostbyte.nowandagain.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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

    val statusColors = when (themeMode) {
        ThemeMode.System -> if(darkTheme) DarkStatus else LightStatus
        ThemeMode.Light -> LightStatus
        ThemeMode.Dark -> DarkStatus
        ThemeMode.Pink -> PinkStatus
    }

    CompositionLocalProvider(
        LocalStatusColors provides statusColors,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = appTypography(),
            shapes = AppShapes,
            content = content,
        )
    }
}
