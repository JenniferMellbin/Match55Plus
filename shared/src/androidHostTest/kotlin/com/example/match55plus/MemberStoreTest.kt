package com.example.match55plus

import androidx.compose.runtime.snapshots.Snapshot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout

class MemberStoreTest {
    private val anna = Person(
        id = "anna", name = "Anna", age = 66, city = "Malmö", about = "", interests = "",
        goal = RelationshipGoal.Both, gender = Gender.Woman, county = "Skåne"
    )
    private val bo = anna.copy(id = "bo", name = "Bo", gender = Gender.Man)
    private val service = FakeMemberService(listOf(bo, anna.copy(id = "cia", name = "Cia")))
    private val store = MemberStore(service, "anna").also { runBlocking { it.loadStatus() } }

    private fun match(id: String, last: ChatMessage? = null, readAt: Long? = null) = MemberMatch(
        id, RelationshipGoal.Love, Instant.fromEpochSeconds(1), last, readAt?.let { Instant.fromEpochSeconds(it) }
    )
    private fun message(at: Long, fromMe: Boolean = false) =
        ChatMessage("Hej", Instant.fromEpochSeconds(at), fromMe)

    // Kör bakgrundsjobben tills villkoret stämmer, som när appen är öppen
    private fun whileListening(job: suspend CoroutineScope.() -> Unit = { store.listen() }, until: () -> Boolean) =
        runBlocking {
            launch { job() }
            withTimeout(5_000) {
                while (!until()) {
                    Snapshot.sendApplyNotifications()
                    delay(5)
                }
            }
            coroutineContext.cancelChildren()
        }

    @Test
    fun waitForReplyAtTheLimit() {
        service.chat.value = (1L..MAX_UNANSWERED.toLong()).map { message(it, fromMe = true) }
        whileListening({ store.followChat("bo") }) { store.messagesWith("bo").size == MAX_UNANSWERED }
        assertFalse(runBlocking { store.send("bo", "Hallå?") })
        assertTrue(service.calls.none { it.startsWith("send ") })
        service.chat.value += message(MAX_UNANSWERED + 1L)
        whileListening({ store.followChat("bo") }) { store.messagesWith("bo").size == MAX_UNANSWERED + 1 }
        assertTrue(runBlocking { store.send("bo", "Tack!") })
        assertEquals("send bo 1 Tack!", service.calls.last())
    }

    @Test
    fun voiceIsLoadedWhenAskedForAndAMissingSoundIsNotACrash() = runBlocking {
        assertEquals(42, store.loadVoice("bo", VoiceNote("finns", 42))?.seconds)
        assertNull(store.loadVoice("bo", VoiceNote("borta", 42)))
        assertTrue(store.send("bo", "Den här texten används inte", VoiceClip(byteArrayOf(1), MAX_VOICE_SECONDS)))
        assertEquals("send bo 1 $VOICE_LABEL", service.calls.last())
    }

    @Test
    fun profileNeedsNameAgeAndGenderToBeShown() {
        val draft = ProfileDraft(displayName = " Anna ", city = "Malmö", gender = Gender.Woman)
        assertNull(draft.copy(displayName = " ").publicProfile("anna", 66, RelationshipGoal.Love))
        assertNull(draft.copy(gender = null).publicProfile("anna", 66, RelationshipGoal.Love))
        assertNull(draft.publicProfile("anna", null, RelationshipGoal.Love))
        val shown = assertNotNull(draft.publicProfile("anna", 66, RelationshipGoal.Love))
        assertEquals("Anna, 66", shown.nameAndAge)
        assertEquals(emptyList(), shown.photoIds)
        assertFalse(photoIdOf("bild 1") == photoIdOf("bild 2"))
    }

    @Test
    fun consentIsSavedBeforeTheProfileIsShown() = runBlocking {
        val withPhoto = anna.copy(photoIds = listOf("1"))
        store.publish(withPhoto, listOf("bild"), visible = true)
        assertEquals(listOf("consent", "publish visible [0]"), service.calls)
        assertTrue(store.status.visible)

        // Samma profil skickas inte igen, men en ändring gör det
        store.update(withPhoto, listOf("bild"))
        assertEquals(2, service.calls.size)
        store.update(withPhoto.copy(city = "Lund"), listOf("bild"))
        assertEquals("publish visible []", service.calls.last())
    }

