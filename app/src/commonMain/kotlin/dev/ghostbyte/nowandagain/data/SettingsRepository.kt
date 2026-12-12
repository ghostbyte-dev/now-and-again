package dev.ghostbyte.nowandagain.data

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ThemeMode { System, Light, Dark, Pink }

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.System,
    val reminderEnabled: Boolean = true,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0,
)

class SettingsRepository(private val prefs: Settings) {
    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        prefs.putString(KEY_THEME, mode.name)
        _settings.update { it.copy(themeMode = mode) }
    }

    fun setReminderEnabled(enabled: Boolean) {
        prefs.putBoolean(KEY_REMINDER, enabled)
        _settings.update { it.copy(reminderEnabled = enabled) }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        prefs.putInt(KEY_HOUR, hour)
        prefs.putInt(KEY_MINUTE, minute)
        _settings.update { it.copy(reminderHour = hour, reminderMinute = minute) }
    }

    private fun load(): AppSettings {
        val themeStr = prefs.getStringOrNull(KEY_THEME)
        val theme = themeStr?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: if (prefs.getBoolean(LEGACY_DARK, false)) ThemeMode.Dark else ThemeMode.System

        return AppSettings(
            themeMode = theme,
            reminderEnabled = prefs.getBoolean(KEY_REMINDER, true),
            reminderHour = prefs.getInt(KEY_HOUR, 9),
            reminderMinute = prefs.getInt(KEY_MINUTE, 0),
        )
    }

    companion object {
        private const val KEY_THEME = "theme_mode"
        private const val KEY_REMINDER = "reminder_enabled"
        private const val KEY_HOUR = "reminder_hour"
        private const val KEY_MINUTE = "reminder_minute"
        private const val LEGACY_DARK = "dark_theme"
    }
}
