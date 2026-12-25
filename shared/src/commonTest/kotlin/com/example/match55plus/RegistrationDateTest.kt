package com.example.match55plus

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RegistrationDateTest {
    @Test
    fun ageReaches55OnBirthday() {
        val birthDate = LocalDate(1971, 12, 24)
        assertEquals(54, calculateAge(birthDate, LocalDate(2026, 12, 23)))
        assertEquals(55, calculateAge(birthDate, LocalDate(2026, 12, 24)))
        assertEquals(55, calculateAge(birthDate, LocalDate(2027, 1, 1)))
    }

    @Test
    fun invalidAndIncompleteDatesAreRejected() {
        assertNull(createBirthDate(null, 2, 28))
        assertNull(createBirthDate(2025, 2, 29))
        assertEquals(LocalDate(2024, 2, 29), createBirthDate(2024, 2, 29))
        assertEquals(28, getDaysInMonth(1900, 2))
        assertEquals(29, getDaysInMonth(2000, 2))
    }
}
