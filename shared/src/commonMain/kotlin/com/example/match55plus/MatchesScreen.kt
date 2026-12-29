package com.example.match55plus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource

internal data class ExampleMatch(val profile: ExampleProfile, val goal: RelationshipGoal)

// Nya matchningar högst upp och pågående samtal under
@Composable
internal fun MatchesScreen(
    matches: List<ExampleMatch>,
    store: ChatStore,
    onOpenChat: (ExampleMatch) -> Unit,
    onDiscover: () -> Unit,
    onUnmatch: (ExampleMatch) -> Unit,
    onBlock: (ExampleMatch) -> Unit,
    onReport: (ExampleMatch) -> Unit
) {
    var selected by remember { mutableStateOf<ExampleMatch?>(null) }
    var safetyMatch by remember { mutableStateOf<ExampleMatch?>(null) }

    val recentNames = store.recentNames()
    val conversations = recentNames.mapNotNull { name ->
        matches.find { it.profile.name == name }
    }
    val newMatches = matches.filter { it.profile.name !in recentNames }

    Column(
        Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 20.dp)
    ) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            Text("Matchningar", color = RoseGold, fontSize = 28.sp, fontFamily = FontFamily.Serif)
            Spacer(Modifier.height(4.dp))
            Text(
                "AI-exempelprofiler · Inget skickas till riktiga personer",
                color = DustyRose, fontSize = 14.sp
            )
            Spacer(Modifier.height(22.dp))
            SectionTitle("Nya matchningar")
            if (newMatches.isEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    if (matches.isEmpty()) {
                        "Inga matchningar än. När du och någon annan har valt varandra i Upptäck visas personen här."
                    } else {
                        "Inga nya matchningar just nu."
                    },
                    color = Cream, fontSize = 17.sp, lineHeight = 25.sp
                )
            }
            if (matches.isEmpty()) {
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onDiscover,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoseGold,
                        contentColor = Burgundy
                    )
                ) {
                    Text("Gå till Upptäck", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Raden går att dra i sidled
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(newMatches, key = { it.profile.name }) { match ->
                NewMatch(match, onClick = { selected = match })
            }
        }

        Column(Modifier.padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(12.dp))
            SectionTitle("Meddelanden")
            if (conversations.isEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    if (matches.isEmpty()) "Inga samtal ännu."
                    else "Tryck på en matchning för att skriva ditt första meddelande.",
                    color = Cream, fontSize = 17.sp, lineHeight = 25.sp
                )
            }
            conversations.forEach { match ->
                val name = match.profile.name
                ConversationRow(
                    match = match,
                    lastMessage = store.messagesWith(name).last(),
                    status = store.statusWith(name),
                    onClick = { onOpenChat(match) }
                )
                HorizontalDivider(color = RoseGold.copy(alpha = 0.15f))
            }
        }
    }

    selected?.let { match ->
        MatchProfileDialog(
            match,
            onDismiss = { selected = null },
            onMessage = {
                selected = null
                onOpenChat(match)
            },
            onMore = {
                selected = null
                safetyMatch = match
            }
        )
    }

    safetyMatch?.let { match ->
        SafetyDialog(
            name = match.profile.name,
            onUnmatch = {
                safetyMatch = null
                onUnmatch(match)
            },
            onBlock = {
                safetyMatch = null
                onBlock(match)
            },
            onReport = {
                safetyMatch = null
                onReport(match)
            },
            onDismiss = { safetyMatch = null }
        )
    }
}

// Rubrik för en del av sidan
@Composable
private fun SectionTitle(text: String) {
    Text(text, color = RoseGold, fontSize = 19.sp, fontWeight = FontWeight.Bold)
}

// Rund bild med symbolen för vänskap, kärlek eller båda
@Composable
private fun NewMatch(match: ExampleMatch, onClick: () -> Unit) {
    val isLove = match.goal == RelationshipGoal.Love
    Column(
        Modifier.clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClickLabel = "Visa profil", onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box {
            Image(
                painterResource(match.profile.photos.first()),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.size(88.dp).clip(CircleShape)
                    .border(3.dp, RoseGold, CircleShape)
            )
            Surface(
                shape = CircleShape,
                color = if (isLove) RoseGold else Bordeaux,
                contentColor = if (isLove) Burgundy else RoseGold,
                border = BorderStroke(2.dp, Burgundy),
                modifier = Modifier.align(Alignment.BottomEnd).height(32.dp).widthIn(min = 32.dp)
                    .semantics { contentDescription = match.goal.label }
            ) {
                GoalIcons(match.goal, Modifier.padding(horizontal = 7.dp))
            }
        }
        Text(match.profile.name, color = Cream, fontSize = 17.sp)
    }
}

// Symbolen för vänskap, kärlek eller båda bredvid varandra
@Composable
private fun GoalIcons(goal: RelationshipGoal, modifier: Modifier = Modifier) {
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        if (goal != RelationshipGoal.Love) {
            Icon(friendshipIcon, contentDescription = null, modifier = Modifier.size(18.dp))
        }
        if (goal != RelationshipGoal.Friendship) {
            Icon(loveIcon, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
}

// Visar vänskap, kärlek eller båda med text, symbol och färg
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
            GoalIcons(goal)
            Text(goal.label, fontSize = 15.sp)
        }
    }
}

// Visar bild, presentation och intressen.
// Knapparna visas bara när onMessage och onMore finns.
@Composable
internal fun MatchProfileDialog(
    match: ExampleMatch,
    onDismiss: () -> Unit,
    onMessage: (() -> Unit)? = null,
    onMore: (() -> Unit)? = null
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
                if (onMore != null) {
                    TextButton(onClick = onMore, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Avmatcha, blockera eller anmäl", color = RoseGold, fontSize = 16.sp)
                    }
                }
                TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Stäng", color = RoseGold, fontSize = 17.sp)
                }
            }
        }
    )
}
