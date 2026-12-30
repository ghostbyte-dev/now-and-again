package dev.ghostbyte.nowandagain.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import dev.ghostbyte.nowandagain.data.ColorTheme

actual val availableColorThemes: List<ColorTheme> = ColorTheme.entries

@Composable
actual fun materialColorScheme(dark: Boolean): ColorScheme =
    materialColorScheme(LocalContext.current, dark)

/** Dynamic colors need Android 12. Takes a [Context] so that the widget can use it too. */
fun materialColorScheme(context: Context, dark: Boolean): ColorScheme = when {
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    dark -> darkColorScheme()
    else -> lightColorScheme()
}
