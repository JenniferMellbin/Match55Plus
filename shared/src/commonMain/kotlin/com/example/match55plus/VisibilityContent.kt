package com.example.match55plus

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Kort beskrivning av läget, till raden i Min profil
internal fun visibilitySummary(status: MemberStatus): String = when {
    status.visible -> "Andra medlemmar kan hitta dig i Upptäck"
    status.review == ReviewStatus.Waiting -> "Vi tittar på din profil. Sedan visas den"
    status.review == ReviewStatus.Denied -> "Något behöver ändras innan den kan visas"
    status.published != null -> "Dold. Bara dina matchningar kan se dig"
    else -> "Du syns inte för andra än"
}

// Innehållet på sidan Synlig för andra.
// profile är det andra får se, eller null när något som behövs saknas i Om mig.
@Composable
internal fun VisibilityContent(
    members: MemberStore,
    profile: Person?,
    photos: List<String>,
    onEditProfile: () -> Unit,
    onBusy: (Boolean) -> Unit
) {
    val scope = rememberCoroutineScope()
    val status = members.status
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var confirmLeave by remember { mutableStateOf(false) }

    // Gör en ändring på kontot och visar ett besked om det inte gick
    fun change(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        onBusy(true)
        error = ""
        scope.launch {
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = "Det gick inte att ändra just nu. Kontrollera anslutningen och försök igen."
            } finally {
                busy = false
                onBusy(false)
            }
        }
    }

    if (status.published == null) {
        FirstTimeVisible(
            profile = profile,
            busy = busy,
            error = error,
            onEditProfile = onEditProfile,
            onAccept = { change { members.publish(checkNotNull(profile), photos, visible = true) } }
        )
        return
    }

    ProfileNote(
        when {
            status.visible ->
                "Din profil är synlig. Andra medlemmar kan hitta dig i Upptäck, och du kan se dem."
            status.review == ReviewStatus.Waiting ->
                "Tack! Vi tittar på alla nya profiler innan de visas, för allas trygghet. " +
                        "Det brukar ta högst ett dygn. Sedan syns du för andra, och du kan se dem."
            status.review == ReviewStatus.Denied ->
                "Din profil kunde inte visas än. Kontrollera att namnet, bilderna och texten är dina egna " +
                        "och att ditt ansikte syns. Skicka sedan in den igen."
            else ->
                "Din profil är dold. Du syns inte i Upptäck och kan inte se andra där. " +
                        "Dina matchningar kan fortfarande läsa din profil och skriva till dig."
        }
    )
    ProfileError(error)
    if (status.visible) {
        OutlineButton(if (busy) "Ändrar…" else "Dölj min profil") {
            change { members.publish(status.published, photos, visible = false) }
        }
    } else if (status.review == ReviewStatus.Waiting) {
        OutlineButton("Ändra Om mig", onClick = onEditProfile)
    } else {
        if (status.review == ReviewStatus.Denied) OutlineButton("Ändra Om mig", onClick = onEditProfile)
        val label = if (status.review == ReviewStatus.Approved) "Visa min profil" else "Skicka in min profil"
        GoldButton(if (busy) "Ändrar…" else label, enabled = !busy) {
            change { members.publish(profile ?: status.published, photos, visible = true) }
        }
    }
    Spacer(Modifier.height(8.dp))
    ProfileRow(
        "Ta tillbaka mitt samtycke", "Tar bort din profil, dina matchningar och dina samtal med medlemmar",
        onClick = { confirmLeave = true }
    )

    if (confirmLeave) {
        AlertDialog(
            onDismissRequest = { confirmLeave = false },
            containerColor = Bordeaux,
            title = { Text("Ta tillbaka samtycket?", color = RoseGold, fontFamily = FontFamily.Serif) },
            text = {
                Text(
                    "Ingen kan se din profil längre. Dina matchningar och samtal med medlemmar raderas och går " +
                            "inte att få tillbaka. Ditt konto och det du har skrivit i Om mig finns kvar.",
                    color = Cream, fontSize = 17.sp, lineHeight = 25.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmLeave = false
                        change { members.leave() }
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Ta bort", color = RoseGold, fontSize = 17.sp) }
            },
            dismissButton = {
                TextButton(onClick = { confirmLeave = false }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Avbryt", color = RoseGold, fontSize = 17.sp)
                }
            }
        )
    }
}

// Första gången: vad andra ser, vad som är privat och ett tydligt ja
@Composable
private fun FirstTimeVisible(
    profile: Person?,
    busy: Boolean,
    error: String,
    onEditProfile: () -> Unit,
    onAccept: () -> Unit
) {
    var consent by remember { mutableStateOf(false) }
    var terms by remember { mutableStateOf(false) }
    val showLegalText = LocalShowLegalText.current

    Text(
        "När din profil är synlig kan andra medlemmar hitta dig i Upptäck, och du kan se dem. " +
                "Vi tittar på alla nya profiler först, för allas trygghet.",
        color = Cream, fontSize = 17.sp, lineHeight = 25.sp
    )
    BulletCard(
        "Det här ser andra",
        listOf(
            "Ditt namn, din ålder, ort och län",
            "Dina bilder, din presentation och dina intressen",
            "Om du är kvinna, man eller annat",
            "Om du söker kärlek, vänskap eller båda",
            "Att du har gillat någon. Det ser bara den du har gillat."
        )
    )
    BulletCard(
        "Det här visas aldrig",
        listOf(
            "Din e-postadress och ditt födelsedatum",
            "Vem du vill träffa",
            "Vem du har hoppat över"
        )
    )

    if (profile == null) {
        ProfileNote("Skriv ditt namn och välj kvinna, man eller annat i Om mig först.")
        GoldButton("Öppna Om mig", onClick = onEditProfile)
        return
    }

    ConsentRow(
        "Ja, visa min profil för andra medlemmar. Match55plus får använda uppgifterna om vem jag är " +
                "och vem jag vill träffa för att hitta matchningar, även om de kan visa min sexuella läggning.",
        checked = consent, enabled = !busy
    ) { consent = it }
    ConsentRow(
        "Jag har läst och godkänner användarvillkoren och integritetspolicyn.",
        checked = terms, enabled = !busy
    ) { terms = it }
    LegalLink("Läs användarvillkoren") { showLegalText(LegalText.Terms) }
    LegalLink("Läs integritetspolicyn") { showLegalText(LegalText.Privacy) }

    ProfileError(error)
    GoldButton(if (busy) "Sparar…" else "Skicka in min profil", enabled = consent && terms && !busy, onClick = onAccept)
    Text(
        "Du kan dölja profilen eller ta tillbaka ditt samtycke när du vill.",
        color = DustyRose, fontSize = 15.sp, lineHeight = 21.sp
    )
}

// En ruta med rubrik och punkter
@Composable
private fun BulletCard(title: String, points: List<String>) {
    Surface(color = Bordeaux, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = RoseGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            points.forEach { Text("•  $it", color = Cream, fontSize = 17.sp, lineHeight = 24.sp) }
        }
    }
}

// En kryssruta med lång text. Hela raden går att trycka på.
@Composable
internal fun ConsentRow(text: String, checked: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
            .toggleable(checked, enabled, role = Role.Checkbox, onValueChange = onChange)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = null,
            modifier = Modifier.padding(4.dp),
            colors = CheckboxDefaults.colors(
                checkedColor = RoseGold, uncheckedColor = DustyRose, checkmarkColor = Burgundy
            )
        )
        Text(text, color = Cream, fontSize = 16.sp, lineHeight = 24.sp)
    }
}
