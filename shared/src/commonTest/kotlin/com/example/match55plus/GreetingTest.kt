package com.example.match55plus

import kotlin.test.Test
import kotlin.test.assertEquals

class GreetingTest {
    @Test
    fun usesLocalTimeAndOnlyFirstName() {
        assertEquals("God morgon, Åsa-Li!", personalGreeting("  Åsa-Li Andersson ", 7))
        assertEquals("Hej, Bo!", personalGreeting("Bo", 13))
        assertEquals("God kväll, Eva!", personalGreeting("Eva", 19))
        assertEquals("Hej, Lars!", personalGreeting("Lars", 2))
    }

    @Test
    fun noGreetingWithAnEmailOrBlankName() {
        assertEquals("Välkommen!", personalGreeting(" ", 9))
        assertEquals("Välkommen!", personalGreeting("test@example.com", 12))
    }
}
