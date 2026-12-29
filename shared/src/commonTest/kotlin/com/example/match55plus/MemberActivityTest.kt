package com.example.match55plus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MemberActivityTest {
    private val eva = exampleProfiles.first { it.name == "Eva" }
    private val lars = exampleProfiles.first { it.name == "Lars" }
    private val maria = exampleProfiles.first { it.name == "Maria" }

    @Test
    fun choicesAndMatchesComeBackAfterRestart() {
        val before = DiscoveryStore()
        before.choose(eva, RelationshipGoal.Both)
        before.choose(lars, RelationshipGoal.Friendship)
        before.choose(maria, null)
        before.unmatch(eva)

        val after = DiscoveryStore()
        after.restore(before.savedChoices())
        assertEquals(before.matches, after.matches)
        assertEquals(listOf(lars), after.matches.map { it.profile })
        assertTrue(after.hasChosen(eva))
        assertTrue(after.hasSkipped)
    }

    @Test
    fun startingOverClearsEverything() {
        val discovery = DiscoveryStore()
        val chats = ChatStore()
        discovery.choose(eva, RelationshipGoal.Both)
        chats.send("Eva", "Hej!")
        discovery.restore(emptyList())
        chats.clear()
        assertTrue(discovery.savedChoices().isEmpty())
        assertTrue(chats.recentNames().isEmpty())
    }

    @Test
    fun blockedPeopleStayBlockedAfterRestart() {
        val before = SafetyStore()
        before.block(eva)
        val after = SafetyStore()
        after.restore(before.savedNames() + "Finns inte")
        assertEquals(listOf(eva), after.blocked)
    }
}
