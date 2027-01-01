package com.example.match55plus

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.*
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.FacebookSdk
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// Inloggning med Google, Apple och Facebook. Tjänsten visar vem man är, och sedan loggar Firebase in i appen.
class AndroidSocialSignIn(private val activity: ComponentActivity) {
    private val auth get() = FirebaseAuth.getInstance()
    private var facebookCallbacks: CallbackManager? = null

    // Startar inloggningen hos vald tjänst
    suspend fun signIn(provider: SocialProvider): AuthUser = withSwedishErrors(provider) {
        val result = when (provider) {
            SocialProvider.Google -> auth.signInWithCredential(googleCredential()).await()
            SocialProvider.Apple ->
                (auth.pendingAuthResult ?: auth.startActivityForSignInWithProvider(activity, appleProvider())).await()
            SocialProvider.Facebook -> auth.signInWithCredential(facebookCredential()).await()
        }
        val user = result.user ?: throw SocialLoginException("Inloggningen gav inget användarkonto.")
        AuthUser(user.uid, user.email, user.isEmailVerified)
    }

    // Bekräftar det konto som redan är inloggat. Ett annat konto godkänns inte.
    suspend fun confirm(provider: SocialProvider) = withSwedishErrors(provider) {
        val user = auth.currentUser ?: throw SocialLoginException("Ingen användare är inloggad.")
        when (provider) {
            SocialProvider.Google -> user.reauthenticate(googleCredential()).await()
            SocialProvider.Apple -> user.startActivityForReauthenticateWithProvider(activity, appleProvider()).await()
            SocialProvider.Facebook -> user.reauthenticate(facebookCredential()).await()
        }
        Unit
    }

    // Översätter felen från tjänsterna till svenska
    private suspend fun <T> withSwedishErrors(provider: SocialProvider, block: suspend () -> T): T {
        try {
            return block()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: GetCredentialCancellationException) {
            throw SocialLoginCancelledException()
        } catch (_: NoCredentialException) {
            throw SocialLoginException("Inget Google-konto kunde väljas. Lägg till ett Google-konto på enheten och försök igen.")
        } catch (_: FirebaseAuthUserCollisionException) {
            throw SocialLoginException("Kontot använder redan en annan inloggningsmetod. Logga in med den metoden i stället.")
        } catch (_: FirebaseNetworkException) {
            throw SocialLoginException("Kontrollera internetanslutningen och försök igen.")
        } catch (error: FirebaseAuthException) {
            when (error.errorCode) {
                "ERROR_WEB_CONTEXT_CANCELED" -> throw SocialLoginCancelledException()
                "ERROR_OPERATION_NOT_ALLOWED", "ERROR_INVALID_OAUTH_CLIENT_ID", "ERROR_INVALID_CERT_HASH" ->
                    throw SocialLoginException("${provider.label}-inloggningen är inte färdigaktiverad ännu. Använd e-post så länge.")
                else -> throw SocialLoginException("${provider.label}-inloggningen kunde inte slutföras. Försök igen eller använd e-post.")
            }
        }
    }

    // Låter användaren välja Google-konto
    private suspend fun googleCredential(): AuthCredential {
        val id = activity.resources.getIdentifier("default_web_client_id", "string", activity.packageName)
        val clientId = if (id != 0) activity.getString(id) else ""
        if (clientId.isBlank()) throw SocialLoginException("Google-inloggningen är inte färdigaktiverad ännu. Använd e-post så länge.")
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(GetSignInWithGoogleOption.Builder(clientId).build()).build()
        val credential = CredentialManager.create(activity).getCredential(activity, request).credential
        if (credential !is CustomCredential || credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            throw SocialLoginException("Google kunde inte bekräfta inloggningen. Försök igen.")
        }
        val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
        return GoogleAuthProvider.getCredential(token, null)
    }

    // Inställningar för Apples inloggningssida
    private fun appleProvider(): OAuthProvider = OAuthProvider.newBuilder("apple.com")
        .setScopes(listOf("email", "name"))
        .addCustomParameter("locale", "sv")
        .build()

    // Loggar in med Facebook
    @Suppress("DEPRECATION")
    private suspend fun facebookCredential(): AuthCredential {
        val appId = activity.getString(R.string.facebook_app_id)
        val clientToken = activity.getString(R.string.facebook_client_token)
        if (appId.isBlank() || clientToken.isBlank()) {
            throw SocialLoginException("Facebook-inloggningen är inte färdigaktiverad ännu. Använd e-post så länge.")
        }
        // Startas först när någon trycker på knappen. Inget om användaren skickas till Facebook i förväg.
        if (!FacebookSdk.isInitialized()) {
            FacebookSdk.setApplicationId(appId)
            FacebookSdk.setClientToken(clientToken)
            FacebookSdk.setAutoLogAppEventsEnabled(false)
            FacebookSdk.setAdvertiserIDCollectionEnabled(false)
            FacebookSdk.sdkInitialize(activity.applicationContext)
            FacebookSdk.fullyInitialize()
        }
        val callbacks = CallbackManager.Factory.create()
        facebookCallbacks = callbacks
        val manager = LoginManager.getInstance()
        val token = try {
            suspendCancellableCoroutine<String> { continuation ->
                manager.registerCallback(callbacks, object : FacebookCallback<LoginResult> {
                    // Facebook godkände inloggningen
                    override fun onSuccess(result: LoginResult) {
                        if (continuation.isActive) continuation.resume(result.accessToken.token)
                    }

                    // Användaren stängde Facebooks fönster
                    override fun onCancel() {
                        if (continuation.isActive) continuation.resumeWithException(SocialLoginCancelledException())
                    }

                    // Något gick fel hos Facebook
                    override fun onError(error: FacebookException) {
                        if (continuation.isActive) continuation.resumeWithException(
                            SocialLoginException("Facebook-inloggningen kunde inte slutföras. Försök igen eller använd e-post.")
                        )
                    }
                })
                manager.logInWithReadPermissions(activity, listOf("public_profile", "email"))
            }
        } finally {
            manager.unregisterCallback(callbacks)
            facebookCallbacks = null
            manager.logOut()
        }
        return FacebookAuthProvider.getCredential(token)
    }

    // Tar emot svaret från Facebooks inloggning. Returnerar true om det hörde hit.
    fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean =
        facebookCallbacks?.onActivityResult(requestCode, resultCode, data) == true
}
