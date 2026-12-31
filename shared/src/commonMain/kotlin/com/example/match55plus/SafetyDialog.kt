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

// Knapparna som alltid syns hos en matchning, så att man inte behöver leta i en meny
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MatchButtons(onUnmatch: () -> Unit, onSafety: () -> Unit, modifier: Modifier = Modifier) {
    FlowRow(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        SafetyTextButton("Avmatcha", onUnmatch)
        SafetyTextButton("Blockera eller anmäl", onSafety)
    }
}

// En enda fråga innan matchningen tas bort
@Composable
internal fun UnmatchDialog(name: String, onUnmatch: () -> Unit, onDismiss: () -> Unit) {
    ConfirmSafetyDialog(
        title = "Vill du avmatcha $name?",
        text = "Ni kan inte skriva till varandra längre och samtalet tas bort. Det går inte att ångra.",
        confirmLabel = "Ja, avmatcha",
        onConfirm = onUnmatch,
        onDismiss = onDismiss
    )
}

// Rutan med Blockera och Anmäl
@Composable
internal fun SafetyDialog(
    name: String,
    onBlock: () -> Unit,
    onReport: () -> Unit,
    onDismiss: () -> Unit
) {
    var confirmBlock by remember { mutableStateOf(false) }

    if (confirmBlock) {
        ConfirmSafetyDialog(
            title = "Vill du blockera $name?",
            text = "Ni ser inte varandra längre i appen. " +
                    "Du kan ångra dig under Blockerade personer i Inställningar.",
            confirmLabel = "Ja, blockera",
            onConfirm = onBlock,
            onDismiss = onDismiss
        )
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = Bordeaux,
            title = { Text(name, color = RoseGold, fontFamily = FontFamily.Serif) },
            text = {
                Column(
                    Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SafetyOption(
                        "Blockera",
                        "Ni ser inte varandra längre. $name får inte veta det."
                    ) { confirmBlock = true }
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
        confirmButton = {
            // Stora knappar under varandra är lättare att träffa rätt på
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GoldButton(confirmLabel, onClick = onConfirm)
                OutlineButton("Nej, gå tillbaka", onClick = onDismiss)
            }
        }
    )
}

// Textknapp i samma storlek i alla trygghetsrutor
@Composable
internal fun SafetyTextButton(text: String, onClick: () -> Unit) {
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
