package com.example.match55plus

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.io.IOException
import kotlin.time.Instant
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

// Sparar samtalen i Firestore under memberChats/{användarens id}
class FirebaseMemberChatStore : MemberChatStore {

    // Pekar ut användarens eget dokument i Firestore
    private fun document(userId: String) =
        FirebaseFirestore.getInstance().collection("memberChats").document(userId)

    // Hämtar samtalen, eller en tom lista för ett nytt konto
    override suspend fun load(userId: String): List<SavedChat> = bounded {
        val doc = document(userId).get().await()
        (doc.get("chats") as? List<*>).orEmpty().mapNotNull { item ->
            val chat = item as? Map<*, *>
            val name = chat?.get("name") as? String
            if (chat == null || name == null) {
                null
            } else {
                SavedChat(
                    name = name,
                    messages = (chat["messages"] as? List<*>).orEmpty().mapNotNull { toMessage(it) },
                    unread = chat["unread"] == true
                )
            }
        }
    }

    // Gör om ett sparat meddelande till appens form, eller null om något saknas
    private fun toMessage(item: Any?): ChatMessage? {
        val message = item as? Map<*, *> ?: return null
        val text = message["text"] as? String ?: return null
        val sentAt = message["sentAt"] as? Long ?: return null
        return ChatMessage(
            text = text,
            sentAt = Instant.fromEpochMilliseconds(sentAt),
            fromMe = message["fromMe"] == true
        )
    }

    // Sparar alla samtal. Utan nät skickar Firebase det när nätet är tillbaka.
    override suspend fun save(userId: String, chats: List<SavedChat>) {
        val data = mapOf(
            "chats" to chats.map { chat ->
                mapOf(
                    "name" to chat.name,
                    "unread" to chat.unread,
                    "messages" to chat.messages.map {
                        mapOf(
                            "text" to it.text,
                            "sentAt" to it.sentAt.toEpochMilliseconds(),
                            "fromMe" to it.fromMe
                        )
                    }
                )
            },
            "updatedAt" to FieldValue.serverTimestamp()
        )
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
