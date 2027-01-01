package com.example.match55plus

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

// En matchning tillsammans med det senaste meddelandet
internal data class Conversation(
    val match: Match,
    val status: ChatStatus,

    // Finns först när någon har skrivit
    val lastMessage: ChatMessage? = null,

    // Matchningen har inte visats för dig än
    val isNew: Boolean = false
) {
    val id: String get() = match.profile.id
}

// Det andra medlemmar får se, eller null när något som behövs saknas
internal fun ProfileDraft.publicProfile(userId: String, age: Int?, goal: RelationshipGoal): Person? {
    val profile = normalized()
    val gender = profile.gender ?: return null
    if (profile.displayName.isEmpty() || age == null) return null
    return Person(
        id = userId,
        name = profile.displayName,
        age = age,
        city = profile.city,
        about = profile.introduction,
        interests = profile.interests,
        goal = goal,
        gender = gender,
        county = profile.county,
        photoIds = profile.photos.map { photoIdOf(it) }
    )
}

// En kort text som blir en annan när bilden byts
internal fun photoIdOf(photo: String): String = "${photo.length}-${photo.hashCode().toUInt()}"

// Visas i matchningar när den andra inte längre är medlem
private fun formerMember(match: MemberMatch) = Person(
    id = match.memberId, name = "Tidigare medlem", age = 0, city = "",
    about = "Personen är inte längre medlem i Match55plus.", interests = "",
    goal = match.goal, gender = Gender.Other
)

// Håller reda på riktiga medlemmar: den egna synligheten, Upptäck, matchningar och samtal.
// Utan service fungerar appen bara med exempelpersoner.
internal class MemberStore(private val service: MemberService?, private val userId: String) {

    // Läget för den egna profilen
    var status by mutableStateOf(MemberStatus())
        private set

    // Medlemmarna som är hämtade till Upptäck
    private val loadedPeople = mutableStateListOf<Person>()
    private var lastLoaded: String? = null
    private var allLoaded by mutableStateOf(false)

    // Visas i Upptäck medan medlemmar hämtas eller när det inte gick
    var loadingPeople by mutableStateOf(false)
        private set
    var peopleFailed by mutableStateOf(false)
        private set

    // Matchningarna och profilerna som hör till. En profil som är null finns inte kvar.
    private var matches by mutableStateOf<List<MemberMatch>>(emptyList())
    private val matchProfiles = mutableStateMapOf<String, Person?>()

    // De som har gillat dig och deras profiler
    private var receivedLikes by mutableStateOf<List<MemberLike>>(emptyList())
    private val likeProfiles = mutableStateMapOf<String, Person>()

    // De som har blockerat dig
    private var blockedBy by mutableStateOf<Set<String>>(emptySet())

    // Meddelandena i samtalen som har öppnats
    private val messages = mutableStateMapOf<String, List<ChatMessage>>()

    // Alla som kan visas i Upptäck
    val people: List<Person>
        get() {
            val hidden = blockedBy + matchedIds + userId
            return loadedPeople.filter { it.id !in hidden }
        }

    // Matchningarna med det senaste meddelandet. De visas när profilen är hämtad.
    val conversations: List<Conversation>
        get() = matches.filter { it.memberId !in blockedBy && it.memberId in matchProfiles }.map { match ->
            val last = match.lastMessage
            Conversation(
                match = Match(matchProfiles[match.memberId] ?: formerMember(match), match.goal),
                status = when {
                    match.unread -> ChatStatus.Unread
                    last?.fromMe == true -> ChatStatus.Sent
                    else -> ChatStatus.Read
                },
                lastMessage = last,
                isNew = match.readAt == null
            )
        }

    // De som har gillat dig, den senaste först. Den som döljer sin profil visas inte.
    val likes: List<Match>
        get() {
            val hidden = blockedBy + matchedIds
            return receivedLikes.filterNot { it.memberId in hidden }
                .mapNotNull { like -> likeProfiles[like.memberId]?.let { Match(it, like.goal) } }
        }

    // Har personen blockerat dig? Appen döljer det utan att berätta varför.
    fun isBlockedBy(memberId: String): Boolean = memberId in blockedBy

    val matchedIds: Set<String> get() = matches.map { it.memberId }.toSet()

    // Falskt när läget inte gick att hämta. Då hämtas det igen i listen().
    private var statusLoaded = service == null

    // Hämtar läget för den egna profilen. Går det inte fungerar resten av appen ändå.
    suspend fun loadStatus() {
        val service = service ?: return
        try {
            status = service.loadStatus(userId)
            statusLoaded = true
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            statusLoaded = false
        }
    }

