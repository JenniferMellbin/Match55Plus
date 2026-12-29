package com.example.match55plus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AdBreakTest {
    @Test
    fun adIsShownAfterEveryTenthProfile() {
        assertFalse(shouldShowAd(previousChoices = 8, choices = 9))
        assertTrue(shouldShowAd(previousChoices = 9, choices = 10))
        assertFalse(shouldShowAd(previousChoices = 10, choices = 11))
        assertTrue(shouldShowAd(previousChoices = 19, choices = 20))
    }

    @Test
    fun startingOverDoesNotShowAnAd() {
        assertFalse(shouldShowAd(previousChoices = 12, choices = 10))
        assertFalse(shouldShowAd(previousChoices = 12, choices = 0))
    }

    @Test
    fun exampleNamesAreUnique() {
        assertEquals(exampleProfiles.size, exampleProfiles.map { it.name }.toSet().size)
    }
}
