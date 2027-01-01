package com.example.match55plus

import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview

// Androids startpunkt. Härifrån öppnas appen, och här kopplas Firebase och telefonens funktioner ihop med skärmarna.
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

    // Körs när appen blir synlig
    override fun onStart() {
        super.onStart()
        isVisible = true
    }

    // Körs när appen inte syns längre
    override fun onStop() {
        isVisible = false
        super.onStop()
    }

    // Körs när man trycker på en notis och appen redan är igång
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openPage = pageFrom(intent)
    }

    // Andra appar kan också starta appen, så bara Matchningar går att öppna
    private fun pageFrom(intent: Intent?): AppScreen? =
        AppScreen.Matches.takeIf { it.name == intent?.getStringExtra(EXTRA_PAGE) }

    // Skickar svaret från Facebook vidare till inloggningen
    @Deprecated("Facebook SDK activity result bridge")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (!::socialSignIn.isInitialized || !socialSignIn.onActivityResult(requestCode, resultCode, data)) {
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

        // Provversionen har inga konton och startar aldrig Firebase-tjänsterna
        if (BuildConfig.DEMO_ONLY) {
            setMatchContent {
                DemoApp(
                    photoPicker = { onBusy, onPicked -> rememberAndroidPhotoPicker(onBusy, onPicked) },
                    fileSaver = { onResult -> rememberAndroidFileSaver(onResult) },
                    backHandler = { enabled, onBack -> BackHandler(enabled, onBack) }
                )
            }
            return
        }
        FirestoreSetup.configure(applicationContext)
        socialSignIn = AndroidSocialSignIn(this)
        if (savedInstanceState == null) openPage = pageFrom(intent)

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

        setMatchContent {

            // Kopplar Firebase till appens gemensamma skärmar
            App(
                features = when {
                    BuildConfig.BETA -> AppFeatures.Beta
                    BuildConfig.DEBUG -> AppFeatures()
                    else -> AppFeatures.Released
                },
                authService = authService,
                socialSignIn = socialSignIn::signIn,
                confirmSocialSignIn = socialSignIn::confirm,
                accountDataStore = accountDataStore,
                profileDraftStore = profileDraftStore,
                birthDateStore = birthDateStore,
                termsStore = FirebaseTermsStore(),
                activityStore = activityStore,
                memberChatStore = memberChatStore,
                memberService = memberService,
                adminService = FirebaseAdminService(),
                backHandler = { enabled, onBack -> BackHandler(enabled, onBack) },
                photoPicker = { onBusy, onPicked -> rememberAndroidPhotoPicker(onBusy, onPicked) },
                fileSaver = { onResult -> rememberAndroidFileSaver(onResult) },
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