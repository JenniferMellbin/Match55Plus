package com.example.match55plus

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.io.IOException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import kotlinx.datetime.LocalDate

// Sparar födelsedatum i Firestore under birthDates/{användarens id}
class FirebaseBirthDateStore : BirthDateStore {

    private val database get() = FirebaseFirestore.getInstance()

    // Pekar ut användarens eget dokument i Firestore
    private fun document(userId: String) =
        database.collection("birthDates").document(userId)

    // Hämtar det sparade födelsedatumet, eller null om det saknas
    override suspend fun load(userId: String): LocalDate? = bounded {
        val doc = document(userId).get().await()

        if (!doc.exists()) {
            null
        } else {
            LocalDate(
                requireNotNull(doc.getLong("year")).toInt(),
                requireNotNull(doc.getLong("month")).toInt(),
                requireNotNull(doc.getLong("day")).toInt()
            )
        }
    }

    // Sparar födelsedatumet om det inte redan finns ett
    override suspend fun save(userId: String, birthDate: LocalDate) {
        val data = mapOf(
            "year" to birthDate.year,
            "month" to birthDate.month.ordinal + 1,
            "day" to birthDate.day,
            "createdAt" to FieldValue.serverTimestamp()
        )
        val reference = document(userId)

        bounded {
            // En transaktion misslyckas utan nät i stället för att sparas senare.
            database.runTransaction { transaction ->
                if (!transaction.get(reference).exists()) {
                    transaction.set(reference, data)
                }
                true
            }.await()
        }
    }

    // Avbryter om Firebase inte svarar, så att laddningen inte fastnar
    private suspend fun <T> bounded(block: suspend () -> T): T = try {
        withTimeout(15_000) { block() }
    } catch (timeout: TimeoutCancellationException) {
        currentCoroutineContext().ensureActive()
        throw IOException("Firebase svarade inte i tid", timeout)
    }
}
