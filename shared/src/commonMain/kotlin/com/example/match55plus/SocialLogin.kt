package com.example.match55plus

import kotlinx.coroutines.CancellationException

// Tjänsterna som koden kan logga in med. AppFeatures.kt bestämmer vilka knappar som visas.
enum class SocialProvider(val label: String) { Google("Google"), Apple("Apple"), Facebook("Facebook") }

// Ett fel med en text som kan visas för användaren
class SocialLoginException(message: String) : Exception(message)

// Användaren stängde fönstret själv, så inget fel ska visas
class SocialLoginCancelledException : Exception()

// Loggar in med vald tjänst och släpper bara in användare med verifierad e-post
suspend fun loginWithSocialProvider(
    auth: AuthService,
    provider: SocialProvider,
    signIn: suspend (SocialProvider) -> AuthUser
): AuthUser {
    try {
        signIn(provider)
        val user = auth.reloadUser().getOrThrow()
        if (!user.emailVerified) {
            if (user.email.isNullOrBlank()) {
                throw SocialLoginException("Kontot saknar en verifierbar e-postadress. Välj ett annat inloggningsalternativ.")
            }
            auth.sendEmailVerification().getOrThrow()
            throw SocialLoginException("Vi har skickat ett verifieringsmejl. Öppna länken och logga sedan in med ${provider.label} igen.")
        }
        return user
    } catch (error: Exception) {
        auth.logout()
        if (error is CancellationException) throw error
        throw error
    }
}
