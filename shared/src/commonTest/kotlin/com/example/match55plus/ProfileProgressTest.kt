package com.example.match55plus

import kotlin.test.Test
import kotlin.test.assertEquals

class ProfileProgressTest {
    private val complete = ProfileDraft(
        displayName = "Anna",
        city = "Malmö",
        introduction = "Jag tycker om morgonpromenader.",
        interests = "Resor, Djur",
        photos = listOf("bild"),
        gender = Gender.Woman
    )

    @Test
    fun newProfileIsMissingEverythingWithTheNameFirst() {
        assertEquals(ProfileStep.entries, ProfileDraft().missingSteps())
        assertEquals(ProfileStep.Name, ProfileDraft().missingSteps().first())
    }

    @Test
    fun completeProfileIsMissingNothing() {
        assertEquals(emptyList(), complete.missingSteps())
    }

    @Test
    fun onlyTheEmptyPartIsMissing() {
        assertEquals(listOf(ProfileStep.Photo), complete.copy(photos = emptyList()).missingSteps())
        assertEquals(listOf(ProfileStep.Gender), complete.copy(gender = null).missingSteps())
        assertEquals(listOf(ProfileStep.City), complete.copy(city = "").missingSteps())
        assertEquals(emptyList(), complete.copy(city = "", county = "Skåne").missingSteps())
        assertEquals(listOf(ProfileStep.Introduction), complete.copy(introduction = "").missingSteps())
        assertEquals(listOf(ProfileStep.Interests), complete.copy(interests = "").missingSteps())
    }

    @Test
    fun spacesDoNotCountAsFilledIn() {
        val blank = complete.copy(displayName = " ", introduction = "  \n ", interests = " , ")
        assertEquals(
            listOf(ProfileStep.Name, ProfileStep.Introduction, ProfileStep.Interests),
            blank.missingSteps()
        )
    }
}
