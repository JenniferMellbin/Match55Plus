package com.example.match55plus

import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.unit.sp
import kotlin.time.Clock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

// Telefonens ruta för att spara en fil. onResult får true när filen är sparad, false om det inte gick
// och null när användaren ångrade sig.
typealias FileSaver = @Composable (onResult: (Boolean?) -> Unit) -> ((name: String, content: String) -> Unit)

// Sidan Mina uppgifter: hämta en kopia, rätta, ta tillbaka samtycket eller radera
@Composable
internal fun MyDataContent(
    loadMyData: (suspend () -> DataExport)?,
    fileSaver: FileSaver?,
    onOpen: (ProfilePage) -> Unit,
    onBusy: (Boolean) -> Unit
) {
    val scope = rememberCoroutineScope()
    val showLegalText = LocalShowLegalText.current
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    val saveFile = fileSaver?.invoke { saved ->
        when (saved) {
            true -> message = "Filen är sparad. Den innehåller privata uppgifter, så var försiktig med vem du delar den med."
            false -> error = "Filen kunde inte sparas. Försök igen."
            null -> Unit
        }
    }

    // Samlar ihop allt och öppnar telefonens ruta där man väljer var filen ska ligga
    fun download() {
        val load = loadMyData ?: return
        val save = saveFile ?: return
        if (busy) return
        busy = true
        onBusy(true)
        message = ""
        error = ""
        scope.launch {
            try {
                val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
                save("match55plus mina uppgifter $today.html", load().toHtml("$today"))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = "Uppgifterna kunde inte hämtas. Kontrollera anslutningen och försök igen."
            } finally {
                busy = false
                onBusy(false)
            }
        }
    }

    Text(
        "Uppgifterna är dina. Här kan du se vad vi har sparat, ändra det eller ta bort det.",
        color = Cream, fontSize = 17.sp, lineHeight = 25.sp
    )
    if (loadMyData != null && saveFile != null) {
        GoldButton(if (busy) "Hämtar…" else "Hämta en kopia", enabled = !busy, onClick = { download() })
        Text(
            "Du får en fil med din profil, dina bilder, val, matchningar, meddelanden och anmälningar. " +
                    "Den öppnas i webbläsaren.",
            color = DustyRose, fontSize = 15.sp, lineHeight = 21.sp
        )
    } else {
        ProfileNote("Det går inte att hämta en kopia på den här telefonen än.")
    }
    ProfileError(error)
    if (message.isNotEmpty()) ProfileNote(message)

    ProfileRow("Ändra uppgifter", "Namn, bilder, ort, presentation och intressen") { onOpen(ProfilePage.About) }
    ProfileRow("Samtycke", "Dölj profilen eller ta tillbaka ditt ja") { onOpen(ProfilePage.Visibility) }
    ProfileRow("Radera konto", "Tar bort din profil och allt vi har sparat om dig") { onOpen(ProfilePage.DeleteAccount) }
    LegalLink("Läs integritetspolicyn") { showLegalText(LegalText.Privacy) }
}
