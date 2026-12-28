package com.example.match55plus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import match55plus.shared.generated.resources.Res
import match55plus.shared.generated.resources.profile_anders
import match55plus.shared.generated.resources.profile_eva
import match55plus.shared.generated.resources.profile_lars
import match55plus.shared.generated.resources.profile_maria

private data class ExampleMatch(
    val name: String,
    val age: Int,
    val city: String,
    val goal: RelationshipGoal,
    val portrait: DrawableResource
)

// Påhittade exempel tills riktiga matchningar finns
private val exampleMatches = listOf(
    ExampleMatch("Eva", 59, "Malmö", RelationshipGoal.Friendship, Res.drawable.profile_eva),
    ExampleMatch("Lars", 64, "Lund", RelationshipGoal.Friendship, Res.drawable.profile_lars),
    ExampleMatch("Maria", 62, "Trelleborg", RelationshipGoal.Love, Res.drawable.profile_maria),
    ExampleMatch("Anders", 67, "Helsingborg", RelationshipGoal.Love, Res.drawable.profile_anders)
)

// Visar användarens matchningar
@Composable
fun MatchesScreen() {

    // null betyder att alla matchningar visas
    var filter by remember { mutableStateOf<RelationshipGoal?>(null) }
    var selected by remember { mutableStateOf<ExampleMatch?>(null) }

    val visibleMatches = exampleMatches.filter { filter == null || it.goal == filter }

    Column(
        Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(20.dp))
        Text("Matchningar", color = RoseGold, fontSize = 28.sp, fontFamily = FontFamily.Serif)
        Spacer(Modifier.height(4.dp))
        Text(
            "AI-exempelprofiler · Inga riktiga matchningar ännu",
            color = DustyRose, fontSize = 14.sp
        )
        Spacer(Modifier.height(16.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MatchFilterButton("Alla", filter == null, Modifier.weight(1f)) {
                filter = null
            }
            MatchFilterButton("Vänskap", filter == RelationshipGoal.Friendship, Modifier.weight(1f)) {
                filter = RelationshipGoal.Friendship
            }
            MatchFilterButton("Kärlek", filter == RelationshipGoal.Love, Modifier.weight(1f)) {
                filter = RelationshipGoal.Love
            }
        }
        Spacer(Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(visibleMatches, key = { it.name }) { match ->
                MatchCard(match, onClick = { selected = match })
            }
        }
    }

    selected?.let { match ->
        MatchDialog(match, onDismiss = { selected = null })
    }
}

// Knapp som väljer vilka matchningar som visas
@Composable
private fun MatchFilterButton(
    label: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = modifier.heightIn(min = 52.dp),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) RoseGold else Color.Transparent,
        contentColor = if (selected) Burgundy else Cream,
        border = BorderStroke(1.dp, if (selected) RoseGold else DustyRose.copy(alpha = 0.6f))
    ) {
        Box(
            Modifier.padding(horizontal = 4.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                label,
                fontSize = 16.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center
            )
        }
    }
}

// Ett kort för varje matchning. Hela kortet går att trycka på.
@Composable
private fun MatchCard(match: ExampleMatch, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Bordeaux
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                painterResource(match.portrait),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.size(100.dp).clip(CircleShape)
                    .border(2.dp, RoseGold, CircleShape)
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "${match.name}, ${match.age}",
                    color = Cream, fontSize = 22.sp, fontFamily = FontFamily.Serif
                )
                Text(match.city, color = DustyRose, fontSize = 16.sp)
                GoalBadge(match.goal)
            }
            Text("›", color = RoseGold, fontSize = 32.sp)
        }
    }
}

// Visar vänskap eller kärlek med text, symbol och färg
@Composable
private fun GoalBadge(goal: RelationshipGoal) {
    val isLove = goal == RelationshipGoal.Love
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isLove) RoseGold else Color.Transparent,
        contentColor = if (isLove) Burgundy else RoseGold,
        border = BorderStroke(1.dp, RoseGold)
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                if (isLove) loveIcon else friendshipIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Text(goal.label, fontSize = 15.sp)
        }
    }
}

// Större bild och kort information om matchningen
@Composable
private fun MatchDialog(match: ExampleMatch, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Bordeaux,
        title = {
            Text("${match.name}, ${match.age}", color = RoseGold, fontFamily = FontFamily.Serif)
        },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Image(
                    painterResource(match.portrait),
                    contentDescription = "AI-porträtt av ${match.name}",
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxWidth().height(260.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Text(match.city, color = Cream, fontSize = 17.sp)
                GoalBadge(match.goal)
                Text(
                    "Det här visar hur en matchning kan se ut. Ingen riktig matchning " +
                            "har skapats och chatt är inte aktiverad ännu.",
                    color = DustyRose, fontSize = 15.sp, lineHeight = 22.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Stäng", color = RoseGold, fontSize = 16.sp)
            }
        }
    )
}
