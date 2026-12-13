package dev.ghostbyte.nowandagain.ui.settings

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import dev.ghostbyte.nowandagain.data.AppLanguage
import dev.ghostbyte.nowandagain.ui.components.LanguageSelectionSection

@Composable
actual fun PlatformLanguageSection() {
    if (Build.VERSION.SDK_INT >= 33) {
        val context = LocalContext.current
        var language by remember { mutableStateOf(AppLanguage.current(context)) }
        LanguageSelectionSection(
            selectedLanguage = language,
            onLanguageSelected = { tag ->
                language = tag
                AppLanguage.set(context, tag)
            },
        )
    }
}
