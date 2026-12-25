package com.example.match55plus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Skapar autentiseringstjänsten för Android
        val authService = AndroidAuthService()
        val profileDraftStore = SyncedProfileDraftStore(
            local = AndroidProfileDraftStore(applicationContext),
            remote = FirebaseProfileDraftStore()
        )

        setContent {

            // Kopplar Firebase till appens gemensamma skärmar
            App(
                authService = authService,
                profileDraftStore = profileDraftStore,
                profilePhoto = { photo, editable, onChange, onBusy ->
                    AndroidProfilePhoto(photo, editable, onChange, onBusy)
                }
            )
        }
    }
}

// Förhandsvisning utan anslutning till Firebase
@Preview
@Composable
fun AppAndroidPreview() {
    App()
}