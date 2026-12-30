package com.example.match55plus

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

// Innehållet på sidan Radera konto. provider är null när man loggar in med e-post och lösenord.
@Composable
internal fun DeleteAccountContent(
    provider: SocialProvider?,
    onDelete: suspend (password: String) -> DeleteResult,
    onBusy: (Boolean) -> Unit
) {
    val scope = rememberCoroutineScope()
    val passwordState = remember { TextFieldState() }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    // Raderar kontot efter att användaren har svarat ja på kontrollfrågan
    fun delete() {
        if (busy) return
        busy = true
        onBusy(true)
        error = ""
        scope.launch {
            try {
                error = onDelete(passwordState.text.toString()).message
                passwordState.clearText()
            } finally {
                busy = false
                onBusy(false)
            }
        }
    }

    Text(
        "När du raderar kontot tar vi bort:",
        color = Cream, fontSize = 17.sp, lineHeight = 25.sp
    )
    Surface(color = Bordeaux, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
                "Din profil och din bild",
                "Dina matchningar och meddelanden",
                "Dina val, inställningar och blockeringar",
                "Ditt födelsedatum och din inloggning"
            ).forEach { Text("•  $it", color = Cream, fontSize = 17.sp, lineHeight = 24.sp) }
        }
    }
    Text(
        "Det går inte att ångra. Vill du bara ta en paus kan du logga ut i stället, då finns allt kvar.",
        color = DustyRose, fontSize = 16.sp, lineHeight = 24.sp
    )

    if (provider == null) {
        Text("Skriv ditt lösenord för att bekräfta att det är du.", color = Cream, fontSize = 17.sp, lineHeight = 25.sp)
        RegistrationPasswordField(
            state = passwordState,
            label = "Lösenord",
            passwordVisible = passwordVisible,
            onTogglePassword = { passwordVisible = !passwordVisible },
            enabled = !busy
        )
    } else {
        Text(
            "Du loggar in med ${provider.label}. Vi ber dig bekräfta det en gång till.",
            color = Cream, fontSize = 17.sp, lineHeight = 25.sp
        )
    }

    if (error.isNotEmpty()) Text(error, color = Color(0xFFFFAAAA), fontSize = 16.sp, lineHeight = 23.sp)

    Button(
        onClick = {
            if (provider == null && passwordState.text.isEmpty()) error = "Skriv ditt lösenord först."
            else confirm = true
        },
        enabled = !busy,
        modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Raspberry,
            contentColor = Cream,
            disabledContainerColor = Raspberry.copy(alpha = 0.6f),
            disabledContentColor = Cream
        )
    ) {
        Text(if (busy) "Raderar…" else "Radera mitt konto", fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            containerColor = Bordeaux,
            title = { Text("Radera kontot för gott?", color = RoseGold, fontFamily = FontFamily.Serif) },
            text = { Text("Allt tas bort direkt och går inte att få tillbaka.", color = Cream, fontSize = 17.sp, lineHeight = 25.sp) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirm = false
                        delete()
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Radera", color = Color(0xFFFFAAAA), fontSize = 17.sp) }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Behåll kontot", color = RoseGold, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
