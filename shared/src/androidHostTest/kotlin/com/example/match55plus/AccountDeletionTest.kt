package com.example.match55plus

import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class AccountDeletionTest {
    // Allt som händer skrivs upp här, så att ordningen går att kontrollera
    private val calls = mutableListOf<String>()

    private fun delete(
        confirm: Result<Unit> = Result.success(Unit),
        data: Result<Unit> = Result.success(Unit),
        account: Result<Unit> = Result.success(Unit)
    ): DeleteResult = runBlocking {
        deleteMyAccount("alice", FakeAuth(account), FakeData(data)) {
            calls += "confirm"
            confirm.getOrThrow()
        }
    }

    @Test
    fun confirmsFirstThenRemovesDataAndLastTheAccount() {
        assertEquals(DeleteResult.Done, delete())
        assertEquals(listOf("confirm", "data alice", "account"), calls)
    }

    @Test
    fun nothingIsRemovedWhenThePersonIsNotConfirmed() {
        val errors = mapOf(
            WrongPasswordException() to DeleteResult.WrongPassword,
            TooManyAttemptsException() to DeleteResult.TooManyAttempts,
            NoConnectionException() to DeleteResult.NoConnection,
            SocialLoginCancelledException() to DeleteResult.Cancelled,
            IllegalStateException() to DeleteResult.NotConfirmed
        )
        errors.forEach { (error, expected) ->
            calls.clear()
            assertEquals(expected, delete(confirm = Result.failure(error)))
            assertEquals(listOf("confirm"), calls)
        }
    }

    @Test
    fun accountIsKeptWhenTheDataCouldNotBeRemoved() {
        assertEquals(DeleteResult.NotFinished, delete(data = Result.failure(IllegalStateException())))
        assertEquals(listOf("confirm", "data alice"), calls)
    }

    @Test
    fun saysThatItIsNotFinishedWhenOnlyTheAccountRemains() {
        assertEquals(DeleteResult.NotFinished, delete(account = Result.failure(IllegalStateException())))
        assertEquals(listOf("confirm", "data alice", "account"), calls)
    }

    private inner class FakeData(private val result: Result<Unit>) : AccountDataStore {
        override suspend fun loadAll(userId: String) = DataExport(emptyList(), emptyList())
        override suspend fun deleteAll(userId: String) {
            calls += "data $userId"
            result.getOrThrow()
        }
    }

    private inner class FakeAuth(private val result: Result<Unit>) : AuthService {
        override suspend fun deleteAccount(): Result<Unit> {
            calls += "account"
            return result
        }
        override fun getCurrentUser(): AuthUser? = null
        override fun logout() = Unit
        override suspend fun login(email: String, password: String): Result<AuthUser> = error("Unused")
        override suspend fun register(email: String, password: String): Result<AuthUser> = error("Unused")
        override suspend fun reloadUser(): Result<AuthUser> = error("Unused")
        override suspend fun sendEmailVerification(): Result<Unit> = error("Unused")
        override suspend fun resetPassword(email: String): Result<Unit> = error("Unused")
    }
}
