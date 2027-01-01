package com.example.match55plus

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlin.io.encoding.Base64
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.LocalDate
import match55plus.shared.generated.resources.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi

// Testanvändaren. Uppgifterna är inte hemliga, för de öppnar bara testläget och aldrig ett riktigt konto.
private const val TEST_USER = "admin"
private const val TEST_PASSWORD = "hello"

// Är det testanvändaren som loggar in? Stor eller liten bokstav i användarnamnet spelar ingen roll.
internal fun isTestLogin(name: String, password: String): Boolean =
    name.trim().equals(TEST_USER, ignoreCase = true) && password == TEST_PASSWORD

// Appen med påhittade uppgifter. Allt ligger bara i telefonens minne och försvinner när man loggar ut.
// Inget hämtas från Firebase och inget skickas dit, så riktiga medlemmar och anmälningar syns aldrig här.
@Composable
internal fun TestModeApp(
    startScreen: AppScreen = AppScreen.Profile,

    // Visar sidan Anmälningar med en påhittad anmälan. Provversionen som delas med andra visar den inte.
    showReports: Boolean = true,
    photoPicker: PhotoPicker? = null,
    fileSaver: FileSaver? = null,
    backHandler: @Composable (Boolean, () -> Unit) -> Unit = { _, _ -> },
    onExit: () -> Unit = {}
) {
    val auth = remember { TestAuth(onExit) }
    val profile = remember { TestProfile() }
    val activity = remember { TestActivity() }
    val chats = remember { TestChats() }
    val members = remember { TestMembers(showReports) }
    val admin = remember { TestAdmin() }
    App(
        authService = auth,
        profileDraftStore = profile,
        birthDateStore = TestBirthDate,
        activityStore = activity,
        memberChatStore = chats,
        memberService = members,
        adminService = admin,
        accountDataStore = remember { TestData(profile) },
        photoPicker = photoPicker,
        fileSaver = fileSaver,
        backHandler = backHandler,
        startScreen = startScreen
    )
}

// En påhittad inloggning
private class TestAuth(private val onExit: () -> Unit) : AuthService {
    private val user = AuthUser("test", "test@example.com", emailVerified = true)

    // Alla svarar med samma påhittade användare, och inget skickas till Firebase
    override fun getCurrentUser(): AuthUser = user
    override suspend fun reloadUser(): Result<AuthUser> = Result.success(user)
    override suspend fun login(email: String, password: String): Result<AuthUser> = Result.success(user)
    override suspend fun register(email: String, password: String): Result<AuthUser> = Result.success(user)
    override suspend fun sendEmailVerification(): Result<Unit> = Result.success(Unit)
    override suspend fun resetPassword(email: String): Result<Unit> = Result.success(Unit)

    // Att logga ut är detsamma som att lämna testläget
    override fun logout() = onExit()
}

// Ett påhittat födelsedatum, så att ålderskontrollen går igenom
private object TestBirthDate : BirthDateStore {
    override suspend fun load(userId: String): LocalDate = LocalDate(1945, 2, 2)
    override suspend fun save(userId: String, birthDate: LocalDate) = Unit
}

// Kopian av uppgifterna i testläget. Kontot går inte att radera här, eftersom det inte finns något riktigt konto.
private class TestData(private val profile: TestProfile) : AccountDataStore {
    // Går inte att göra i testläget
    override suspend fun deleteAll(userId: String) = error("Testläget har inget konto")

    // Gör en kopia av den påhittade profilen, så att sidan Mina uppgifter går att prova
    override suspend fun loadAll(userId: String): DataExport {
        val draft = profile.load(userId)
        return DataExport(
            listOf(
                ExportSection("Konto", listOf("E-postadress" to "test@example.com")),
                ExportSection(
                    "Om mig",
                    listOf("Namn" to draft.displayName, "Ort" to draft.city, "Intressen" to draft.interests,
                        "Presentation" to draft.introduction)
                )
            ),
            draft.photos
        )
    }
}

// En kopia av Jennifers profil. Den går att ändra så länge testläget är öppet, men hennes riktiga konto påverkas inte.
private class TestProfile : ProfileDraftStore {
    private var draft: ProfileDraft? = null

    // Hämtar profilen. Första gången skapas den.
    override suspend fun load(userId: String): ProfileDraft = draft ?: ProfileDraft(
        displayName = "Mebban",
        city = "Biskop",
        interests = "Matlagning · Resor · Djur · Friluftsliv · Fika",
        photos = listOfNotNull(loadPhoto()),
        goal = RelationshipGoal.Both
    ).also { draft = it }

    // Sparar ändringen i minnet tills testläget stängs
    override suspend fun save(userId: String, draft: ProfileDraft) {
        this.draft = draft
    }

    // Bilden följer med appen. Går den inte att läsa visas en symbol i stället.
    @OptIn(ExperimentalResourceApi::class)
    private suspend fun loadPhoto(): String? = try {
        Base64.encode(Res.readBytes("files/test_profile.jpg"))
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    }
}

// Tre matchningar med exempelpersoner, så att det finns något att titta på
private class TestActivity : MemberActivityStore {
    private var activity = MemberActivity(
        choices = listOf(
            SavedChoice("Bengt", RelationshipGoal.Both),
            SavedChoice("Lars", RelationshipGoal.Friendship),
            SavedChoice("Maria", RelationshipGoal.Love)
        )
    )

