package com.example.match55plus

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.IOException

// Det privata utkastet, bara text. Bilderna sparas av FirebaseMemberService när medlemmen vill visa sin profil.
class FirebaseProfileDraftStore : ProfileDraftStore {
    private val auth get() = FirebaseAuth.getInstance()
    private val database get() = FirebaseFirestore.getInstance()

    // Kontrollerar att rätt användare är inloggad och har verifierat sin e-post
    private suspend fun requireOwner(userId: String) {
        val user = requireNotNull(auth.currentUser)
        check(user.uid == userId && user.isEmailVerified)
        // Hämtar ny information om inloggningen, så att Firebase vet att e-postadressen är bekräftad
        user.getIdToken(true).await()
    }

    // Hämtar profiltexten från Firestore, eller null om den inte finns
    override suspend fun load(userId: String): ProfileDraft? = bounded(25_000) {
        requireOwner(userId)
        val doc = database.collection("privateProfiles").document(userId).get(Source.SERVER).await()
        if (!doc.exists()) return@bounded null
        ProfileDraft(
            displayName = requireNotNull(doc.getString("displayName")),
            city = doc.getString("city").orEmpty(),
            introduction = doc.getString("introduction").orEmpty(),
            interests = doc.getString("interests").orEmpty(),
            goal = RelationshipGoal.valueOf(requireNotNull(doc.getString("goal"))),
            gender = Gender.entries.find { it.name == doc.getString("gender") },
            county = doc.getString("county").orEmpty()
        ).also { require(it.validationError() == null) }
    }

    // Sparar profiltexten i Firestore. Bilden skickas aldrig med.
    override suspend fun save(userId: String, draft: ProfileDraft) = bounded(40_000) {
        val profile = draft.normalized()
        require(profile.validationError() == null)
        requireOwner(userId)
        val data = mapOf(
            "displayName" to profile.displayName,
            "city" to profile.city,
            "introduction" to profile.introduction,
            "interests" to profile.interests,
            "goal" to requireNotNull(profile.goal).name,
            "gender" to profile.gender?.name,
            "county" to profile.county,
            // Alltid null. Fältet finns kvar för att reglerna i Firestore kräver det.
            "photoPath" to null,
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

    // Avbryter om Firebase inte svarar i tid
    private suspend fun <T> bounded(milliseconds: Long, block: suspend () -> T): T = try {
        withTimeout(milliseconds) { block() }
    } catch (timeout: TimeoutCancellationException) {
        currentCoroutineContext().ensureActive()
        throw IOException("Firebase svarade inte i tid", timeout)
    }

}
