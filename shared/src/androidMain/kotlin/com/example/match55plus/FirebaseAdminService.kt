package com.example.match55plus

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.Transaction
import kotlinx.coroutines.tasks.await

// Läser och hanterar anmälningar. Reglerna släpper bara in den som finns under admins i Firestore.
class FirebaseAdminService : AdminService {

    private val database get() = FirebaseFirestore.getInstance()

    private fun reportDoc(report: MemberReport) = database.collection("reports").document(report.id)
    private fun suspendedDoc(report: MemberReport) = database.collection("suspended").document(report.aboutId)

    override suspend fun loadWaitingProfiles(): List<Person> = firebaseCall(30_000) {
        database.collection("approvals").whereEqualTo("status", "waiting").limit(50)
            .get(Source.SERVER).await().documents.sortedBy { it.instant("createdAt") }
            .mapNotNull { toPerson(database.collection("members").document(it.id).get(Source.SERVER).await()) }
    }

    // Svaret och profilen ändras på en gång, så att en godkänd profil alltid syns
    override suspend fun reviewProfile(memberId: String, approved: Boolean) = firebaseCall {
        database.runTransaction { transaction ->
            transaction.update(
                database.collection("approvals").document(memberId),
                mapOf("status" to if (approved) "approved" else "denied", "handledAt" to FieldValue.serverTimestamp())
            )
            if (approved) transaction.update(database.collection("members").document(memberId), "visible", true)
            true
        }.await()
        Unit
    }

    override suspend fun loadFeedback(): List<Feedback> = firebaseCall {
        database.collection("feedback").orderBy("createdAt", Query.Direction.DESCENDING).limit(100)
            .get(Source.SERVER).await().documents.mapNotNull {
                Feedback(it.getString("text") ?: return@mapNotNull null, it.instant("createdAt") ?: return@mapNotNull null)
            }
    }

    override suspend fun loadReports(): List<MemberReport> = firebaseCall(30_000) {
        deleteOldReports()
        database.collection("reports").orderBy("createdAt", Query.Direction.DESCENDING).limit(100)
            .get(Source.SERVER).await().documents.mapNotNull { toReport(it) }
    }

    // Anmälningar sparas i högst ett år. De som hör till en avstängning behövs så länge den gäller.
    private suspend fun deleteOldReports() {
        val yearAgo = Timestamp(Timestamp.now().seconds - 365L * 24 * 60 * 60, 0)
        val old = database.collection("reports").whereLessThan("createdAt", yearAgo).limit(300)
            .get(Source.SERVER).await().documents.filter { it.getString("status") != "suspended" }
        if (old.isEmpty()) return
        val batch = database.batch()
        old.forEach { batch.delete(it.reference) }
        batch.commit().await()
    }

    override suspend fun closeReport(report: MemberReport) = handle(report, "closed")

    override suspend fun suspendMember(report: MemberReport) = handle(report, "suspended") {
        it.set(
            suspendedDoc(report),
            mapOf("reason" to report.reason.label, "createdAt" to FieldValue.serverTimestamp())
        )
        it.delete(database.collection("members").document(report.aboutId))

        // Öppnas kontot igen behöver profilen godkännas på nytt
        it.delete(database.collection("approvals").document(report.aboutId))
        repeat(MAX_PHOTOS) { slot ->
            it.delete(
                database.collection("memberPhotos").document(report.aboutId).collection("photos").document("$slot")
            )
        }
    }

    override suspend fun liftSuspension(report: MemberReport) = handle(report, "closed") {
        it.delete(suspendedDoc(report))
    }

    // Ändrar anmälan och det som hör till på en gång
    private suspend fun handle(report: MemberReport, status: String, change: (Transaction) -> Unit = {}) = firebaseCall {
        database.runTransaction { transaction ->
            change(transaction)
            transaction.update(
                reportDoc(report), mapOf("status" to status, "handledAt" to FieldValue.serverTimestamp())
            )
            true
        }.await()
        Unit
    }

    private fun toReport(doc: DocumentSnapshot): MemberReport? {
        return MemberReport(
            id = doc.id,
            aboutId = doc.getString("about") ?: return null,
            aboutName = doc.getString("aboutName").orEmpty(),
            reason = ReportReason.entries.find { it.name == doc.getString("reason") } ?: ReportReason.Other,
            details = doc.getString("details").orEmpty(),
            createdAt = doc.instant("createdAt") ?: return null,
            status = when (doc.getString("status")) {
                "closed" -> ReportStatus.Closed
                "suspended" -> ReportStatus.Suspended
                else -> ReportStatus.New
            }
        )
    }
}