    // Hämtar de egna bilderna, till exempel på en ny telefon
    suspend fun loadOwnPhotos(): List<String> =
        status.published?.photoIds.orEmpty().indices.mapNotNull { service?.loadPhoto(userId, it) }

    // Visar, uppdaterar eller döljer den egna profilen. Bara bilderna som har ändrats skickas.
    // En ny profil sparas dold och visas först när en administratör har godkänt den.
    suspend fun publish(profile: Person, photos: List<String>, visible: Boolean) {
        val service = checkNotNull(service)
        val before = status
        if (before.published == null) service.saveConsent(userId)
        val changedPhotos = (0 until MAX_PHOTOS).filter { slot ->
            before.published?.photoIds?.getOrNull(slot) != profile.photoIds.getOrNull(slot)
        }
        val show = visible && before.review == ReviewStatus.Approved
        val published = service.publish(
            userId, profile.copy(thumb = before.published?.thumb.orEmpty()), show, photos, changedPhotos
        )
        status = status.copy(published = published, visible = show)
        if (before.visible != show) reloadPeople()
        if (visible && !show) {
            service.requestReview(userId)
            status = status.copy(review = ReviewStatus.Waiting)
        }
    }

    // Ser till att andra ser det senaste efter att profilen har ändrats
    suspend fun update(profile: Person?, photos: List<String>) {
        val published = status.published?.copy(thumb = "")
        if (profile == null || published == null || profile.copy(thumb = "") == published) return
        retrying { publish(profile, photos, status.visible) }
    }

    // Sparar ett nytt ja när villkoren har ändrats
    suspend fun acceptTerms() {
        checkNotNull(service).saveConsent(userId)
        status = status.copy(termsAccepted = true)
    }

    // Finns bilderna även på kontot? Då behövs de inte på telefonen efter en utloggning.
    fun hasPublished(photos: List<String>): Boolean = status.published?.photoIds == photos.map { photoIdOf(it) }

    // Tar tillbaka samtycket. Profilen, matchningarna och samtalen försvinner, men kontot finns kvar.
    suspend fun leave() {
        checkNotNull(service).leave(userId)
        status = status.copy(published = null, visible = false, review = ReviewStatus.None)
        matches = emptyList()
        receivedLikes = emptyList()
        messages.clear()
        reloadPeople()
    }

    // Börjar om från den första medlemmen
    fun reloadPeople() {
        loadedPeople.clear()
        lastLoaded = null
        allLoaded = false
        peopleFailed = false
    }

    // Hämtar fler medlemmar när det börjar ta slut i Upptäck
    suspend fun keepPeopleLoaded(needsMore: () -> Boolean) {
        // Ska fler hämtas nu? Bara när profilen är synlig, det finns fler och det senaste försöket gick bra.
        fun shouldLoad() = service != null && status.visible && !allLoaded && !peopleFailed && needsMore()
        snapshotFlow { shouldLoad() }.collect {
            while (shouldLoad()) loadMorePeople()
        }
    }

    // Hämtar nästa del av medlemmarna
    private suspend fun loadMorePeople() {
        loadingPeople = true
        try {
            val page = checkNotNull(service).loadMembers(lastLoaded)
            loadedPeople.addAll(page.people.filter { new -> loadedPeople.none { it.id == new.id } })
            lastLoaded = page.last
            allLoaded = page.last == null
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            peopleFailed = true
        } finally {
            loadingPeople = false
        }

        // Efter ett fel görs ett nytt försök om en stund, eller direkt när användaren ber om det
        if (peopleFailed) {
            withTimeoutOrNull(30_000) { snapshotFlow { peopleFailed }.first { !it } }
            peopleFailed = false
        }
    }

    // Låter Upptäck försöka igen efter ett fel
    fun retryPeople() {
        peopleFailed = false
    }

