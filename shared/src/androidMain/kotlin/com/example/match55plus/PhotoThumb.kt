package com.example.match55plus

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import java.io.ByteArrayOutputStream

// Den lilla bildens sida i punkter
private const val THUMB_SIZE = 176

// Gör en liten fyrkantig bild av profilbilden. Den följer med profilen, så att listor går fort att visa.
// Går bilden inte att läsa blir svaret en tom text och då visas en symbol i stället.
internal fun createThumb(photo: String): String {
    val bytes = runCatching { Base64.decode(photo, Base64.NO_WRAP) }.getOrNull() ?: return ""
    val original = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return ""
    val side = minOf(original.width, original.height)

    // Den övre delen av en stående bild, för där brukar ansiktet vara
    val square = Bitmap.createBitmap(original, (original.width - side) / 2, 0, side, side)
    val small = Bitmap.createScaledBitmap(square, THUMB_SIZE, THUMB_SIZE, true)
    val output = ByteArrayOutputStream()
    small.compress(Bitmap.CompressFormat.JPEG, 72, output)
    return Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
}
