package com.example.match55plus

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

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

            Unit
        }

    // Uppdaterar användarens verifieringsstatus
    override suspend fun reloadUser(): Result<AuthUser> =
        runCatching {

            val user = auth.currentUser
                ?: error("Ingen användare är inloggad.")

            user.reload().await()

            auth.currentUser?.toAuthUser()
                ?: error("Användaren kunde inte hämtas.")
        }

    // Skickar en länk för återställning av lösenord
    override suspend fun resetPassword(
        email: String
    ): Result<Unit> = runCatching {

        auth.setLanguageCode("sv")
        auth.sendPasswordResetEmail(email.trim()).await()

        Unit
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