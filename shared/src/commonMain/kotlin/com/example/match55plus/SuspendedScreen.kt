package com.example.match55plus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Visas i stället för appens flikar när en administratör har stängt av kontot
@Composable
internal fun SuspendedScreen(onDeleteAccount: () -> Unit, onLogout: () -> Unit) {
    val showLegalText = LocalShowLegalText.current
    Column(
        Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 60.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            "Ditt konto är avstängt",
            color = RoseGold, fontSize = 30.sp, lineHeight = 38.sp, fontFamily = FontFamily.Serif
        )
        Text(
            "Vi har stängt av kontot efter en anmälan. Din profil visas inte för andra, och du kan inte skriva " +
                    "meddelanden. Tycker du att det är fel kan du skriva till $CONTACT_EMAIL.",
            color = Cream, fontSize = 18.sp, lineHeight = 27.sp
        )
        LegalLink("Läs användarvillkoren") { showLegalText(LegalText.Terms) }
        OutlineButton("Logga ut", onClick = onLogout)
        ProfileRow("Radera konto", "Tar bort allt vi har sparat om dig", onClick = onDeleteAccount)
    }
}
