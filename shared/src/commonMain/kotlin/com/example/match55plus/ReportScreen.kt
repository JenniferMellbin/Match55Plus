package com.example.match55plus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Så lång får beskrivningen i en anmälan vara
private const val MAX_REPORT_LENGTH = 1000

// Skärmen där man anmäler någon och kan blockera personen samtidigt.
// onSend skickar anmälan och kastar ett fel om den inte kom fram.
@Composable
internal fun ReportScreen(
    profile: Person,
    onSend: suspend (ReportReason, String) -> Unit,
    onBack: () -> Unit,
    onBlock: () -> Unit,
    onDone: () -> Unit
) {
    var reason by remember { mutableStateOf<ReportReason?>(null) }
    var alsoBlock by remember { mutableStateOf(true) }
    var details by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var sent by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Skickar anmälan. Blockeringen görs först när anmälan har kommit fram.
    fun send() {
        val chosen = reason
        if (sending) return
        if (chosen == null) {
            error = "Välj vad som har hänt först."
            return
        }
        sending = true
        error = ""
        scope.launch {
            try {
                onSend(chosen, details)
                if (alsoBlock) onBlock()
                sent = true
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = "Anmälan kunde inte skickas. Kontrollera anslutningen och försök igen."
            } finally {
                sending = false
            }
        }
    }

    Column(
        Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        if (sent) {
            ReportThanks(profile, reason, blocked = alsoBlock, onDone = onDone)
        } else {
            TextButton(
                onClick = onBack,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("‹ Tillbaka", color = RoseGold, fontSize = 17.sp)
            }
            Text(
                "Anmäl ${profile.name}",
                color = RoseGold, fontSize = 28.sp, fontFamily = FontFamily.Serif
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Vad har hänt? ${profile.name} får inte veta att du har anmält.",
                color = Cream, fontSize = 17.sp, lineHeight = 25.sp
            )
            Spacer(Modifier.height(16.dp))

            Column(
                Modifier.selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ReportReason.entries.forEach { option ->
                    ReasonOption(option.label, selected = reason == option) {
                        reason = option
                        error = ""
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = details,
                onValueChange = { if (it.length <= MAX_REPORT_LENGTH) details = it },
                enabled = !sending,
                label = { Text("Vill du berätta mer? (valfritt)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Cream, unfocusedTextColor = Cream,
                    focusedLabelColor = RoseGold, unfocusedLabelColor = DustyRose,
                    focusedBorderColor = RoseGold, unfocusedBorderColor = DustyRose.copy(alpha = 0.6f),
                    cursorColor = RoseGold
                )
            )
            Spacer(Modifier.height(8.dp))

            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .toggleable(alsoBlock, role = Role.Checkbox) { alsoBlock = it }
                    .heightIn(min = 56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = alsoBlock,
                    onCheckedChange = null,
                    modifier = Modifier.padding(12.dp),
                    colors = CheckboxDefaults.colors(
                        checkedColor = RoseGold,
                        uncheckedColor = DustyRose,
                        checkmarkColor = Burgundy
                    )
                )
                Text("Blockera ${profile.name} också", color = Cream, fontSize = 17.sp)
            }

            if (error.isNotEmpty()) {
                Text(
                    error,
                    color = Color(0xFFFFAAAA), fontSize = 16.sp, lineHeight = 23.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            ReportButton(if (sending) "Skickar…" else "Skicka anmälan") { send() }
        }
    }
}

// En orsak som går att välja. Bara en kan vara vald.
@Composable
private fun ReasonOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (selected) Bordeaux else Color.Transparent,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, if (selected) RoseGold else DustyRose.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
    ) {
        Row(
            Modifier.heightIn(min = 54.dp).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            RadioButton(
                selected = selected,
                onClick = null,
                colors = RadioButtonDefaults.colors(
                    selectedColor = RoseGold,
                    unselectedColor = DustyRose
                )
            )
            Text(label, color = Cream, fontSize = 18.sp)
        }
    }
}

// Tack efter anmälan, med ett råd när det gäller pengar eller hot
@Composable
private fun ReportThanks(
    profile: Person,
    reason: ReportReason?,
    blocked: Boolean,
    onDone: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Spacer(Modifier.height(40.dp))
        Text(
            "Tack för att du berättade",
            color = RoseGold, fontSize = 28.sp, lineHeight = 36.sp, fontFamily = FontFamily.Serif
        )
        if (blocked) {
            Text(
                "${profile.name} är blockerad. Du kan ångra dig under Blockerade personer i Min profil.",
                color = Cream, fontSize = 17.sp, lineHeight = 25.sp
            )
        }
        val advice = when (reason) {
            ReportReason.Money -> "Skicka aldrig pengar till någon du bara har träffat på nätet."
            ReportReason.Threat -> "Känner du dig hotad kan du kontakta polisen. Ring 112 om det är akut."
            else -> null
        }
        if (advice != null) {
            Surface(color = Bordeaux, shape = RoundedCornerShape(16.dp)) {
                Text(
                    advice, color = Cream, fontSize = 18.sp, lineHeight = 26.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.padding(18.dp)
                )
            }
        }
        Text(
            if (profile.isExample) {
                "Det här är en exempelprofil, så anmälan har inte skickats till någon."
            } else {
                "Vi läser alla anmälningar och kan stänga av konton som bryter mot reglerna."
            },
            color = DustyRose, fontSize = 16.sp, lineHeight = 23.sp
        )
        ReportButton("Klar", onDone)
    }
}

// Bred guldfärgad knapp
@Composable
private fun ReportButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = RoseGold, contentColor = Burgundy)
    ) {
        Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}
