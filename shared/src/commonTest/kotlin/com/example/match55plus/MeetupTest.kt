package com.example.match55plus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone

class MeetupTest {
    private val zone = TimeZone.UTC
    private val now = Instant.parse("2027-01-01T12:00:00Z")
    private val meetup = Meetup(
        id = "1", ownerId = "anna", ownerName = "Anna", title = "Promenad", kind = MeetupKind.Walk,
        description = "", city = "Malmö", county = "Skåne", startsAt = Instant.parse("2027-01-03T14:30:00Z"),
        maxPeople = 2, participants = listOf("anna")
    )

    @Test
    fun timeIsWrittenInWords() {
        assertEquals("Söndag 3 januari kl. 14.30", meetup.timeLabel(now, zone))
        assertEquals("I morgon kl. 14.30", meetup.timeLabel(now + 24.hours, zone))
        assertEquals("I dag kl. 14.30", meetup.timeLabel(now + 48.hours, zone))
    }

    @Test
    fun formSaysWhatIsMissing() {
        val complete = MeetupDraft(
            title = "Fika", kind = MeetupKind.Coffee, city = "Lund",
            date = LocalDate(2027, 1, 2), time = LocalTime(10, 0)
        )
        assertNull(complete.validationError(now, zone))
        assertNotNull(complete.copy(kind = null).validationError(now, zone))
        assertNotNull(complete.copy(title = " ").validationError(now, zone))
        assertNotNull(complete.copy(city = "").validationError(now, zone))
        assertNotNull(complete.copy(date = null).validationError(now, zone))
        assertNotNull(complete.copy(time = null).validationError(now, zone))
        assertNotNull(complete.copy(date = LocalDate(2027, 1, 1)).validationError(now, zone))
    }

    @Test
    fun onlyOthersNewMessagesAreUnread() {
        val written = meetup.copy(lastAt = now, lastFrom = "bo")
        assertFalse(meetup.copy(lastAt = now).isUnread("anna"))
        assertTrue(written.isUnread("anna"))
        assertFalse(written.isUnread("bo"))
        assertFalse(written.copy(readAt = now).isUnread("anna"))
    }

    @Test
    fun meetupStaysForADayAndCanBeFull() {
        assertFalse(meetup.isPast(meetup.startsAt + 23.hours))
        assertTrue(meetup.isPast(meetup.startsAt + 25.hours))
        assertFalse(meetup.isFull)
        assertTrue(meetup.copy(participants = listOf("anna", "bo")).isFull)
    }

    @Test
    fun guideNeedsNameAndGenderFirst() {
        assertNotNull(GuideStep.You.missing(ProfileDraft()))
        assertNotNull(GuideStep.You.missing(ProfileDraft(displayName = "Anna")))
        assertNull(GuideStep.You.missing(ProfileDraft(displayName = "Anna", gender = Gender.Woman)))
        assertNull(GuideStep.Place.missing(ProfileDraft()))
    }
}
