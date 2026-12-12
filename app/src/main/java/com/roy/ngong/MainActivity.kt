package com.roy.ngong

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.roy.ngong.platform.AndroidPlatform
import com.roy.ngong.ui.admin.AuthViewModel

/**
 * Android entry point. The screens themselves are in the shared module (App.kt);
 * this Activity only adds the Android Google Sign-In flow.
 */
class MainActivity : ComponentActivity() {
    private lateinit var googleSignInClient: GoogleSignInClient
    private val authViewModel: AuthViewModel by viewModels()

    private val googleSignInLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val idToken = account?.idToken
            if (idToken != null) {
                authViewModel.signInWithGoogle(idToken)
            } else {
                android.util.Log.e("MainActivity", "Google Sign-In failed: ID Token is null")
                authViewModel.setSignInError("Google Sign-In failed: ID Token is null")
            }
        } catch (e: ApiException) {
            android.util.Log.e("MainActivity", "Google Sign-In failed: ${e.statusCode}", e)
            authViewModel.setSignInError("Google Sign-In failed: ${e.message}")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Gives the shared code the app Context it needs (e.g. for the local database).
        AndroidPlatform.init(this)

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        setContent {
            App(
                onGoogleSignInClick = {
                    googleSignInLauncher.launch(googleSignInClient.signInIntent)
                }
            )
        }
    }
}
