package com.example.match55plus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Samtalet med en matchning. onSend svarar om meddelandet togs emot.
@Composable
internal fun ChatScreen(
    match: Match,
    messages: List<ChatMessage>,
    unread: Boolean,
    sendFailed: Boolean,
    onSend: (String) -> Boolean,
    onRead: () -> Unit,
    onBack: () -> Unit,
    onUnmatch: () -> Unit,
    onBlock: () -> Unit,
    onReport: () -> Unit
) {
    val profile = match.profile
    val listState = rememberLazyListState()

    // Råd när den andra skriver om pengar, koder eller vill flytta samtalet
    val warnings = remember(messages) { scamWarnings(messages) }

    var text by remember { mutableStateOf("") }
    var showProfile by remember { mutableStateOf(false) }
    var showSafety by remember { mutableStateOf(false) }

    // Det som syns i ett öppet samtal räknas som läst
    val currentOnRead by rememberUpdatedState(onRead)
    LaunchedEffect(profile.id, unread) { if (unread) currentOnRead() }

    // Rullar ner till det senaste meddelandet
    LaunchedEffect(messages.lastOrNull()) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size)
    }

    Column(Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding()) {

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("‹ Tillbaka", color = RoseGold, fontSize = 17.sp)
            }

            // Tryck på bilden eller namnet för att läsa presentationen
            Row(
                Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                    .clickable(role = Role.Button, onClickLabel = "Visa profil") {
                        showProfile = true
                    }
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PersonPhoto(
                    profile,
                    contentDescription = null,
                    modifier = Modifier.size(52.dp).clip(CircleShape)
                        .border(2.dp, RoseGold, CircleShape),
                    small = true
                )
                Column {
                    Text(
                        profile.nameAndAge,
                        color = Cream, fontSize = 20.sp, fontFamily = FontFamily.Serif,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Text("Visa profil ›", color = RoseGold, fontSize = 15.sp)
                }
            }

            // Avmatcha, blockera eller anmäl
            OutlinedButton(
                onClick = { showSafety = true },
                modifier = Modifier.heightIn(min = 48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, RoseGold),
                contentPadding = PaddingValues(horizontal = 14.dp)
            ) {
                Text("Mer", color = RoseGold, fontSize = 16.sp)
            }
        }
        HorizontalDivider(color = RoseGold.copy(alpha = 0.2f))

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    color = Bordeaux,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (profile.isExample) {
                            "${profile.name} är en exempelprofil. Meddelandet skickas inte till någon riktig person."
                        } else {
                            "Skicka aldrig pengar till någon du inte har träffat. Tryck på Mer om något inte känns rätt."
                        },
                        color = DustyRose, fontSize = 15.sp, lineHeight = 22.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
            itemsIndexed(messages) { index, message ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    MessageBubble(message, isExample = profile.isExample)
                    warnings[index]?.let { warning -> ScamWarningCard(warning, onAct = { showSafety = true }) }
                }
            }
            if (messages.isEmpty() && !profile.hasLeft) {
                item { FirstMessages(profile, onChoose = { text = it }) }
            }
        }

        HorizontalDivider(color = RoseGold.copy(alpha = 0.2f))
        if (sendFailed) {
            Text(
                "Meddelandet kom inte fram. Kontrollera anslutningen och försök igen.",
                color = Color(0xFFFFAAAA), fontSize = 16.sp, lineHeight = 23.sp,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)
            )
        }
        if (profile.hasLeft) {
            Text(
                "Det går inte att skriva till den här personen längre.",
                color = DustyRose, fontSize = 16.sp, modifier = Modifier.padding(20.dp)
            )
        } else {
            MessageInput(text, onTextChange = { text = it }) { if (onSend(text)) text = "" }
        }
    }

    if (showProfile) {
        MatchProfileDialog(match, onDismiss = { showProfile = false })
    }
    if (showSafety) {
        SafetyDialog(
            name = profile.name,
            onUnmatch = onUnmatch,
            onBlock = onBlock,
            onReport = onReport,
            onDismiss = { showSafety = false }
        )
    }
}

// Egna meddelanden visas till höger och andras till vänster. I en grupp visas även namnet.
@Composable
internal fun MessageBubble(message: ChatMessage, isExample: Boolean = false, name: String? = null) {
    val fromMe = message.fromMe
    val status = when {
        message.pending -> "Skickas…"
        fromMe -> "Skickat"
        isExample -> "Exempelmeddelande"
        else -> null
    }
    Column(
        Modifier.fillMaxWidth().padding(
            start = if (fromMe) 48.dp else 0.dp,
            end = if (fromMe) 0.dp else 48.dp
        ),
        horizontalAlignment = if (fromMe) Alignment.End else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (name != null && !fromMe) Text(name, color = RoseGold, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Surface(
            color = if (fromMe) RoseGold else Bordeaux,
            contentColor = if (fromMe) Burgundy else Cream,
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomEnd = if (fromMe) 5.dp else 20.dp,
                bottomStart = if (fromMe) 20.dp else 5.dp
            )
        ) {
            Text(
                message.text, fontSize = 18.sp, lineHeight = 26.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
        Text(
            listOfNotNull(message.timeLabel(), status).joinToString(" · "),
            color = DustyRose, fontSize = 15.sp
        )
    }
}

// Skrivfältet och knappen Skicka. Stannar och frågar om texten ser ut som ett kortnummer eller personnummer.
@Composable
internal fun MessageInput(text: String, onTextChange: (String) -> Unit, onSend: () -> Unit) {
    var sensitiveNumber by remember { mutableStateOf<SensitiveNumber?>(null) }

    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = { if (it.length <= MAX_MESSAGE_LENGTH) onTextChange(it) },
            placeholder = { Text("Skriv ett meddelande", fontSize = 17.sp) },
            textStyle = TextStyle(fontSize = 18.sp),
            maxLines = 4,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Cream,
                unfocusedTextColor = Cream,
                focusedPlaceholderColor = DustyRose,
                unfocusedPlaceholderColor = DustyRose,
                focusedBorderColor = RoseGold,
                unfocusedBorderColor = DustyRose.copy(alpha = 0.6f),
                cursorColor = RoseGold,
                focusedContainerColor = Color.White.copy(alpha = 0.05f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.05f)
            )
        )
        Button(
            onClick = {
                val number = sensitiveNumberIn(text)
                if (number != null) sensitiveNumber = number else onSend()
            },
            modifier = Modifier.heightIn(min = 56.dp),
            shape = RoundedCornerShape(18.dp),
            contentPadding = PaddingValues(horizontal = 20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = RoseGold,
                contentColor = Burgundy
            )
        ) {
            Text("Skicka", fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
    }

    sensitiveNumber?.let { number ->
        SensitiveNumberDialog(
            number,
            onSendAnyway = {
                sensitiveNumber = null
                onSend()
            },
            onDismiss = { sensitiveNumber = null }
        )
    }
}
