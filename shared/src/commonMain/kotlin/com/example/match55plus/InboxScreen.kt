package com.example.match55plus

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource

// Visar användarens samtal, det senaste först
@Composable
internal fun InboxScreen(
    store: ChatStore,
    onOpenChat: (ExampleMatch) -> Unit,
    onShowMatches: () -> Unit
) {
    val conversations = store.recentNames().mapNotNull { name ->
        exampleMatches.find { it.profile.name == name }
    }

    Column(
        Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Text("Meddelanden", color = RoseGold, fontSize = 28.sp, fontFamily = FontFamily.Serif)

        if (conversations.isEmpty()) {
            EmptyInbox(onShowMatches)
        } else {
            Spacer(Modifier.height(4.dp))
            Text("Exempelsamtal · Skickas inte till någon", color = DustyRose, fontSize = 14.sp)
            Spacer(Modifier.height(16.dp))
            conversations.forEach { match ->
                ConversationCard(
                    match,
                    lastMessage = store.messagesWith(match.profile.name).last(),
                    onClick = { onOpenChat(match) }
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

// Ett samtal i listan. Hela kortet går att trycka på.
@Composable
private fun ConversationCard(match: ExampleMatch, lastMessage: ChatMessage, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = Bordeaux,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Image(
                painterResource(match.profile.photos.first()),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.size(76.dp).clip(CircleShape)
                    .border(2.dp, RoseGold, CircleShape)
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${match.profile.name}, ${match.profile.age}",
                        color = Cream, fontSize = 21.sp, fontFamily = FontFamily.Serif,
                        modifier = Modifier.weight(1f)
                    )
                    Text(lastMessage.timeLabel, color = DustyRose, fontSize = 14.sp)
                }
                Text(
                    "Du: ${lastMessage.text}",
                    color = DustyRose, fontSize = 16.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// Visas innan användaren har skrivit till någon
@Composable
private fun EmptyInbox(onShowMatches: () -> Unit) {
    Column {
        Spacer(Modifier.height(72.dp))

        Surface(
            color = Bordeaux,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    messageIcon, contentDescription = null,
                    tint = RoseGold, modifier = Modifier.size(44.dp)
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    "Inga samtal ännu", color = RoseGold, fontSize = 24.sp,
                    fontFamily = FontFamily.Serif, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Tryck på en matchning för att skriva ditt första meddelande.",
                    color = Cream, fontSize = 17.sp, lineHeight = 25.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onShowMatches,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoseGold,
                        contentColor = Burgundy
                    )
                ) {
                    Text("Se dina matchningar", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
