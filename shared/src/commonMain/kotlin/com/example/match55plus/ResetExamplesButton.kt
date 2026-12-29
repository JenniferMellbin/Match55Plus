package com.example.match55plus

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Bara för utvecklingen. Ta bort filen och anropen i ProfileScreen.kt och DiscoverScreen.kt innan appen släpps.
// Tömmer val, matchningar och samtal efter en kontrollfråga. Blockeringar ligger kvar.
@Composable
internal fun ResetExamplesButton(onReset: () -> Unit, label: String) {
    var confirm by remember { mutableStateOf(false) }

    OutlinedButton(
        onClick = { confirm = true },
        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
    ) {
        Text(
            label,
            color = RoseGold, fontSize = 17.sp, textAlign = TextAlign.Center
        )
    }

    if (confirm) ResetDialog(onReset, onDismiss = { confirm = false })
}

// Samma sak som en rad under Inställningar
@Composable
internal fun ResetExamplesRow(onReset: () -> Unit) {
    var confirm by remember { mutableStateOf(false) }

    ProfileRow(
        title = "Börja om med exempelprofilerna",
        description = "Bara under utvecklingen",
        onClick = { confirm = true }
    )

    if (confirm) ResetDialog(onReset, onDismiss = { confirm = false })
}

// Kontrollfrågan innan något tas bort
@Composable
private fun ResetDialog(onReset: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Bordeaux,
        title = { Text("Börja om?", color = RoseGold, fontFamily = FontFamily.Serif) },
        text = {
            Text(
                "Dina val, matchningar och meddelanden tas bort. " +
                        "Personer du har blockerat är fortfarande blockerade. Din egen profil ändras inte.",
                color = Cream, fontSize = 17.sp, lineHeight = 25.sp
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onDismiss()
                    onReset()
                },
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("Börja om", color = RoseGold, fontSize = 17.sp) }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("Avbryt", color = RoseGold, fontSize = 17.sp) }
        }
    )
}
