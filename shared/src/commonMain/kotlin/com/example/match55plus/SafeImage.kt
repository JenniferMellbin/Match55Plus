package com.example.match55plus

import androidx.compose.ui.graphics.ImageBitmap
import org.jetbrains.compose.resources.decodeToImageBitmap

// Appen sparar bilder på högst 900 punkter. Större bilder kommer inte från appen och öppnas inte.
private const val MAX_IMAGE_SIDE = 2000

// Öppnar en bild från en annan medlem, eller svarar med null om den inte är en vanlig bild i rimlig storlek.
// En liten fil kan annars innehålla en enorm bild som fyller telefonens minne och kraschar appen.
internal fun safeImage(file: ByteArray): ImageBitmap? {
    val (width, height) = jpegSize(file) ?: return null
    if (width !in 1..MAX_IMAGE_SIDE || height !in 1..MAX_IMAGE_SIDE) return null
    return runCatching { file.decodeToImageBitmap() }.getOrNull()
}

// Läser bredd och höjd i början av en JPEG-fil utan att öppna bilden. Null om det inte är en JPEG.
internal fun jpegSize(file: ByteArray): Pair<Int, Int>? {
    // Ett tecken i filen som ett tal mellan 0 och 255
    fun byte(index: Int): Int = file[index].toInt() and 0xFF

    // Två tecken tillsammans blir ett större tal, till exempel bredden
    fun number(index: Int): Int = byte(index) * 256 + byte(index + 1)

    if (file.size < 4 || byte(0) != 0xFF || byte(1) != 0xD8) return null
    var position = 2

    // Filen består av delar som börjar med FF, en typ och en längd. En av dem innehåller storleken.
    while (position + 9 < file.size) {
        if (byte(position) != 0xFF) return null
        val type = byte(position + 1)
        when {
            type == 0xFF -> position++
            type in 0xC0..0xCF && type != 0xC4 && type != 0xC8 && type != 0xCC ->
                return number(position + 7) to number(position + 5)
            else -> {
                val length = number(position + 2)
                if (length < 2) return null
                position += 2 + length
            }
        }
    }
    return null
}
