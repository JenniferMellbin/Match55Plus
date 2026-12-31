package com.example.match55plus

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// De som har gillat dig högst upp, sedan nya matchningar och pågående samtal
@Composable
internal fun MatchesScreen(
    conversations: List<Conversation>,
    likes: List<Match>,
    onAnswerLike: (Person, RelationshipGoal?) -> Unit,
    onOpenChat: (Match) -> Unit,
    onDiscover: () -> Unit,
    onUnmatch: (Match) -> Unit,
    onBlock: (Match) -> Unit,
    onReport: (Match) -> Unit
) {
    var selected by remember { mutableStateOf<Match?>(null) }
    var selectedLike by remember { mutableStateOf<Match?>(null) }
    var unmatchMatch by remember { mutableStateOf<Match?>(null) }
    var safetyMatch by remember { mutableStateOf<Match?>(null) }

    // De man har skrivit med ligger under Meddelanden, det senaste samtalet först
    val chats = conversations.filter { it.lastMessage != null }.sortedByDescending { it.lastMessage?.sentAt }
    val newMatches = conversations.filter { it.lastMessage == null }.map { it.match }

    Column(
        Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 20.dp)
    ) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            Text("Matchningar", color = RoseGold, fontSize = 28.sp, fontFamily = FontFamily.Serif)
            Spacer(Modifier.height(4.dp))
            if (conversations.any { it.match.profile.isExample } || likes.any { it.profile.isExample }) {
                Text(
                    "Exempelpersonerna är märkta. Inget skickas till dem.",
                    color = DustyRose, fontSize = 15.sp
                )
            }
            Spacer(Modifier.height(22.dp))
            SectionTitle(if (likes.isEmpty()) "Har gillat dig" else "Har gillat dig (${likes.size})")
            Spacer(Modifier.height(4.dp))
            Text(
                if (likes.isEmpty()) "När någon gillar dig visas personen här."
                else "Tryck på en person för att svara.",
                color = Cream, fontSize = 17.sp, lineHeight = 25.sp
            )
        }
        PeopleRow(likes, onClick = { selectedLike = it })

        Column(Modifier.padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(12.dp))
            SectionTitle("Nya matchningar")
            if (newMatches.isEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    if (conversations.isEmpty()) {
                        "Inga matchningar än. När du och någon annan har valt varandra i Upptäck visas personen här."
                    } else {
                        "Inga nya matchningar just nu."
                    },
                    color = Cream, fontSize = 17.sp, lineHeight = 25.sp
                )
            }
            if (conversations.isEmpty()) {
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

        PeopleRow(newMatches, onClick = { selected = it })

        Column(Modifier.padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(12.dp))
            SectionTitle("Meddelanden")
            if (chats.isEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    if (conversations.isEmpty()) "Inga samtal ännu."
                    else "Tryck på en matchning för att skriva ditt första meddelande.",
                    color = Cream, fontSize = 17.sp, lineHeight = 25.sp
                )
            }
            chats.forEach { chat ->
                chat.lastMessage?.let { message ->
                    ConversationRow(
                        match = chat.match,
                        lastMessage = message,
                        status = chat.status,
                        onClick = { onOpenChat(chat.match) }
                    )
                }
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
            onUnmatch = {
                selected = null
                unmatchMatch = match
            },
            onSafety = {
                selected = null
                safetyMatch = match
            }
        )
    }

    selectedLike?.let { like ->
        LikeDialog(
            like,
            onAnswer = { goal ->
                selectedLike = null
                onAnswerLike(like.profile, goal)
            },
            onSafety = {
                selectedLike = null
                safetyMatch = like
            },
            onDismiss = { selectedLike = null }
        )
    }

    unmatchMatch?.let { match ->
        UnmatchDialog(
            match.profile.name,
            onUnmatch = {
                unmatchMatch = null
                onUnmatch(match)
            },
            onDismiss = { unmatchMatch = null }
        )
    }

    safetyMatch?.let { match ->
        SafetyDialog(
            name = match.profile.name,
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

// Runda bilder i en rad som går att dra i sidled
@Composable
private fun PeopleRow(people: List<Match>, onClick: (Match) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(people, key = { it.profile.id }) { person -> NewMatch(person, onClick = { onClick(person) }) }
    }
}

// Visar någon som har gillat dig. Har personen valt både vänskap och kärlek får du välja vad du vill.
@Composable
private fun LikeDialog(
    like: Match,
    onAnswer: (RelationshipGoal?) -> Unit,
    onSafety: () -> Unit,
    onDismiss: () -> Unit
) {
    var choosing by remember { mutableStateOf(false) }

    if (!choosing) {
        MatchProfileDialog(
            like,
            onDismiss = onDismiss,
            onSafety = onSafety,
            onLikeBack = { if (like.goal == RelationshipGoal.Both) choosing = true else onAnswer(like.goal) },
            onDecline = { onAnswer(null) }
        )
        return
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Bordeaux,
        title = { Text("Gilla ${like.profile.name} tillbaka", color = RoseGold, fontFamily = FontFamily.Serif) },
        text = { Text("Vad vill du visa intresse för?", color = Cream, fontSize = 17.sp) },
        confirmButton = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GoldButton("Vänskap") { onAnswer(RelationshipGoal.Friendship) }
                GoldButton("Kärlek") { onAnswer(RelationshipGoal.Love) }
                GoldButton("Båda") { onAnswer(RelationshipGoal.Both) }
            }
        }
    )
}

