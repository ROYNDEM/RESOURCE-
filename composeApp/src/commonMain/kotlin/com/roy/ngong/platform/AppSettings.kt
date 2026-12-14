package com.roy.ngong.platform

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** How the app picks light or dark colors. */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

/**
 * Small preferences kept on the phone (SharedPreferences on Android, NSUserDefaults on iOS):
 * appearance, and the last values used in the entry form so teachers don't retype them.
 */
object AppSettings {
    private val settings: Settings by lazy { Settings() }

    private const val KEY_THEME = "theme_mode"
    private const val KEY_LAST_SERVICE = "last_service"
    private const val KEY_LAST_CLASS = "last_class"
    private const val KEY_RECENT_TEACHERS = "recent_teachers"
    private const val KEY_RECENT_HELPERS = "recent_helpers"
    private const val MAX_RECENT_NAMES = 12

    private val _themeMode = MutableStateFlow(readThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private fun readThemeMode(): ThemeMode =
        runCatching { ThemeMode.valueOf(settings.getString(KEY_THEME, ThemeMode.SYSTEM.name)) }
            .getOrDefault(ThemeMode.SYSTEM)

    fun setThemeMode(mode: ThemeMode) {
        settings.putString(KEY_THEME, mode.name)
        _themeMode.value = mode
    }

    var lastService: String
        get() = settings.getString(KEY_LAST_SERVICE, "")
        set(value) = settings.putString(KEY_LAST_SERVICE, value)

    var lastClass: String
        get() = settings.getString(KEY_LAST_CLASS, "")
        set(value) = settings.putString(KEY_LAST_CLASS, value)

    val recentTeachers: List<String> get() = readNames(KEY_RECENT_TEACHERS)
    val recentHelpers: List<String> get() = readNames(KEY_RECENT_HELPERS)

    /** Remembers names typed in the entry form, most recent first, to offer as quick picks. */
    fun rememberTeachers(names: List<String>) = rememberNames(KEY_RECENT_TEACHERS, names)
    fun rememberHelpers(names: List<String>) = rememberNames(KEY_RECENT_HELPERS, names)

    private fun readNames(key: String): List<String> =
        settings.getString(key, "").split('\n').map { it.trim() }.filter { it.isNotEmpty() }

    private fun rememberNames(key: String, names: List<String>) {
        if (names.isEmpty()) return
        val merged = (names + readNames(key))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
            .take(MAX_RECENT_NAMES)
        settings.putString(key, merged.joinToString("\n"))
    }
}
