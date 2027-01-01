package com.example.match55plus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Byt båda uppgifterna tillsammans först när användaren valt en ort.
@Composable
internal fun PlaceField(
    city: String,
    county: String,
    enabled: Boolean = true,
    onChange: (city: String, county: String) -> Unit
) {
    val selected = county.takeIf { it in counties } ?: findPlace(city, "")?.county
    var open by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PlaceChoice("Län", selected.orEmpty(), enabled) {
            pending = null
            open = true
        }
        PlaceChoice("Ort", city, enabled && selected != null) {
            pending = selected
            open = true
        }
    }

    if (open) {
        key(pending) {
            PlaceDialog(
                county = pending,
                onCounty = { pending = it },
                onChoose = { place ->
                    open = false
                    onChange(place.name, place.county)
                },
                onDismiss = { open = false }
            )
        }
    }
}

// En av raderna Län och Ort, med det som är valt
@Composable
private fun PlaceChoice(label: String, current: String, enabled: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        color = Color.White.copy(alpha = 0.05f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, DustyRose.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.heightIn(min = 58.dp).padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (current.isEmpty()) label else "$label · $current",
                color = if (current.isEmpty()) DustyRose else Cream,
                fontSize = 18.sp, modifier = Modifier.weight(1f)
            )
            Text(
                when {
                    !enabled -> ""
                    current.isEmpty() -> "Välj ›"
                    else -> "Ändra ›"
                },
                color = RoseGold, fontSize = 16.sp
            )
        }
    }
}

// Rutan med sökfält och lista. Utan county väljer man län, annars ort i det länet.
@Composable
private fun PlaceDialog(
    county: String?,
    onCounty: (String?) -> Unit,
    onChoose: (Place) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    val found = remember(text, county) {
        if (county == null) counties.filter { it.contains(text.trim(), ignoreCase = true) }
        else searchPlaces(text, county).map { it.name }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Bordeaux,
        title = { Text(if (county == null) "Välj län" else "Välj ort i $county", color = RoseGold, fontFamily = FontFamily.Serif) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(40) },
                    label = { Text(if (county == null) "Sök län" else "Sök ort") },
                    textStyle = TextStyle(fontSize = 18.sp),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Cream, unfocusedTextColor = Cream,
                        focusedLabelColor = RoseGold, unfocusedLabelColor = DustyRose,
                        focusedBorderColor = RoseGold, unfocusedBorderColor = DustyRose,
                        cursorColor = RoseGold
                    )
                )
                if (county != null || found.isEmpty()) {
                    Text(
                        when {
                            found.isEmpty() -> "Inga träffar. Prova färre bokstäver."
                            else -> "Saknas din ort, eller vill du vara mer anonym? Välj en större ort i närheten."
                        },
                        color = DustyRose, fontSize = 15.sp, lineHeight = 21.sp
                    )
                }
                LazyColumn(Modifier.heightIn(max = 320.dp)) {
                    items(found, key = { it }) { name ->
                        TextButton(
                            onClick = {
                                if (county == null) onCounty(name)
                                else onChoose(places.first { it.county == county && it.name == name })
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        ) {
                            Text(name, color = Cream, fontSize = 18.sp, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        },
        dismissButton = {
            if (county != null) {
                TextButton(onClick = { onCounty(null) }) {
                    Text("Byt län", color = RoseGold, fontSize = 17.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Stäng", color = RoseGold, fontSize = 17.sp)
            }
        }
    )
}
