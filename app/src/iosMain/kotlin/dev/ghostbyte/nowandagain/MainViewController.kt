package dev.ghostbyte.nowandagain

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLocaleList
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.window.ComposeUIViewController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.russhwolf.settings.NSUserDefaultsSettings
import dev.ghostbyte.nowandagain.data.AppLanguage
import dev.ghostbyte.nowandagain.data.SettingsRepository
import dev.ghostbyte.nowandagain.data.getDatabaseBuilder
import dev.ghostbyte.nowandagain.data.getRoomDatabase
import dev.ghostbyte.nowandagain.notifications.ReminderScheduler
import dev.ghostbyte.nowandagain.ui.AppNavigation
import dev.ghostbyte.nowandagain.ui.theme.NowAndAgainTheme
import platform.Foundation.NSLocale
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSUserDefaults
import platform.Foundation.preferredLanguages
import platform.UIKit.UIApplicationDidBecomeActiveNotification
import platform.UIKit.UIApplicationWillEnterForegroundNotification
import platform.UIKit.UIViewController

private const val APP_GROUP_ID = "group.dev.ghostbyte.nowandagain"

fun MainViewController(
    onTaskChanged: (() -> Unit)? = null,
): UIViewController {
    val database = getRoomDatabase(getDatabaseBuilder())
    val userDefaults = NSUserDefaults(suiteName = APP_GROUP_ID) ?: NSUserDefaults.standardUserDefaults
    val settingsRepository = SettingsRepository(NSUserDefaultsSettings(userDefaults))

    NSNotificationCenter.defaultCenter.addObserverForName(
        name = UIApplicationWillEnterForegroundNotification,
        `object` = null,
        queue = NSOperationQueue.mainQueue,
    ) { _ ->
        database.invalidationTracker.refreshAsync()
    }

    NSNotificationCenter.defaultCenter.addObserverForName(
        name = UIApplicationDidBecomeActiveNotification,
        `object` = null,
        queue = NSOperationQueue.mainQueue,
    ) { _ ->
        database.invalidationTracker.refreshAsync()
    }

    fun handleTaskOrSettingsChanged() {
        onTaskChanged?.invoke()
        ReminderScheduler.schedule(database, settingsRepository)
    }

    AppLanguage.onLanguageChanged = {
        handleTaskOrSettingsChanged()
    }

    return ComposeUIViewController {
        val settings by settingsRepository.settings.collectAsStateWithLifecycle()
        val languageTag by AppLanguage.language.collectAsStateWithLifecycle()

        val localeList = remember(languageTag) {
            val tag = languageTag
            if (tag != null) {
                LocaleList(Locale(tag))
            } else {
                val preferred = NSLocale.preferredLanguages.firstOrNull() as? String
                if (preferred != null) {
                    LocaleList(Locale(preferred))
                } else {
                    LocaleList(Locale("en"))
                }
            }
        }

        LaunchedEffect(settings.themeMode, settings.colorTheme) {
            onTaskChanged?.invoke()
        }

        LaunchedEffect(settings.reminderEnabled, settings.reminderHour, settings.reminderMinute) {
            ReminderScheduler.schedule(database, settingsRepository)
        }

        @Suppress("UNCHECKED_CAST")
        val providableLocaleList = LocalLocaleList as ProvidableCompositionLocal<LocaleList>

        key(languageTag) {
            CompositionLocalProvider(providableLocaleList provides localeList) {
                NowAndAgainTheme(themeMode = settings.themeMode, colorTheme = settings.colorTheme) {
                    AppNavigation(
                        database = database,
                        settingsRepository = settingsRepository,
                        onTaskChanged = {
                            handleTaskOrSettingsChanged()
                        },
                    )
                }
            }
        }
    }
}