    @Test
    fun onlyChangedPhotosAreSent() = runBlocking {
        val photos = listOf("a", "b", "c")
        store.publish(anna.copy(photoIds = photos), photos, visible = true)
        store.update(anna.copy(photoIds = listOf("a", "c")), listOf("a", "c"))
        assertEquals(listOf("consent", "publish visible [0, 1, 2]", "publish visible [1, 2]"), service.calls)
        assertEquals("liten bild", store.status.published?.thumb)
    }

    @Test
    fun newProfilesAreHiddenUntilSomeoneApprovesThem() {
        service.review.value = ReviewStatus.None
        runBlocking {
            store.loadStatus()
            store.publish(anna, emptyList(), visible = true)
        }
        assertEquals(listOf("consent", "publish []", "review"), service.calls)
        assertFalse(store.status.visible)
        assertEquals(ReviewStatus.Waiting, store.status.review)

        // En ändring medan man väntar visar inte profilen
        runBlocking { store.update(anna.copy(city = "Lund"), emptyList()) }
        assertEquals("publish []", service.calls.last())

        service.review.value = ReviewStatus.Approved
        whileListening { store.status.visible }
        assertEquals(ReviewStatus.Approved, store.status.review)
    }

    @Test
    fun nothingIsPublishedWithoutConsent() = runBlocking {
        store.update(anna, emptyList())
        assertTrue(service.calls.isEmpty())
    }

    @Test
    fun peopleAreOnlyLoadedForVisibleMembers() {
        runBlocking { store.publish(anna, emptyList(), visible = true) }
        whileListening({ store.keepPeopleLoaded { store.people.size < 5 } }) { store.people.size == 2 }
        assertEquals(listOf("bo", "cia"), store.people.map { it.id })

        // Den som har blockerat dig och den du har matchat med visas inte
        service.blockers.value = setOf("cia")
        service.matches.value = listOf(match("bo"))
        whileListening { store.people.isEmpty() }
        assertEquals(listOf("Bo"), store.conversations.map { it.match.profile.name })
    }

    @Test
    fun someoneWhoUnblocksYouComesBackWithTheRightProfile() {
        service.blockers.value = setOf("bo")
        service.matches.value = listOf(match("bo"))
        whileListening { store.matchedIds == setOf("bo") }
        assertTrue(store.conversations.isEmpty())
        service.blockers.value = emptySet()
        whileListening { store.conversations.isNotEmpty() }
        assertEquals("Bo, 66", store.conversations.single().match.profile.nameAndAge)
    }

    @Test
    fun conversationsShowWhatIsNewAndUnread() {
        service.matches.value = listOf(
            match("bo"),
            match("cia", message(10), readAt = 5),
            match("dan", message(10), readAt = 20),
            match("eva", message(10, fromMe = true), readAt = 10)
        )
        whileListening { store.conversations.size == 4 }
        val chats = store.conversations.associateBy { it.id }
        assertTrue(chats.getValue("bo").isNew)
        assertEquals(ChatStatus.Unread, chats.getValue("cia").status)
        assertEquals(ChatStatus.Read, chats.getValue("dan").status)
        assertEquals(ChatStatus.Sent, chats.getValue("eva").status)

        // Dan finns inte kvar bland medlemmarna
        assertTrue(chats.getValue("dan").match.profile.hasLeft)
        assertEquals("Tidigare medlem", chats.getValue("dan").match.profile.nameAndAge)
    }

    @Test
    fun onlyNewThingsAreMarkedAsRead() {
        service.matches.value = listOf(match("bo"), match("cia", message(10), readAt = 20))
        whileListening { store.conversations.size == 2 }
        runBlocking {
            store.markAsRead("cia")
            store.markAsRead("bo")
        }
        assertEquals(listOf("read bo"), service.calls)
    }

    @Test
    fun choicesAreSentInOrderAndOnlyOnce() {
        val discovery = DiscoveryStore()
        discovery.choose(bo, RelationshipGoal.Love)
        discovery.choose(anna.copy(id = "cia"), null)
        whileListening({ store.sendChoices({ discovery.unsentChoices }, discovery::markAsSent) }) {
            discovery.unsentChoices.isEmpty()
        }
        assertEquals(listOf("choose bo Love", "choose cia null"), service.calls)
    }

    @Test
    fun incomingLikesCountIncludesOlderProfilesAndShrinksWhenRemoved() {
        val people = (1..62).map { bo.copy(id = "p$it") }
        val source = FakeMemberService(people)
        val inbox = MemberStore(source, "anna")
        source.likes.value = people.mapIndexed { index, person ->
            MemberLike(person.id, RelationshipGoal.Both, Instant.fromEpochSeconds(index.toLong()))
        }
        whileListening({ inbox.listen() }) { inbox.likes.size == 62 }
        assertEquals("p62", inbox.likes.first().profile.id)
        assertEquals("p1", inbox.likes.last().profile.id)
        source.likes.value = source.likes.value.drop(2)
        whileListening({ inbox.listen() }) { inbox.likes.size == 60 }
        assertEquals("p3", inbox.likes.last().profile.id)
    }

