package dev.ghostbyte.nowandagain

import androidx.compose.ui.window.ComposeUIViewController
import com.russhwolf.settings.NSUserDefaultsSettings
import dev.ghostbyte.nowandagain.data.SettingsRepository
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
        NowAndAgainTheme {
            AppNavigation(
                database = database,
                settingsRepository = settingsRepository,
            )
        }
    }
}
