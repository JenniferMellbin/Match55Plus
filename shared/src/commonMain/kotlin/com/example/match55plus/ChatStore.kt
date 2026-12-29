package com.example.match55plus

import androidx.compose.runtime.mutableStateMapOf
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

// Längsta meddelandet som går att skriva
const val MAX_MESSAGE_LENGTH = 1000

// Visas under det senaste meddelandet i listan
enum class ChatStatus(val label: String) {
    Unread("Oläst"),
    Read("Läst"),
    Sent("Skickat")
}

data class ChatMessage(
    val text: String,
    val sentAt: Instant,
    val fromMe: Boolean = true
) {

    // Klockslaget som visas i samtalet, till exempel 21.05
    val timeLabel: String
        get() {
            val time = sentAt.toLocalDateTime(TimeZone.currentSystemDefault())
            return "${time.hour.toString().padStart(2, '0')}.${time.minute.toString().padStart(2, '0')}"
        }
}

// Håller reda på exempelsamtalen. App.kt sparar dem på användarens konto.
// Inget skickas till någon annan.
class ChatStore {

    private val conversations = mutableStateMapOf<String, List<ChatMessage>>()

    // Namnen på dem som har skrivit något du inte har läst
    private val unreadNames = mutableStateMapOf<String, Boolean>()

    // Alla meddelanden till en person, det äldsta först
    fun messagesWith(name: String): List<ChatMessage> = conversations[name].orEmpty()

    // Lägger till ett meddelande. Tomma meddelanden ignoreras.
    fun send(name: String, text: String, now: Instant = Clock.System.now()): Boolean {
        val message = text.trim().take(MAX_MESSAGE_LENGTH)
        if (message.isEmpty()) return false
        conversations[name] = messagesWith(name) + ChatMessage(message, now)
        unreadNames.remove(name)
        return true
    }

    // Lägger till ett meddelande från den andra personen
    fun receive(name: String, text: String, now: Instant = Clock.System.now()) {
        conversations[name] = messagesWith(name) + ChatMessage(text, now, fromMe = false)
        unreadNames[name] = true
    }

    // Tar bort hela samtalet
    fun delete(name: String) {
        conversations.remove(name)
        unreadNames.remove(name)
    }

    // Samtalen i den form som sparas på kontot
    fun savedChats(): List<SavedChat> = conversations.map { (name, messages) ->
        SavedChat(name, messages.takeLast(MAX_SAVED_MESSAGES), unreadNames[name] == true)
    }

    // Lägger tillbaka sparade samtal när användaren loggar in
    fun restore(saved: List<SavedChat>) {
        clear()
        saved.filter { it.messages.isNotEmpty() }.forEach { chat ->
            conversations[chat.name] = chat.messages
            if (chat.unread) unreadNames[chat.name] = true
        }
    }

    // Tar bort alla samtal
    fun clear() {
        conversations.clear()
        unreadNames.clear()
    }

    // Anropas när samtalet öppnas
    fun markAsRead(name: String) {
        unreadNames.remove(name)
    }

    // Visar om det senaste meddelandet är oläst, läst eller skickat
    fun statusWith(name: String): ChatStatus = when {
        unreadNames[name] == true -> ChatStatus.Unread
        messagesWith(name).lastOrNull()?.fromMe == true -> ChatStatus.Sent
        else -> ChatStatus.Read
    }

    // Namnen man har skrivit till, det senaste samtalet först
    fun recentNames(): List<String> =
        conversations.entries
            .sortedByDescending { it.value.last().sentAt }
            .map { it.key }
}

// Maria skriver först när hon blir en matchning, för att visa hur Oläst ser ut
internal fun ChatStore.addExampleMessage(match: ExampleMatch) {
    val name = match.profile.name
    if (name == "Maria" && messagesWith(name).isEmpty()) {
        receive(name, "Hej! Jag älskar att dansa. Vilken musik tycker du om?")
    }
}
