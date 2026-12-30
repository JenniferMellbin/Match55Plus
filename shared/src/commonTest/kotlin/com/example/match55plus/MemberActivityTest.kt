package com.example.match55plus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant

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
        assertTrue(after.canStartOver())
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
        assertTrue(chats.savedChats().isEmpty())
    }

    @Test
    fun seekingDecidesWhoIsShown() {
        assertEquals(listOf(eva), listOf(eva, lars).filter { Seeking.Women.includes(it.gender) })
        assertEquals(listOf(lars), listOf(eva, lars).filter { Seeking.Men.includes(it.gender) })
        assertEquals(listOf(eva, lars), listOf(eva, lars).filter { Seeking.Both.includes(it.gender) })
        assertEquals(Seeking.Both, MemberActivity().search.seeking)
    }

    @Test
    fun searchUsesAgeGenderAndGoal() {
        val search = SearchPreferences(RelationshipGoal.Friendship, Seeking.Men, 60, 70)
        val person = lars.copy(age = 64, gender = Gender.Man, goal = RelationshipGoal.Friendship)
        assertTrue(search.matches(person))
        assertTrue(search.matches(person.copy(goal = RelationshipGoal.Both)))
        assertFalse(search.matches(person.copy(goal = RelationshipGoal.Love)))
        assertFalse(search.matches(person.copy(gender = Gender.Woman)))
        assertFalse(search.matches(person.copy(age = 59)))
    }

    @Test
    fun searchCanBeLimitedToOneCounty() {
        val person = lars.copy(county = "Skåne")
        assertTrue(SearchPreferences().matches(person))
        assertTrue(SearchPreferences(county = "Skåne").matches(person))
        assertFalse(SearchPreferences(county = "Dalarna").matches(person))
        assertEquals(21, counties.size)
    }

    @Test
    fun otherIsOnlyShownToThoseWhoWantToMeetBoth() {
        assertFalse(Seeking.Women.includes(Gender.Other))
        assertFalse(Seeking.Men.includes(Gender.Other))
        assertTrue(Seeking.Both.includes(Gender.Other))
    }

    @Test
    fun interestsCanBeToggledUpToFive() {
        assertEquals("Dans", toggleInterest("", "Dans"))
        assertEquals("", toggleInterest("Dans", "Dans"))
        assertEquals("Djur · Resor · Dans", toggleInterest("Djur, Resor", "Dans"))
        val five = "Dans · Djur · Film · Konst · Musik"
        assertEquals(five, toggleInterest(five, "Resor"))
        assertEquals(4, parseInterests(toggleInterest(five, "Film")).size)
    }

    @Test
    fun chatsComeBackAfterRestart() {
        val before = ChatStore()
        before.send("Eva", "Hej!", Instant.fromEpochMilliseconds(1_000))
        before.receive("Maria", "Hej du!", Instant.fromEpochMilliseconds(2_000))
        val after = ChatStore()
        after.restore(before.savedChats())
        assertEquals(setOf("Maria", "Eva"), after.savedChats().map { it.id }.toSet())
        assertEquals(before.messagesWith("Eva"), after.messagesWith("Eva"))
        assertEquals(ChatStatus.Unread, after.statusWith("Maria"))
        assertEquals(ChatStatus.Sent, after.statusWith("Eva"))
    }

    @Test
    fun blockedPeopleStayBlockedAfterRestart() {
        val before = SafetyStore()
        before.block(eva)
        val after = SafetyStore()
        after.restore(before.savedBlocks())
        assertEquals(listOf(BlockedPerson("Eva", "Eva")), after.blocked)
        assertTrue(after.isBlocked(eva))
    }
}
