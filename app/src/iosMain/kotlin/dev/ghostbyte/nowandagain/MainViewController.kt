package dev.ghostbyte.nowandagain

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.ui.window.ComposeUIViewController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.russhwolf.settings.NSUserDefaultsSettings
import dev.ghostbyte.nowandagain.data.SettingsRepository
import dev.ghostbyte.nowandagain.data.ThemeMode
import dev.ghostbyte.nowandagain.data.getDatabaseBuilder
import dev.ghostbyte.nowandagain.data.getRoomDatabase
import dev.ghostbyte.nowandagain.ui.AppNavigation
import dev.ghostbyte.nowandagain.ui.theme.NowAndAgainTheme
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    val database = getRoomDatabase(getDatabaseBuilder())
    val settingsRepository = SettingsRepository(NSUserDefaultsSettings(NSUserDefaults.standardUserDefaults))
    return ComposeUIViewController {
        val settings by settingsRepository.settings.collectAsStateWithLifecycle()
        val dark = when (settings.themeMode) {
            ThemeMode.System -> isSystemInDarkTheme()
            ThemeMode.Light -> false
            ThemeMode.Dark -> true
            ThemeMode.Pink -> false
        }

        NowAndAgainTheme(themeMode = settings.themeMode) {
            AppNavigation(
                database = database,
                settingsRepository = settingsRepository,
            )
        }
    }
}
