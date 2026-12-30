package com.example.match55plus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Sveriges 21 län i bokstavsordning
internal val counties = listOf(
    "Blekinge", "Dalarna", "Gotland", "Gävleborg", "Halland", "Jämtland", "Jönköping",
    "Kalmar", "Kronoberg", "Norrbotten", "Skåne", "Stockholm", "Södermanland", "Uppsala",
    "Värmland", "Västerbotten", "Västernorrland", "Västmanland", "Västra Götaland", "Örebro", "Östergötland"
)

// Fältet där man väljer län. emptyLabel visas när inget är valt, till exempel "Hela Sverige".
@Composable
internal fun CountyField(
    county: String,
    emptyLabel: String,
    enabled: Boolean = true,
    onChange: (String) -> Unit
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
                county.ifEmpty { emptyLabel },
                color = if (county.isEmpty()) DustyRose else Cream,
                fontSize = 17.sp, modifier = Modifier.weight(1f)
            )
            Text("Välj ›", color = RoseGold, fontSize = 16.sp)
        }
    }

    if (open) {
        AlertDialog(
            onDismissRequest = { open = false },
            containerColor = Bordeaux,
            title = { Text("Välj län", color = RoseGold, fontFamily = FontFamily.Serif) },
            text = {
                LazyColumn {
                    items(listOf("") + counties) { option ->
                        CountyRow(option.ifEmpty { emptyLabel }, selected = option == county) {
                            onChange(option)
                            open = false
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

// Ett län i listan
@Composable
private fun CountyRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 52.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            colors = RadioButtonDefaults.colors(selectedColor = RoseGold, unselectedColor = DustyRose)
        )
        Text(label, color = Cream, fontSize = 18.sp)
    }
}
