package com.example.match55plus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

// Högsta åldern som går att välja i sökningen
const val MAXIMUM_SEARCH_AGE = 100

// Det man själv är. Den som väljer Annat visas för dem som vill träffa båda.
enum class Gender(val label: String) {
    Woman("Kvinna"),
    Man("Man"),
    Other("Annat")
}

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

// Allt under Vem jag söker. Samma val används i filtret i Upptäck.
data class SearchPreferences(
    val goal: RelationshipGoal = RelationshipGoal.Both,
    val seeking: Seeking = Seeking.Both,
    val minAge: Int = MINIMUM_AGE,
    val maxAge: Int = 85,

    // Länet man söker i. Tom text betyder hela Sverige.
    val county: String = ""
) {

    // Avgör om en person passar in på det användaren söker
    fun matches(person: Person): Boolean =
        person.age in minAge..maxAge && seeking.includes(person.gender) &&
                commonGoal(goal, person.goal) != null &&
                (county.isEmpty() || county == person.county)
}

// Kort text för knapparna och menyn
private fun shortLabel(goal: RelationshipGoal): String = when (goal) {
    RelationshipGoal.Love -> "Kärlek"
    RelationshipGoal.Friendship -> "Vänskap"
    RelationshipGoal.Both -> "Båda"
}

// Sammanfattningen som visas i Min profil, till exempel "Kärlek, 60 till 75 år"
internal fun searchSummary(search: SearchPreferences): String {
    val goal = if (search.goal == RelationshipGoal.Both) "Kärlek och vänskap" else shortLabel(search.goal)
    val place = if (search.county.isEmpty()) "" else ", ${search.county}"
    return "$goal, ${search.minAge} till ${search.maxAge} år$place"
}

// Knappar i rad där en är vald
@Composable
internal fun <T> ChoiceRow(
    options: List<T>,
    selected: T?,
    label: (T) -> String,
    enabled: Boolean = true,
    onSelect: (T) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            val shape = RoundedCornerShape(14.dp)
            Surface(
                color = if (isSelected) RoseGold else Color.Transparent,
                shape = shape,
                border = BorderStroke(1.5.dp, if (isSelected) RoseGold else DustyRose.copy(alpha = 0.6f)),
                modifier = Modifier.weight(1f)
                    .clip(shape)
                    .selectable(isSelected, enabled, role = Role.RadioButton) { onSelect(option) }
            ) {
                Box(
                    Modifier.heightIn(min = 52.dp).padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label(option),
                        color = if (isSelected) Burgundy else Cream,
                        fontSize = 16.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

// Fälten för vad man söker, vem man vill träffa, ålder och län.
// Används både i Min profil och i filtret.
@Composable
internal fun SearchFields(search: SearchPreferences, onChange: (SearchPreferences) -> Unit) {

    // Reglaget rör sig fritt och åldern sparas först när man släpper det
    var ages by remember { mutableStateOf(search.minAge.toFloat()..search.maxAge.toFloat()) }
    LaunchedEffect(search.minAge, search.maxAge) {
        ages = search.minAge.toFloat()..search.maxAge.toFloat()
    }

    // Reglaget minns sin funktion, så här hämtas alltid de senaste valen.
    // Annars skulle en ändrad ålder kunna skriva över de andra valen.
    val currentSearch by rememberUpdatedState(search)
    val currentOnChange by rememberUpdatedState(onChange)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Vad söker du?", color = RoseGold, fontSize = 18.sp)
        ChoiceRow(
            RelationshipGoal.entries, search.goal, ::shortLabel,
            onSelect = { onChange(search.copy(goal = it)) }
        )
        Spacer(Modifier.height(6.dp))
        Text("Vem vill du träffa?", color = RoseGold, fontSize = 18.sp)
        ChoiceRow(
            Seeking.entries, search.seeking, { it.label },
            onSelect = { onChange(search.copy(seeking = it)) }
        )
        Spacer(Modifier.height(6.dp))
        Text("Ålder", color = RoseGold, fontSize = 18.sp)
        Text(
            "${ages.start.roundToInt()} till ${ages.endInclusive.roundToInt()} år",
            color = Cream, fontSize = 18.sp
        )
        RangeSlider(
            value = ages,
            onValueChange = { ages = it },
            onValueChangeFinished = {
                currentOnChange(
                    currentSearch.copy(
                        minAge = ages.start.roundToInt(),
                        maxAge = ages.endInclusive.roundToInt()
                    )
                )
            },
            valueRange = MINIMUM_AGE.toFloat()..MAXIMUM_SEARCH_AGE.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = RoseGold,
                activeTrackColor = RoseGold,
                inactiveTrackColor = DustyRose.copy(alpha = 0.4f)
            )
        )
        Text("Var?", color = RoseGold, fontSize = 18.sp)
        CountyField(search.county, emptyLabel = "Hela Sverige") { onChange(search.copy(county = it)) }
    }
}
