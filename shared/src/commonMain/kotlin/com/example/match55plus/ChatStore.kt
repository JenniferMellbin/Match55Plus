package com.example.match55plus

import androidx.compose.runtime.mutableStateMapOf
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toLocalDateTime

// Längsta meddelandet som går att skriva
const val MAX_MESSAGE_LENGTH = 1000

// Så många meddelanden i rad går att skicka utan svar
internal const val MAX_UNANSWERED = 10

// Räknar de egna meddelandena sedan den andra senast skrev
internal fun unanswered(messages: List<ChatMessage>): Int =
    messages.asReversed().take(MAX_UNANSWERED).takeWhile { it.fromMe }.size

// Visas under det senaste meddelandet i listan
enum class ChatStatus(val label: String) {
    Unread("Oläst"),
    Read("Läst"),
    Sent("Skickat")
}

private val shortMonths = listOf("jan", "feb", "mars", "apr", "maj", "juni", "juli", "aug", "sep", "okt", "nov", "dec")

// Ett meddelande i ett samtal, med text eller röst
data class ChatMessage(
    val text: String,
    val sentAt: Instant,
    val fromMe: Boolean = true,

    // Meddelandet är inte framme än, till exempel när nätet saknas
    val pending: Boolean = false,

    // Finns bara när meddelandet är inspelat
    val voice: VoiceNote? = null
) {

    // Klockslaget, till exempel "21.05". Äldre meddelanden får även dagen.
    fun timeLabel(
        now: Instant = Clock.System.now(),
        zone: TimeZone = TimeZone.currentSystemDefault()
    ): String {
        val time = sentAt.toLocalDateTime(zone)
        val clock = "${time.hour.toString().padStart(2, '0')}.${time.minute.toString().padStart(2, '0')}"
        val daysAgo = time.date.daysUntil(now.toLocalDateTime(zone).date)
        return when {
            daysAgo <= 0 -> clock
            daysAgo == 1 -> "I går $clock"
            else -> "${time.date.day} ${shortMonths[time.date.month.ordinal]} $clock"
        }
    }
}

// Håller reda på samtalen med exempelpersoner. App.kt sparar dem på användarens konto.
// Inget skickas till någon annan. Samtal mellan medlemmar finns i MemberStore.
internal class ChatStore {

    private val conversations = mutableStateMapOf<String, List<ChatMessage>>()

    // De som har skrivit något du inte har läst
    private val unreadIds = mutableStateMapOf<String, Boolean>()

    // Alla meddelanden till en person, det äldsta först
    fun messagesWith(id: String): List<ChatMessage> = conversations[id].orEmpty()

    // Lägger till ett meddelande. Tomma meddelanden ignoreras.
    fun send(id: String, text: String, now: Instant = Clock.System.now()): Boolean {
        val message = text.trim().take(MAX_MESSAGE_LENGTH)
        if (message.isEmpty()) return false
        conversations[id] = messagesWith(id) + ChatMessage(message, now)
        unreadIds.remove(id)
        return true
    }

    // Testljud stannar i minnet och följer aldrig med till kontot.
    fun tryVoice(id: String, clip: VoiceClip) {
        val note = VoiceNote("test", clip.seconds, clip)
        conversations[id] = messagesWith(id) + ChatMessage(VOICE_LABEL, Clock.System.now(), voice = note)
        unreadIds.remove(id)
    }

    // Lägger till ett meddelande från den andra personen
    fun receive(id: String, text: String, now: Instant = Clock.System.now()) {
        conversations[id] = messagesWith(id) + ChatMessage(text, now, fromMe = false)
        unreadIds[id] = true
    }

    // Tar bort hela samtalet
    fun delete(id: String) {
        conversations.remove(id)
        unreadIds.remove(id)
    }

    // Samtalen i den form som sparas på kontot
    fun savedChats(): List<SavedChat> = conversations.map { (id, messages) ->
        SavedChat(id, messages.filter { it.voice == null }.takeLast(MAX_SAVED_MESSAGES), unreadIds[id] == true)
    }

    // Lägger tillbaka sparade samtal när användaren loggar in
    fun restore(saved: List<SavedChat>) {
        clear()
        saved.filter { it.messages.isNotEmpty() }.forEach { chat ->
            conversations[chat.id] = chat.messages
            if (chat.unread) unreadIds[chat.id] = true
        }
    }

    // Tar bort alla samtal
    fun clear() {
        conversations.clear()
        unreadIds.clear()
    }

    // Anropas när samtalet öppnas
    fun markAsRead(id: String) {
        unreadIds.remove(id)
    }

    // Visar om det senaste meddelandet är oläst, läst eller skickat
    fun statusWith(id: String): ChatStatus = when {
        unreadIds[id] == true -> ChatStatus.Unread
        messagesWith(id).lastOrNull()?.fromMe == true -> ChatStatus.Sent
        else -> ChatStatus.Read
    }

    // Matchningen tillsammans med det senaste meddelandet
    fun conversationWith(match: Match): Conversation {
        val id = match.profile.id
        return Conversation(match, statusWith(id), messagesWith(id).lastOrNull())
    }
}

// Maria skriver först när hon blir en matchning, för att visa hur Oläst ser ut
internal fun ChatStore.addExampleMessage(match: Match) {
    val id = match.profile.id
    if (id == "Maria" && messagesWith(id).isEmpty()) {
        receive(id, "Hej! Jag älskar att dansa. Vilken musik tycker du om?")
    }
}
