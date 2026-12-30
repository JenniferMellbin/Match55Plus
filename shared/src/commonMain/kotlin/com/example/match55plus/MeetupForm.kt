package com.example.match55plus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.time.Clock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

// Sidan där man ordnar en träff. onSave kastar ett fel om träffen inte kunde sparas.
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MeetupForm(initial: MeetupDraft, onSave: suspend (MeetupDraft) -> Unit, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var draft by remember { mutableStateOf(initial) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val today = remember { Clock.System.todayIn(TimeZone.currentSystemDefault()) }

    // Uppdaterar formuläret och tar bort gamla felmeddelanden
    fun update(value: MeetupDraft) {
        draft = value
        error = ""
    }

    // Kontrollerar uppgifterna och sparar träffen
    fun save() {
        if (saving) return
        draft.validationError()?.let {
            error = it
            return
        }
        saving = true
        scope.launch {
            try {
                onSave(draft)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = "Träffen kunde inte sparas. Kontrollera anslutningen och försök igen."
            } finally {
                saving = false
            }
        }
    }

    Column(
        Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PageHeader("Ordna en träff", onBack, backLabel = "Träffar")

        Text("Vad ska ni göra?", color = RoseGold, fontSize = 18.sp)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MeetupKind.entries.forEach { kind ->
                InterestChip(kind.label, selected = draft.kind == kind, onToggle = { update(draft.copy(kind = kind)) })
            }
        }
        ProfileField("Rubrik", draft.title, 80, !saving) { update(draft.copy(title = it)) }
        ProfileField("Beskrivning (valfritt)", draft.description, 500, !saving, multiline = true) {
            update(draft.copy(description = it))
        }

        Text("När?", color = RoseGold, fontSize = 18.sp)
        ListField(
            "Dag", draft.date, selectableDays(today), { dayLabel(it, today) }, !saving
        ) { update(draft.copy(date = it)) }
        ListField("Tid", draft.time, selectableTimes, { clockLabel(it) }, !saving) { update(draft.copy(time = it)) }

        Text("Var?", color = RoseGold, fontSize = 18.sp)
        ProfileField("Ort", draft.city, 80, !saving) { update(draft.copy(city = it)) }
        CountyField(draft.county, emptyLabel = "Välj län (valfritt)", enabled = !saving) {
            update(draft.copy(county = it))
        }
        ProfileNote("Alla medlemmar kan läsa det här. Skriv den exakta platsen i gruppen i stället.")

        Text("Hur många kan vara med, du inräknad?", color = RoseGold, fontSize = 18.sp)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            CountButton("−", "Färre", draft.maxPeople > MIN_MEETUP_PEOPLE) {
                update(draft.copy(maxPeople = draft.maxPeople - 1))
            }
            Text("${draft.maxPeople}", color = Cream, fontSize = 24.sp)
            CountButton("+", "Fler", draft.maxPeople < MAX_MEETUP_PEOPLE) {
                update(draft.copy(maxPeople = draft.maxPeople + 1))
            }
        }

        ProfileError(error)
        GoldButton(if (saving) "Sparar…" else "Lägg upp träffen", enabled = !saving, onClick = { save() })
    }
}

// Knapparna för färre och fler
@Composable
private fun CountButton(symbol: String, label: String, enabled: Boolean, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.heightIn(min = 52.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, if (enabled) RoseGold else DustyRose.copy(alpha = 0.4f))
    ) {
        Text("$symbol $label", color = if (enabled) RoseGold else DustyRose, fontSize = 17.sp)
    }
}

// Ett fält som öppnar en lista att välja i, till exempel dagar
@Composable
private fun <T> ListField(
    title: String,
    selected: T?,
    options: List<T>,
    label: (T) -> String,
    enabled: Boolean,
    onSelect: (T) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    Surface(
        onClick = { open = true },
        enabled = enabled,
        color = Color.White.copy(alpha = 0.05f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, DustyRose.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.heightIn(min = 58.dp).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                selected?.let(label) ?: title,
                color = if (selected == null) DustyRose else Cream,
                fontSize = 17.sp, modifier = Modifier.weight(1f)
            )
            Text("Välj ›", color = RoseGold, fontSize = 16.sp)
        }
    }

    if (open) {
        AlertDialog(
            onDismissRequest = { open = false },
            containerColor = Bordeaux,
            title = { Text(title, color = RoseGold, fontFamily = FontFamily.Serif) },
            text = {
                LazyColumn {
                    items(options) { option ->
                        TextButton(
                            onClick = {
                                onSelect(option)
                                open = false
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        ) {
                            Text(
                                label(option), fontSize = 18.sp,
                                color = if (option == selected) RoseGold else Cream,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { open = false }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Stäng", color = RoseGold, fontSize = 17.sp)
                }
            }
        )
    }
}
