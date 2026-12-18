package com.example.match55plus

// Information om den inloggade användaren
data class AuthUser(
    val uid: String,
    val email: String?,
    val emailVerified: Boolean
)

// Gemensamma funktioner för autentisering
interface AuthService {

    // Hämtar den inloggade användaren
    fun getCurrentUser(): AuthUser?

    // Registrerar ett nytt användarkonto
    suspend fun register(
        email: String,
        password: String
    ): Result<AuthUser>

    // Loggar in en befintlig användare
    suspend fun login(
        email: String,
        password: String
    ): Result<AuthUser>

    // Skickar en verifieringslänk till användarens e-post
    suspend fun sendEmailVerification(): Result<Unit>

    // Uppdaterar användarens verifieringsstatus
    suspend fun reloadUser(): Result<AuthUser>

    // Skickar en länk för återställning av lösenord
    suspend fun resetPassword(
        email: String
    ): Result<Unit>

    // Loggar ut användaren
    fun logout()
}