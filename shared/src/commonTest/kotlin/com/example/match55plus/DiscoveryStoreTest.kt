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
    fun bothMustChooseEachOtherForTheSameThing() {
        val store = DiscoveryStore()
        val maria = exampleProfiles.first { it.name == "Maria" }
        val anders = exampleProfiles.first { it.name == "Anders" }

        // Maria vill ha kärlek, inte vänskap. Anders har inte valt dig.
        assertNull(store.choose(maria, RelationshipGoal.Friendship))
        assertNull(store.choose(anders, RelationshipGoal.Love))
        assertTrue(store.matches.isEmpty())
        assertTrue(store.hasChosen(anders))
    }

    @Test
    fun choosingBothMatchesFriendshipAndLove() {
        val both = RelationshipGoal.Both
        val love = RelationshipGoal.Love
        val friendship = RelationshipGoal.Friendship
        assertEquals(both, commonGoal(both, both))
        assertEquals(love, commonGoal(both, love))
        assertEquals(friendship, commonGoal(friendship, both))
        assertNull(commonGoal(friendship, love))
        assertNull(commonGoal(both, null))
    }

    @Test
    fun skippedProfilesCanBeShownAgainWithoutLosingMatches() {
        val store = DiscoveryStore()
        store.choose(first, null)
        store.choose(second, RelationshipGoal.Friendship)
        assertTrue(store.hasSkipped)
        store.showSkippedAgain()
        assertFalse(store.hasChosen(first))
        assertTrue(store.hasChosen(second))
        assertEquals(1, store.matches.size)
    }
}
