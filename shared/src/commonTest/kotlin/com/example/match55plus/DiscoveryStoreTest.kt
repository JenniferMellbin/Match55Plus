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
    fun answeringAnIncomingLikeSeparatesItFromPendingLikes() {
        val store = DiscoveryStore()
        val like = Match(first, requireNotNull(first.example?.likesYouFor))
        assertTrue(store.isWaitingForAnswer(like))
        assertTrue(store.matches.isEmpty())
        store.answer(first, like.goal)
        assertFalse(store.isWaitingForAnswer(like))
        assertEquals(listOf(like), store.matches)
        val restored = DiscoveryStore().apply { restore(store.savedChoices()) }
        assertFalse(restored.isWaitingForAnswer(like))
        assertEquals(listOf(like), restored.matches)
        restored.unmatch(first)
        assertFalse(restored.isWaitingForAnswer(like))
        assertTrue(restored.matches.isEmpty())
    }

    @Test
    fun decliningALikeRemovesItFromBothLists() {
        val store = DiscoveryStore()
        val like = Match(first, requireNotNull(first.example?.likesYouFor))
        store.answer(first, null)
        assertFalse(store.isWaitingForAnswer(like))
        assertTrue(store.matches.isEmpty())
    }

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
    fun startingOverKeepsMatchesAndShowsEveryoneElse() {
        val store = DiscoveryStore()
        val maria = exampleProfiles.first { it.name == "Maria" }
        val anders = exampleProfiles.first { it.name == "Anders" }
        val goran = exampleProfiles.first { it.name == "Göran" }
        store.choose(first, null)
        store.choose(second, RelationshipGoal.Friendship)
        store.choose(anders, RelationshipGoal.Both)
        store.choose(maria, RelationshipGoal.Friendship)
        store.choose(goran, RelationshipGoal.Love)
        store.unmatch(goran)
        assertTrue(store.canStartOver())
        store.startOver()

        // Överhoppade och de som inte valde dig kommer tillbaka
        listOf(first, anders, maria).forEach { assertFalse(store.hasChosen(it)) }

        // Matchningen ligger kvar och den avmatchade kommer inte tillbaka
        assertEquals(listOf(second), store.matches.map { it.profile })
        assertTrue(store.hasChosen(goran))
        assertFalse(store.canStartOver())
    }

    // En riktig medlem, till skillnad från exempelpersonerna
    private fun member(id: String) = first.copy(id = id, name = "Anna", example = null)

    @Test
    fun choicesOfMembersWaitUntilTheyHaveArrived() {
        val store = DiscoveryStore()
        store.choose(first, RelationshipGoal.Love)
        assertNull(store.choose(member("a"), RelationshipGoal.Love))
        assertEquals(listOf("a"), store.unsentChoices.map { it.id })

        // Det som inte kom fram finns kvar efter en omstart
        val after = DiscoveryStore()
        after.restore(store.savedChoices())
        after.markAsSent(after.unsentChoices.single())
        assertTrue(after.unsentChoices.isEmpty())
        assertTrue(after.hasChosen(member("a")))
    }

    @Test
    fun matchedMembersStayWhenStartingOver() {
        val store = DiscoveryStore()
        listOf("a", "b", "c").forEach { store.choose(member(it), RelationshipGoal.Both) }
        store.unmatch(member("c"))
        store.startOver(matchedMembers = setOf("a"))
        assertTrue(store.hasChosen(member("a")))
        assertFalse(store.hasChosen(member("b")))
        assertTrue(store.hasUnmatched("c"))
    }

    @Test
    fun resettingExamplesKeepsChoicesOfMembers() {
        val store = DiscoveryStore()
        store.choose(second, RelationshipGoal.Friendship)
        store.choose(member("a"), RelationshipGoal.Love)
        store.resetExamples()
        assertTrue(store.matches.isEmpty())
        assertFalse(store.hasChosen(second))
        assertTrue(store.hasChosen(member("a")))
    }

    @Test
    fun oldestSkippedAreForgottenFirst() {
        val store = DiscoveryStore()
        store.choose(member("vald"), RelationshipGoal.Love)
        repeat(MAX_SAVED_CHOICES) { store.choose(member("hoppad$it"), null) }
        val saved = store.savedChoices().map { it.id }
        assertEquals(MAX_SAVED_CHOICES, saved.size)
        assertTrue("vald" in saved)
        assertFalse("hoppad0" in saved)
    }

    @Test
    fun answeringALikeCanChangeAnEarlierChoice() {
        val store = DiscoveryStore()
        val like = Match(member("a"), RelationshipGoal.Love)
        assertTrue(store.isWaitingForAnswer(like))

        // Olika val ger ingen matchning, så då kan man ändra sig
        store.choose(member("a"), RelationshipGoal.Friendship)
        assertTrue(store.isWaitingForAnswer(like))
        store.answer(member("a"), RelationshipGoal.Love)
        assertFalse(store.isWaitingForAnswer(like))
        assertEquals(RelationshipGoal.Love, store.unsentChoices.single().goal)

        // Efter nej tack kommer personen tillbaka bara om den gillar dig igen
        store.answer(member("a"), null)
        assertFalse(store.isWaitingForAnswer(like))
        store.markAsSent(store.unsentChoices.single())
        assertTrue(store.isWaitingForAnswer(like))

        // Den man har avmatchat kommer inte tillbaka
        store.unmatch(member("a"))
        assertFalse(store.isWaitingForAnswer(like))
        store.answer(member("a"), RelationshipGoal.Love)
        assertTrue(store.hasUnmatched("a"))
    }
}