    @Test
    fun likesShowWhoIsWaitingForAnAnswer() {
        fun like(id: String, at: Long) = MemberLike(id, RelationshipGoal.Love, Instant.fromEpochSeconds(at))
        service.likes.value = listOf(like("bo", 1), like("cia", 2), like("borta", 3))
        whileListening { store.likes.size == 2 }
        assertEquals(listOf("cia", "bo"), store.likes.map { it.profile.id })

        // Den som har blockerat dig och den du har matchat med visas inte
        service.blockers.value = setOf("cia")
        service.matches.value = listOf(match("bo"))
        whileListening { store.likes.isEmpty() }
    }

    @Test
    fun leavingHidesTheProfileAndRemovesMatches() {
        runBlocking { store.publish(anna, emptyList(), visible = true) }
        service.matches.value = listOf(match("bo"))
        whileListening { store.conversations.isNotEmpty() }
        runBlocking { store.leave() }
        assertNull(store.status.published)
        assertFalse(store.status.visible)
        assertTrue(store.conversations.isEmpty())
    }
}

// Låtsas vara Firebase och skriver upp vad som skickas
private class FakeMemberService(private val members: List<Person>) : MemberService {
    val calls = mutableListOf<String>()
    val matches = MutableStateFlow<List<MemberMatch>>(emptyList())
    val likes = MutableStateFlow<List<MemberLike>>(emptyList())
    val blockers = MutableStateFlow<Set<String>>(emptySet())

    var review = MutableStateFlow(ReviewStatus.Approved)
    var shown: Person? = null
    override suspend fun loadStatus(userId: String) = MemberStatus(
        published = shown, visible = shown != null && review.value == ReviewStatus.Approved, review = review.value
    )
    override suspend fun requestReview(userId: String) {
        calls += "review"
        review.value = ReviewStatus.Waiting
    }
    override fun review(userId: String): Flow<ReviewStatus> = review
    override suspend fun sendFeedback(userId: String, text: String) { calls += "feedback $text" }
    override suspend fun saveConsent(userId: String) { calls += "consent" }
    override suspend fun publish(
        userId: String, profile: Person, visible: Boolean, photos: List<String>, changedPhotos: List<Int>
    ): Person {
        calls += "publish" + (if (visible) " visible " else " ") + changedPhotos
        return profile.copy(thumb = "liten bild").also { shown = it }
    }
    override suspend fun leave(userId: String) { calls += "leave" }
    override suspend fun loadMembers(after: String?) = MemberPage(members, last = null)
    override suspend fun loadMember(memberId: String) = members.find { it.id == memberId }
        ?: members.first().takeIf { memberId == "eva" }?.copy(id = "eva")
    override suspend fun loadPhoto(memberId: String, slot: Int): String? = null
    override suspend fun choose(userId: String, memberId: String, goal: RelationshipGoal?) {
        calls += "choose $memberId $goal"
    }
    override fun matches(userId: String): Flow<List<MemberMatch>> = matches
    override fun likes(userId: String): Flow<List<MemberLike>> = likes
    val chat = MutableStateFlow<List<ChatMessage>>(emptyList())
    override fun messages(userId: String, memberId: String): Flow<List<ChatMessage>> = chat
    override suspend fun send(userId: String, memberId: String, text: String, consecutive: Int, voice: VoiceClip?) { calls += "send $memberId $consecutive $text" }
    override suspend fun loadVoice(userId: String, memberId: String, note: VoiceNote): VoiceClip? =
        if (note.id == "finns") VoiceClip(byteArrayOf(1), note.seconds) else error("Inget nät")
    override suspend fun markAsRead(userId: String, memberId: String) { calls += "read $memberId" }
    override suspend fun unmatch(userId: String, memberId: String) { calls += "unmatch $memberId" }
    override fun blockedBy(userId: String): Flow<Set<String>> = blockers
    override suspend fun block(userId: String, memberId: String) { calls += "block $memberId" }
    override suspend fun unblock(userId: String, memberId: String) { calls += "unblock $memberId" }
    override suspend fun report(userId: String, person: Person, reason: ReportReason, details: String) {
        calls += "report ${person.id}"
    }
}
