package com.example.match55plus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DiscoveryStoreTest {
    private val first = exampleProfiles[0]
    private val second = exampleProfiles[1]

    @Test
    fun onlyChosenProfilesBecomeMatches() {
        val store = DiscoveryStore()
        assertNull(store.choose(first, null))
        store.choose(second, RelationshipGoal.Friendship)
        assertEquals(listOf(second), store.matches.map { it.profile })
        assertEquals(RelationshipGoal.Friendship, store.matches.single().goal)
    }

    @Test
    fun skippedProfilesCanBeShownAgainWithoutLosingMatches() {
        val store = DiscoveryStore()
        store.choose(first, null)
        store.choose(second, RelationshipGoal.Love)
        assertTrue(store.hasSkipped)
        store.showSkippedAgain()
        assertFalse(store.hasChosen(first))
        assertTrue(store.hasChosen(second))
        assertEquals(1, store.matches.size)
    }
}
