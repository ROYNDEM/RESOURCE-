package com.roy.ngong.platform

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.FirebaseOptions
import dev.gitlive.firebase.apps
import dev.gitlive.firebase.initialize

/**
 * Starts Firebase once, if it isn't running yet.
 * - Android starts Firebase automatically from google-services.json, so this does nothing there.
 * - iOS reads GoogleService-Info.plist (added to the Xcode project) and starts Firebase here.
 * - The web has no config file, so it passes its settings in code (see WebFirebaseConfig).
 */
fun initializeFirebase() {
    if (Firebase.apps().isEmpty()) {
        val options = platformFirebaseOptions()
        if (options != null) {
            Firebase.initialize(options = options)
        } else {
            Firebase.initialize()
        }
    }
}

/** Firebase settings given in code; null where a config file is used instead (Android, iOS). */
internal expect fun platformFirebaseOptions(): FirebaseOptions?
