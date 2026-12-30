package com.example.match55plus

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Telefonens egen bildväljare. Anropet ger en funktion som öppnar den.
// onPicked får bilden som text, eller null när den inte gick att läsa. Den som ångrar sig får inget svar.
typealias PhotoPicker = @Composable (onBusy: (Boolean) -> Unit, onPicked: (String?) -> Unit) -> (() -> Unit)

// De tre rutorna för bilder i Om mig. Den första är profilbilden.
@Composable
internal fun PhotoFields(
    photos: List<String>,
    enabled: Boolean,
    picker: PhotoPicker?,
    onBusy: (Boolean) -> Unit,
    onChange: (List<String>) -> Unit
) {
    // Rutan som man har tryckt på
    var slot by remember { mutableIntStateOf(0) }
    var showOptions by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }

    val openPicker = picker?.invoke({ busy = it; onBusy(it) }) { photo ->
        failed = photo == null
        if (photo != null) {
            onChange(if (slot < photos.size) photos.mapIndexed { i, old -> if (i == slot) photo else old } else photos + photo)
        }
    }

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(MAX_PHOTOS) { index ->
            val photo = photos.getOrNull(index)
            PhotoSlot(
                photo = photo,
                isFirst = index == 0,
                // Bilderna fylls på från vänster
                busy = busy && index == minOf(slot, photos.size),
                modifier = Modifier.weight(1f),
                onClick = {
                    if (enabled && !busy) {
                        slot = index
                        failed = false
                        if (photo == null) openPicker?.invoke() else showOptions = true
                    }
                }
            )
        }
    }
    Text(
        when {
            picker == null -> "Bilder går inte att lägga till på den här telefonen än."
            failed -> "Bilden kunde inte öppnas. Försök med en annan bild."
            else -> "Upp till tre bilder. Andra ser dem bara om din profil är synlig."
        },
        color = if (failed) Color(0xFFFFAAAA) else DustyRose, fontSize = 15.sp, lineHeight = 21.sp
    )

    if (showOptions) {
        PhotoOptions(
            isFirst = slot == 0,
            onReplace = {
                showOptions = false
                openPicker?.invoke()
            },
            onMakeFirst = {
                showOptions = false
                photos.getOrNull(slot)?.let { chosen -> onChange(listOf(chosen) + photos.filterIndexed { i, _ -> i != slot }) }
            },
            onRemove = {
                showOptions = false
                onChange(photos.filterIndexed { i, _ -> i != slot })
            },
            onDismiss = { showOptions = false }
        )
    }
}

// En ruta med en bild eller ett plus
@Composable
private fun PhotoSlot(photo: String?, isFirst: Boolean, busy: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val image = rememberProfileImage(photo)
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier.aspectRatio(0.75f).clip(shape).background(Bordeaux)
            .border(2.dp, if (photo != null) RoseGold else DustyRose.copy(alpha = 0.5f), shape)
            .clickable(role = Role.Button, onClickLabel = if (photo == null) "Lägg till bild" else "Ändra bilden", onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        when {
            busy -> CircularProgressIndicator(color = RoseGold)
            image != null -> Image(
                image, if (isFirst) "Din profilbild" else "Din bild", Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop, alignment = Alignment.TopCenter
            )
            else -> Icon(plusIcon, contentDescription = "Lägg till bild", tint = RoseGold, modifier = Modifier.size(34.dp))
        }
        if (isFirst && !busy) {
            Text(
                "Profilbild",
                color = RoseGold, fontSize = 14.sp, textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .background(Burgundy.copy(alpha = 0.75f)).padding(vertical = 4.dp)
            )
        }
    }
}

// Vad man vill göra med en bild som redan finns
@Composable
private fun PhotoOptions(
    isFirst: Boolean,
    onReplace: () -> Unit,
    onMakeFirst: () -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Bordeaux,
        title = { Text("Din bild", color = RoseGold, fontFamily = FontFamily.Serif) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlineButton("Byt bild", onClick = onReplace)
                if (!isFirst) OutlineButton("Gör till profilbild", onClick = onMakeFirst)
                OutlineButton("Ta bort bilden", onClick = onRemove)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Stäng", color = RoseGold, fontSize = 17.sp)
            }
        }
    )
}
