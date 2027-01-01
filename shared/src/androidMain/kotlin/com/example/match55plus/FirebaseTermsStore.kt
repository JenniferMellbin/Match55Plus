package com.example.match55plus

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

// Sparar godkännandet i Firestore under accountTerms/{användarens id}
class FirebaseTermsStore : TermsStore {

    // Var godkännandet ligger i databasen
    private fun document(userId: String) =
        FirebaseFirestore.getInstance().collection("accountTerms").document(userId)

    // Den som har godkänt en äldre version får frågan när profilen ska visas
    override suspend fun hasAccepted(userId: String): Boolean = firebaseCall {
        document(userId).get().await().exists()
    }

    // En transaktion misslyckas utan nät i stället för att sparas senare
    override suspend fun accept(userId: String) {
        firebaseCall {
            FirebaseFirestore.getInstance().runTransaction { transaction ->
                transaction.set(
                    document(userId),
                    mapOf("version" to TERMS_VERSION, "sensitive" to true, "acceptedAt" to FieldValue.serverTimestamp())
                )
                true
            }.await()
        }
    }
}
