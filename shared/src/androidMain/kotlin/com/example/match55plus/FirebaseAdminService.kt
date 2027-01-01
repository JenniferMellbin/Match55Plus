package com.example.match55plus

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.AggregateSource
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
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

    override suspend fun overview(): AdminOverview = firebaseCall {
        val uid = checkNotNull(FirebaseAuth.getInstance().currentUser).uid
        val admin = database.collection("admins").document(uid).get(Source.SERVER).await()
        check(admin.exists())
        val stats = admin.instant("statistics.updated")?.let { time ->
            AdminStatistics(
                admin.getLong("statistics.accounts") ?: return@let null,
                admin.getLong("statistics.love") ?: return@let null,
                admin.getLong("statistics.friendship") ?: return@let null,
                admin.getLong("statistics.both") ?: return@let null, time
            )
        }
        coroutineScope {
            suspend fun Query.total() = count().get(AggregateSource.SERVER).await().count
            val waiting = async { database.collection("approvals").whereEqualTo("status", "waiting").total() }
            val reports = async { database.collection("reports").whereEqualTo("status", "new").total() }
            val suspended = async { database.collection("suspended").total() }
            AdminOverview(waiting.await(), reports.await(), suspended.await(), stats)
        }
    }

    override suspend fun loadWaitingProfiles(): List<Person> = firebaseCall(30_000) {
        database.collection("approvals").whereEqualTo("status", "waiting")
            .get(Source.SERVER).await().documents.sortedBy { it.instant("createdAt") }
            .asSequence().take(50).toList().mapNotNull { toPerson(database.collection("members").document(it.id).get(Source.SERVER).await()) }
    }

    // Svaret och profilen ändras på en gång, så att en godkänd profil alltid syns
    override suspend fun reviewProfile(memberId: String, approved: Boolean) = firebaseCall {
        database.runTransaction { transaction ->
            val approval = database.collection("approvals").document(memberId)
            check(transaction.get(approval).getString("status") == "waiting")
            check(!transaction.get(database.collection("suspended").document(memberId)).exists())
            transaction.update(
                approval,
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
        val reports = database.collection("reports")
        val active = reports.whereIn("status", listOf("new", "suspended")).get(Source.SERVER).await()
        val recent = reports.orderBy("createdAt", Query.Direction.DESCENDING).limit(100).get(Source.SERVER).await()
        (recent.documents + active.documents).distinctBy { it.id }.mapNotNull { toReport(it) }
            .sortedByDescending { it.createdAt }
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
            val current = transaction.get(reportDoc(report))
            val reopening = report.status == ReportStatus.Suspended
            check(current.getString("status") == if (reopening) "suspended" else "new")
            check(current.getString("about") == report.aboutId)
            if (status == "suspended") check(!transaction.get(suspendedDoc(report)).exists())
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
