package com.example.match55plus

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.time.Clock
import kotlinx.coroutines.CancellationException

// Håller reda på träffarna. Utan service visas bara ett besked om att de inte finns här.
internal class MeetupStore(private val service: MeetupService?, private val userId: String) {

    val isAvailable: Boolean get() = service != null

    private var joined by mutableStateOf<List<Meetup>>(emptyList())
    private var loaded by mutableStateOf<List<Meetup>>(emptyList())

    // Visas medan träffarna hämtas eller när det inte gick
    var isLoading by mutableStateOf(false)
        private set
    var loadFailed by mutableStateOf(false)
        private set

    // Meddelandena i grupperna som har öppnats
    private val messages = mutableStateMapOf<String, List<GroupMessage>>()

    // Träffarna du ska på, den närmaste först
    val mine: List<Meetup> get() = joined.filter { !it.isPast() }.sortedBy { it.startsAt }

    // Andra träffar som går att anmäla sig till
    val upcoming: List<Meetup>
        get() {
            val now = Clock.System.now()
            val mineIds = joined.map { it.id }.toSet()
            return loaded.filter {
                it.id !in mineIds && !it.cancelled && it.startsAt > now && userId !in it.removed
            }
        }

    // Antalet grupper där någon har skrivit något nytt
    val unreadCount: Int get() = mine.count { it.isUnread(userId) }

    // Hittar en träff, även när den inte syns i listan längre
    fun find(id: String): Meetup? = joined.find { it.id == id } ?: loaded.find { it.id == id }

    fun isGoing(meetup: Meetup): Boolean = joined.any { it.id == meetup.id }
    fun isUnread(meetup: Meetup): Boolean = meetup.isUnread(userId)
    fun isOwner(meetup: Meetup): Boolean = meetup.ownerId == userId

    // Följer träffarna du ska på så länge appen är öppen
    suspend fun listen() {
        val service = service ?: return
        retrying { service.mine(userId).collect { joined = it } }
    }

    // Hämtar de närmaste träffarna
    suspend fun refresh() {
        val service = service ?: return
        isLoading = true
        loadFailed = false
        try {
            loaded = service.upcoming()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            loadFailed = true
        } finally {
            isLoading = false
        }
    }

    // Allt nedan kastar ett fel när det inte gick, så att skärmen kan berätta det
    suspend fun create(ownName: String, draft: MeetupDraft) = checkNotNull(service).create(userId, ownName, draft)

    suspend fun join(meetup: Meetup) = checkNotNull(service).join(userId, meetup.id)

    // Avanmäler dig och hämtar listan igen, så att träffen visar rätt antal
    suspend fun leave(meetup: Meetup) {
        checkNotNull(service).leave(userId, meetup.id)
        joined = joined.filter { it.id != meetup.id }
        refresh()
    }

    suspend fun remove(meetup: Meetup, memberId: String) = checkNotNull(service).remove(meetup.id, memberId)

    suspend fun cancel(meetup: Meetup, ownName: String) =
        checkNotNull(service).cancel(userId, ownName, meetup.id)

    // Lämnar träffar som ordnas av någon du har blockerat och tar bort personen från dina egna
    suspend fun block(memberId: String) {
        val service = service ?: return
        joined.filter { it.ownerId == memberId }.forEach { retrying { service.leave(userId, it.id) } }
        joined.filter { it.ownerId == userId && memberId in it.participants }
            .forEach { retrying { service.remove(it.id, memberId) } }
    }

    // Meddelandena i en grupp, det äldsta först
    fun messagesIn(id: String): List<GroupMessage> = messages[id].orEmpty()

    // Följer en grupp så länge den är öppen
    suspend fun followChat(id: String) {
        val service = service ?: return
        retrying { service.messages(userId, id).collect { messages[id] = it } }
    }

    // Skriver i gruppen och svarar om det gick
    suspend fun send(id: String, ownName: String, text: String): Boolean = try {
        checkNotNull(service).send(userId, ownName, id, text.trim().take(MAX_MESSAGE_LENGTH))
        true
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        false
    }

    // Sparar att gruppen är läst, men bara om något är nytt
    suspend fun markAsRead(id: String) {
        if (find(id)?.isUnread(userId) != true) return
        try {
            service?.markAsRead(userId, id)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // Gruppen visas som oläst tills nästa gång den öppnas
        }
    }
}
