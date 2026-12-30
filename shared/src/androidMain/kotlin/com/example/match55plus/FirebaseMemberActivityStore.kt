package com.example.match55plus

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.io.IOException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

// Sparar val och blockeringar i Firestore under memberActivity/{användarens id}
class FirebaseMemberActivityStore : MemberActivityStore {

    // Pekar ut användarens eget dokument i Firestore
    private fun document(userId: String) =
        FirebaseFirestore.getInstance().collection("memberActivity").document(userId)

    // Hämtar valen och blockeringarna, eller tomma listor för ett nytt konto
    override suspend fun load(userId: String): MemberActivity = bounded {
        val doc = document(userId).get().await()
        val choices = (doc.get("choices") as? List<*>).orEmpty().mapNotNull { item ->
            val choice = item as? Map<*, *>
            // Fältet heter name sedan tiden då det bara fanns exempelpersoner
            val id = choice?.get("name") as? String
            if (choice == null || id == null) {
                null
            } else {
                SavedChoice(
                    id = id,
                    goal = RelationshipGoal.entries.find { it.name == choice["goal"] },
                    unmatched = choice["unmatched"] == true,
                    sent = choice["sent"] != false
                )
            }
        }
        val blocked = (doc.get("blocked") as? List<*>).orEmpty().mapNotNull { toBlockedPerson(it) }
        // Äldre konton saknar vissa val och får då samma som ett nytt konto
        val standard = SearchPreferences()
        val search = SearchPreferences(
            goal = RelationshipGoal.entries.find { it.name == doc.getString("goal") } ?: standard.goal,
            seeking = Seeking.entries.find { it.name == doc.getString("seeking") } ?: standard.seeking,
            minAge = doc.getLong("minAge")?.toInt() ?: standard.minAge,
            maxAge = doc.getLong("maxAge")?.toInt() ?: standard.maxAge,
            maxDistance = doc.getLong("maxDistance")?.toInt() ?: standard.maxDistance
        )
        MemberActivity(choices, blocked, search)
    }

    // En exempelperson är sparad som bara ett namn och en medlem med både id och namn
    private fun toBlockedPerson(item: Any?): BlockedPerson? = when (item) {
        is String -> BlockedPerson(id = item, name = item)
        is Map<*, *> -> (item["id"] as? String)?.let { BlockedPerson(it, item["name"] as? String ?: "Medlem") }
        else -> null
    }

    // Sparar allt i ett dokument. Utan nät skickar Firebase det när nätet är tillbaka.
    override suspend fun save(userId: String, activity: MemberActivity) {
        val data = mapOf(
            "choices" to activity.choices.map {
                mapOf("name" to it.id, "goal" to it.goal?.name, "unmatched" to it.unmatched, "sent" to it.sent)
            },
            "blocked" to activity.blocked.map {
                if (it.id == it.name) it.name else mapOf("id" to it.id, "name" to it.name)
            },
            "seeking" to activity.search.seeking.name,
            "goal" to activity.search.goal.name,
            "minAge" to activity.search.minAge,
            "maxAge" to activity.search.maxAge,
            "updatedAt" to FieldValue.serverTimestamp()
        ) + if (activity.search.maxDistance == 0) {
            // Hela Sverige är standard och behöver inte sparas
            emptyMap()
        } else {
            mapOf("maxDistance" to activity.search.maxDistance)
        }
        bounded { document(userId).set(data).await() }
    }

    // Avbryter väntan om Firebase inte svarar
    private suspend fun <T> bounded(block: suspend () -> T): T = try {
        withTimeout(15_000) { block() }
    } catch (timeout: TimeoutCancellationException) {
        currentCoroutineContext().ensureActive()
        throw IOException("Firebase svarade inte i tid", timeout)
    }
}
