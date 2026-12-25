package com.example.match55plus

import android.util.Base64
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Source
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.IOException
import java.util.UUID

/** Private account data. Storage is read with authentication, never public download URLs. */
class FirebaseProfileDraftStore : ProfileDraftStore {
    private val auth get() = FirebaseAuth.getInstance()
    private val database get() = FirebaseFirestore.getInstance()
    private val storage get() = FirebaseStorage.getInstance()

    private suspend fun requireOwner(userId: String) {
        val user = requireNotNull(auth.currentUser)
        check(user.uid == userId && user.isEmailVerified)
        // Refresh the claim after the user has followed the verification link.
        user.getIdToken(true).await()
    }

    override suspend fun load(userId: String): ProfileDraft? = bounded(25_000) {
        requireOwner(userId)
        val doc = database.collection("privateProfiles").document(userId).get(Source.SERVER).await()
        if (!doc.exists()) return@bounded null
        val path = doc.getString("photoPath")
        val photo = path?.let {
            require(it.startsWith("privateProfilePhotos/$userId/") && it.endsWith(".jpg"))
            Base64.encodeToString(storage.reference.child(it).getBytes(MAX_PHOTO_BYTES).await(), Base64.NO_WRAP)
        }
        ProfileDraft(
            displayName = requireNotNull(doc.getString("displayName")),
            city = doc.getString("city").orEmpty(),
            introduction = doc.getString("introduction").orEmpty(),
            interests = doc.getString("interests").orEmpty(),
            goal = RelationshipGoal.valueOf(requireNotNull(doc.getString("goal"))),
            photoBase64 = photo
        ).also { require(it.validationError() == null) }
    }

    override suspend fun save(userId: String, draft: ProfileDraft) = bounded(40_000) {
        val profile = draft.normalized()
        require(profile.validationError() == null)
        requireOwner(userId)
        val path = profile.photoBase64?.let {
            val bytes = Base64.decode(it, Base64.NO_WRAP)
            require(bytes.isNotEmpty() && bytes.size <= MAX_PHOTO_BYTES)
            val name = "privateProfilePhotos/$userId/${UUID.randomUUID()}.jpg"
            val upload = storage.reference.child(name).putBytes(
                bytes, StorageMetadata.Builder().setContentType("image/jpeg").build()
            )
            try {
                upload.await()
            } finally {
                if (!upload.isComplete) upload.cancel()
            }
            name
        }
        val data = mapOf(
            "displayName" to profile.displayName,
            "city" to profile.city,
            "introduction" to profile.introduction,
            "interests" to profile.interests,
            "goal" to requireNotNull(profile.goal).name,
            "photoPath" to path,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        // Transactions fail offline instead of leaving a queued write that could
        // later overwrite a newer draft after the UI has reported a local-only save.
        val reference = database.collection("privateProfiles").document(userId)
        database.runTransaction { transaction ->
            transaction.get(reference)
            transaction.set(reference, data)
            Unit
        }.await()
        Unit
    }

    private suspend fun <T> bounded(milliseconds: Long, block: suspend () -> T): T = try {
        withTimeout(milliseconds) { block() }
    } catch (timeout: TimeoutCancellationException) {
        currentCoroutineContext().ensureActive()
        throw IOException("Firebase svarade inte i tid", timeout)
    }

    private companion object {
        const val MAX_PHOTO_BYTES = 1024L * 1024L
    }
}