    // Lyssnar på matchningar, meddelanden och blockeringar så länge appen är öppen
    suspend fun listen() = coroutineScope {
        if (service == null) return@coroutineScope
        if (!statusLoaded) launch { retrying { status = service.loadStatus(userId); statusLoaded = true } }
        launch {
            retrying {
                service.blockedBy(userId).collect {
                    blockedBy = it
                    loadMatchProfiles()
                }
            }
        }
        launch {
            retrying {
                service.matches(userId).conflate().collect { current ->
                    matches = current.sortedByDescending { it.createdAt }
                    loadMatchProfiles()
                }
            }
        }
        launch {
            // Hämtar läget igen när en administratör har svarat, så att profilen visas som synlig direkt
            retrying {
                service.review(userId).collect { review ->
                    if (review == status.review) return@collect
                    val wasVisible = status.visible
                    status = service.loadStatus(userId)
                    if (status.visible != wasVisible) reloadPeople()
                }
            }
        }
        launch {
            retrying {
                service.likes(userId).conflate().collect { current ->
                    receivedLikes = current.sortedByDescending { it.createdAt }
                    // Hämta några profiler åt gången även när många har gillat samtidigt.
                    val waiting = current.map { it.memberId }.toSet()
                    likeProfiles.keys.toList().filterNot { it in waiting }.forEach { likeProfiles.remove(it) }
                    val missing = waiting - likeProfiles.keys - blockedBy - matchedIds
                    for (ids in missing.chunked(6)) {
                        coroutineScope {
                            ids.map { id ->
                                async { loadedPeople.find { it.id == id } ?: service.loadMember(id) }
                            }.awaitAll().filterNotNull().forEach { likeProfiles[it.id] = it }
                        }
                    }
                }
            }
        }
        Unit
    }

    // Hämtar profilerna som saknas. Den som har blockerat dig går inte att hämta och ska inte visas.
    private suspend fun loadMatchProfiles() {
        matches.map { it.memberId }.filter { it !in matchProfiles && it !in blockedBy }.forEach { id ->
            matchProfiles[id] = loadedPeople.find { it.id == id } ?: service?.loadMember(id)
        }
    }

    // Skickar valen i tur och ordning. Utan nät väntar de och skickas senare.
    suspend fun sendChoices(unsent: () -> List<SavedChoice>, onSent: (SavedChoice) -> Unit) {
        val service = service ?: return
        snapshotFlow(unsent).collect { choices ->
            choices.forEach { choice ->
                retrying { service.choose(userId, choice.id, choice.goal) }
                onSent(choice)
            }
        }
    }

    // Meddelandena i ett samtal, det äldsta först
    fun messagesWith(memberId: String): List<ChatMessage> = messages[memberId].orEmpty()

    // Följer ett samtal så länge det är öppet
    suspend fun followChat(memberId: String) {
        val service = service ?: return
        retrying { service.messages(userId, memberId).collect { messages[memberId] = it } }
    }

    // Skickar ett meddelande och svarar om det gick
    suspend fun send(memberId: String, text: String, voice: VoiceClip? = null): Boolean = try {
        val previous = unanswered(messagesWith(memberId))
        val body = if (voice == null) text.trim().take(MAX_MESSAGE_LENGTH) else VOICE_LABEL
        if (previous >= MAX_UNANSWERED || body.isBlank()) false else {
            checkNotNull(service).send(userId, memberId, body, previous + 1, voice)
            true
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        false
    }

    // Hämtar ljudet i ett röstmeddelande. Svarar med null om det inte gick.
    suspend fun loadVoice(memberId: String, note: VoiceNote): VoiceClip? = try {
        service?.loadVoice(userId, memberId, note)
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    }

    // Sparar att matchningen är öppnad, men bara om något är nytt
    suspend fun markAsRead(memberId: String) {
        val match = matches.find { it.memberId == memberId } ?: return
        if (match.readAt != null && !match.unread) return
        try {
            service?.markAsRead(userId, memberId)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // Den visas som oläst tills nästa gång samtalet öppnas
        }
    }

    // Avslutar matchningen. Den försvinner direkt ur listan.
    suspend fun unmatch(memberId: String) {
        val service = service ?: return
        matches = matches.filter { it.memberId != memberId }
        messages.remove(memberId)
        retrying { service.unmatch(userId, memberId) }
    }

    // Döljer dig för en annan medlem
    suspend fun block(memberId: String) {
        val service = service ?: return
        retrying { service.block(userId, memberId) }
    }

    // Ångrar blockeringen
    suspend fun unblock(memberId: String) {
        val service = service ?: return
        retrying { service.unblock(userId, memberId) }
    }

    // Skickar en anmälan. Kastar ett fel om den inte kom fram.
    suspend fun report(person: Person, reason: ReportReason, details: String) {
        checkNotNull(service).report(userId, person, reason, details.trim())
    }

    // Skickar en synpunkt om appen. Kastar ett fel om den inte kom fram.
    suspend fun sendFeedback(text: String) {
        checkNotNull(service).sendFeedback(userId, text)
    }
}
