package com.example.match55plus

import androidx.compose.runtime.mutableStateMapOf
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

// Längsta meddelandet som går att skriva
const val MAX_MESSAGE_LENGTH = 1000

data class ChatMessage(val text: String, val sentAt: Instant) {

    // Klockslaget som visas i samtalet, till exempel 21.05
    val timeLabel: String
        get() {
            val time = sentAt.toLocalDateTime(TimeZone.currentSystemDefault())
            return "${time.hour.toString().padStart(2, '0')}.${time.minute.toString().padStart(2, '0')}"
        }
}

// Håller reda på exempelsamtalen medan appen är igång.
// Inget skickas till någon och inget sparas på telefonen eller i Firebase.
class ChatStore {

    private val conversations = mutableStateMapOf<String, List<ChatMessage>>()

    // Alla meddelanden till en person, det äldsta först
    fun messagesWith(name: String): List<ChatMessage> = conversations[name].orEmpty()

    // Lägger till ett meddelande. Tomma meddelanden ignoreras.
    fun send(name: String, text: String, now: Instant = Clock.System.now()): Boolean {
        val message = text.trim().take(MAX_MESSAGE_LENGTH)
        if (message.isEmpty()) return false
        conversations[name] = messagesWith(name) + ChatMessage(message, now)
        return true
    }

    // Namnen man har skrivit till, det senaste samtalet först
    fun recentNames(): List<String> =
        conversations.entries
            .sortedByDescending { it.value.last().sentAt }
            .map { it.key }
}
