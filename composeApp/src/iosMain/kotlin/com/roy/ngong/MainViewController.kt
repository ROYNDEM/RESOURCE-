package com.roy.ngong

import androidx.compose.ui.window.ComposeUIViewController
import com.roy.ngong.platform.initializeFirebase
import platform.UIKit.UIViewController

/**
 * iOS entry point, called from Swift (iosApp/iosApp/ContentView.swift).
 * Firebase is started here from GoogleService-Info.plist (see initializeFirebase).
 *
 * Google Sign-In on iPhone needs Google's iOS SDK in the Xcode project; until that is
 * added the Google button is hidden and users sign in with email and password.
 */
fun MainViewController(): UIViewController {
    initializeFirebase()
    return ComposeUIViewController {
        App(onGoogleSignInClick = null)
    }
}
