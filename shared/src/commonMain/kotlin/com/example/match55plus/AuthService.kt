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

    // Tjänsten kontot loggar in med, eller null för e-post och lösenord
    fun socialProvider(): SocialProvider? = null

    // Kontrollerar lösenordet igen innan något viktigt tas bort
    suspend fun confirmPassword(password: String): Result<Unit> =
        Result.failure(UnsupportedOperationException())

    // Raderar själva kontot. Uppgifterna ska vara borttagna först.
    suspend fun deleteAccount(): Result<Unit> =
        Result.failure(UnsupportedOperationException())

    // Loggar ut användaren
    fun logout()
}