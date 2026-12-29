package com.example.match55plus

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource

// Ett samtal i listan med förhandsvisning av det senaste meddelandet.
// Hela raden går att trycka på.
@Composable
internal fun ConversationRow(
    match: ExampleMatch,
    lastMessage: ChatMessage,
    status: ChatStatus,
    onClick: () -> Unit
) {
    val unread = status == ChatStatus.Unread

    Surface(onClick = onClick, color = Color.Transparent, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Image(
                painterResource(match.profile.photos.first()),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.size(74.dp).clip(CircleShape)
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        match.profile.name,
                        color = Cream, fontSize = 20.sp,
                        fontWeight = if (unread) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(lastMessage.timeLabel, color = DustyRose, fontSize = 14.sp)
                }

                // En rad av meddelandet. Resten ersätts med tre punkter.
                Text(
                    if (lastMessage.fromMe) "Du: ${lastMessage.text}" else lastMessage.text,
                    color = if (unread) Cream else DustyRose,
                    fontSize = 17.sp,
                    fontWeight = if (unread) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                StatusLabel(status)
            }
        }
    }
}

// Oläst får en tydlig märkning, Läst och Skickat visas med lugnare text
@Composable
private fun StatusLabel(status: ChatStatus) {
    if (status == ChatStatus.Unread) {
        Surface(color = RoseGold, contentColor = Burgundy, shape = RoundedCornerShape(10.dp)) {
            Text(
                status.label, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
            )
        }
    } else {
        Text(status.label, color = DustyRose, fontSize = 15.sp)
    }
}
