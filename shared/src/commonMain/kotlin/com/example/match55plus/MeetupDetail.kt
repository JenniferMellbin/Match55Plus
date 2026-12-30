package com.example.match55plus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Något som ska bekräftas innan det händer
private class MeetupQuestion(val title: String, val text: String, val yes: String, val action: suspend () -> Unit)

// Allt om en träff, med knapparna för att följa med, skriva, avanmäla sig eller ställa in
@Composable
internal fun MeetupDetail(
    meetup: Meetup,
    store: MeetupStore,
    ownName: String,
    canJoin: Boolean,
    isHidden: (String) -> Boolean,
    loadMember: suspend (String) -> Person?,
    onOpenChat: () -> Unit,
    onShowVisibility: () -> Unit,
    onReport: (Person) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var question by remember { mutableStateOf<MeetupQuestion?>(null) }
    val going = store.isGoing(meetup)
    val owner = store.isOwner(meetup)

    // Profilerna för dem som ska med. En dold profil går inte att hämta och visas som Medlem.
    val people = remember(meetup.id) { mutableStateMapOf<String, Person?>() }
    LaunchedEffect(meetup.participants) {
        meetup.participants.filter { it !in people }.forEach { id ->
            try {
                people[id] = loadMember(id)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Visas som Medlem tills sidan öppnas igen
            }
        }
    }

    // Gör en ändring och visar ett besked om det inte gick
    fun change(message: String, action: suspend () -> Unit) {
        if (busy) return
        busy = true
        error = ""
        scope.launch {
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = message
            } finally {
                busy = false
            }
        }
    }

    Column(
        Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PageHeader(meetup.title, onBack, backLabel = "Träffar")
        if (meetup.cancelled) ProfileNote("Träffen är inställd.")
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(meetup.timeLabel(), color = RoseGold, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text("${meetup.kind.label} · ${meetup.place}", color = Cream, fontSize = 18.sp, lineHeight = 26.sp)
            Text("Ordnas av ${if (owner) "dig" else meetup.ownerName}", color = DustyRose, fontSize = 16.sp)
        }
        if (meetup.description.isNotBlank()) {
            Text(meetup.description, color = Cream, fontSize = 17.sp, lineHeight = 25.sp)
        }

        ProfileError(error)
        when {
            going -> GoldButton("Skriv i gruppen", onClick = onOpenChat)
            meetup.cancelled -> Unit
            !canJoin -> OutlineButton("Visa min profil för att följa med", onClick = onShowVisibility)
            meetup.isFull -> ProfileNote("Träffen är full. Titta gärna igen, någon kan få förhinder.")
            else -> {
                GoldButton(if (busy) "Anmäler…" else "Jag vill följa med", enabled = !busy) {
                    change("Det gick inte att anmäla dig. Träffen kan ha blivit full. Försök igen.") {
                        try {
                            store.join(meetup)
                        } catch (failed: Exception) {
                            store.refresh()
                            throw failed
                        }
                    }
                }
                Text(
                    "De som ska med ser din profil. Mötesplatsen står i gruppen.",
                    color = DustyRose, fontSize = 15.sp, lineHeight = 21.sp
                )
            }
        }

        Text(
            "Ska med, ${meetup.participants.size} av ${meetup.maxPeople}",
            color = RoseGold, fontSize = 19.sp, fontWeight = FontWeight.Bold
        )
        meetup.participants.filter { !isHidden(it) }.forEach { id ->
            val person = people[id]
            val name = person?.nameAndAge ?: if (id == meetup.ownerId) meetup.ownerName else "Medlem"
            ParticipantRow(
                person, name,
                onRemove = if (owner && id != meetup.ownerId && !meetup.cancelled) {
                    {
                        question = MeetupQuestion(
                            "Ta bort $name?", "Personen kan inte anmäla sig till träffen igen.", "Ta bort"
                        ) { store.remove(meetup, id) }
                    }
                } else null
            )
        }

        if (!meetup.cancelled) {
            ProfileNote("Träffas på en allmän plats och berätta för någon vart du ska.")
            if (owner) {
                OutlineButton("Ställ in träffen") {
                    question = MeetupQuestion(
                        "Ställa in träffen?", "Alla som ska med får se det i gruppen. Det går inte att ångra.", "Ställ in"
                    ) { store.cancel(meetup, ownName) }
                }
            }
        }
        if (going && !owner) {
            OutlineButton("Jag kan inte komma") {
                question = MeetupQuestion(
                    "Vill du avanmäla dig?", "Du kan anmäla dig igen om det finns plats.", "Avanmäl mig"
                ) {
                    store.leave(meetup)
                }
            }
        }
        if (!owner) {
            LegalLink("Anmäl ${meetup.ownerName}") {
                onReport(people[meetup.ownerId] ?: memberNamed(meetup.ownerId, meetup.ownerName))
            }
        }
    }

    question?.let { asked ->
        AlertDialog(
            onDismissRequest = { question = null },
            containerColor = Bordeaux,
            title = { Text(asked.title, color = RoseGold, fontFamily = FontFamily.Serif) },
            text = { Text(asked.text, color = Cream, fontSize = 17.sp, lineHeight = 25.sp) },
            confirmButton = {
                TextButton(
                    onClick = {
                        question = null
                        change("Det gick inte att ändra just nu. Försök igen.", asked.action)
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(asked.yes, color = RoseGold, fontSize = 17.sp) }
            },
            dismissButton = {
                TextButton(onClick = { question = null }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Avbryt", color = RoseGold, fontSize = 17.sp)
                }
            }
        )
    }
}

// Räcker för att blockera eller anmäla någon när hela profilen inte är hämtad
internal fun memberNamed(id: String, name: String) = Person(
    id = id, name = name, age = 0, city = "", about = "", interests = "",
    goal = RelationshipGoal.Friendship, gender = Gender.Other
)

// En person som ska med. Den som ordnar träffen kan ta bort andra.
@Composable
private fun ParticipantRow(person: Person?, name: String, onRemove: (() -> Unit)?) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 60.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PersonPhoto(
            person ?: memberNamed("", name), contentDescription = null,
            modifier = Modifier.size(52.dp).clip(CircleShape), small = true
        )
        Text(name, color = Cream, fontSize = 18.sp, modifier = Modifier.weight(1f))
        if (onRemove != null) {
            TextButton(onClick = onRemove, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Ta bort", color = RoseGold, fontSize = 16.sp)
            }
        }
    }
}
