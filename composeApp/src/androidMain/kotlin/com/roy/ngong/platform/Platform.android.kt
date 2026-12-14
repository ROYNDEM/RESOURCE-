package com.roy.ngong.platform

import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

/**
 * Holds the application Context, which the shared code needs on Android (for the
 * Room database). MainActivity calls [init] before showing any screen.
 */
object AndroidPlatform {
    lateinit var appContext: Context
        private set

    fun init(context: Context) {
        appContext = context.applicationContext
    }
}

internal actual fun platformLog(level: String, tag: String, message: String, throwable: Throwable?) {
    when (level) {
        "E" -> android.util.Log.e(tag, message, throwable)
        "W" -> android.util.Log.w(tag, message, throwable)
        else -> android.util.Log.d(tag, message, throwable)
    }
}

@Composable
actual fun rememberShowMessage(): (String) -> Unit {
    val context = LocalContext.current
    return remember(context) {
        { message: String -> Toast.makeText(context, message, Toast.LENGTH_LONG).show() }
    }
}

@Composable
actual fun rememberFileSharer(): FileSharer {
    val context = LocalContext.current
    return remember(context) {
        object : FileSharer {
            override fun shareFile(fileName: String, content: String) {
                try {
                    val file = File(context.cacheDir, fileName)
                    FileOutputStream(file).use { it.write(content.toByteArray()) }

                    val uri = FileProvider.getUriForFile(context, "com.roy.ngong.fileprovider", file)
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent, "Export $fileName"))
                } catch (e: Exception) {
                    android.util.Log.e("DVBSScreen", "Error exporting CSV", e)
                }
            }
        }
    }
}

@Composable
actual fun rememberTextSharer(): (String) -> Unit {
    val context = LocalContext.current
    return remember(context) {
        { text: String ->
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(intent, "Share"))
        }
    }
}

@Composable
actual fun platformDynamicColorScheme(darkTheme: Boolean): ColorScheme? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    val context = LocalContext.current
    return if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
}
