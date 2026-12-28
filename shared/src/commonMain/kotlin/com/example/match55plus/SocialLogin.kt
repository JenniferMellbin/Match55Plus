package com.example.match55plus

import kotlinx.coroutines.CancellationException

enum class SocialProvider(val label: String) { Google("Google"), Apple("Apple"), Facebook("Facebook") }
class SocialLoginException(message: String) : Exception(message)
class SocialLoginCancelledException : Exception()

/** Preserve the same verified-email gate used by email login and Firestore rules. */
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
