package com.example.match55plus

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.painterResource

// Hämtar medlemmarnas bilder och minns dem, så att samma bild inte hämtas flera gånger
internal class MemberPhotos(
    private val scope: CoroutineScope,
    private val load: suspend (memberId: String) -> String?
) {
    private val images = mutableStateMapOf<String, ImageBitmap>()
    private val loading = mutableSetOf<String>()

    // En ny bild får ett nytt nummer och hämtas därför på nytt
    private fun keyOf(person: Person) = "${person.id} ${person.photoId}"

    // Bilden om den är hämtad, annars null
    fun imageOf(person: Person): ImageBitmap? = images[keyOf(person)]

    // Börjar hämta bilden om den inte redan finns. Går det inte visas en symbol i stället.
    @OptIn(ExperimentalEncodingApi::class)
    fun request(person: Person) {
        val key = keyOf(person)
        if (person.isExample || person.photoId.isEmpty() || key in images || !loading.add(key)) return
        scope.launch {
            try {
                val photo = load(person.id)
                if (photo != null) {
                    images[key] = withContext(Dispatchers.Default) { Base64.decode(photo).decodeToImageBitmap() }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Nästa gång personen visas görs ett nytt försök
            } finally {
                loading -= key
            }
        }
    }
}

// Gör bilderna tillgängliga på alla sidor
internal val LocalMemberPhotos = staticCompositionLocalOf<MemberPhotos?> { null }

// Personens bild. Exempelpersonernas bilder finns i appen och medlemmarnas hämtas från kontot.
@Composable
internal fun PersonPhoto(
    person: Person,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    index: Int = 0
) {
    val examplePhotos = person.example?.photos
    if (examplePhotos != null) {
        Image(
            painterResource(examplePhotos.getOrElse(index) { examplePhotos.first() }),
            contentDescription,
            modifier,
            alignment = Alignment.TopCenter,
            contentScale = ContentScale.Crop
        )
        return
    }

    val photos = LocalMemberPhotos.current
    LaunchedEffect(person.id, person.photoId) { photos?.request(person) }

    val image = photos?.imageOf(person)
    if (image != null) {
        Image(
            image, contentDescription, modifier,
            alignment = Alignment.TopCenter, contentScale = ContentScale.Crop
        )
    } else {
        // Visas medan bilden hämtas och för den som inte har någon bild
        Box(modifier.background(Raspberry), contentAlignment = Alignment.Center) {
            Icon(profileIcon, contentDescription, Modifier.fillMaxSize(0.5f), tint = DustyRose)
        }
    }
}
