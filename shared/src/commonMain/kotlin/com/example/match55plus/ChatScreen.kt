package com.example.match55plus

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
import kotlinx.coroutines.launch

// Samtalet med en matchning. onSend svarar om meddelandet togs emot.
@Composable
internal fun ChatScreen(
    match: Match,
    messages: List<ChatMessage>,
    unread: Boolean,
    sendFailed: Boolean,
    onSend: (String) -> Boolean,
    loadVoice: suspend (VoiceNote) -> VoiceClip?,
    onVoice: (VoiceClip) -> Unit,
    onRead: () -> Unit,
    onBack: () -> Unit,
    onUnmatch: () -> Unit,
    onBlock: () -> Unit,
    onReport: () -> Unit
) {
    val profile = match.profile
    val voice = key(profile.id) { LocalVoiceSession.current?.invoke() }
    val limited = !profile.isExample && unanswered(messages) >= MAX_UNANSWERED
    LaunchedEffect(limited, profile.hasLeft) {
        if (limited || profile.hasLeft) voice?.discard()
    }
    val listState = rememberLazyListState()

    // Råd när den andra skriver om pengar, koder eller vill flytta samtalet
    val warnings = remember(messages) { scamWarnings(messages) }

    var text by remember { mutableStateOf("") }
    var showProfile by remember { mutableStateOf(false) }
    var showSafety by remember { mutableStateOf(false) }
    var showUnmatch by remember { mutableStateOf(false) }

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
                    Text(if (profile.isExample) "Exempelprofil ›" else "Visa profil ›", color = RoseGold, fontSize = 15.sp, lineHeight = 21.sp)
                }
            }
        }
        MatchButtons(onUnmatch = { showUnmatch = true }, onSafety = { showSafety = true })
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
                            "Skicka aldrig pengar till någon du inte har träffat. Blockera eller anmäl om något inte känns rätt."
                        },
                        color = DustyRose, fontSize = 15.sp, lineHeight = 22.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
            itemsIndexed(messages) { index, message ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    MessageBubble(message, isExample = profile.isExample, session = voice, loadVoice = loadVoice)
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
        if (!profile.hasLeft && limited) {
            Text("Du har skickat $MAX_UNANSWERED meddelanden i rad. Vänta på svar innan du skriver igen.",
                color = Cream, fontSize = 17.sp, lineHeight = 24.sp, modifier = Modifier.padding(16.dp))
        } else if (profile.hasLeft) {
            Text(
                "Det går inte att skriva till den här personen längre.",
                color = DustyRose, fontSize = 16.sp, modifier = Modifier.padding(20.dp)
            )
        } else {
            if (voice != null) VoiceControls(voice, profile.isExample, onVoice)
            if (voice?.recording != true && voice?.draft == null) {
                MessageInput(text, onTextChange = { text = it }) { if (onSend(text)) text = "" }
            }
        }
    }

    if (showProfile) {
        MatchProfileDialog(match, onDismiss = { showProfile = false })
    }
    if (showUnmatch) {
        UnmatchDialog(profile.name, onUnmatch = onUnmatch, onDismiss = { showUnmatch = false })
    }
    if (showSafety) {
        SafetyDialog(
            name = profile.name,
            onBlock = onBlock,
            onReport = onReport,
            onDismiss = { showSafety = false }
        )
    }
}

// Egna meddelanden visas till höger och den andras till vänster
@Composable
private fun MessageBubble(
    message: ChatMessage,
    isExample: Boolean,
    session: VoiceSession?,
    loadVoice: suspend (VoiceNote) -> VoiceClip?
) {
    val fromMe = message.fromMe
    val status = when {
        isExample && message.voice != null -> "Test · bara på denna enhet"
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
            val note = message.voice
            if (note != null && session != null) {
                PlayVoice(session, note, LocalContentColor.current, loadVoice)
            } else Text(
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
private fun MessageInput(text: String, onTextChange: (String) -> Unit, onSend: () -> Unit) {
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
            enabled = text.isNotBlank(),
            onClick = {
                val number = sensitiveNumberIn(text)
                if (number != null) sensitiveNumber = number else onSend()
            },
            modifier = Modifier.heightIn(min = 56.dp),
            shape = RoundedCornerShape(18.dp),
            contentPadding = PaddingValues(horizontal = 20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = RoseGold,
                contentColor = Burgundy,
                disabledContainerColor = Bordeaux,
                disabledContentColor = DustyRose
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

// Knappen som hämtar och spelar upp ett röstmeddelande
@Composable
private fun PlayVoice(
    session: VoiceSession,
    note: VoiceNote,
    color: Color,
    loadVoice: suspend (VoiceNote) -> VoiceClip?
) {
    val scope = rememberCoroutineScope()
    var clip by remember(note) { mutableStateOf(note.clip) }
    var loading by remember(note) { mutableStateOf(false) }
    var failed by remember(note) { mutableStateOf(false) }

    TextButton(
        onClick = {
            val ready = clip
            if (ready != null) {
                session.toggle(ready)
            } else if (!loading) {
                loading = true
                failed = false
                scope.launch {
                    clip = loadVoice(note)
                    loading = false
                    failed = clip == null
                    clip?.let { session.toggle(it) }
                }
            }
        },
        enabled = !session.recording,
        modifier = Modifier.heightIn(min = 52.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        Text(
            when {
                clip != null && session.playing === clip -> "■  Stoppa"
                loading -> "Hämtar…"
                failed -> "Gick inte att hämta. Försök igen"
                else -> "▶  Lyssna · ${voiceLength(note.seconds)}"
            },
            color = color, fontSize = 17.sp, fontWeight = FontWeight.Bold
        )
    }
}

// Spelar in, lyssnar igenom och skickar
@Composable
private fun VoiceControls(session: VoiceSession, example: Boolean, send: (VoiceClip) -> Unit) {
    val clip = session.draft
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        session.error?.let { Text(it, color = Cream, fontSize = 16.sp, lineHeight = 22.sp) }
        when {
            session.recording -> {
                Text("Spelar in · ${voiceLength(session.elapsed)} av ${voiceLength(MAX_VOICE_SECONDS)}", color = Cream,
                    fontSize = 18.sp, modifier = Modifier.padding(vertical = 8.dp))
                GoldButton("Stoppa inspelning") { session.stop() }
                TextButton(onClick = session::discard) { Text("Avbryt", color = Cream, fontSize = 17.sp) }
            }
            clip != null -> {
                if (example) Text("Testljudet sparas bara under den här sessionen.", color = DustyRose, fontSize = 15.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically) {
                    PlayVoice(session, remember(clip) { VoiceNote("draft", clip.seconds, clip) }, RoseGold) { it.clip }
                    TextButton(onClick = session::discard) { Text("Ta bort", color = Cream, fontSize = 17.sp) }
                }
                GoldButton(if (example) "Prova att skicka" else "Skicka röstmeddelande") {
                    if (session.draft === clip) {
                        session.discard()
                        send(clip)
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            else -> TextButton(onClick = session::record, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Icon(microphoneIcon, null, tint = RoseGold)
                Spacer(Modifier.width(8.dp))
                Text("Spela in röstmeddelande", color = RoseGold, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
