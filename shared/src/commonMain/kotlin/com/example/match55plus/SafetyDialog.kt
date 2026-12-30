package com.example.match55plus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Valet som användaren ska bekräfta
private enum class SafetyChoice { Unmatch, Block }

// Rutan med Avmatcha, Blockera och Anmäl.
// Avmatcha visas bara när onUnmatch finns, alltså när man har en matchning.
@Composable
internal fun SafetyDialog(
    name: String,
    onBlock: () -> Unit,
    onReport: () -> Unit,
    onDismiss: () -> Unit,
    onUnmatch: (() -> Unit)? = null
) {
    var toConfirm by remember { mutableStateOf<SafetyChoice?>(null) }

    when (toConfirm) {
        null -> AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = Bordeaux,
            title = { Text(name, color = RoseGold, fontFamily = FontFamily.Serif) },
            text = {
                Column(
                    Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (onUnmatch != null) {
                        SafetyOption(
                            "Avmatcha",
                            "Matchningen och samtalet tas bort. $name får inte veta det."
                        ) { toConfirm = SafetyChoice.Unmatch }
                    }
                    SafetyOption(
                        "Blockera",
                        "Ni ser inte varandra längre. $name får inte veta det."
                    ) { toConfirm = SafetyChoice.Block }
                    SafetyOption(
                        "Anmäl",
                        "Berätta för oss om något inte känns rätt.",
                        onClick = onReport
                    )
                }
            },
            confirmButton = {
                SafetyTextButton("Avbryt", onDismiss)
            }
        )

        SafetyChoice.Unmatch -> ConfirmSafetyDialog(
            title = "Avmatcha $name?",
            text = "Matchningen och hela samtalet tas bort. Det går inte att ångra.",
            confirmLabel = "Avmatcha",
            onConfirm = { onUnmatch?.invoke() },
            onDismiss = onDismiss
        )

        SafetyChoice.Block -> ConfirmSafetyDialog(
            title = "Blockera $name?",
            text = "$name försvinner från Upptäck, matchningar och meddelanden. " +
                    "Du kan ångra dig under Blockerade personer i Min profil.",
            confirmLabel = "Blockera",
            onConfirm = onBlock,
            onDismiss = onDismiss
        )
    }
}

// Ett stort val med en kort förklaring under
@Composable
private fun SafetyOption(title: String, description: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, DustyRose.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title, color = Cream, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(description, color = DustyRose, fontSize = 16.sp, lineHeight = 22.sp)
        }
    }
}

// Kontrollfråga innan något tas bort
@Composable
private fun ConfirmSafetyDialog(
    title: String,
    text: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Bordeaux,
        title = { Text(title, color = RoseGold, fontFamily = FontFamily.Serif) },
        text = { Text(text, color = Cream, fontSize = 17.sp, lineHeight = 25.sp) },
        confirmButton = { SafetyTextButton(confirmLabel, onConfirm) },
        dismissButton = { SafetyTextButton("Avbryt", onDismiss) }
    )
}

// Textknapp i samma storlek i alla trygghetsrutor
@Composable
private fun SafetyTextButton(text: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.heightIn(min = 48.dp)) {
        Text(text, color = RoseGold, fontSize = 17.sp)
    }
}

// Raden under Inställningar som visar blockerade personer och låter användaren ångra sig
@Composable
internal fun BlockedPeopleRow(blocked: List<BlockedPerson>, onUnblock: (BlockedPerson) -> Unit) {
    var showList by remember { mutableStateOf(false) }

    ProfileRow(
        title = "Blockerade personer",
        description = when (val count = blocked.size) {
            0 -> "Ingen är blockerad"
            1 -> "1 person"
            else -> "$count personer"
        },
        onClick = { showList = true }
    )

    if (showList) {
        AlertDialog(
            onDismissRequest = { showList = false },
            containerColor = Bordeaux,
            title = {
                Text("Blockerade personer", color = RoseGold, fontFamily = FontFamily.Serif)
            },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    if (blocked.isEmpty()) {
                        Text("Du har inte blockerat någon.", color = Cream, fontSize = 17.sp)
                    }
                    blocked.forEach { person ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                person.name,
                                color = Cream, fontSize = 18.sp,
                                modifier = Modifier.weight(1f)
                            )
                            SafetyTextButton("Avblockera") { onUnblock(person) }
                        }
                    }
                }
            },
            confirmButton = { SafetyTextButton("Stäng") { showList = false } }
        )
    }
}
