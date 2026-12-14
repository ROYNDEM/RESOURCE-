@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package com.roy.ngong.platform

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

// Small browser helpers written in JavaScript (Kotlin/Wasm calls them directly).

private fun consoleLog(text: String): Unit = js("console.log(text)")

private fun browserAlert(message: String): Unit = js("window.alert(message)")

/** Downloads [content] as a file (e.g. a CSV report). */
private fun downloadTextFile(fileName: String, content: String, mimeType: String): Unit = js(
    """{
        const blob = new Blob([content], { type: mimeType });
        const link = document.createElement('a');
        link.href = URL.createObjectURL(blob);
        link.download = fileName;
        document.body.appendChild(link);
        link.click();
        link.remove();
        setTimeout(() => URL.revokeObjectURL(link.href), 2000);
    }"""
)

/** Uses the phone's share sheet when the browser supports it (Safari on iPhone does), else copies. */
private fun shareOrCopyText(text: String): Unit = js(
    """{
        if (navigator.share) {
            navigator.share({ text: text }).catch(() => {});
        } else if (navigator.clipboard) {
            navigator.clipboard.writeText(text).then(() => window.alert('Copied to clipboard'));
        }
    }"""
)

internal actual fun platformLog(level: String, tag: String, message: String, throwable: Throwable?) {
    val extra = throwable?.let { " | ${it.message}" } ?: ""
    consoleLog("$level/$tag: $message$extra")
}

@Composable
actual fun rememberShowMessage(): (String) -> Unit = remember { { message: String -> browserAlert(message) } }

@Composable
actual fun rememberFileSharer(): FileSharer = remember {
    object : FileSharer {
        // On the web, "export" downloads the CSV; from Files on iPhone it can then be shared.
        override fun shareFile(fileName: String, content: String) = downloadTextFile(fileName, content, "text/csv")
    }
}

@Composable
actual fun rememberTextSharer(): (String) -> Unit = remember { { text: String -> shareOrCopyText(text) } }

@Composable
actual fun platformDynamicColorScheme(darkTheme: Boolean): ColorScheme? = null
