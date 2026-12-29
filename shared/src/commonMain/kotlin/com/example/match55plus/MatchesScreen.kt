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
import org.jetbrains.compose.resources.painterResource

internal data class ExampleMatch(val profile: ExampleProfile, val goal: RelationshipGoal)

private fun exampleMatch(name: String, goal: RelationshipGoal) =
    ExampleMatch(exampleProfiles.first { it.name == name }, goal)

// Påhittade exempel tills riktiga matchningar finns
internal val exampleMatches = listOf(
    exampleMatch("Eva", RelationshipGoal.Friendship),
    exampleMatch("Lars", RelationshipGoal.Friendship),
    exampleMatch("Maria", RelationshipGoal.Love),
    exampleMatch("Anders", RelationshipGoal.Love)
)

// Visar användarens matchningar
@Composable
internal fun MatchesScreen(onMessage: (ExampleMatch) -> Unit) {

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
            items(visibleMatches, key = { it.profile.name }) { match ->
                MatchCard(match, onClick = { selected = match })
            }
        }
    }

    selected?.let { match ->
        MatchProfileDialog(
            match,
            onDismiss = { selected = null },
            onMessage = {
                selected = null
                onMessage(match)
            }
        )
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
                painterResource(match.profile.photos.first()),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.size(100.dp).clip(CircleShape)
                    .border(2.dp, RoseGold, CircleShape)
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "${match.profile.name}, ${match.profile.age}",
                    color = Cream, fontSize = 22.sp, fontFamily = FontFamily.Serif
                )
                Text(match.profile.city, color = DustyRose, fontSize = 16.sp)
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

// Visar bild, presentation och intressen.
// Knappen för meddelanden visas bara när onMessage finns.
@Composable
internal fun MatchProfileDialog(
    match: ExampleMatch,
    onDismiss: () -> Unit,
    onMessage: (() -> Unit)? = null
) {
    val profile = match.profile
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Bordeaux,
        title = {
            Text("${profile.name}, ${profile.age}", color = RoseGold, fontFamily = FontFamily.Serif)
        },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painterResource(profile.photos.first()),
                    contentDescription = "AI-porträtt av ${profile.name}",
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxWidth().height(220.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Text(profile.city, color = Cream, fontSize = 17.sp)
                GoalBadge(match.goal)
                Text("Om ${profile.name}", color = RoseGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(profile.about, color = Cream, fontSize = 17.sp, lineHeight = 25.sp)
                Text("Intressen", color = RoseGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(profile.interests, color = Cream, fontSize = 17.sp, lineHeight = 25.sp)
                Text("Exempelprofil, ingen riktig person.", color = DustyRose, fontSize = 15.sp)
            }
        },
        confirmButton = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                if (onMessage != null) {
                    Button(
                        onClick = onMessage,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoseGold,
                            contentColor = Burgundy
                        )
                    ) {
                        Text("Skicka meddelande", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
                TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Stäng", color = RoseGold, fontSize = 17.sp)
                }
            }
        }
    )
}
