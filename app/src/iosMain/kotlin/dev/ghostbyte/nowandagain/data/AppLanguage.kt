package dev.ghostbyte.nowandagain.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.Foundation.NSUserDefaults

private const val APP_GROUP_ID = "group.dev.ghostbyte.nowandagain"
private const val KEY_APP_LANGUAGE = "app_language"
private const val KEY_APPLE_LANGUAGES = "AppleLanguages"

object AppLanguage {
    private val defaults: NSUserDefaults
        get() = NSUserDefaults(suiteName = APP_GROUP_ID) ?: NSUserDefaults.standardUserDefaults

    private val _language = MutableStateFlow(current())
    val language: StateFlow<String?> = _language.asStateFlow()

    var onLanguageChanged: (() -> Unit)? = null

    /** null = follow the system */
    fun current(): String? {
        return defaults.stringForKey(KEY_APP_LANGUAGE)
    }

    fun set(languageTag: String?) {
        if (languageTag == null) {
            defaults.removeObjectForKey(KEY_APP_LANGUAGE)
            NSUserDefaults.standardUserDefaults.removeObjectForKey(KEY_APPLE_LANGUAGES)
        } else {
            defaults.setObject(languageTag, forKey = KEY_APP_LANGUAGE)
            NSUserDefaults.standardUserDefaults.setObject(listOf(languageTag), forKey = KEY_APPLE_LANGUAGES)
        }
        defaults.synchronize()
        NSUserDefaults.standardUserDefaults.synchronize()
        _language.value = languageTag
        onLanguageChanged?.invoke()
    }
}
