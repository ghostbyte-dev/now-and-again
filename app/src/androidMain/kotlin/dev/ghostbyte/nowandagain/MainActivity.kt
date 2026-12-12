package dev.ghostbyte.nowandagain

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.work.ExistingWorkPolicy
import com.russhwolf.settings.SharedPreferencesSettings
import dev.ghostbyte.nowandagain.data.SettingsRepository
import dev.ghostbyte.nowandagain.data.ThemeMode
import dev.ghostbyte.nowandagain.data.getDatabaseBuilder
import dev.ghostbyte.nowandagain.data.getRoomDatabase
import dev.ghostbyte.nowandagain.notifications.Notifications
import dev.ghostbyte.nowandagain.notifications.ReminderScheduler
import dev.ghostbyte.nowandagain.ui.AppNavigation
import dev.ghostbyte.nowandagain.ui.theme.NowAndAgainTheme
import dev.ghostbyte.nowandagain.widget.NextTasksWidget
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Notifications.createChannel(this)

        if (savedInstanceState != null) {
            lifecycleScope.launch { NextTasksWidget.refresh(applicationContext) }
        }

        val database = getRoomDatabase(getDatabaseBuilder(this))
        val settingsRepo = SettingsRepository(
            SharedPreferencesSettings(getSharedPreferences("settings", MODE_PRIVATE))
        )

        setContent {
            val settings by settingsRepo.settings.collectAsStateWithLifecycle()
            val dark = when (settings.themeMode) {
                ThemeMode.System -> isSystemInDarkTheme()
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
                ThemeMode.Pink -> false
            }

            androidx.compose.runtime.LaunchedEffect(settings.themeMode) {
                NextTasksWidget.refresh(applicationContext)
            }

            DisposableEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        Color.TRANSPARENT, Color.TRANSPARENT
                    ) { dark },
                    navigationBarStyle = SystemBarStyle.auto(
                        Color.TRANSPARENT, Color.TRANSPARENT
                    ) { dark },
                )
                onDispose {}
            }

            NowAndAgainTheme(themeMode = settings.themeMode) {
                AppNavigation(
                    database = database,
                    settingsRepository = settingsRepo,
                    onTaskChanged = { NextTasksWidget.refresh(applicationContext) },
                    onReminderTimeChanged = { _, _ ->
                        ReminderScheduler.schedule(applicationContext, ExistingWorkPolicy.REPLACE)
                    },
                )
            }
        }
    }
}
