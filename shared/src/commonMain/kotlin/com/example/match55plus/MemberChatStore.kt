package com.example.match55plus

// Så många av de senaste meddelandena sparas i varje exempelsamtal
const val MAX_SAVED_MESSAGES = 100

// Ett exempelsamtal i den form som sparas på kontot
data class SavedChat(
    val id: String,
    val messages: List<ChatMessage>,
    val unread: Boolean = false
)

// Sparar samtalen med exempelpersoner privat på användarens konto.
// Inget skickas till någon annan. Samtal mellan medlemmar finns i MemberService.
interface MemberChatStore {

    // Hämtar samtalen, eller en tom lista för ett nytt konto
    suspend fun load(userId: String): List<SavedChat>

    // Ersätter samtalen som var sparade tidigare
    suspend fun save(userId: String, chats: List<SavedChat>)
}
