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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview

class MainActivity : ComponentActivity() {
    private lateinit var socialSignIn: AndroidSocialSignIn

    // Sidan som en notis vill öppna
    private var openPage by mutableStateOf<AppScreen?>(null)

    companion object {
        // Sant när appen syns. Då behövs inga notiser.
        @Volatile
        var isVisible = false
            private set
    }

    override fun onStart() {
        super.onStart()
        isVisible = true
    }

    override fun onStop() {
        isVisible = false
        super.onStop()
    }

    // Körs när man trycker på en notis och appen redan är igång
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openPage = pageFrom(intent)
    }

    // Andra appar kan också starta appen, så bara de här två sidorna går att öppna
    private fun pageFrom(intent: Intent?): AppScreen? =
        listOf(AppScreen.Matches, AppScreen.Meetups).find { it.name == intent?.getStringExtra(EXTRA_PAGE) }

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
        if (savedInstanceState == null) openPage = pageFrom(intent)

        // Skapar autentiseringstjänsten för Android
        val authService = AndroidAuthService()
        val localDrafts = AndroidProfileDraftStore(applicationContext)
        val profileDraftStore = SyncedProfileDraftStore(
            local = localDrafts,
            remote = FirebaseProfileDraftStore()
        )
        val meetupService = FirebaseMeetupService()
        val memberService = FirebaseMemberService(meetupService)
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
                meetupService = meetupService,
                backHandler = { enabled, onBack -> BackHandler(enabled, onBack) },
                photoPicker = { onBusy, onPicked -> rememberAndroidPhotoPicker(onBusy, onPicked) },
                notices = { rememberAndroidNotices() },
                openPage = openPage,
                onPageOpened = { openPage = null }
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