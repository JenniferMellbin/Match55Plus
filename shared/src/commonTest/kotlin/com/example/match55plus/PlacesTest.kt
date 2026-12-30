package com.example.match55plus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PlacesTest {
    private val gothenburg = findPlace("Göteborg", "")
    private val person = exampleProfiles.first().copy(city = "Lund", county = "Skåne")

    @Test
    fun placesAreFoundByNameOrCounty() {
        assertEquals("Skåne", findPlace(" malmö ", "")?.county)
        assertEquals("Växjö", findPlace("En liten by", "Kronoberg")?.name)
        assertNull(findPlace("En liten by", ""))
        assertEquals(21, places.map { it.county }.distinct().size)
        assertEquals(places.size, places.map { it.name }.distinct().size)
        places.forEach { assertTrue(it.latitude in 55.0..69.5 && it.longitude in 10.5..24.5, it.name) }
    }

    @Test
    fun aFewLettersAreEnough() {
        assertEquals("Malmö", searchPlaces("malm").first().name)
        assertEquals("Upplands Väsby", searchPlaces("väsby").first().name)
        assertTrue(searchPlaces("gotland").any { it.name == "Visby" })
        assertTrue(searchPlaces("xyz").isEmpty())
    }

    @Test
    fun distanceIsCountedFromHome() {
        val malmo = assertNotNull(findPlace("Malmö", ""))
        assertTrue(kilometersBetween(malmo, assertNotNull(findPlace("Lund", ""))) in 14..20)
        assertTrue(kilometersBetween(malmo, assertNotNull(gothenburg)) in 225..255)
    }

    @Test
    fun wholeSwedenShowsPeopleFarAway() {
        assertTrue(SearchPreferences().matches(person, gothenburg))
        assertFalse(SearchPreferences(maxDistance = 100).matches(person, gothenburg))
        assertTrue(SearchPreferences(maxDistance = 20).matches(person, findPlace("Malmö", "")))

        // Den som saknar ort visas bara i hela Sverige
        val unknown = person.copy(city = "", county = "")
        assertTrue(SearchPreferences().matches(unknown, gothenburg))
        assertFalse(SearchPreferences(maxDistance = 200).matches(unknown, gothenburg))

        // Utan egen ort går det inte att räkna, så då visas alla
        assertTrue(SearchPreferences(maxDistance = 20).matches(person, null))
    }

    @Test
    fun sliderEndsWithTheWholeOfSweden() {
        assertEquals(10, distanceAt(1))
        assertEquals(500, distanceAt(50))
        assertEquals(0, distanceAt(51))
        listOf(0, 10, 120, 500).forEach { assertEquals(it, distanceAt(positionOf(it))) }
    }
}
