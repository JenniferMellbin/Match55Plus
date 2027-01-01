package com.example.match55plus

import com.google.firebase.Timestamp
import com.google.firebase.firestore.Blob
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.Transaction
import java.io.IOException
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

// Så många medlemmar hämtas åt gången. Reglerna tillåter inte fler.
private const val PAGE_SIZE = 50L

// Så många av de senaste meddelandena visas i ett samtal
private const val MAX_SHOWN_MESSAGES = 200L

// Så lång är förhandsvisningen i listan med samtal
private const val PREVIEW_LENGTH = 200

// Allt som delas mellan medlemmar i Firestore. firestore.rules bestämmer vem som får göra vad.
class FirebaseMemberService : MemberService {

    private val database get() = FirebaseFirestore.getInstance()

    // Var allt ligger i databasen
    private fun memberDoc(id: String) = database.collection("members").document(id)

    // En av bilderna i profilen. slot är platsen: 0, 1 eller 2.
    private fun photoDoc(id: String, slot: Int) =
        database.collection("memberPhotos").document(id).collection("photos").document("$slot")

    // Samtycket till att visa profilen
    private fun consentDoc(id: String) = database.collection("consents").document(id)

    // Granskningen av profilen: väntar, godkänd eller nekad
    private fun reviewDoc(id: String) = database.collection("approvals").document(id)

    // De som användaren har gillat
    private fun likesFrom(id: String) = database.collection("likes").document(id).collection("sent")

    // De som har gillat användaren
    private fun likesTo(id: String) = database.collection("likedBy").document(id).collection("from")

    // De som har blockerat användaren
    private fun blocksFor(viewer: String) = database.collection("hidden").document(viewer).collection("from")

    // Två medlemmar har alltid samma matchning, oavsett vem som valde först
    private fun matchDoc(a: String, b: String) =
        database.collection("matches").document(listOf(a, b).sorted().joinToString("_"))

    // Sparar allt eller inget. Utan nät misslyckas det direkt i stället för att skickas senare.
    private suspend fun write(block: (Transaction) -> Unit) {
        database.runTransaction { transaction ->
            block(transaction)
            true
        }.await()
    }

    // Hämtar allt om den egna medlemmen vid inloggningen. Alla fem frågorna ställs samtidigt med async.
    override suspend fun loadStatus(userId: String): MemberStatus = firebaseCall {
        coroutineScope {
            val own = async { memberDoc(userId).get().await() }
            val suspended = async { database.collection("suspended").document(userId).get().await().exists() }
            val admin = async { database.collection("admins").document(userId).get().await().exists() }
            val review = async { reviewDoc(userId).get().await() }
            val consent = async { consentDoc(userId).get().await().getString("version") }
            MemberStatus(
                published = toPerson(own.await()),
                visible = own.await().getBoolean("visible") == true,
                suspended = suspended.await(),
                admin = admin.await(),
                termsAccepted = consent.await() == TERMS_VERSION,
                review = toReview(review.await())
            )
        }
    }

    // Sparar att medlemmen har sagt ja, med version och tid
    override suspend fun saveConsent(userId: String) = firebaseCall {
        write {
            it.set(
                consentDoc(userId),
                mapOf("version" to TERMS_VERSION, "sensitive" to true, "acceptedAt" to FieldValue.serverTimestamp())
            )
        }
    }

