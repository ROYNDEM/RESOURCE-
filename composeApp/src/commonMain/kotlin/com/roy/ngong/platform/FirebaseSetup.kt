package com.roy.ngong.platform

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.apps
import dev.gitlive.firebase.initialize

/**
 * Starts Firebase once, if it isn't running yet.
 * - Android starts Firebase automatically from google-services.json, so this does nothing there.
 * - iOS reads GoogleService-Info.plist (added to the Xcode project) and starts Firebase here.
 */
fun initializeFirebase() {
    if (Firebase.apps().isEmpty()) {
        Firebase.initialize()
    }
}