    // Valen ligger bara i minnet och försvinner när testläget stängs
    override suspend fun load(userId: String): MemberActivity = activity
    override suspend fun save(userId: String, activity: MemberActivity) {
        this.activity = activity
    }
}

// Ett samtal med Maria som redan har börjat
private class TestChats : MemberChatStore {
    private var chats = listOf(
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

    // Samtalen ligger också bara i minnet
    override suspend fun load(userId: String): List<SavedChat> = chats
    override suspend fun save(userId: String, chats: List<SavedChat>) {
        this.chats = chats
    }
}

// Inga riktiga medlemmar. Den egna profilen går att visa och dölja, men ingen annan ser den.
private class TestMembers(admin: Boolean) : MemberService {
    private var status = MemberStatus(admin = admin, review = ReviewStatus.Approved)

    // Svarar med läget som det är just nu i testet
    override suspend fun loadStatus(userId: String): MemberStatus = status
    override suspend fun saveConsent(userId: String) = Unit

    // Visar eller döljer den egna profilen, men bara i testet
    override suspend fun publish(
        userId: String,
        profile: Person,
        visible: Boolean,
        photos: List<String>,
        changedPhotos: List<Int>
    ): Person {
        status = status.copy(published = profile, visible = visible)
        return profile
    }

    // Profilen räknas alltid som godkänd i testläget
    override suspend fun requestReview(userId: String) = Unit
    override fun review(userId: String): Flow<ReviewStatus> = flowOf(ReviewStatus.Approved)
    override suspend fun sendFeedback(userId: String, text: String) = Unit

    // Tar bort den visade profilen ur testet
    override suspend fun leave(userId: String) {
        status = status.copy(published = null, visible = false)
    }

    // Det finns inga andra medlemmar i testläget. Därför är listorna tomma och resten gör ingenting.
    override suspend fun loadMembers(after: String?) = MemberPage(emptyList(), last = null)
    override suspend fun loadMember(memberId: String): Person? = null
    override suspend fun loadPhoto(memberId: String, slot: Int): String? = null
    override suspend fun choose(userId: String, memberId: String, goal: RelationshipGoal?) = Unit
    override fun matches(userId: String): Flow<List<MemberMatch>> = flowOf(emptyList())
    override fun likes(userId: String): Flow<List<MemberLike>> = flowOf(emptyList())
    override fun messages(userId: String, memberId: String): Flow<List<ChatMessage>> = flowOf(emptyList())
    override suspend fun send(userId: String, memberId: String, text: String, consecutive: Int, voice: VoiceClip?) = Unit
    override suspend fun loadVoice(userId: String, memberId: String, note: VoiceNote): VoiceClip? = null
    override suspend fun markAsRead(userId: String, memberId: String) = Unit
    override suspend fun unmatch(userId: String, memberId: String) = Unit
    override fun blockedBy(userId: String): Flow<Set<String>> = flowOf(emptySet())
    override suspend fun block(userId: String, memberId: String) = Unit
    override suspend fun unblock(userId: String, memberId: String) = Unit
    override suspend fun report(userId: String, person: Person, reason: ReportReason, details: String) = Unit
}

// En påhittad anmälan, så att administratörens sida också går att prova
private class TestAdmin : AdminService {
    // Räknar det påhittade, så att adminpanelen har något att visa
    override suspend fun overview() = AdminOverview(
        waiting.size.toLong(),
        reports.count { it.status == ReportStatus.New }.toLong(),
        reports.count { it.status == ReportStatus.Suspended }.toLong(),
        null
    )
    private var reports = listOf(
        MemberReport(
            id = "test",
            aboutId = "test-viktor",
            aboutName = "Viktor (exempel)",
            reason = ReportReason.Money,
            details = "Påhittad anmälan. Han bad mig swisha pengar efter två meddelanden.",
            createdAt = Clock.System.now() - 3.hours,
            status = ReportStatus.New
        )
    )

    // Byter läge på anmälan i listan
    private fun change(report: MemberReport, status: ReportStatus) {
        reports = reports.map { if (it.id == report.id) it.copy(status = status) else it }
    }

    // En exempelperson som väntar på att bli godkänd
    private var waiting = exampleProfiles.take(1)

    // Visar exempelpersonen som väntar
    override suspend fun loadWaitingProfiles(): List<Person> = waiting

    // Tar bort personen ur kön, oavsett om svaret är ja eller nej
    override suspend fun reviewProfile(memberId: String, approved: Boolean) {
        waiting = waiting.filter { it.id != memberId }
    }

    // En påhittad synpunkt att titta på
    override suspend fun loadFeedback(): List<Feedback> =
        listOf(Feedback("Påhittad synpunkt. Lätt att använda, men texten i filtret kunde vara större.", Clock.System.now() - 5.hours))

    // Den påhittade anmälan, och vad som händer med den när man trycker på knapparna
    override suspend fun loadReports(): List<MemberReport> = reports
    override suspend fun closeReport(report: MemberReport) = change(report, ReportStatus.Closed)
    override suspend fun suspendMember(report: MemberReport) = change(report, ReportStatus.Suspended)
    override suspend fun liftSuspension(report: MemberReport) = change(report, ReportStatus.Closed)
}