    // Sparar profilen som andra ser. Bara bilder som har ändrats skickas.
    override suspend fun publish(
        userId: String,
        profile: Person,
        visible: Boolean,
        photos: List<String>,
        changedPhotos: List<Int>
    ): Person = firebaseCall(60_000) {
        val thumb = if (0 in changedPhotos) photos.firstOrNull()?.let { createThumb(it) }.orEmpty() else profile.thumb
        val data = mapOf(
            "displayName" to profile.name,
            "age" to profile.age,
            "gender" to profile.gender.name,
            "city" to profile.city,
            "county" to profile.county,
            "introduction" to profile.about,
            "interests" to profile.interests,
            "goal" to profile.goal.name,
            "photoIds" to profile.photoIds,
            "thumb" to thumb,
            "visible" to visible,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        write { transaction ->
            transaction.set(memberDoc(userId), data)
            changedPhotos.forEach { slot ->
                val photo = photos.getOrNull(slot)
                if (photo == null) {
                    transaction.delete(photoDoc(userId, slot))
                } else {
                    transaction.set(
                        photoDoc(userId, slot), mapOf("image" to photo, "updatedAt" to FieldValue.serverTimestamp())
                    )
                }
            }
        }
        profile.copy(thumb = thumb)
    }

    // Ställer profilen i kö för godkännande
    override suspend fun requestReview(userId: String) = firebaseCall {
        write {
            it.set(reviewDoc(userId), mapOf("status" to "waiting", "createdAt" to FieldValue.serverTimestamp()))
        }
    }

    // Lyssnar på granskningen, så att appen märker direkt när profilen är godkänd
    override fun review(userId: String): Flow<ReviewStatus> = callbackFlow {
        val registration = reviewDoc(userId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
            } else if (snapshot != null && !snapshot.metadata.isFromCache) {
                trySend(toReview(snapshot))
            }
        }
        awaitClose { registration.remove() }
    }

    // Gör om texten i databasen till ett av appens lägen
    private fun toReview(doc: DocumentSnapshot): ReviewStatus = when (doc.getString("status")) {
        "waiting" -> ReviewStatus.Waiting
        "approved" -> ReviewStatus.Approved
        "denied" -> ReviewStatus.Denied
        else -> ReviewStatus.None
    }

    // Varje konto har hundra platser. Är platsen upptagen provas en annan.
    override suspend fun sendFeedback(userId: String, text: String) = firebaseCall(30_000) {
        val data = mapOf("from" to userId, "text" to text, "createdAt" to FieldValue.serverTimestamp())
        val sent = (0..99).shuffled().take(5).any { slot ->
            nullIfDenied { write { it.set(database.collection("feedback").document("${userId}_$slot"), data) } } != null
        }
        if (!sent) throw IOException("Synpunkten kunde inte skickas")
    }

    // Tar bort allt som andra kan se: profil, bilder, matchningar och gillningar. Kontot finns kvar.
    override suspend fun leave(userId: String) = firebaseCall(120_000) {
        // Profilen försvinner först, så att ingen ny kan se den
        write { transaction ->
            transaction.delete(memberDoc(userId))
            repeat(MAX_PHOTOS) { transaction.delete(photoDoc(userId, it)) }
        }
        val matches = database.collection("matches").whereArrayContains("members", userId)
        matches.get(Source.SERVER).await().documents.forEach { closeMatch(userId, it.reference) }
        deleteAll(likesFrom(userId)) { transaction, like -> transaction.delete(likesTo(like.id).document(userId)) }
        deleteAll(likesTo(userId))
        write {
            it.delete(consentDoc(userId))
            it.delete(reviewDoc(userId))
        }
    }

    // Hämtar en sida med synliga medlemmar. after är den sista från förra sidan.
    override suspend fun loadMembers(after: String?): MemberPage = firebaseCall {
        val visible = database.collection("members").whereEqualTo("visible", true)
            .orderBy(FieldPath.documentId()).limit(PAGE_SIZE)
        val page = if (after == null) visible else visible.startAfter(after)
        val documents = page.get(Source.SERVER).await().documents
        MemberPage(
            // Blandas så att inte alla får se samma personer först
            people = documents.mapNotNull { toPerson(it) }.shuffled(),
            last = if (documents.size < PAGE_SIZE) null else documents.last().id
        )
    }

    // Reglerna säger nej både när profilen är dold och när den inte finns
    override suspend fun loadMember(memberId: String): Person? = firebaseCall {
        nullIfDenied { toPerson(memberDoc(memberId).get().await()) }
    }

    // Hämtar en bild som text, eller null om den inte finns eller inte får visas
    override suspend fun loadPhoto(memberId: String, slot: Int): String? = firebaseCall(30_000) {
        nullIfDenied { photoDoc(memberId, slot).get().await().getString("image") }
    }

