package com.example.match55plus

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

// Tar bort allt som är sparat om användaren: det andra ser, de egna dokumenten och utkastet på telefonen.
// Lägg till nya samlingar här när appen börjar spara mer om en medlem.
class FirebaseAccountDataStore(
    private val drafts: AndroidProfileDraftStore,
    private val activity: MemberActivityStore,
    private val members: MemberService
) : AccountDataStore {

    private val collections = listOf("privateProfiles", "memberActivity", "memberChats", "birthDates")

    override suspend fun deleteAll(userId: String) {
        require(userId.isNotBlank())

        // Blockeringarna ligger hos de andra och hittas bara via den egna listan
        activity.load(userId).blocked.forEach { members.unblock(userId, it.id) }
        members.leave(userId)

        // En transaktion tar bort allt eller inget, och misslyckas direkt utan nät
        val database = FirebaseFirestore.getInstance()
        withTimeout(20_000) {
            database.runTransaction { transaction ->
                collections.forEach { transaction.delete(database.collection(it).document(userId)) }
                true
            }.await()
        }
        drafts.delete(userId)
    }
}
