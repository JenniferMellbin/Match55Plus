package com.example.match55plus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant

class ChatStoreTest {
    @Test
    fun blankMessagesAreIgnored() {
        val store = ChatStore()
        assertFalse(store.send("Eva", "   "))
        assertTrue(store.recentNames().isEmpty())
    }

    @Test
    fun latestConversationComesFirst() {
        val store = ChatStore()
        store.send("Eva", " Hej ", Instant.fromEpochSeconds(1))
        store.send("Lars", "Hej", Instant.fromEpochSeconds(2))
        assertEquals(listOf("Lars", "Eva"), store.recentNames())
        store.send("Eva", "Igen", Instant.fromEpochSeconds(3))
        assertEquals(listOf("Eva", "Lars"), store.recentNames())
        assertEquals(listOf("Hej", "Igen"), store.messagesWith("Eva").map { it.text })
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
