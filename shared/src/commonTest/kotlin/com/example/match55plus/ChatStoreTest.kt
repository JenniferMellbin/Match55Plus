package com.example.match55plus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.datetime.TimeZone

class ChatStoreTest {
    @Test
    fun blankMessagesAreIgnored() {
        val store = ChatStore()
        assertFalse(store.send("Eva", "   "))
        assertTrue(store.savedChats().isEmpty())
    }

    @Test
    fun conversationShowsTheLatestMessage() {
        val store = ChatStore()
        val eva = Match(exampleProfiles.first { it.name == "Eva" }, RelationshipGoal.Both)
        assertNull(store.conversationWith(eva).lastMessage)
        store.send("Eva", " Hej ", Instant.fromEpochSeconds(1))
        store.send("Eva", "Igen", Instant.fromEpochSeconds(3))
        assertEquals(listOf("Hej", "Igen"), store.messagesWith("Eva").map { it.text })
        assertEquals("Igen", store.conversationWith(eva).lastMessage?.text)
    }

    @Test
    fun olderMessagesShowTheDay() {
        val zone = TimeZone.UTC
        val now = Instant.parse("2026-12-30T10:00:00Z")
        fun label(time: String) = ChatMessage("Hej", Instant.parse(time)).timeLabel(now, zone)
        assertEquals("09.05", label("2026-12-30T09:05:00Z"))
        assertEquals("I går 23.59", label("2026-12-29T23:59:00Z"))
        assertEquals("3 mars 08.00", label("2026-03-03T08:00:00Z"))
    }

    @Test
    fun statusFollowsTheLatestMessage() {
        val store = ChatStore()
        store.receive("Maria", "Hej!", Instant.fromEpochSeconds(1))
        assertEquals(ChatStatus.Unread, store.statusWith("Maria"))
        store.markAsRead("Maria")
        assertEquals(ChatStatus.Read, store.statusWith("Maria"))
        store.send("Maria", "Hej Maria!", Instant.fromEpochSeconds(2))
        assertEquals(ChatStatus.Sent, store.statusWith("Maria"))
    }
}
