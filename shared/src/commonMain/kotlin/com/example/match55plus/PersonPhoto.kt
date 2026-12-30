package com.example.match55plus

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.painterResource

// Så många bilder hålls färdiga att visa. Fler skulle ta för mycket minne i äldre telefoner.
private const val MAX_READY_IMAGES = 20

// Hämtar medlemmarnas bilder och minns dem, så att samma bild inte hämtas flera gånger
internal class MemberPhotos(
    private val scope: CoroutineScope,
    private val load: suspend (memberId: String, slot: Int) -> String?
) {
    // Bilderna som de skickades, och de som är uppackade och färdiga att visa
    private val files = mutableMapOf<String, ByteArray>()
    private val images = mutableStateMapOf<String, ImageBitmap>()
    private val oldestFirst = mutableListOf<String>()

    // Bilderna som syns just nu, och på hur många ställen
    private val visible = mutableMapOf<String, Int>()
    private val loading = mutableSetOf<String>()

    // En ny bild får en ny text och hämtas därför på nytt
    private fun keyOf(person: Person, slot: Int) = "${person.id} ${person.photoIds.getOrNull(slot)}"

    // Bilden om den är färdig, annars null
    fun imageOf(person: Person, slot: Int = 0): ImageBitmap? = images[keyOf(person, slot)]

    // Anropas när bilden börjar visas
    fun show(person: Person, slot: Int) {
        val key = keyOf(person, slot)
        visible[key] = (visible[key] ?: 0) + 1
        request(person, slot)
    }

    // Anropas när bilden inte längre visas
    fun hide(person: Person, slot: Int) {
        val key = keyOf(person, slot)
        val left = (visible[key] ?: 1) - 1
        if (left > 0) visible[key] = left else visible.remove(key)
        removeOldest()
    }

    // Hämtar bilden om den inte redan finns. Går det inte visas en symbol i stället.
    @OptIn(ExperimentalEncodingApi::class)
    fun request(person: Person, slot: Int = 0) {
        val key = keyOf(person, slot)
        if (person.isExample || slot !in person.photoIds.indices || key in images || !loading.add(key)) return
        scope.launch {
            try {
                val file = files[key] ?: load(person.id, slot)?.let { Base64.decode(it) }
                if (file != null) {
                    files[key] = file
                    images[key] = withContext(Dispatchers.Default) { file.decodeToImageBitmap() }
                    oldestFirst.add(key)
                    removeOldest()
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

    // Glömmer de äldsta färdiga bilderna som inte syns. De packas upp igen om de behövs.
    private fun removeOldest() {
        while (images.size > MAX_READY_IMAGES) {
            val key = oldestFirst.firstOrNull { it !in visible } ?: return
            oldestFirst.remove(key)
            images.remove(key)
        }
    }
}

// Gör bilderna tillgängliga på alla sidor
internal val LocalMemberPhotos = staticCompositionLocalOf<MemberPhotos?> { null }

// Personens bild. Exempelpersonernas bilder finns i appen och medlemmarnas hämtas från kontot.
// small används i listor. Då räcker den lilla bilden som redan följde med profilen.
@Composable
internal fun PersonPhoto(
    person: Person,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    index: Int = 0,
    small: Boolean = false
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

    // Den lilla bilden visas också medan den stora hämtas
    val thumb = rememberProfileImage(person.thumb.takeIf { index == 0 && it.isNotEmpty() })
    val photos = LocalMemberPhotos.current
    if (!small || thumb == null) {
        DisposableEffect(photos, person.id, person.photoIds, index) {
            photos?.show(person, index)
            onDispose { photos?.hide(person, index) }
        }
    }

    val image = if (small && thumb != null) thumb else photos?.imageOf(person, index) ?: thumb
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

// Bilder man bläddrar mellan genom att trycka till vänster eller höger. Strecken visar vilken som syns.
@Composable
internal fun PhotoPager(count: Int, modifier: Modifier = Modifier, photo: @Composable (index: Int) -> Unit) {
    var current by remember(count) { mutableIntStateOf(0) }
    Box(modifier) {
        photo(current)
        if (count > 1) {
            Row(Modifier.fillMaxSize()) {
                Box(
                    Modifier.weight(1f).fillMaxHeight()
                        .clickable(onClickLabel = "Förra bilden") { if (current > 0) current-- }
                )
                Box(
                    Modifier.weight(1f).fillMaxHeight()
                        .clickable(onClickLabel = "Nästa bild") { if (current < count - 1) current++ }
                )
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(count) { index ->
                    val color = if (index == current) RoseGold else Burgundy.copy(alpha = 0.6f)
                    Box(
                        Modifier.weight(1f).height(7.dp).background(color, RoundedCornerShape(4.dp))
                            .border(1.dp, if (index == current) RoseGold else Cream, RoundedCornerShape(4.dp))
                    )
                }
            }
        }
    }
}
