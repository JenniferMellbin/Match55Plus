package com.example.match55plus

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FirebaseFirestoreException
import java.io.IOException
import kotlin.time.Instant
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

// Avbryter väntan om Firebase inte svarar i tid
internal suspend fun <T> firebaseCall(milliseconds: Long = 15_000, block: suspend () -> T): T = try {
    withTimeout(milliseconds) { block() }
} catch (timeout: TimeoutCancellationException) {
    currentCoroutineContext().ensureActive()
    throw IOException("Firebase svarade inte i tid", timeout)
}

// Kör block och svarar med null när reglerna i Firestore säger nej eller när dokumentet inte finns
internal suspend fun <T> nullIfDenied(block: suspend () -> T): T? = try {
    block()
} catch (error: FirebaseFirestoreException) {
    when (error.code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED, FirebaseFirestoreException.Code.NOT_FOUND -> null
        else -> throw error
    }
}

// Tiden i appens form
internal fun Timestamp.asInstant(): Instant = Instant.fromEpochSeconds(seconds, nanoseconds)

// Läser en tid. Innan servern har svarat används telefonens klocka.
internal fun DocumentSnapshot.instant(field: String): Instant? =
    getTimestamp(field, ServerTimestampBehavior.ESTIMATE)?.asInstant()
