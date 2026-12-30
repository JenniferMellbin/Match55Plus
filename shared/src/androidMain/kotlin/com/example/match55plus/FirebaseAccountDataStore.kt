package com.example.match55plus

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

// Tar bort användarens alla dokument i Firestore och utkastet på telefonen.
// Lägg till nya samlingar här när appen börjar spara mer om en medlem.
class FirebaseAccountDataStore(private val drafts: AndroidProfileDraftStore) : AccountDataStore {

    private val collections = listOf("privateProfiles", "memberActivity", "memberChats", "birthDates")

    // En transaktion tar bort allt eller inget, och misslyckas direkt utan nät
    override suspend fun deleteAll(userId: String) {
        require(userId.isNotBlank())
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
