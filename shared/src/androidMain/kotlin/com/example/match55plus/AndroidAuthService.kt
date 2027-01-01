package com.example.match55plus

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

// Sköter konton med Firebase Authentication: logga in, registrera, bekräfta e-post och radera
class AndroidAuthService : AuthService {

    private val auth = FirebaseAuth.getInstance()

    // Hämtar den inloggade användaren
    override fun getCurrentUser(): AuthUser? {
        return auth.currentUser?.toAuthUser()
    }

    // Registrerar ett nytt konto i Firebase
    override suspend fun register(
        email: String,
        password: String
    ): Result<AuthUser> = runCatching {

        val result = auth.createUserWithEmailAndPassword(
            email.trim(),
            password
        ).await()

        val user = result.user
            ?: error("Det gick inte att skapa kontot.")

        user.toAuthUser()
    }

    // Loggar in användaren
    override suspend fun login(
        email: String,
        password: String
    ): Result<AuthUser> = runCatching {

        val result = auth.signInWithEmailAndPassword(
            email.trim(),
            password
        ).await()

        val user = result.user
            ?: error("Det gick inte att logga in.")

        user.toAuthUser()
    }

    // Skickar en verifieringslänk
    override suspend fun sendEmailVerification(): Result<Unit> =
        runCatching {

            val user = auth.currentUser
                ?: error("Ingen användare är inloggad.")

            auth.setLanguageCode("sv")
            user.sendEmailVerification().await()
        }

    // Uppdaterar användarens verifieringsstatus
    override suspend fun reloadUser(): Result<AuthUser> =
        runCatching {

            val user = auth.currentUser
                ?: error("Ingen användare är inloggad.")

            // Skiljer på att nätet saknas och att kontot inte längre gäller
            try {
                user.reload().await()
            } catch (offline: FirebaseNetworkException) {
                throw NoConnectionException(offline)
            } catch (ended: FirebaseAuthInvalidUserException) {
                throw SessionEndedException(ended)
            }

            auth.currentUser?.toAuthUser()
                ?: error("Användaren kunde inte hämtas.")
        }

    // Skickar en länk för återställning av lösenord
    override suspend fun resetPassword(
        email: String
    ): Result<Unit> = runCatching {

        auth.setLanguageCode("sv")
        auth.sendPasswordResetEmail(email.trim()).await()
    }

    // Ser i Firebase om kontot använder lösenord eller en annan tjänst
    override fun socialProvider(): SocialProvider? {
        val providers = auth.currentUser?.providerData.orEmpty().map { it.providerId }
        return when {
            EmailAuthProvider.PROVIDER_ID in providers -> null
            "google.com" in providers -> SocialProvider.Google
            "facebook.com" in providers -> SocialProvider.Facebook
            "apple.com" in providers -> SocialProvider.Apple
            else -> null
        }
    }

    // Loggar in på samma konto en gång till med lösenordet
    override suspend fun confirmPassword(password: String): Result<Unit> = runCatching {
        val user = auth.currentUser ?: error("Ingen användare är inloggad.")
        val email = user.email ?: error("Kontot saknar e-postadress.")
        try {
            user.reauthenticate(EmailAuthProvider.getCredential(email, password)).await()
        } catch (wrong: FirebaseAuthInvalidCredentialsException) {
            throw WrongPasswordException(wrong)
        } catch (many: FirebaseTooManyRequestsException) {
            throw TooManyAttemptsException(many)
        } catch (offline: FirebaseNetworkException) {
            throw NoConnectionException(offline)
        }
    }

    // Tar bort kontot i Firebase. Användaren loggas ut samtidigt.
    override suspend fun deleteAccount(): Result<Unit> = runCatching {
        val user = auth.currentUser ?: error("Ingen användare är inloggad.")
        user.delete().await()
    }

    // Loggar ut användaren
    override fun logout() {
        auth.signOut()
    }

    // Omvandlar Firebase-användaren till vår gemensamma modell
    private fun FirebaseUser.toAuthUser(): AuthUser {
        return AuthUser(
            uid = uid,
            email = email,
            emailVerified = isEmailVerified
        )
    }
}
