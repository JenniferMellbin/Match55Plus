package com.example.match55plus

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull

// Telefonen når inte internet
class NoConnectionException(cause: Throwable? = null) : Exception(cause)

// Kontot är borttaget, avstängt eller måste logga in på nytt
class SessionEndedException(cause: Throwable? = null) : Exception(cause)

// Vad som ska visas när appen har startat
internal sealed interface StartResult {
    // Inloggningen gäller, så appen kan öppnas direkt
    data class SignedIn(val user: AuthUser) : StartResult
    data object LoginNeeded : StartResult
    data object NoConnection : StartResult
    data object NoAnswer : StartResult
}

// Kontrollerar den sparade inloggningen mot Firebase.
// Bara ett avslutat konto leder till inloggningen, aldrig ett tillfälligt nätfel.
internal suspend fun restoreSession(auth: AuthService, timeout: Long = 15_000): StartResult {
    val result = withTimeoutOrNull(timeout) { auth.reloadUser() } ?: return StartResult.NoAnswer
    val user = result.getOrElse { error ->
        return when {
            error is CancellationException -> throw error
            error is SessionEndedException || auth.getCurrentUser() == null -> {
                auth.logout()
                StartResult.LoginNeeded
            }
            error is NoConnectionException -> StartResult.NoConnection
            else -> StartResult.NoAnswer
        }
    }
    if (user.emailVerified) return StartResult.SignedIn(user)
    auth.logout()
    return StartResult.LoginNeeded
}
