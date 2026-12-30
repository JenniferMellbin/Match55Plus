package com.example.match55plus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SafetyStoreTest {
    private val eva = exampleProfiles.first { it.name == "Eva" }

    @Test
    fun blockingCanBeUndone() {
        val store = SafetyStore()
        store.block(eva)
        store.block(eva)
        assertEquals(listOf("Eva"), store.blocked.map { it.name })
        store.unblock(store.blocked.single())
        assertFalse(store.isBlocked(eva))
    }

    @Test
    fun unmatchingRemovesTheMatchAndTheChat() {
        val discovery = DiscoveryStore()
        val chats = ChatStore()
        discovery.choose(eva, RelationshipGoal.Both)
        chats.send("Eva", "Hej!")
        discovery.unmatch(eva)
        chats.delete("Eva")
        assertTrue(discovery.matches.isEmpty())
        assertTrue(discovery.hasChosen(eva))
        assertTrue(chats.savedChats().isEmpty())
    }
}
