package com.example.match55plus

// Så många av de senaste meddelandena sparas i varje samtal
const val MAX_SAVED_MESSAGES = 100

// Ett samtal i den form som sparas på kontot
data class SavedChat(
    val name: String,
    val messages: List<ChatMessage>,
    val unread: Boolean = false
)

// Sparar exempelsamtalen privat på användarens konto.
// Inget skickas till någon annan. Riktiga samtal mellan två medlemmar byggs senare.
interface MemberChatStore {

    // Hämtar samtalen, eller en tom lista för ett nytt konto
    suspend fun load(userId: String): List<SavedChat>

    // Ersätter samtalen som var sparade tidigare
    suspend fun save(userId: String, chats: List<SavedChat>)
}
