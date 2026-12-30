package com.example.match55plus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import org.jetbrains.compose.resources.decodeToImageBitmap

// Reglage, för Inställningar
internal val settingsIcon = ImageVector.Builder("Inställningar", 24.dp, 24.dp, 24f, 24f).apply {
    path(
        fill = null, stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round
    ) {
        moveTo(3f, 7f); lineTo(12f, 7f)
        moveTo(18f, 7f); lineTo(21f, 7f)
        moveTo(3f, 17f); lineTo(6f, 17f)
        moveTo(12f, 17f); lineTo(21f, 17f)
        moveTo(15f, 4f); lineTo(15f, 10f)
        moveTo(9f, 14f); lineTo(9f, 20f)
    }
}.build()

// Penna, på profilbilden
internal val editIcon = ImageVector.Builder("Ändra", 24.dp, 24.dp, 24f, 24f).apply {
    path(
        fill = null, stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round
    ) {
        moveTo(4f, 20f); lineTo(5f, 15.5f); lineTo(16f, 4.5f); lineTo(19.5f, 8f); lineTo(8.5f, 19f); close()
        moveTo(13.5f, 7f); lineTo(17f, 10.5f)
    }
}.build()

// Plus, för saker som saknas i profilen
internal val plusIcon = ImageVector.Builder("Lägg till", 24.dp, 24.dp, 24f, 24f).apply {
    path(
        fill = null, stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round
    ) {
        moveTo(12f, 5f); lineTo(12f, 19f)
        moveTo(5f, 12f); lineTo(19f, 12f)
    }
}.build()

// Öga, för Synlig för andra
internal val visibleIcon = ImageVector.Builder("Synlig", 24.dp, 24.dp, 24f, 24f).apply {
    path(
        fill = null, stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round
    ) {
        moveTo(2f, 12f)
        curveTo(6f, 4.5f, 18f, 4.5f, 22f, 12f)
        curveTo(18f, 19.5f, 6f, 19.5f, 2f, 12f); close()
        moveTo(15f, 12f)
        curveTo(15f, 16f, 9f, 16f, 9f, 12f)
        curveTo(9f, 8f, 15f, 8f, 15f, 12f); close()
    }
}.build()

// Tillbaka och rubrik högst upp på undersidorna
@Composable
internal fun PageHeader(title: String, onBack: () -> Unit, backLabel: String = "Min profil") {
    Column {
        TextButton(
            onClick = onBack,
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Text("‹ $backLabel", color = RoseGold, fontSize = 17.sp)
        }
        Text(title, color = RoseGold, fontFamily = FontFamily.Serif, fontSize = 30.sp)
    }
}

// Felmeddelande. Utan text visas ingenting.
@Composable
internal fun ProfileError(text: String) {
    if (text.isNotEmpty()) Text(text, color = Color(0xFFFFAAAA), fontSize = 16.sp, lineHeight = 23.sp)
}

// Ruta med en kort förklaring
@Composable
internal fun ProfileNote(text: String) {
    Surface(color = Bordeaux, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Text(text, color = DustyRose, fontSize = 16.sp, lineHeight = 23.sp, modifier = Modifier.padding(16.dp))
    }
}

// Guldfärgad huvudknapp
@Composable
internal fun GoldButton(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = RoseGold,
            contentColor = Burgundy,
            disabledContainerColor = RoseGold.copy(alpha = 0.6f),
            disabledContentColor = Burgundy
        )
    ) {
        Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

// Knapp med ram för det som inte är huvudvalet
@Composable
internal fun OutlineButton(text: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, RoseGold)
    ) {
        Text(text, color = RoseGold, fontSize = 18.sp)
    }
}

// En bred rad med rubrik, förklaring och pil
@Composable
internal fun ProfileRow(
    title: String,
    description: String,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Bordeaux,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.heightIn(min = 76.dp).padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = RoseGold, modifier = Modifier.size(28.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = Cream, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(description, color = DustyRose, fontSize = 15.sp, lineHeight = 21.sp)
            }
            Text("›", color = RoseGold, fontSize = 28.sp)
        }
    }
}

// Gör om den sparade bilden till något som går att visa, eller null om det inte går
@OptIn(ExperimentalEncodingApi::class)
@Composable
internal fun rememberProfileImage(photoBase64: String?): ImageBitmap? = remember(photoBase64) {
    photoBase64?.let { runCatching { Base64.decode(it).decodeToImageBitmap() }.getOrNull() }
}
