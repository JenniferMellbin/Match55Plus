package com.example.match55plus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AdBreakTest {
    @Test
    fun adIsShownAfterEveryTenthProfile() {
        val counter = AdCounter(previousChoices = 0)
        val ads = (1..20).filter { counter.update(it) }
        assertEquals(listOf(10, 20), ads)
    }

    @Test
    fun countingContinuesAfterStartingOver() {
        // Åtta profiler är valda och fem matchningar ligger kvar när man börjar om
        val counter = AdCounter(previousChoices = 8)
        assertFalse(counter.update(5))
        assertFalse(counter.update(6))
        assertTrue(counter.update(7))
        assertFalse(counter.update(8))
    }

    @Test
    fun exampleNamesAreUnique() {
        assertEquals(exampleProfiles.size, exampleProfiles.map { it.name }.toSet().size)
    }
}
