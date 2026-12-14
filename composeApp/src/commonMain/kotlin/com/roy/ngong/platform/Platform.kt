package com.roy.ngong.platform

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable

/**
 * The few things that work differently on Android and iOS. Each `expect` here has an
 * `actual` in androidMain (Android) and iosMain (iPhone).
 */

/** Logging: android.util.Log on Android, the Xcode console on iOS. */
object Log {
    fun d(tag: String, message: String) = platformLog("D", tag, message, null)
    fun w(tag: String, message: String, throwable: Throwable? = null) = platformLog("W", tag, message, throwable)
    fun e(tag: String, message: String, throwable: Throwable? = null) = platformLog("E", tag, message, throwable)
}

internal expect fun platformLog(level: String, tag: String, message: String, throwable: Throwable?)

/** Shows a short message: a Toast on Android, a brief alert on iOS. */
@Composable
expect fun rememberShowMessage(): (String) -> Unit

/** Saves text to a file and opens the system share sheet for it (used for CSV exports). */
interface FileSharer {
    fun shareFile(fileName: String, content: String)
}

@Composable
expect fun rememberFileSharer(): FileSharer

/** Opens the system share sheet for plain text (e.g. sharing the verse of the day). */
@Composable
expect fun rememberTextSharer(): (String) -> Unit

/**
 * Material You wallpaper-based colors (Android 12+ only). Returns null where not
 * available, e.g. on iOS or older Android, so the brand colors are used instead.
 */
@Composable
expect fun platformDynamicColorScheme(darkTheme: Boolean): ColorScheme?
