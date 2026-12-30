package com.example.match55plus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

// Gruppen för dem som ska på en träff
@Composable
internal fun MeetupChat(
    meetup: Meetup,
    store: MeetupStore,
    ownName: String,
    isHidden: (String) -> Boolean,
    onBlock: (Person) -> Unit,
    onReport: (Person) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var text by remember { mutableStateOf("") }
    var sendFailed by remember { mutableStateOf(false) }

    // Personen som varningsrutan gäller
    var safetyFor by remember { mutableStateOf<Person?>(null) }

    val messages = store.messagesIn(meetup.id).filter { !isHidden(it.from) }
    val warnings = remember(messages) { scamWarnings(messages.map { it.message }) }
    val unread = store.isUnread(meetup)

    LaunchedEffect(meetup.id) { store.followChat(meetup.id) }

    // Det som syns i en öppen grupp räknas som läst
    LaunchedEffect(unread) { if (unread) store.markAsRead(meetup.id) }

    // Rullar ner till det senaste meddelandet
    LaunchedEffect(messages.lastOrNull()) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size)
    }

    Column(Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding()) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
            PageHeader(meetup.title, onBack, backLabel = "Träffen")
            Text(meetup.timeLabel(), color = DustyRose, fontSize = 16.sp)
        }
        HorizontalDivider(color = RoseGold.copy(alpha = 0.2f))

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { ProfileNote("Alla som ska med kan läsa det här. Bestäm gärna var ni ses.") }
            itemsIndexed(messages) { index, message ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    MessageBubble(message.message, name = message.name)
                    warnings[index]?.let { warning ->
                        ScamWarningCard(warning, onAct = { safetyFor = memberNamed(message.from, message.name) })
                    }
                }
            }
        }

        HorizontalDivider(color = RoseGold.copy(alpha = 0.2f))
        if (sendFailed) {
            Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
                ProfileError("Meddelandet kom inte fram. Kontrollera anslutningen och försök igen.")
            }
        }
        if (meetup.cancelled) {
            Text(
                "Träffen är inställd, så det går inte att skriva mer.",
                color = DustyRose, fontSize = 16.sp, modifier = Modifier.padding(20.dp)
            )
        } else {
            MessageInput(text, onTextChange = { text = it }) {
                val message = text
                if (message.isNotBlank()) {
                    text = ""
                    sendFailed = false
                    scope.launch {
                        // Texten kommer tillbaka om den inte kom fram och inget nytt är skrivet
                        if (!store.send(meetup.id, ownName, message)) {
                            sendFailed = true
                            if (text.isEmpty()) text = message
                        }
                    }
                }
            }
        }
    }

    safetyFor?.let { person ->
        SafetyDialog(
            name = person.name,
            onBlock = {
                safetyFor = null
                onBlock(person)
            },
            onReport = {
                safetyFor = null
                onReport(person)
            },
            onDismiss = { safetyFor = null }
        )
    }
}
