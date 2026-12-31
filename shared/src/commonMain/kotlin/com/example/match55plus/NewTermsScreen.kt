package com.example.match55plus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Visas när villkoren har ändrats sedan medlemmen sa ja. Profilen är kvar som den var tills medlemmen har valt.
@Composable
internal fun NewTermsScreen(onAccept: suspend () -> Unit, onWithdraw: suspend () -> Unit, onLogout: () -> Unit) {
    val scope = rememberCoroutineScope()
    val showLegalText = LocalShowLegalText.current
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    // Sparar valet och visar ett besked om det inte gick
    fun choose(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        error = ""
        scope.launch {
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = "Det gick inte att spara. Kontrollera anslutningen och försök igen."
            } finally {
                busy = false
            }
        }
    }

    Column(
        Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Vi har ändrat villkoren", color = RoseGold, fontFamily = FontFamily.Serif, fontSize = 29.sp, lineHeight = 37.sp)
        Text(
            "Läs dem gärna. Säger du ja visas din profil som vanligt. Då får Match55plus fortsätta använda uppgifterna " +
                    "om vem du är och vem du vill träffa för att hitta matchningar, även om de kan visa din sexuella läggning.",
            color = Cream, fontSize = 17.sp, lineHeight = 25.sp
        )
        LegalLink("Läs användarvillkoren") { showLegalText(LegalText.Terms) }
        LegalLink("Läs integritetspolicyn") { showLegalText(LegalText.Privacy) }
        ProfileError(error)
        GoldButton(if (busy) "Sparar…" else "Ja, jag godkänner", enabled = !busy) { choose(onAccept) }
        OutlineButton("Nej, ta bort min profil") { choose(onWithdraw) }
        Text(
            "Väljer du nej tas din profil, dina matchningar och samtal med medlemmar bort. Kontot finns kvar.",
            color = DustyRose, fontSize = 15.sp, lineHeight = 21.sp
        )
        OutlineButton("Logga ut", onClick = onLogout)
    }
}
