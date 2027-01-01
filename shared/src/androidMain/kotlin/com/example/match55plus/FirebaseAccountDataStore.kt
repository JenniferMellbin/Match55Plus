package com.example.match55plus

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.io.encoding.Base64
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

// Tar bort allt som är sparat om användaren: det andra ser, de egna dokumenten och utkastet på telefonen.
// Lägg till nya samlingar här när appen börjar spara mer om en medlem.
class FirebaseAccountDataStore(
    private val drafts: AndroidProfileDraftStore,
    private val activity: MemberActivityStore,
    private val members: MemberService
) : AccountDataStore {

    private val collections = listOf("privateProfiles", "memberActivity", "memberChats", "birthDates", "accountTerms")

    // Raderar allt om användaren, steg för steg. Går något fel stannar det, så att man kan försöka igen.
    override suspend fun deleteAll(userId: String) {
        require(userId.isNotBlank())

        // Blockeringarna ligger hos de andra och hittas bara via den egna listan
        activity.load(userId).blocked.forEach { members.unblock(userId, it.id) }
        members.leave(userId)

        val database = FirebaseFirestore.getInstance()
        withTimeout(20_000) {
            val feedback = database.collection("feedback").whereEqualTo("from", userId).get(Source.SERVER).await()
            val batch = database.batch()
            feedback.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
        }

        // En transaktion tar bort allt eller inget, och misslyckas direkt utan nät
        withTimeout(20_000) {
            database.runTransaction { transaction ->
                collections.forEach { transaction.delete(database.collection(it).document(userId)) }
                true
            }.await()
        }
        drafts.delete(userId)
    }

    // Hämtar allt som finns om medlemmen. Saknas något delvis på grund av nätet misslyckas hela hämtningen,
    // så att kopian aldrig ser komplett ut när den inte är det.
    override suspend fun loadAll(userId: String): DataExport = firebaseCall(120_000) {
        val database = FirebaseFirestore.getInstance()

        // Ett dokument som en lista med namn och värde
        suspend fun section(title: String, collection: String, vararg hidden: String): ExportSection {
            val data = database.collection(collection).document(userId).get(Source.SERVER).await().data.orEmpty()
            return ExportSection(title, rowsOf(data - hidden.toSet()))
        }

        val sections = mutableListOf(accountSection())
        sections += section("Födelsedatum", "birthDates")
        sections += section("Om mig", "privateProfiles", "photoPath")
        sections += section("Profilen som andra ser", "members", "thumb", "photoIds")
        sections += section("Villkor när kontot skapades", "accountTerms")
        sections += section("Samtycke", "consents")
        sections += section("Granskning av profilen", "approvals")
        sections += section("Mina val, blockeringar och filter", "memberActivity")
        sections += section("Samtal med exempelpersoner", "memberChats")

        // Medlemmar jag har valt
        val likes = database.collection("likes").document(userId).collection("sent").get(Source.SERVER).await()
        sections += ExportSection("Medlemmar jag har valt", likes.documents.map { it.id to readable(it.data.orEmpty()) })

        // Medlemmar som har gillat mig
        val liked = database.collection("likedBy").document(userId).collection("from").get(Source.SERVER).await()
        sections += ExportSection("Medlemmar som har gillat mig", liked.documents.map { it.id to readable(it.data.orEmpty()) })

        // Matchningar med alla meddelanden, även den andras, eftersom de är en del av samtalet
        val matches = database.collection("matches").whereArrayContains("members", userId).get(Source.SERVER).await()
        val sounds = mutableListOf<ExportSound>()
        matches.documents.filter { it.getString("closedBy") == null }.forEach { match ->
            val other = (match.get("members") as? List<*>).orEmpty().firstOrNull { it != userId }?.toString().orEmpty()
            val name = members.loadMember(other)?.name ?: "En medlem"
            val messages = match.reference.collection("messages").orderBy("sentAt").get(Source.SERVER).await()
            sections += ExportSection(
                "Samtal med $name",
                listOf("Matchade" to readable(match.get("createdAt"))) + messages.documents.map {
                    val from = if (it.getString("from") == userId) "Jag" else name
                    "$from, ${readable(it.get("sentAt"))}" to it.getString("text").orEmpty()
                }
            )
            messages.documents.filter { it.contains("seconds") }.forEach {
                val sound = match.reference.collection("audio").document(it.id).get(Source.SERVER).await().getBlob("sound")
                val from = if (it.getString("from") == userId) "Jag till $name" else "$name till mig"
                if (sound != null) {
                    sounds += ExportSound("$from, ${readable(it.get("sentAt"))}", Base64.encode(sound.toBytes()))
                }
            }
        }

        val reports = database.collection("reports").whereEqualTo("from", userId).get(Source.SERVER).await()
        sections += ExportSection(
            "Anmälningar jag har skickat",
            reports.documents.map { readable(it.get("createdAt")) to readable(it.data.orEmpty() - setOf("from", "createdAt")) }
        )

        val feedback = database.collection("feedback").whereEqualTo("from", userId).get(Source.SERVER).await()
        sections += ExportSection(
            "Synpunkter jag har skickat",
            feedback.documents.map { readable(it.get("createdAt")) to it.getString("text").orEmpty() }
        )

        // Bilderna finns på telefonen, eller på kontot om de har visats för andra
        val photos = drafts.load(userId)?.photos.orEmpty().ifEmpty {
            (0 until MAX_PHOTOS).mapNotNull { members.loadPhoto(userId, it) }
        }
        DataExport(sections, photos, sounds)
    }

    // Uppgifterna om själva inloggningen
    private fun accountSection(): ExportSection {
        val user = FirebaseAuth.getInstance().currentUser
        return ExportSection(
            "Konto",
            listOfNotNull(
                user?.uid?.let { "Kontonummer" to it },
                user?.email?.let { "E-postadress" to it },
                user?.metadata?.let { "Skapat" to dateText(it.creationTimestamp) },
                user?.metadata?.let { "Senaste inloggning" to dateText(it.lastSignInTimestamp) },
                user?.providerData?.map { it.providerId }?.filter { it != "firebase" }
                    ?.let { "Loggar in med" to it.joinToString() }
            )
        )
    }

    // Gör om ett dokument till rader med svenska namn, i bokstavsordning
    private fun rowsOf(data: Map<String, Any?>): List<Pair<String, String>> =
        data.toSortedMap().map { (name, value) -> (labels[name] ?: name) to readable(value) }

    // Gör om värdena i databasen till vanlig text
    private fun readable(value: Any?): String = when (value) {
        null -> ""
        is Timestamp -> dateText(value.toDate().time)
        is Map<*, *> -> value.entries.joinToString("\n") { (name, item) -> "${labels[name] ?: name}: ${readable(item)}" }
        is List<*> -> value.joinToString("\n\n") { readable(it) }
        true -> "Ja"
        false -> "Nej"
        else -> value.toString()
    }

    // Gör om en tid till text, till exempel "2026-12-31 18:30"
    private fun dateText(milliseconds: Long): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.forLanguageTag("sv")).format(Date(milliseconds))

    // Svenska namn på fälten i databasen
    private val labels = mapOf(
        "displayName" to "Namn", "age" to "Ålder", "gender" to "Jag är", "city" to "Ort", "county" to "Län",
        "introduction" to "Presentation", "interests" to "Intressen", "goal" to "Söker", "visible" to "Synlig",
        "updatedAt" to "Ändrad", "createdAt" to "Sparad", "acceptedAt" to "Godkänt", "version" to "Version av villkoren",
        "sensitive" to "Ja till att använda känsliga uppgifter", "year" to "År", "month" to "Månad", "day" to "Dag",
        "choices" to "Val", "blocked" to "Blockerade", "seeking" to "Vill träffa", "minAge" to "Lägsta ålder",
        "maxAge" to "Högsta ålder", "maxDistance" to "Längsta avstånd i kilometer", "chats" to "Samtal",
        "messages" to "Meddelanden", "text" to "Text", "fromMe" to "Från mig", "sentAt" to "Skickat", "unread" to "Oläst",
        "name" to "Namn", "id" to "Medlem", "about" to "Gäller medlem", "aboutName" to "Gäller", "reason" to "Orsak",
        "details" to "Beskrivning", "status" to "Läge", "handledAt" to "Hanterad"
    )
}
