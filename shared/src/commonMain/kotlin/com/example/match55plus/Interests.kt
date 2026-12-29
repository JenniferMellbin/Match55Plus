package com.example.match55plus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Så många intressen går det att välja
internal const val MAX_INTERESTS = 5

// Färdiga intressen att trycka på. Lägg till eller ta bort fritt i listan.
internal val suggestedInterests = listOf(
    "Promenader", "Matlagning", "Resor", "Musik", "Dans", "Böcker", "Trädgård", "Djur",
    "Film", "Konst", "Hantverk", "Friluftsliv", "Träning", "Historia", "Spel", "Fika"
)

// Delar upp den sparade texten. Intressen som skrevs för hand följer med.
internal fun parseInterests(text: String): List<String> =
    text.split('·', ',', '\n').map { it.trim() }.filter { it.isNotEmpty() }.distinct()

// Lägger till eller tar bort ett intresse. Över gränsen händer ingenting.
internal fun toggleInterest(text: String, interest: String): String {
    val current = parseInterests(text)
    val updated = when {
        interest in current -> current - interest
        current.size >= MAX_INTERESTS -> return text
        else -> current + interest
    }
    return updated.joinToString(" · ")
}

// Knapparna för intressen i Om mig
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun InterestPicker(text: String, enabled: Boolean, onChange: (String) -> Unit) {
    val selected = parseInterests(text)
    val options = suggestedInterests + selected.filter { it !in suggestedInterests }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { interest ->
                InterestChip(
                    interest,
                    selected = interest in selected,
                    onToggle = if (enabled) {
                        { onChange(toggleInterest(text, interest)) }
                    } else null
                )
            }
        }
        if (selected.size >= MAX_INTERESTS) {
            Text(
                "Du har valt fem. Ta bort ett om du vill byta.",
                color = DustyRose, fontSize = 15.sp
            )
        }
    }
}

// Ett intresse. Utan onToggle visas det bara, till exempel i förhandsvisningen.
@Composable
internal fun InterestChip(label: String, selected: Boolean = false, onToggle: (() -> Unit)? = null) {
    val shape = RoundedCornerShape(24.dp)
    Surface(
        color = if (selected) RoseGold else Color.Transparent,
        shape = shape,
        border = BorderStroke(1.5.dp, if (selected) RoseGold else DustyRose.copy(alpha = 0.6f)),
        modifier = Modifier.clip(shape).then(
            if (onToggle != null) {
                Modifier.toggleable(selected, role = Role.Checkbox) { onToggle() }
            } else Modifier
        )
    ) {
        Box(
            Modifier.heightIn(min = if (onToggle != null) 48.dp else 38.dp).padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                if (selected) "$label ✓" else label,
                color = if (selected) Burgundy else Cream,
                fontSize = 16.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}
