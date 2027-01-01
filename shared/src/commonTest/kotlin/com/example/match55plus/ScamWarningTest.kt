package com.example.match55plus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

class ScamWarningTest {

    @Test
    fun newRiskSignals() {
        assertEquals(ScamWarning.Money, scamWarningFor("Kan du s w i s h a?"))
        assertEquals(ScamWarning.Money, scamWarningFor("Swi\u200Bsha mig"))
        assertEquals(ScamWarning.Codes, scamWarningFor("Använd Bank-ID"))
        assertEquals(ScamWarning.Codes, scamWarningFor("Vad är din sms-kod?"))
        assertEquals(ScamWarning.Link, scamWarningFor("Gå till bit.ly/test"))
        assertEquals(ScamWarning.OtherApp, scamWarningFor("Skriv på Whats App"))
    }

    @Test
    fun onlyAReplyRestartsSending() {
        val mine = ChatMessage("Hej", Instant.fromEpochSeconds(1))
        val reply = mine.copy(fromMe = false)
        val sent = listOf(mine, mine, mine.copy(pending = true))
        assertEquals(0, unanswered(emptyList()))
        assertEquals(3, unanswered(sent))
        assertTrue(unanswered(sent) < MAX_UNANSWERED)
        assertEquals(MAX_UNANSWERED, unanswered(List(MAX_UNANSWERED + 2) { mine }))
        assertEquals(0, unanswered(sent + reply))
        assertEquals(1, unanswered(sent + reply + mine))
    }

    @Test
    fun onlyRealApprovedProfilesGetABadge() {
        val example = exampleProfiles.first().copy(approvedWithVerifiedEmail = true)
        val person = example.copy(example = null)
        assertTrue(person.showEmailBadge)
        assertTrue(!example.showEmailBadge)
        assertTrue(!person.copy(age = 0).showEmailBadge)
        assertTrue(!person.copy(approvedWithVerifiedEmail = false).showEmailBadge)
    }

    @Test
    fun asksForMoney() {
        listOf(
            "Kan du swisha 2000 kr så länge?",
            "Jag behöver låna lite pengar till på fredag",
            "Kan du skicka 500kr?",
            "Kan du betala min räkning den här månaden",
            "Köp ett presentkort och läs upp numret",
            "I need you to send money for the hospital",
            "Har du testat att investera i Bitcoin?"
        ).forEach { assertEquals(ScamWarning.Money, scamWarningFor(it), it) }
    }

    @Test
    fun asksForCodes() {
        listOf(
            "Starta ditt BankID och logga in",
            "Vad är ditt kortnummer?",
            "Du fick en kod nu, kan du läsa upp den?",
            "Skicka koden till mig!"
        ).forEach { assertEquals(ScamWarning.Codes, scamWarningFor(it), it) }
    }

    @Test
    fun wantsToLeaveTheApp() {
        assertEquals(ScamWarning.OtherApp, scamWarningFor("Kan vi prata på WhatsApp istället?"))
        assertEquals(ScamWarning.OtherApp, scamWarningFor("Skriv till lars.larsson@example.com"))
        assertEquals(ScamWarning.Link, scamWarningFor("Titta här: https://example.com/bild"))
    }

    @Test
    fun ordinaryMessagesGetNoWarning() {
        listOf(
            "Hej! Jag älskar att dansa. Vilken musik tycker du om?",
            "Tusen tack för hjälpen i trädgården",
            "Inträdet kostar 80 kr men det är värt det",
            "Jag bjuder på fikat, du behöver inte ta med något",
            "Vi kan betala var sin lunch",
            "Ge mig en signal när du är framme",
            "Vi ses kl 14.30, jag har röd halsduk",
            "Mitt barnbarn fyller 7 på lördag"
        ).forEach { assertNull(scamWarningFor(it), it) }
    }

    @Test
    fun eachWarningIsShownOnceAtTheLatestMessage() {
        fun from(text: String, fromMe: Boolean = false) = ChatMessage(text, Instant.fromEpochSeconds(1), fromMe)
        val warnings = scamWarnings(
            listOf(from("Kan du swisha?"), from("Nej, jag swishar inte", fromMe = true), from("Snälla, låna mig 300 kr"))
        )
        assertEquals(mapOf(2 to ScamWarning.Money), warnings)
    }

    @Test
    fun sensitiveNumbersAreFoundBeforeSending() {
        // Påhittade nummer som bara följer reglerna för kontrollsiffran
        assertEquals(SensitiveNumber.Card, sensitiveNumberIn("Mitt kort är 4111 1111 1111 1111"))
        assertEquals(SensitiveNumber.Personal, sensitiveNumberIn("Jag är född 500101-0007"))
        assertEquals(SensitiveNumber.Personal, sensitiveNumberIn("195001010007"))
        listOf("Ring mig på 070-174 06 05", "Vi ses 2 januari klockan 11", "Jag har bott här sedan 1987", "").forEach {
            assertNull(sensitiveNumberIn(it), it)
        }
    }

    @Test
    fun questionsStartWithTheOtherPersonsInterests() {
        val person = exampleProfiles.first().copy(interests = "Dans · Fika · Något eget")
        val questions = questionsFor(person)
        assertTrue(questions[0].contains("dansa") && questions[1].contains("fikabröd"))
        assertEquals(3, questionsFor(person, round = 0).size)
        assertTrue(questionsFor(person, 0) != questionsFor(person, 1))

        // Alla färdiga intressen har en egen fråga
        suggestedInterests.forEach { interest ->
            assertTrue(questionsFor(person.copy(interests = interest)).size > questionsFor(person.copy(interests = "")).size, interest)
        }
    }
}
