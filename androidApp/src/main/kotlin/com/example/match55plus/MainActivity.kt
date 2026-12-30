package com.example.match55plus

import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

class MainActivity : ComponentActivity() {
    private lateinit var socialSignIn: AndroidSocialSignIn

    // Skickar svaret från Facebook vidare till inloggningen
    @Deprecated("Facebook SDK activity result bridge")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (!socialSignIn.onActivityResult(requestCode, resultCode, data)) {
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

    // Körs när appen startar. Skapar tjänsterna och visar appens skärmar.
    override fun onCreate(savedInstanceState: Bundle?) {
        // Ljus klocka, nät och batteri, eftersom appen alltid är mörk
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        socialSignIn = AndroidSocialSignIn(this)

        // Skapar autentiseringstjänsten för Android
        val authService = AndroidAuthService()
        val localDrafts = AndroidProfileDraftStore(applicationContext)
        val profileDraftStore = SyncedProfileDraftStore(
            local = localDrafts,
            remote = FirebaseProfileDraftStore()
        )
        val memberService = FirebaseMemberService()
        val activityStore = FirebaseMemberActivityStore()
        val accountDataStore = FirebaseAccountDataStore(localDrafts, activityStore, memberService)
        val birthDateStore = FirebaseBirthDateStore()
        val memberChatStore = FirebaseMemberChatStore()

        setContent {

            // Kopplar Firebase till appens gemensamma skärmar
            App(
                authService = authService,
                socialSignIn = socialSignIn::signIn,
                confirmSocialSignIn = socialSignIn::confirm,
                accountDataStore = accountDataStore,
                profileDraftStore = profileDraftStore,
                birthDateStore = birthDateStore,
                activityStore = activityStore,
                memberChatStore = memberChatStore,
                memberService = memberService,
                adminService = FirebaseAdminService(),
                backHandler = { enabled, onBack -> BackHandler(enabled, onBack) },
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