    // Sparar valet i Upptäck. goal är null när man hoppar över personen.
    override suspend fun choose(userId: String, memberId: String, goal: RelationshipGoal?) = firebaseCall<Unit>(30_000) {
        val like = likesFrom(userId).document(memberId)
        if (goal == null) {
            // Ett nej tack tar också bort den andras gillning ur listan över dem som har gillat dig
            write {
                it.delete(like)
                it.delete(likesTo(memberId).document(userId))
                it.delete(likesTo(userId).document(memberId))
            }
        } else {
            // Nekas valet har den andra blockerat dig eller lämnat appen
            val saved = nullIfDenied {
                val data = mapOf("goal" to goal.name, "createdAt" to FieldValue.serverTimestamp())
                write {
                    it.set(like, data)
                    it.set(likesTo(memberId).document(userId), data)
                }
            }
            if (saved != null) createMatch(userId, memberId, goal)
        }
    }

    // Provar att skapa en matchning. Reglerna säger ja bara när den andra har valt samma sak.
    private suspend fun createMatch(userId: String, memberId: String, goal: RelationshipGoal) {
        val possible = if (goal == RelationshipGoal.Both) {
            listOf(RelationshipGoal.Both, RelationshipGoal.Love, RelationshipGoal.Friendship)
        } else {
            listOf(goal)
        }
        for (common in possible) {
            val created = nullIfDenied {
                write {
                    it.set(
                        matchDoc(userId, memberId),
                        mapOf(
                            "members" to listOf(userId, memberId).sorted(),
                            "goal" to common.name,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "lastAt" to FieldValue.serverTimestamp(),
                            "lastFrom" to null,
                            "lastText" to null,
                            "readAt" to emptyMap<String, Any>(),
                            "closedBy" to null
                        )
                    )
                }
            }
            if (created != null) return
        }
    }

