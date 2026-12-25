package com.example.match55plus

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class EmailLoginTest {
    @Test
    fun usesFreshVerificationAfterEmailLinkWasOpened() = runBlocking {
        val auth = FakeAuthService()
        val user = loginWithVerifiedEmail(auth, "test@example.com", "test-password")
        assertTrue(user.emailVerified)
        assertEquals(listOf("login", "reload"), auth.calls)
    }

    @Test
    fun unverifiedAccountIsSignedOut() = runBlocking {
        val auth = FakeAuthService(reloadResult = Result.success(user(false)))
        assertFailsWith<EmailNotVerifiedException> {
            loginWithVerifiedEmail(auth, "test@example.com", "test-password")
        }
        assertEquals(listOf("login", "reload", "logout"), auth.calls)
    }

    @Test
    fun failedStatusCheckDoesNotApproveLogin() = runBlocking {
        val auth = FakeAuthService(reloadResult = Result.failure(IllegalStateException("Offline")))
        assertFailsWith<IllegalStateException> {
            loginWithVerifiedEmail(auth, "test@example.com", "test-password")
        }
        assertEquals(listOf("login", "reload", "logout"), auth.calls)
    }

    @Test
    fun failedLoginDoesNotContinueToVerification() = runBlocking {
        val auth = FakeAuthService(loginResult = Result.failure(IllegalArgumentException("Invalid credentials")))
        assertFailsWith<IllegalArgumentException> {
            loginWithVerifiedEmail(auth, "test@example.com", "test-password")
        }
        assertEquals(listOf("login", "logout"), auth.calls)
    }

    @Test
    fun cancellationIsPreservedAndSessionIsCleared() = runBlocking {
        val auth = FakeAuthService(reloadResult = Result.failure(CancellationException()))
        assertFailsWith<CancellationException> {
            loginWithVerifiedEmail(auth, "test@example.com", "test-password")
        }
        assertEquals(listOf("login", "reload", "logout"), auth.calls)
    }

    // Testdubbeln simulerar att mejlet verifierats efter den sparade inloggningsstatusen.
    private class FakeAuthService(
        val loginResult: Result<AuthUser> = Result.success(user(false)),
        val reloadResult: Result<AuthUser> = Result.success(user(true))
    ) : AuthService {
        val calls = mutableListOf<String>()
        override fun getCurrentUser(): AuthUser? = null
        override suspend fun login(email: String, password: String): Result<AuthUser> {
            calls += "login"
            return loginResult
        }
        override suspend fun reloadUser(): Result<AuthUser> {
            calls += "reload"
            return reloadResult
        }
        override fun logout() { calls += "logout" }
        override suspend fun register(email: String, password: String): Result<AuthUser> = error("Unused")
        override suspend fun sendEmailVerification(): Result<Unit> = error("Unused")
        override suspend fun resetPassword(email: String): Result<Unit> = error("Unused")
    }

    companion object {
        private fun user(verified: Boolean) = AuthUser("test-user", "test@example.com", verified)
    }
}
