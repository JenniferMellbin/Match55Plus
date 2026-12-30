package com.example.match55plus

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

// Så många träffar hämtas. Reglerna tillåter inte fler.
private const val MAX_LISTED = 50L

// Träffarna i Firestore. firestore.rules bestämmer vem som får göra vad.
class FirebaseMeetupService : MeetupService {

    private val database get() = FirebaseFirestore.getInstance()
    private val meetups get() = database.collection("meetups")

    // Ändrar en träff. Utan nät misslyckas det direkt i stället för att skickas senare.
    private suspend fun change(meetup: DocumentReference, values: Map<String, Any>) = firebaseCall {
        database.runTransaction { transaction ->
            transaction.update(meetup, values)
            true
        }.await()
        Unit
    }

    override suspend fun upcoming(): List<Meetup> = firebaseCall {
        meetups.whereGreaterThan("startsAt", Timestamp.now()).orderBy("startsAt").limit(MAX_LISTED)
            .get(Source.SERVER).await().documents.mapNotNull { toMeetup(it, userId = null) }
    }

    override fun mine(userId: String): Flow<List<Meetup>> = callbackFlow {
        val registration = meetups.whereArrayContains("participants", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                } else if (snapshot != null) {
                    trySend(snapshot.documents.mapNotNull { toMeetup(it, userId) })
                }
            }
        awaitClose { registration.remove() }
    }

    override suspend fun create(userId: String, ownName: String, draft: MeetupDraft) = firebaseCall {
        val start = checkNotNull(draft.startsAt())
        val data = mapOf(
            "owner" to userId,
            "ownerName" to ownName,
            "title" to draft.title.trim(),
            "kind" to checkNotNull(draft.kind).name,
            "description" to draft.description.trim(),
            "city" to draft.city.trim(),
            "county" to draft.county,
            "startsAt" to Timestamp(start.epochSeconds, start.nanosecondsOfSecond),
            "maxPeople" to draft.maxPeople,
            "participants" to listOf(userId),
            "removed" to emptyList<String>(),
            "cancelled" to false,
            "createdAt" to FieldValue.serverTimestamp(),
            "lastAt" to FieldValue.serverTimestamp(),
            "lastFrom" to null,
            "readAt" to emptyMap<String, Any>()
        )
        val meetup = meetups.document()
        database.runTransaction { transaction ->
            transaction.set(meetup, data)
            true
        }.await()
        Unit
    }

    override suspend fun join(userId: String, meetupId: String) =
        change(meetups.document(meetupId), mapOf("participants" to FieldValue.arrayUnion(userId)))

    override suspend fun leave(userId: String, meetupId: String) =
        change(meetups.document(meetupId), mapOf("participants" to FieldValue.arrayRemove(userId)))

    override suspend fun remove(meetupId: String, memberId: String) = change(
        meetups.document(meetupId),
        mapOf("participants" to FieldValue.arrayRemove(memberId), "removed" to FieldValue.arrayUnion(memberId))
    )

    // Meddelandet skickas först, för i en inställd träff går det inte att skriva
    override suspend fun cancel(userId: String, ownName: String, meetupId: String) {
        firebaseCall { send(userId, ownName, meetupId, "Träffen är tyvärr inställd.") }
        change(meetups.document(meetupId), mapOf("cancelled" to true))
    }

    override fun messages(userId: String, meetupId: String): Flow<List<GroupMessage>> = callbackFlow {
        val registration = meetups.document(meetupId).collection("messages")
            .orderBy("sentAt").limitToLast(200)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                if (error != null) {
                    close(error)
                } else if (snapshot != null) {
                    trySend(snapshot.documents.mapNotNull { toMessage(it, userId) })
                }
            }
        awaitClose { registration.remove() }
    }

    // Meddelandet och tiden på träffen sparas tillsammans, så att de andra ser att något är nytt
    override suspend fun send(userId: String, ownName: String, meetupId: String, text: String) {
        val meetup = meetups.document(meetupId)
        val now = FieldValue.serverTimestamp()
        database.batch()
            .set(
                meetup.collection("messages").document(),
                mapOf("from" to userId, "name" to ownName, "text" to text, "sentAt" to now)
            )
            .update(meetup, mapOf("lastAt" to now, "lastFrom" to userId, "readAt.$userId" to now))
            .commit().await()
    }

    override suspend fun markAsRead(userId: String, meetupId: String) {
        meetups.document(meetupId).update("readAt.$userId", FieldValue.serverTimestamp()).await()
    }

    // Används när ett konto stängs av: ställer in personens träffar och tar bort personen från andras.
    // Reglerna tillåter det bara för en administratör. Meddelandena i grupperna läses aldrig.
    suspend fun closeFor(memberId: String) {
        val documents = firebaseCall {
            meetups.whereArrayContains("participants", memberId).get(Source.SERVER).await().documents
        }
        documents.forEach { doc ->
            when {
                doc.getString("owner") != memberId -> remove(doc.id, memberId)
                doc.getBoolean("cancelled") != true -> change(doc.reference, mapOf("cancelled" to true))
            }
        }
    }

    // Tar bort medlemmen ur alla träffar: egna träffar raderas och i andras raderas det medlemmen har skrivit
    suspend fun leaveAll(userId: String) {
        meetups.whereArrayContains("participants", userId).get(Source.SERVER).await().documents.forEach { doc ->
            val messages = doc.reference.collection("messages")
            if (doc.getString("owner") == userId) {
                deleteAll(messages)
                doc.reference.delete().await()
            } else {
                deleteAll(messages.whereEqualTo("from", userId))
                change(doc.reference, mapOf("participants" to FieldValue.arrayRemove(userId)))
            }
        }
    }

    // Tar bort alla dokument som frågan hittar, en bit i taget
    private suspend fun deleteAll(query: Query) {
        while (true) {
            val documents = query.limit(300).get(Source.SERVER).await().documents
            if (documents.isEmpty()) return
            val batch = database.batch()
            documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
        }
    }

    private fun toMessage(doc: DocumentSnapshot, userId: String): GroupMessage? {
        val from = doc.getString("from") ?: return null
        return GroupMessage(
            from = from,
            name = doc.getString("name").orEmpty(),
            message = ChatMessage(
                text = doc.getString("text") ?: return null,
                sentAt = doc.instant("sentAt") ?: return null,
                fromMe = from == userId,
                pending = doc.metadata.hasPendingWrites()
            )
        )
    }

    // Gör om ett dokument till en träff, eller null om något saknas
    private fun toMeetup(doc: DocumentSnapshot, userId: String?): Meetup? {
        val readAt = doc.get("readAt", ServerTimestampBehavior.ESTIMATE) as? Map<*, *>
        return Meetup(
            id = doc.id,
            ownerId = doc.getString("owner") ?: return null,
            ownerName = doc.getString("ownerName").orEmpty(),
            title = doc.getString("title") ?: return null,
            kind = MeetupKind.entries.find { it.name == doc.getString("kind") } ?: MeetupKind.Other,
            description = doc.getString("description").orEmpty(),
            city = doc.getString("city").orEmpty(),
            county = doc.getString("county").orEmpty(),
            startsAt = doc.instant("startsAt") ?: return null,
            maxPeople = doc.getLong("maxPeople")?.toInt() ?: return null,
            participants = (doc.get("participants") as? List<*>).orEmpty().filterIsInstance<String>(),
            removed = (doc.get("removed") as? List<*>).orEmpty().filterIsInstance<String>(),
            cancelled = doc.getBoolean("cancelled") == true,
            lastAt = doc.instant("lastAt"),
            lastFrom = doc.getString("lastFrom"),
            readAt = (readAt?.get(userId) as? Timestamp)?.asInstant()
        )
    }
}
