package com.example.match55plus

import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

// Vad man ska göra tillsammans. Samma namn finns i firestore.rules.
enum class MeetupKind(val label: String) {
    Walk("Promenad"),
    Coffee("Fika"),
    Food("Mat"),
    Culture("Kultur"),
    Music("Musik"),
    Nature("Natur"),
    Games("Spel"),
    Other("Annat")
}

// Så många kan vara med, den som ordnar träffen räknas också
internal const val MIN_MEETUP_PEOPLE = 2
internal const val MAX_MEETUP_PEOPLE = 20

// En träff som en medlem har ordnat
data class Meetup(
    val id: String,
    val ownerId: String,
    val ownerName: String,
    val title: String,
    val kind: MeetupKind,
    val description: String,
    val city: String,
    val county: String,
    val startsAt: Instant,
    val maxPeople: Int,

    // Alla som ska med, även den som ordnar
    val participants: List<String>,

    // De som har tagits bort och därför inte kan vara med
    val removed: List<String> = emptyList(),
    val cancelled: Boolean = false,

    // Det senaste som hände i gruppen och när du själv läste den
    val lastAt: Instant? = null,
    val lastFrom: String? = null,
    val readAt: Instant? = null
) {
    val isFull: Boolean get() = participants.size >= maxPeople

    val place: String get() = listOf(city, county).filter { it.isNotBlank() }.distinct().joinToString(", ")

    // Har någon annan skrivit något du inte har läst?
    fun isUnread(userId: String): Boolean =
        lastAt != null && lastFrom != null && lastFrom != userId && (readAt == null || readAt < lastAt)

    // Träffen ligger kvar i ett dygn, så att gruppen kan skriva till varandra efteråt
    fun isPast(now: Instant = Clock.System.now()): Boolean = startsAt + 24.hours < now
}

// Det man fyller i när man ordnar en träff
data class MeetupDraft(
    val title: String = "",
    val kind: MeetupKind? = null,
    val description: String = "",
    val city: String = "",
    val county: String = "",
    val date: LocalDate? = null,
    val time: LocalTime? = null,
    val maxPeople: Int = 6
) {
    // När träffen börjar, eller null när dagen eller tiden saknas
    fun startsAt(zone: TimeZone = TimeZone.currentSystemDefault()): Instant? =
        if (date == null || time == null) null else LocalDateTime(date, time).toInstant(zone)

    // Berättar vad som saknas, eller null när allt är ifyllt
    fun validationError(
        now: Instant = Clock.System.now(),
        zone: TimeZone = TimeZone.currentSystemDefault()
    ): String? {
        val start = startsAt(zone)
        return when {
            kind == null -> "Välj vad ni ska göra."
            title.isBlank() -> "Skriv en rubrik."
            city.isBlank() -> "Skriv vilken ort träffen är i."
            date == null -> "Välj en dag."
            time == null || start == null -> "Välj en tid."
            start <= now -> "Tiden har redan varit. Välj en senare tid."
            else -> null
        }
    }
}

// Ett meddelande i gruppen för en träff
data class GroupMessage(val from: String, val name: String, val message: ChatMessage)

// Träffarna i Firebase. firestore.rules bestämmer vem som får göra vad.
interface MeetupService {

    // De närmaste träffarna, den som är först överst
    suspend fun upcoming(): List<Meetup>

    // Träffarna du ska på, om och om igen så fort något ändras
    fun mine(userId: String): Flow<List<Meetup>>

    // Skapar en träff
    suspend fun create(userId: String, ownName: String, draft: MeetupDraft)

    // Anmäler dig. Kastar ett fel om träffen är full eller inställd.
    suspend fun join(userId: String, meetupId: String)

    // Avanmäler dig
    suspend fun leave(userId: String, meetupId: String)

    // Tar bort en deltagare. Personen kan inte anmäla sig igen.
    suspend fun remove(meetupId: String, memberId: String)

    // Berättar i gruppen att träffen är inställd och ställer in den
    suspend fun cancel(userId: String, ownName: String, meetupId: String)

    // Meddelandena i gruppen, det äldsta först
    fun messages(userId: String, meetupId: String): Flow<List<GroupMessage>>

    // Skriver i gruppen
    suspend fun send(userId: String, ownName: String, meetupId: String, text: String)

    // Sparar att gruppen är läst
    suspend fun markAsRead(userId: String, meetupId: String)
}

private val weekdays = listOf("Måndag", "Tisdag", "Onsdag", "Torsdag", "Fredag", "Lördag", "Söndag")
private val months = listOf(
    "januari", "februari", "mars", "april", "maj", "juni",
    "juli", "augusti", "september", "oktober", "november", "december"
)

// Dagen i ord, till exempel "I dag", "I morgon" eller "Lördag 3 januari"
internal fun dayLabel(date: LocalDate, today: LocalDate): String = when (today.daysUntil(date)) {
    0 -> "I dag"
    1 -> "I morgon"
    else -> "${weekdays[date.dayOfWeek.ordinal]} ${date.day} ${months[date.month.ordinal]}"
}

// Klockslaget, till exempel "14.30"
internal fun clockLabel(time: LocalTime): String =
    "${time.hour.toString().padStart(2, '0')}.${time.minute.toString().padStart(2, '0')}"

// När träffen börjar, till exempel "Lördag 3 januari kl. 14.30"
internal fun Meetup.timeLabel(
    now: Instant = Clock.System.now(),
    zone: TimeZone = TimeZone.currentSystemDefault()
): String {
    val start = startsAt.toLocalDateTime(zone)
    return "${dayLabel(start.date, now.toLocalDateTime(zone).date)} kl. ${clockLabel(start.time)}"
}

// Dagarna som går att välja, två månader framåt
internal fun selectableDays(today: LocalDate): List<LocalDate> = List(60) { today.plus(it, DateTimeUnit.DAY) }

// Tiderna som går att välja, varje halvtimme mellan 07.00 och 21.30
internal val selectableTimes: List<LocalTime> = (7..21).flatMap { listOf(LocalTime(it, 0), LocalTime(it, 30)) }
