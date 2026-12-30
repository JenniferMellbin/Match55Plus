package com.example.match55plus

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

// Bildens längsta sida och hur stor den får vara som text. Samma gräns finns i firestore.rules.
private const val PHOTO_SIZE = 900f
private const val MAX_PHOTO_LENGTH = 400_000

// Visar profilbilden och låter användaren välja, byta eller ta bort den
@Composable
fun AndroidProfilePhoto(photo: String?, editable: Boolean, onChange: (String?) -> Unit, onBusy: (Boolean) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentOnChange by rememberUpdatedState(onChange)
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val bitmap = remember(photo) {
        photo?.let { encoded ->
            runCatching {
                val bytes = Base64.decode(encoded, Base64.NO_WRAP)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }.getOrNull()
        }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            busy = true
            onBusy(true)
            error = null
            scope.launch {
                try {
                    val encoded = withContext(Dispatchers.IO) { readProfilePhoto(context, uri) }
                    currentOnChange(encoded)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    error = "Bilden kunde inte öppnas. Försök med en annan bild."
                } finally {
                    busy = false
                    onBusy(false)
                }
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (bitmap != null) {
            Image(bitmap, "Din profilbild", Modifier.size(160.dp).clip(CircleShape), contentScale = ContentScale.Crop)
        } else {
            Text(if (photo == null) "Ingen profilbild vald" else "Bilden kunde inte visas", color = DustyRose)
        }
        if (editable) {
            OutlinedButton(
                enabled = !busy,
                onClick = {
                    error = null
                    try {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    } catch (_: Exception) {
                        error = "Bildväljaren kunde inte öppnas. Försök igen."
                    }
                }
            ) { Text(if (busy) "Läser bild…" else if (photo == null) "Välj profilbild" else "Byt profilbild", color = RoseGold) }
            if (photo != null) {
                TextButton(enabled = !busy, onClick = { error = null; onChange(null) }) {
                    Text("Ta bort bilden", color = RoseGold)
                }
            }
            Text("Bilden sparas när du trycker på Spara. Andra ser den bara om din profil är synlig.", color = DustyRose)
        }
        error?.let { Text(it, color = Cream) }
    }
}

// Läs i begränsad storlek och skapa en egen JPEG utan originalets platsmetadata.
private fun readProfilePhoto(context: Context, uri: Uri): String {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri).use { BitmapFactory.decodeStream(requireNotNull(it), null, bounds) }
    require(bounds.outWidth > 0 && bounds.outHeight > 0)
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 2 * PHOTO_SIZE) sample *= 2
    val decoded = resolver.openInputStream(uri).use {
        requireNotNull(BitmapFactory.decodeStream(requireNotNull(it), null, BitmapFactory.Options().apply { inSampleSize = sample }))
    }
    try {
        val orientation = resolver.openInputStream(uri).use {
            ExifInterface(requireNotNull(it)).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        }
        val matrix = Matrix().apply {
            when (orientation) {
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> setScale(-1f, 1f)
                ExifInterface.ORIENTATION_ROTATE_180 -> setRotate(180f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> setScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> { setRotate(90f); postScale(-1f, 1f) }
                ExifInterface.ORIENTATION_ROTATE_90 -> setRotate(90f)
                ExifInterface.ORIENTATION_TRANSVERSE -> { setRotate(-90f); postScale(-1f, 1f) }
                ExifInterface.ORIENTATION_ROTATE_270 -> setRotate(-90f)
            }
        }
        val oriented = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        try {
            val scale = minOf(1f, PHOTO_SIZE / maxOf(oriented.width, oriented.height))
            val small = Bitmap.createScaledBitmap(oriented, maxOf(1, (oriented.width * scale).toInt()), maxOf(1, (oriented.height * scale).toInt()), true)
            try {
                // Sänker kvaliteten lite i taget om bilden blir för stor
                for (quality in listOf(82, 70, 55, 40)) {
                    val output = ByteArrayOutputStream()
                    check(small.compress(Bitmap.CompressFormat.JPEG, quality, output))
                    val photo = Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
                    if (photo.length <= MAX_PHOTO_LENGTH) return photo
                }
                error("Bilden är för stor")
            } finally {
                if (small !== oriented) small.recycle()
            }
        } finally {
            if (oriented !== decoded) oriented.recycle()
        }
    } finally {
        decoded.recycle()
    }
}