    // Lyssnar på matchningarna och skickar en ny lista varje gång något ändras
    override fun matches(userId: String): Flow<List<MemberMatch>> = callbackFlow {
        var checkedLeftovers = false
        val registration = database.collection("matches").whereArrayContains("members", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                } else if (snapshot != null) {
                    trySend(snapshot.documents.mapNotNull { toMatch(it, userId) })

                    // Tar bort matchningar som avslutades förra gången men inte hann raderas
                    if (!checkedLeftovers && !snapshot.metadata.isFromCache) {
                        checkedLeftovers = true
                        snapshot.documents.filter { it.getString("closedBy") == userId }.forEach {
                            launch { runCatching { closeMatch(userId, it.reference) } }
                        }
                    }
                }
            }
        awaitClose { registration.remove() }
    }

    // Lyssnar på de som har gillat användaren, den senaste först
    override fun likes(userId: String): Flow<List<MemberLike>> = callbackFlow {
        val registration = likesTo(userId).orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                } else if (snapshot != null) {
                    trySend(snapshot.documents.mapNotNull { doc ->
                        MemberLike(
                            memberId = doc.id,
                            goal = RelationshipGoal.entries.find { it.name == doc.getString("goal") } ?: return@mapNotNull null,
                            createdAt = doc.instant("createdAt") ?: return@mapNotNull null
                        )
                    })
                }
            }
        awaitClose { registration.remove() }
    }

    // Lyssnar på meddelandena i ett samtal. Ett meddelande syns direkt, även innan det har kommit fram.
    override fun messages(userId: String, memberId: String): Flow<List<ChatMessage>> = callbackFlow {
        val registration = matchDoc(userId, memberId).collection("messages")
            .orderBy("sentAt").limitToLast(MAX_SHOWN_MESSAGES)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                if (error != null) {
                    close(error)
                } else if (snapshot != null) {
                    trySend(snapshot.documents.mapNotNull { toMessage(it, userId) })
                }
            }
        awaitClose { registration.remove() }
    }

    // Meddelandet, ljudet och förhandsvisningen sparas tillsammans. Utan nät skickas de när nätet är tillbaka.
    override suspend fun send(userId: String, memberId: String, text: String, consecutive: Int, voice: VoiceClip?) {
        val match = matchDoc(userId, memberId)
        val now = FieldValue.serverTimestamp()
        val message = match.collection("messages").document()
        val body = mutableMapOf<String, Any>("from" to userId, "text" to text, "sentAt" to now)
        val batch = database.batch()
        if (voice != null) {
            body["seconds"] = voice.seconds
            batch.set(match.collection("audio").document(message.id), mapOf("sound" to Blob.fromBytes(voice.bytes)))
        }
        batch.set(message, body)
            .update(
                match,
                mapOf(
                    "lastAt" to now, "lastFrom" to userId, "lastText" to previewOf(text), "readAt.$userId" to now,
                    "lastMessageId" to message.id, "consecutive" to consecutive
                )
            )
            .commit().await()
    }

    // Hämtar ljudet i ett röstmeddelande när någon trycker på Lyssna
    override suspend fun loadVoice(userId: String, memberId: String, note: VoiceNote): VoiceClip? = firebaseCall(30_000) {
        matchDoc(userId, memberId).collection("audio").document(note.id).get().await().getBlob("sound")
            ?.toBytes()?.takeIf { it.size in 1..MAX_VOICE_BYTES }?.let { VoiceClip(it, note.seconds) }
    }

    // Sparar när användaren senast läste samtalet
    override suspend fun markAsRead(userId: String, memberId: String) {
        matchDoc(userId, memberId).update("readAt.$userId", FieldValue.serverTimestamp()).await()
    }

    // Avslutar matchningen och tar bort gillningarna åt båda hållen
    override suspend fun unmatch(userId: String, memberId: String) = firebaseCall(60_000) {
        closeMatch(userId, matchDoc(userId, memberId))
        write {
            it.delete(likesFrom(userId).document(memberId))
            it.delete(likesTo(memberId).document(userId))
            it.delete(likesTo(userId).document(memberId))
        }
    }

    // Lyssnar på vilka som har blockerat användaren, så att de kan döljas
    override fun blockedBy(userId: String): Flow<Set<String>> = callbackFlow {
        val registration = blocksFor(userId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
            } else if (snapshot != null) {
                trySend(snapshot.documents.map { it.id }.toSet())
            }
        }
        awaitClose { registration.remove() }
    }

    // Är personen redan blockerad säger reglerna nej, och då är allt som det ska
    override suspend fun block(userId: String, memberId: String) = firebaseCall {
        nullIfDenied {
            write { it.set(blocksFor(memberId).document(userId), mapOf("createdAt" to FieldValue.serverTimestamp())) }
        }
        // Den som är blockerad ska inte längre se att du har gillat personen
        write { it.delete(likesTo(memberId).document(userId)) }
    }

    // Tar bort blockeringen
    override suspend fun unblock(userId: String, memberId: String) = firebaseCall {
        write { it.delete(blocksFor(memberId).document(userId)) }
    }

    // Reglerna tillåter tre anmälningar om samma person, så att ingen kan skicka hur många som helst
    override suspend fun report(userId: String, person: Person, reason: ReportReason, details: String) = firebaseCall(30_000) {
        val data = mapOf(
            "from" to userId,
            "about" to person.id,
            "aboutName" to person.name,
            "reason" to reason.name,
            "details" to details,
            "status" to "new",
            "createdAt" to FieldValue.serverTimestamp()
        )
        val documents = (1..3).map { database.collection("reports").document("${userId}_${person.id}_$it") }
        val sent = documents.any { document -> nullIfDenied { write { it.set(document, data) } } != null }

        // Är alla tre redan skickade finns anmälan hos administratören
        if (!sent && nullIfDenied { documents.last().get(Source.SERVER).await().exists() } != true) {
            throw IOException("Anmälan kunde inte skickas")
        }
    }

    // Avslutar en matchning. Den döljs för båda och sedan tas meddelandena och matchningen bort.
    private suspend fun closeMatch(userId: String, match: DocumentReference) {
        val closed = nullIfDenied { write { it.update(match, "closedBy", userId) } }
        if (closed == null) {
            // Den är redan avslutad. Den som avslutade matchningen tar bort resten.
            val closedBy = nullIfDenied { match.get(Source.SERVER).await().getString("closedBy") }
            if (closedBy != userId) return
        }
        deleteAll(match.collection("messages")) { transaction, message ->
            if (message.contains("seconds")) transaction.delete(match.collection("audio").document(message.id))
        }
        write { it.delete(match) }
    }

    // Tar bort alla dokument i en samling, en bit i taget
    // also tar bort något mer som hör till varje dokument
    private suspend fun deleteAll(
        collection: CollectionReference,
        also: (Transaction, DocumentSnapshot) -> Unit = { _, _ -> }
    ) {
        while (true) {
            val documents = collection.limit(200).get(Source.SERVER).await().documents
            if (documents.isEmpty()) return
            write { transaction ->
                documents.forEach {
                    transaction.delete(it.reference)
                    also(transaction, it)
                }
            }
        }
    }

    // En rad av meddelandet, utan att klippa av en emoji på mitten
    private fun previewOf(text: String): String {
        val preview = text.replace('\n', ' ').take(PREVIEW_LENGTH)
        return if (preview.last().isHighSurrogate()) preview.dropLast(1) else preview
    }

    // Gör om ett dokument till ett meddelande, eller null om text eller tid saknas
    private fun toMessage(doc: DocumentSnapshot, userId: String): ChatMessage? {
        return ChatMessage(
            text = doc.getString("text") ?: return null,
            sentAt = doc.instant("sentAt") ?: return null,
            fromMe = doc.getString("from") == userId,
            pending = doc.metadata.hasPendingWrites(),
            voice = doc.getLong("seconds")?.toInt()?.takeIf { it in 1..MAX_VOICE_SECONDS }?.let { VoiceNote(doc.id, it) }
        )
    }

    // En avslutad matchning räknas inte, även om den inte hunnit tas bort
    private fun toMatch(doc: DocumentSnapshot, userId: String): MemberMatch? {
        if (doc.getString("closedBy") != null) return null
        val members = (doc.get("members") as? List<*>).orEmpty().filterIsInstance<String>()
        val text = doc.getString("lastText")
        val lastAt = doc.instant("lastAt")
        val readAt = doc.get("readAt", ServerTimestampBehavior.ESTIMATE) as? Map<*, *>
        return MemberMatch(
            memberId = members.firstOrNull { it != userId } ?: return null,
            goal = RelationshipGoal.entries.find { it.name == doc.getString("goal") } ?: return null,
            createdAt = doc.instant("createdAt") ?: return null,
            lastMessage = if (text == null || lastAt == null) {
                null
            } else {
                ChatMessage(text, lastAt, fromMe = doc.getString("lastFrom") == userId)
            },
            readAt = (readAt?.get(userId) as? Timestamp)?.asInstant()
        )
    }
}

// Gör om ett dokument till en person, eller null om det inte finns
internal fun toPerson(doc: DocumentSnapshot): Person? {
    return Person(
        id = doc.id,
        name = doc.getString("displayName") ?: return null,
        age = doc.getLong("age")?.toInt() ?: return null,
        city = doc.getString("city").orEmpty(),
        about = doc.getString("introduction").orEmpty(),
        interests = doc.getString("interests").orEmpty(),
        goal = RelationshipGoal.entries.find { it.name == doc.getString("goal") } ?: return null,
        gender = Gender.entries.find { it.name == doc.getString("gender") } ?: return null,
        county = doc.getString("county").orEmpty(),
        photoIds = (doc.get("photoIds") as? List<*>).orEmpty().filterIsInstance<String>(),
        thumb = doc.getString("thumb").orEmpty(),
        approvedWithVerifiedEmail = doc.getBoolean("visible") == true && !doc.metadata.hasPendingWrites()
    )
}
