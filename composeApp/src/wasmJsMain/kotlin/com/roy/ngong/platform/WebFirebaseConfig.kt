package com.roy.ngong.platform

import dev.gitlive.firebase.FirebaseOptions

/**
 * Firebase settings for the WEB version.
 *
 * Fill these in from the Firebase console (see WEB_SETUP.md, step 1):
 * Project settings → General → Your apps → the Web app (</>) → "SDK setup and configuration" → Config.
 * Copy each value from the `firebaseConfig` object shown there.
 *
 * These values are not secret: every web app sends them to the browser. Access to your data is
 * controlled by Firebase Authentication and your Firestore security rules.
 */
private object WebFirebaseConfig {
    const val apiKey = "AIzaSyDuh61TNZDFXWGG7OUZmGSG6RyGXevQuWY"
    const val appId = "1:503247305701:web:5b8da909eab16ac8eecd0c"               // looks like 1:503247305701:web:xxxxxxxx
    const val authDomain = "kids-2a3df.firebaseapp.com"
    const val projectId = "kids-2a3df"
    const val storageBucket = "kids-2a3df.firebasestorage.app"
    const val messagingSenderId = "503247305701"
}

internal actual fun platformFirebaseOptions(): FirebaseOptions? = FirebaseOptions(
    applicationId = WebFirebaseConfig.appId,
    apiKey = WebFirebaseConfig.apiKey,
    storageBucket = WebFirebaseConfig.storageBucket,
    projectId = WebFirebaseConfig.projectId,
    gcmSenderId = WebFirebaseConfig.messagingSenderId,
    authDomain = WebFirebaseConfig.authDomain
)

/** True until the placeholders above are replaced, so the app can show a clear message. */
internal val webFirebaseConfigMissing: Boolean
    get() = WebFirebaseConfig.apiKey.startsWith("PASTE_") || WebFirebaseConfig.appId.startsWith("PASTE_")
