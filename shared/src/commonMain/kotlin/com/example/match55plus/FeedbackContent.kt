package com.example.match55plus

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Så lång får en synpunkt vara
private const val MAX_FEEDBACK_LENGTH = 1000

// En synpunkt så som administratören ser den. Den visar inte vem som har skrivit.
data class Feedback(val text: String, val createdAt: Instant)

// Sidan där man berättar vad man tycker om appen
@Composable
internal fun FeedbackContent(onSend: suspend (String) -> Unit) {
    val scope = rememberCoroutineScope()
    var text by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var sent by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    // Skickar texten och tömmer rutan när den har kommit fram
    fun send() {
        if (sending) return
        sending = true
        error = ""
        scope.launch {
            try {
                onSend(text.trim())
                text = ""
                sent = true
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = "Det gick inte att skicka. Kontrollera anslutningen och försök igen."
            } finally {
                sending = false
            }
        }
    }

    Text(
        "Var något svårt, konstigt eller bra? Allt du berättar hjälper oss att göra appen bättre.",
        color = Cream, fontSize = 17.sp, lineHeight = 25.sp
    )
    OutlinedTextField(
        value = text,
        onValueChange = {
            if (it.length <= MAX_FEEDBACK_LENGTH) text = it
            sent = false
        },
        enabled = !sending,
        label = { Text("Skriv här") },
        minLines = 5,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Cream, unfocusedTextColor = Cream,
            focusedLabelColor = RoseGold, unfocusedLabelColor = DustyRose,
            focusedBorderColor = RoseGold, unfocusedBorderColor = DustyRose.copy(alpha = 0.6f),
            cursorColor = RoseGold
        )
    )
    ProfileError(error)
    if (sent) ProfileNote("Tack! Vi har fått det du skrev.")
    GoldButton(if (sending) "Skickar…" else "Skicka", enabled = text.isNotBlank() && !sending) { send() }
    Text(
        "Skriv inget känsligt här. Vill du anmäla någon gör du det på personens profil.",
        color = DustyRose, fontSize = 15.sp, lineHeight = 21.sp
    )
}

// Listan med synpunkter som administratören läser, den nyaste först
@Composable
internal fun FeedbackList(admin: AdminService) {
    var feedback by remember { mutableStateOf<List<Feedback>?>(null) }
    var failed by remember { mutableStateOf(false) }
    var attempt by remember { mutableIntStateOf(0) }

    LaunchedEffect(attempt) {
        failed = false
        try {
            feedback = admin.loadFeedback()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failed = true
        }
    }

    if (failed) {
        ProfileError("Det gick inte. Kontrollera anslutningen och försök igen.")
        OutlineButton("Försök igen") { attempt++ }
    }
    val loaded = feedback
    if (loaded == null) {
        if (!failed) CircularProgressIndicator(color = RoseGold)
        return
    }
    if (loaded.isEmpty()) ProfileNote("Ingen har skrivit något än.")
    loaded.forEach { item ->
        Surface(color = Bordeaux, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(ChatMessage("", item.createdAt).timeLabel(), color = DustyRose, fontSize = 15.sp)
                Text(item.text, color = Cream, fontSize = 17.sp, lineHeight = 25.sp)
            }
        }
    }
}
