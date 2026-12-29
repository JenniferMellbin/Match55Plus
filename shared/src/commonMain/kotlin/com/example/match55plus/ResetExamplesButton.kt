package com.example.match55plus

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Bara för utvecklingen. Ta bort filen och anropen i App.kt och DiscoverScreen.kt innan appen släpps.
// Tömmer val, matchningar och samtal efter en kontrollfråga. Blockeringar ligger kvar.
@Composable
internal fun ResetExamplesButton(
    onReset: () -> Unit,
    label: String = "Börja om med exempelprofilerna"
) {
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

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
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
                        confirm = false
                        onReset()
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Börja om", color = RoseGold, fontSize = 17.sp) }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirm = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Avbryt", color = RoseGold, fontSize = 17.sp) }
            }
        )
    }
}
