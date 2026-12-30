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

// Fältet där man väljer var man bor. Länet följer med orten av sig självt.
@Composable
internal fun PlaceField(
    city: String,
    county: String,
    enabled: Boolean = true,
    onChange: (city: String, county: String) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    val current = listOf(city, county).filter { it.isNotBlank() }.distinct().joinToString(", ")

    Surface(
        onClick = { open = true },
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
                current.ifEmpty { "Välj din ort" },
                color = if (current.isEmpty()) DustyRose else Cream,
                fontSize = 18.sp, modifier = Modifier.weight(1f)
            )
            Text(if (current.isEmpty()) "Välj ›" else "Ändra ›", color = RoseGold, fontSize = 16.sp)
        }
    }

    if (open) {
        PlaceDialog(
            onChoose = {
                open = false
                onChange(it.name, it.county)
            },
            onDismiss = { open = false }
        )
    }
}

// Listan med orter. Några bokstäver räcker för att hitta rätt.
@Composable
private fun PlaceDialog(onChoose: (Place) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf("") }
    val found = remember(text) { searchPlaces(text) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Bordeaux,
        title = { Text("Var bor du?", color = RoseGold, fontFamily = FontFamily.Serif) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(40) },
                    label = { Text("Skriv din ort") },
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
                Text(
                    "Finns inte din ort? Välj den närmaste.",
                    color = DustyRose, fontSize = 15.sp
                )
                LazyColumn(Modifier.heightIn(max = 320.dp)) {
                    items(found, key = { it.name }) { place ->
                        TextButton(onClick = { onChoose(place) }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                            Text(place.label, color = Cream, fontSize = 18.sp, modifier = Modifier.fillMaxWidth())
                        }
                    }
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
