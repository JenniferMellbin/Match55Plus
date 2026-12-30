package com.example.match55plus

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SessionStartTest {
    private val user = AuthUser("test-user", "test@example.com", emailVerified = true)

    @Test
    fun verifiedUserComesStraightIn() = runBlocking {
        val auth = FakeAuth(user) { Result.success(user) }
        assertEquals(StartResult.SignedIn(user), restoreSession(auth))
        assertFalse(auth.loggedOut)
    }

    @Test
    fun missingNetworkKeepsTheLogin() = runBlocking {
        val auth = FakeAuth(user) { Result.failure(NoConnectionException()) }
        assertEquals(StartResult.NoConnection, restoreSession(auth))
        assertFalse(auth.loggedOut)
    }

    @Test
    fun unknownErrorKeepsTheLogin() = runBlocking {
        val auth = FakeAuth(user) { Result.failure(IllegalStateException("Okänt fel")) }
        assertEquals(StartResult.NoAnswer, restoreSession(auth))
        assertFalse(auth.loggedOut)
    }

    @Test
    fun slowAnswerKeepsTheLogin() = runBlocking {
        val auth = FakeAuth(user) {
            delay(5_000)
            Result.success(user)
        }
        assertEquals(StartResult.NoAnswer, restoreSession(auth, timeout = 50))
        assertFalse(auth.loggedOut)
    }

    @Test
    fun endedAccountHasToLogInAgain() = runBlocking {
        val auth = FakeAuth(user) { Result.failure(SessionEndedException()) }
        assertEquals(StartResult.LoginNeeded, restoreSession(auth))
        assertTrue(auth.loggedOut)
    }

    @Test
    fun unverifiedEmailIsNotLetIn() = runBlocking {
        val auth = FakeAuth(user) { Result.success(user.copy(emailVerified = false)) }
        assertEquals(StartResult.LoginNeeded, restoreSession(auth))
        assertTrue(auth.loggedOut)
    }

    // Låtsas vara Firebase och svarar med det som testet bestämmer
    private class FakeAuth(
        private val savedUser: AuthUser?,
        private val reload: suspend () -> Result<AuthUser>
    ) : AuthService {
        var loggedOut = false
        override fun getCurrentUser(): AuthUser? = savedUser.takeUnless { loggedOut }
        override suspend fun reloadUser(): Result<AuthUser> = reload()
        override fun logout() { loggedOut = true }
        override suspend fun login(email: String, password: String): Result<AuthUser> = error("Unused")
        override suspend fun register(email: String, password: String): Result<AuthUser> = error("Unused")
        override suspend fun sendEmailVerification(): Result<Unit> = error("Unused")
        override suspend fun resetPassword(email: String): Result<Unit> = error("Unused")
    }
}
