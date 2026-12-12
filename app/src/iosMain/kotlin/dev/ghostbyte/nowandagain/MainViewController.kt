package dev.ghostbyte.nowandagain

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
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

private const val APP_GROUP_ID = "group.dev.ghostbyte.nowandagain"

fun MainViewController(
    onTaskChanged: (() -> Unit)? = null,
): UIViewController {
    val database = getRoomDatabase(getDatabaseBuilder())
    val userDefaults = NSUserDefaults(suiteName = APP_GROUP_ID) ?: NSUserDefaults.standardUserDefaults
    val settingsRepository = SettingsRepository(NSUserDefaultsSettings(userDefaults))
    return ComposeUIViewController {
        val settings by settingsRepository.settings.collectAsStateWithLifecycle()

        LaunchedEffect(settings.themeMode) {
            onTaskChanged?.invoke()
        }

        NowAndAgainTheme(themeMode = settings.themeMode) {
            AppNavigation(
                database = database,
                settingsRepository = settingsRepository,
                onTaskChanged = {
                    onTaskChanged?.invoke()
                },
            )
        }
    }
}
