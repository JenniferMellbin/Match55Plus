package com.example.match55plus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ProfileDraftTest {
    @Test
    fun requiresNameAndRelationshipGoal() {
        assertNotNull(ProfileDraft(goal = RelationshipGoal.Both).validationError())
        assertNotNull(ProfileDraft(displayName = "Eva").validationError())
        assertNull(ProfileDraft(displayName = "Eva", goal = RelationshipGoal.Both).validationError())
    }

    @Test
    fun optionalFieldsCanBeEmptyForEveryGoal() {
        RelationshipGoal.entries.forEach { goal ->
            assertNull(ProfileDraft(displayName = "Eva", goal = goal).validationError())
        }
    }

    @Test
    fun preservesContentAndTrimsSurroundingWhitespace() {
        val profile = ProfileDraft("  Eva  ", " Göteborg ", " Hej!\nJag gillar djur. ", " Djur, resor ", RelationshipGoal.Friendship)
            .normalized()
        assertEquals("Eva", profile.displayName)
        assertEquals("Göteborg", profile.city)
        assertEquals("Hej!\nJag gillar djur.", profile.introduction)
        assertEquals("Djur, resor", profile.interests)
        assertEquals(RelationshipGoal.Friendship, profile.goal)
    }

    @Test
    fun rejectsOversizedFieldsButAcceptsTheirLimits() {
        val profile = ProfileDraft("a".repeat(50), "b".repeat(80), "c".repeat(500), "d".repeat(200), RelationshipGoal.Love)
        assertNull(profile.validationError())
        assertNotNull(profile.copy(displayName = "a".repeat(51)).validationError())
        assertNotNull(profile.copy(city = "b".repeat(81)).validationError())
        assertNotNull(profile.copy(introduction = "c".repeat(501)).validationError())
        assertNotNull(profile.copy(interests = "d".repeat(201)).validationError())
    }
}
