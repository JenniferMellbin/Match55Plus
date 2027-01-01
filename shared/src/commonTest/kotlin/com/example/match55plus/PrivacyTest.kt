package com.example.match55plus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PrivacyTest {

    // Början av en JPEG med vald storlek
    private fun jpeg(width: Int, height: Int): ByteArray = listOf(
        0xFF, 0xD8, 0xFF, 0xE0, 0, 4, 0, 0, 0xFF, 0xC0, 0, 11, 8,
        height / 256, height % 256, width / 256, width % 256, 1, 1, 17, 0
    ).map { it.toByte() }.toByteArray()

    @Test
    fun imageSizeIsReadWithoutOpeningTheImage() {
        assertEquals(675 to 900, jpegSize(jpeg(675, 900)))
        assertEquals(60000 to 60000, jpegSize(jpeg(60000, 60000)))
        assertNull(jpegSize("inte en bild".encodeToByteArray()))
        assertNull(jpegSize(byteArrayOf()))
        assertNull(jpegSize(jpeg(675, 900).copyOf(9)))
    }

    @Test
    fun hugeOrBrokenImagesAreNotOpened() {
        assertNull(safeImage(jpeg(60000, 60000)))
        assertNull(safeImage(jpeg(0, 900)))
        assertNull(safeImage("inte en bild".encodeToByteArray()))
    }

    @Test
    fun textFromOthersCannotBecomeCodeInTheExport() {
        val html = DataExport(
            listOf(ExportSection("Samtal med <b>Bo</b>", listOf("Bo" to "<script>alert('hej')</script>")), ExportSection("Tom", emptyList())),
            photos = listOf("abc+/=", "\"><script>"),
            sounds = listOf(ExportSound("<b>Bo</b>", "def+/="), ExportSound("Fel", "\"><script>"))
        ).toHtml("2026-12-31")
        assertFalse("<script" in html)
        assertFalse("<b>Bo" in html)
        assertTrue("&lt;script&gt;" in html)
        assertTrue("base64,abc+/=" in html)
        assertTrue("audio/mp4;base64,def+/=" in html)
        assertTrue("Inget sparat." in html)
    }

    @Test
    fun voiceLengthIsShownInMinutesAndSeconds() {
        assertEquals("0:05", voiceLength(5))
        assertEquals("1:00", voiceLength(MAX_VOICE_SECONDS))
    }
}
