package com.example.match55plus

import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow

// Versionen av villkoren som medlemmen godkänner. Byt datum när texterna ändras på ett viktigt sätt.
const val TERMS_VERSION = "2026-12-31 beta 2"

// Har en administratör tittat på profilen? Den syns för andra först när den är godkänd.
enum class ReviewStatus { None, Waiting, Approved, Denied }

// Läget för det egna kontot bland medlemmarna
data class MemberStatus(
    // Den egna profilen som andra ser den, eller null om den inte finns för andra
    val published: Person? = null,

    // Visas profilen i Upptäck?
    val visible: Boolean = false,

    // Är kontot avstängt av en administratör?
    val suspended: Boolean = false,

    // Får kontot läsa anmälningar?
    val admin: Boolean = false,

    // Har medlemmen sagt ja till den senaste versionen av villkoren?
    val termsAccepted: Boolean = true,

    // Får profilen visas för andra?
    val review: ReviewStatus = ReviewStatus.None
)

// En del av alla medlemmar. last används för att hämta nästa del och är null när alla är hämtade.
data class MemberPage(val people: List<Person>, val last: String?)

// En riktig matchning mellan två medlemmar
data class MemberMatch(
    val memberId: String,
    val goal: RelationshipGoal,
    val createdAt: Instant,
    val lastMessage: ChatMessage? = null,

    // När du senast öppnade samtalet, eller null om matchningen är helt ny
    val readAt: Instant? = null
) {
    // Har den andra skrivit något du inte har läst?
    val unread: Boolean
        get() = lastMessage != null && !lastMessage.fromMe && (readAt == null || readAt < lastMessage.sentAt)
}

// Någon som har gillat dig
data class MemberLike(val memberId: String, val goal: RelationshipGoal, val createdAt: Instant)

// Allt som rör riktiga medlemmar. Firebase kontrollerar själv vem som får göra vad.
interface MemberService {

    // Hämtar läget för det egna kontot
    suspend fun loadStatus(userId: String): MemberStatus

    // Sparar att medlemmen har godkänt villkoren och att profilen visas för andra
    suspend fun saveConsent(userId: String)

    // Visar, uppdaterar eller döljer den egna profilen. Svarar med profilen så som andra ser den.
    // changedPhotos är platserna 0 till 2 där bilden är ny, bytt eller borttagen.
    suspend fun publish(
        userId: String,
        profile: Person,
        visible: Boolean,
        photos: List<String>,
        changedPhotos: List<Int>
    ): Person

    // Ber en administratör att titta på profilen
    suspend fun requestReview(userId: String)

    // Svaret från administratören, om och om igen så fort det ändras
    fun review(userId: String): Flow<ReviewStatus>

    // Tar bort profilen, valen, matchningarna, samtalen och samtycket. Kontot finns kvar.
    suspend fun leave(userId: String)

    // Hämtar synliga medlemmar till Upptäck
    suspend fun loadMembers(after: String?): MemberPage

    // Hämtar en profil, eller null om den inte finns kvar
    suspend fun loadMember(memberId: String): Person?

    // Hämtar bilden på plats 0, 1 eller 2, eller null om den saknas
    suspend fun loadPhoto(memberId: String, slot: Int): String?

    // Sparar valet. Har den andra redan valt samma sak skapas matchningen.
    // goal är null när profilen hoppas över.
    suspend fun choose(userId: String, memberId: String, goal: RelationshipGoal?)

    // Matchningarna, om och om igen så fort något ändras
    fun matches(userId: String): Flow<List<MemberMatch>>

    // De som har gillat dig, om och om igen så fort något ändras
    fun likes(userId: String): Flow<List<MemberLike>>

    // Meddelandena i ett samtal, det äldsta först
    fun messages(userId: String, memberId: String): Flow<List<ChatMessage>>

    // Skickar ett meddelande till en matchning
    suspend fun send(userId: String, memberId: String, text: String, consecutive: Int, voice: VoiceClip? = null)

    // Hämtar ljudet i ett röstmeddelande, eller null om det inte finns kvar
    suspend fun loadVoice(userId: String, memberId: String, note: VoiceNote): VoiceClip?

    // Sparar att samtalet eller matchningen är öppnad
    suspend fun markAsRead(userId: String, memberId: String)

    // Avslutar matchningen och tar bort samtalet för båda
    suspend fun unmatch(userId: String, memberId: String)

    // De som har blockerat dig. Appen döljer dem utan att berätta varför.
    fun blockedBy(userId: String): Flow<Set<String>>

    // Döljer dig för en annan medlem
    suspend fun block(userId: String, memberId: String)

    // Ångrar blockeringen
    suspend fun unblock(userId: String, memberId: String)

    // Skickar en anmälan till administratören
    suspend fun report(userId: String, person: Person, reason: ReportReason, details: String)

    // Skickar en synpunkt om appen
    suspend fun sendFeedback(userId: String, text: String)
}

// Vad som har hänt med en anmälan
enum class ReportStatus { New, Closed, Suspended }

// En anmälan så som administratören ser den
data class MemberReport(
    val id: String,
    val aboutId: String,
    val aboutName: String,
    val reason: ReportReason,
    val details: String,
    val createdAt: Instant,
    val status: ReportStatus
)

// Antal konton och matchningar, mätta av firebase-tests/admin-statistics.mjs
data class AdminStatistics(
    val accounts: Long, val love: Long, val friendship: Long, val both: Long, val updated: Instant
) {
    val matches get() = love + friendship + both
}

// Det som visas överst i adminpanelen
data class AdminOverview(val waiting: Long, val reports: Long, val suspended: Long, val stats: AdminStatistics?)

// Det som bara en administratör får göra
interface AdminService {

    // Antalen i adminpanelen
    suspend fun overview(): AdminOverview

    // Profilerna som väntar på att bli godkända, den som har väntat längst först
    suspend fun loadWaitingProfiles(): List<Person>

    // Visar profilen för andra eller nekar den
    suspend fun reviewProfile(memberId: String, approved: Boolean)

    // De senaste synpunkterna, den nyaste först
    suspend fun loadFeedback(): List<Feedback>

    // De senaste anmälningarna, den nyaste först
    suspend fun loadReports(): List<MemberReport>

    // Lägger undan en anmälan utan åtgärd
    suspend fun closeReport(report: MemberReport)

    // Stänger av kontot och tar bort profilen, så att ingen kan se den
    suspend fun suspendMember(report: MemberReport)

    // Låter personen visa sin profil igen
    suspend fun liftSuspension(report: MemberReport)
}
