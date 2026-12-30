package com.example.match55plus

import androidx.compose.runtime.Composable
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlinx.datetime.LocalDate

// Visar appen med en påhittad inloggning och påhittade uppgifter.
// Används bara för skärmbilderna på iPhone. Inget skickas till Firebase.
@Composable
internal fun ScreenshotDemo(page: AppScreen) {
    App(
        authService = DemoAuth,
        profileDraftStore = DemoProfile,
        birthDateStore = DemoBirthDate,
        activityStore = DemoActivity,
        memberChatStore = DemoChats,
        startScreen = page
    )
}

private object DemoAuth : AuthService {
    private val user = AuthUser("demo", "demo@example.com", emailVerified = true)
    override fun getCurrentUser(): AuthUser = user
    override suspend fun reloadUser(): Result<AuthUser> = Result.success(user)
    override suspend fun login(email: String, password: String): Result<AuthUser> = Result.success(user)
    override suspend fun register(email: String, password: String): Result<AuthUser> = Result.success(user)
    override suspend fun sendEmailVerification(): Result<Unit> = Result.success(Unit)
    override suspend fun resetPassword(email: String): Result<Unit> = Result.success(Unit)
    override fun logout() = Unit
}

private object DemoBirthDate : BirthDateStore {
    override suspend fun load(userId: String): LocalDate = LocalDate(1966, 5, 12)
    override suspend fun save(userId: String, birthDate: LocalDate) = Unit
}

private object DemoProfile : ProfileDraftStore {
    override suspend fun load(userId: String) = ProfileDraft(
        displayName = "Anna",
        city = "Malmö",
        interests = "Promenader · Matlagning · Böcker",
        goal = RelationshipGoal.Both,
        gender = Gender.Woman,
        county = "Skåne"
    )

    override suspend fun save(userId: String, draft: ProfileDraft) = Unit
}

private object DemoActivity : MemberActivityStore {
    override suspend fun load(userId: String) = MemberActivity(
        choices = listOf(
            SavedChoice("Bengt", RelationshipGoal.Both),
            SavedChoice("Lars", RelationshipGoal.Friendship),
            SavedChoice("Maria", RelationshipGoal.Love)
        )
    )

    override suspend fun save(userId: String, activity: MemberActivity) = Unit
}

private object DemoChats : MemberChatStore {
    override suspend fun load(userId: String) = listOf(
        SavedChat(
            id = "Maria",
            messages = listOf(
                ChatMessage(
                    "Hej! Jag älskar att dansa. Vilken musik tycker du om?",
                    Clock.System.now() - 20.minutes,
                    fromMe = false
                )
            ),
            unread = true
        )
    )

    override suspend fun save(userId: String, chats: List<SavedChat>) = Unit
}
