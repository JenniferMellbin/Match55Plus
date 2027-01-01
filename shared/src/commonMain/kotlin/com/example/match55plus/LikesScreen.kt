package com.example.match55plus

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Sidan med alla som har gillat dig och väntar på svar. Den öppnas med hjärtat i Matchningar.
@Composable
internal fun LikesScreen(
    likes: List<Match>,
    onBack: () -> Unit,
    onAnswerLike: (Person, RelationshipGoal?) -> Unit,
    onDiscover: () -> Unit,
    onBlock: (Match) -> Unit,
    onReport: (Match) -> Unit
) {
    var selectedId by remember { mutableStateOf<String?>(null) }
    var safetyId by remember { mutableStateOf<String?>(null) }
    LazyColumn(
        Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PageHeader("Gillar dig", onBack = onBack, backLabel = "Matchningar")
            Spacer(Modifier.height(8.dp))
            Text(
                if (likes.isEmpty()) "Här visas personer som gillar din profil och väntar på ditt svar."
                else "De här personerna har gillat din profil. Gilla tillbaka för att matcha och börja skriva.",
                color = Cream, fontSize = 17.sp, lineHeight = 25.sp
            )
        }
        if (likes.isEmpty()) item { GoldButton("Gå till Upptäck", onClick = onDiscover) }
        items(likes, key = { it.profile.id }) { like ->
            val person = like.profile
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Bordeaux)
                    .clickable(role = Role.Button, onClickLabel = "Visa profil och svara") { selectedId = person.id }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PersonPhoto(person, null, Modifier.size(82.dp).clip(CircleShape)
                    .border(2.dp, RoseGold, CircleShape), small = true)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(person.nameAndAge, color = Cream, fontFamily = FontFamily.Serif,
                        fontSize = 22.sp, lineHeight = 28.sp)
                    if (person.isExample) Text("Exempelprofil", color = DustyRose, fontSize = 15.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CompositionLocalProvider(LocalContentColor provides RoseGold) { GoalIcons(like.goal) }
                        Text(if (like.goal == RelationshipGoal.Both) "Båda" else like.goal.label,
                            color = Cream, fontSize = 16.sp, lineHeight = 21.sp)
                    }
                    Text("Visa profil  ›", color = RoseGold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }

    // Stäng frågan om personen försvinner från listan, till exempel efter ett svar på en annan enhet.
    val selected = likes.find { it.profile.id == selectedId }
    val safety = likes.find { it.profile.id == safetyId }
    LaunchedEffect(selected, safety) {
        if (selected == null) selectedId = null
        if (safety == null) safetyId = null
    }
    selected?.let { like ->
        key(like.profile.id, like.goal) {
            LikeDialog(like,
                onAnswer = { goal ->
                    selectedId = null
                    onAnswerLike(like.profile, goal)
                },
                onSafety = { selectedId = null; safetyId = like.profile.id },
                onDismiss = { selectedId = null }
            )
        }
    }
    safety?.let { like ->
        SafetyDialog(
            name = like.profile.name,
            onBlock = { safetyId = null; onBlock(like) },
            onReport = { safetyId = null; onReport(like) },
            onDismiss = { safetyId = null }
        )
    }
}