// Rund bild med symbolen för vänskap, kärlek eller båda
@Composable
private fun NewMatch(match: Match, onClick: () -> Unit) {
    val isLove = match.goal == RelationshipGoal.Love
    Column(
        Modifier.clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClickLabel = "Visa profil", onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box {
            PersonPhoto(
                match.profile,
                contentDescription = null,
                modifier = Modifier.size(88.dp).clip(CircleShape)
                    .border(3.dp, RoseGold, CircleShape),
                small = true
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
        if (match.profile.isExample) Text("Exempel", color = DustyRose, fontSize = 15.sp)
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
// Knapparna visas bara när de har något att göra.
@Composable
internal fun MatchProfileDialog(
    match: Match,
    onDismiss: () -> Unit,
    onMessage: (() -> Unit)? = null,
    onUnmatch: (() -> Unit)? = null,
    onSafety: (() -> Unit)? = null,
    onLikeBack: (() -> Unit)? = null,
    onDecline: (() -> Unit)? = null
) {
    val profile = match.profile
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Bordeaux,
        title = {
            Text(profile.nameAndAge, color = RoseGold, fontFamily = FontFamily.Serif)
        },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PhotoPager(
                    profile.photoCount,
                    Modifier.fillMaxWidth().height(300.dp).clip(RoundedCornerShape(16.dp))
                ) { index ->
                    PersonPhoto(profile, "Bild ${index + 1} av ${profile.name}", Modifier.fillMaxSize(), index)
                }
                if (profile.place.isNotEmpty()) Text(profile.place, color = Cream, fontSize = 17.sp)
                if (onLikeBack != null) Text("Har gillat dig för", color = Cream, fontSize = 17.sp)
                GoalBadge(match.goal)
                Text("Om ${profile.name}", color = RoseGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(
                    profile.about.ifBlank { "${profile.name} har inte skrivit något om sig än." },
                    color = Cream, fontSize = 17.sp, lineHeight = 25.sp
                )
                if (profile.interests.isNotBlank()) {
                    Text("Intressen", color = RoseGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(profile.interests, color = Cream, fontSize = 17.sp, lineHeight = 25.sp)
                }
                if (profile.isExample) {
                    Text("Exempelprofil, ingen riktig person.", color = DustyRose, fontSize = 15.sp)
                }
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
                if (onLikeBack != null) GoldButton("Gilla tillbaka", onClick = onLikeBack)
                if (onDecline != null) {
                    Spacer(Modifier.height(8.dp))
                    OutlineButton("Nej tack", onClick = onDecline)
                }
                if (onUnmatch != null && onSafety != null) MatchButtons(onUnmatch, onSafety)
                else if (onSafety != null) SafetyTextButton("Blockera eller anmäl", onSafety)
                TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Stäng", color = RoseGold, fontSize = 17.sp)
                }
            }
        }
    )
}
