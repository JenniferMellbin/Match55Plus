package com.example.match55plus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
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

// Exempelpersonens kön
enum class Gender { Woman, Man }

// Vem användaren vill träffa
enum class Seeking(val label: String) {
    Women("Kvinnor"),
    Men("Män"),
    Both("Båda");

    // Avgör om en person ska visas i Upptäck
    fun includes(gender: Gender): Boolean = when (this) {
        Women -> gender == Gender.Woman
        Men -> gender == Gender.Man
        Both -> true
    }
}

// Tre knappar i rad: Kvinnor, Män och Båda. Används i Min profil och i filtret.
@Composable
internal fun SeekingChoice(selected: Seeking, onSelect: (Seeking) -> Unit) {
    Row(
        Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Seeking.entries.forEach { option ->
            val isSelected = option == selected
            val shape = RoundedCornerShape(14.dp)
            Surface(
                color = if (isSelected) RoseGold else Color.Transparent,
                shape = shape,
                border = BorderStroke(1.5.dp, if (isSelected) RoseGold else DustyRose.copy(alpha = 0.6f)),
                modifier = Modifier.weight(1f)
                    .clip(shape)
                    .selectable(isSelected, role = Role.RadioButton) { onSelect(option) }
            ) {
                Box(
                    Modifier.heightIn(min = 52.dp).padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        option.label,
                        color = if (isSelected) Burgundy else Cream,
                        fontSize = 16.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

// Inställningen i Min profil. Valet sparas direkt.
@Composable
internal fun SeekingSetting(selected: Seeking, onSelect: (Seeking) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Vem vill du träffa?", color = RoseGold, fontSize = 20.sp)
        SeekingChoice(selected, onSelect)
        Text(
            "Styr vilka du ser i Upptäck. Valet sparas direkt och visas inte för andra.",
            color = DustyRose, fontSize = 15.sp, lineHeight = 21.sp
        )
    }
}
