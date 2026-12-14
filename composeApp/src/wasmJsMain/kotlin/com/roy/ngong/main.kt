package com.roy.ngong

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ComposeViewport
import com.roy.ngong.platform.initializeFirebase
import com.roy.ngong.platform.webFirebaseConfigMissing
import kotlinx.browser.document

/**
 * Web entry point (index.html loads this). Same App() as Android and iPhone.
 * Google Sign-In isn't set up for the web yet, so the Google button is hidden.
 */
@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    if (webFirebaseConfigMissing) {
        ComposeViewport(document.body!!) {
            MaterialTheme {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(
                        "Setup needed: add the Firebase web settings in WebFirebaseConfig.kt (see WEB_SETUP.md).",
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        return
    }
    initializeFirebase()
    ComposeViewport(document.body!!) {
        App(onGoogleSignInClick = null)
    }
}
