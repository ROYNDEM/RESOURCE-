package com.roy.ngong.platform

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSLog
import platform.Foundation.NSString
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.writeToFile
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIAlertAction
import platform.UIKit.UIAlertActionStyleDefault
import platform.UIKit.UIAlertController
import platform.UIKit.UIAlertControllerStyleAlert
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController
import platform.UIKit.popoverPresentationController

internal actual fun platformLog(level: String, tag: String, message: String, throwable: Throwable?) {
    val extra = throwable?.let { " | ${it.message}" } ?: ""
    NSLog("%@", "$level/$tag: $message$extra")
}

/** The screen currently shown, so alerts and share sheets can be presented on top of it. */
private fun topViewController(): UIViewController? {
    @Suppress("DEPRECATION")
    var controller = UIApplication.sharedApplication.keyWindow?.rootViewController
    while (controller?.presentedViewController != null) {
        controller = controller.presentedViewController
    }
    return controller
}

@Composable
actual fun rememberShowMessage(): (String) -> Unit = remember {
    { message: String ->
        val alert = UIAlertController.alertControllerWithTitle(
            title = null,
            message = message,
            preferredStyle = UIAlertControllerStyleAlert
        )
        alert.addAction(UIAlertAction.actionWithTitle("OK", UIAlertActionStyleDefault, null))
        topViewController()?.presentViewController(alert, animated = true, completion = null)
    }
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
@Composable
actual fun rememberFileSharer(): FileSharer = remember {
    object : FileSharer {
        override fun shareFile(fileName: String, content: String) {
            val path = NSTemporaryDirectory() + fileName
            val written = NSString.create(string = content)
                .writeToFile(path, atomically = true, encoding = NSUTF8StringEncoding, error = null)
            if (!written) {
                Log.e("DVBSScreen", "Error exporting CSV: could not write $path")
                return
            }
            val presenter = topViewController() ?: return
            val shareSheet = UIActivityViewController(
                activityItems = listOf(NSURL.fileURLWithPath(path)),
                applicationActivities = null
            )
            // On iPad the share sheet is a popover and needs an anchor.
            shareSheet.popoverPresentationController?.sourceView = presenter.view
            presenter.presentViewController(shareSheet, animated = true, completion = null)
        }
    }
}

@Composable
actual fun rememberTextSharer(): (String) -> Unit = remember {
    { text: String ->
        topViewController()?.let { presenter ->
            val shareSheet = UIActivityViewController(activityItems = listOf(text), applicationActivities = null)
            shareSheet.popoverPresentationController?.sourceView = presenter.view
            presenter.presentViewController(shareSheet, animated = true, completion = null)
        }
    }
}

@Composable
actual fun platformDynamicColorScheme(darkTheme: Boolean): ColorScheme? = null
