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

// Sparar att den som skapar ett konto har kryssat i villkoren
interface TermsStore {

    // Har användaren redan godkänt villkoren?
    suspend fun hasAccepted(userId: String): Boolean

    // Sparar versionen av villkoren och tiden
    suspend fun accept(userId: String)
}

// Gör lagringen tillgänglig för registreringsskärmen
val LocalTermsStore = staticCompositionLocalOf<TermsStore?> { null }

// Det som ska kryssas i. Ingen ruta är ikryssad från början.
internal class TermsChoices {
    var terms by mutableStateOf(false)
    var privacy by mutableStateOf(false)
    var sensitive by mutableStateOf(false)
    val allAccepted: Boolean get() = terms && privacy && sensitive
}

// De tre kryssrutorna med länkar till texterna
@Composable
internal fun TermsCheckboxes(choices: TermsChoices, enabled: Boolean) {
    val showLegalText = LocalShowLegalText.current
    ConsentRow("Jag godkänner användarvillkoren.", choices.terms, enabled) { choices.terms = it }
    LegalLink("Läs användarvillkoren") { showLegalText(LegalText.Terms) }
    ConsentRow("Jag har läst integritetspolicyn.", choices.privacy, enabled) { choices.privacy = it }
    LegalLink("Läs integritetspolicyn") { showLegalText(LegalText.Privacy) }
    ConsentRow(
        "Ja, Match55plus får spara vem jag är och vem jag vill träffa, även om det kan visa min sexuella läggning.",
        choices.sensitive, enabled
    ) { choices.sensitive = it }
}

// Visas efter första inloggningen tills villkoren är ikryssade, till exempel för den som loggar in med Google
@Composable
internal fun AccountTermsScreen(userId: String, store: TermsStore, onAccepted: () -> Unit, onLogout: () -> Unit) {
    val scope = rememberCoroutineScope()
    val choices = remember { TermsChoices() }
    var loading by remember { mutableStateOf(true) }
    var loadFailed by remember { mutableStateOf(false) }
    var attempt by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    // Den som redan har godkänt går vidare direkt
    LaunchedEffect(attempt) {
        loading = true
        loadFailed = false
        try {
            if (store.hasAccepted(userId)) onAccepted() else loading = false
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            loading = false
            loadFailed = true
        }
    }

    // Sparar godkännandet och går vidare
    fun accept() {
        if (busy || !choices.allAccepted) return
        busy = true
        error = ""
        scope.launch {
            try {
                store.accept(userId)
                onAccepted()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = "Det gick inte att spara. Kontrollera anslutningen och försök igen."
            } finally {
                busy = false
            }
        }
    }

    if (loading) {
        LoadingScreen()
        return
    }

    Column(
        Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (loadFailed) {
            BirthDateMessage("Något gick fel", "Vi kunde inte hämta dina uppgifter. Kontrollera anslutningen och försök igen.")
            GoldButton("Försök igen") { attempt++ }
        } else {
            Text("Välkommen!", color = RoseGold, fontFamily = FontFamily.Serif, fontSize = 30.sp, lineHeight = 38.sp)
            Text(
                "Innan du börjar behöver du läsa och kryssa i de här tre rutorna.",
                color = Cream, fontSize = 17.sp, lineHeight = 25.sp
            )
            TermsCheckboxes(choices, enabled = !busy)
            ProfileError(error)
            GoldButton(if (busy) "Sparar…" else "Fortsätt", enabled = choices.allAccepted && !busy) { accept() }
            Text(
                "Du kan ändra dig när du vill genom att radera kontot under Inställningar.",
                color = DustyRose, fontSize = 15.sp, lineHeight = 21.sp
            )
        }
        OutlineButton("Logga ut", onClick = onLogout)
    }
}
