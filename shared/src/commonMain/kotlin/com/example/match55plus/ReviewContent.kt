package com.example.match55plus

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Innehållet på sidan Nya profiler. Den syns bara för en administratör.
@Composable
internal fun ReviewContent(admin: AdminService) {
    val scope = rememberCoroutineScope()
    var people by remember { mutableStateOf<List<Person>?>(null) }
    var failed by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var attempt by remember { mutableIntStateOf(0) }

    // Hämtar profilerna som väntar
    LaunchedEffect(attempt) {
        failed = false
        try {
            people = admin.loadWaitingProfiles()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failed = true
        }
    }

    // Sparar svaret och tar bort profilen ur listan
    fun answer(person: Person, approved: Boolean) {
        if (busy) return
        busy = true
        failed = false
        scope.launch {
            try {
                admin.reviewProfile(person.id, approved)
                people = people?.filter { it.id != person.id }
                if (people.isNullOrEmpty()) attempt++
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                failed = true
            } finally {
                busy = false
            }
        }
    }

    if (failed) {
        ProfileError("Det gick inte. Kontrollera anslutningen och försök igen.")
        OutlineButton("Försök igen") { attempt++ }
    }
    val waiting = people
    if (waiting == null) {
        if (!failed) CircularProgressIndicator(color = RoseGold)
        return
    }
    if (waiting.isEmpty()) {
        ProfileNote("Inga profiler väntar just nu.")
        return
    }
    Text(
        "Titta om bilderna och texten verkar äkta och om åldern kan stämma. Neka om du är osäker.",
        color = Cream, fontSize = 17.sp, lineHeight = 25.sp
    )
    waiting.forEach { person ->
        key(person.id) {
            Surface(color = Bordeaux, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PhotoPager(
                        person.photoCount,
                        Modifier.fillMaxWidth().height(320.dp).clip(RoundedCornerShape(14.dp))
                    ) { index ->
                        PersonPhoto(person, "Bild ${index + 1} av ${person.name}", Modifier.fillMaxSize(), index)
                    }
                    Text(person.nameAndAge, color = RoseGold, fontFamily = FontFamily.Serif, fontSize = 24.sp)
                    Text(
                        listOf(person.gender.label, person.place, "söker ${person.goal.label.lowercase()}")
                            .filter { it.isNotBlank() }.joinToString(" · "),
                        color = Cream, fontSize = 16.sp, lineHeight = 23.sp
                    )
                    Text(
                        person.about.ifBlank { "Ingen presentation." },
                        color = Cream, fontSize = 17.sp, lineHeight = 25.sp
                    )
                    if (person.interests.isNotBlank()) {
                        Text(person.interests, color = DustyRose, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    }
                    GoldButton("Godkänn", enabled = !busy) { answer(person, approved = true) }
                    OutlineButton("Neka") { answer(person, approved = false) }
                }
            }
        }
    }
}
