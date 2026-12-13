package dev.ghostbyte.nowandagain.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import dev.ghostbyte.nowandagain.data.AppLanguage
import dev.ghostbyte.nowandagain.ui.components.LanguageSelectionSection

@Composable
actual fun PlatformLanguageSection() {
    val language by AppLanguage.language.collectAsState()

    key(language) {
        LanguageSelectionSection(
            selectedLanguage = language,
            onLanguageSelected = { tag ->
                AppLanguage.set(tag)
            },
        )
    }
}
