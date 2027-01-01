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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

// Telefonens position hålls separat från sökvalen som sparas på kontot.
internal val LocalSearchLocation = compositionLocalOf<MutableState<Place?>> { error("Saknar söksession") }
typealias LocationPicker = @Composable (onLocation: (Double, Double) -> Unit) -> Unit
val LocalLocationPicker = staticCompositionLocalOf<LocationPicker?> { null }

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

    // Så långt bort får personen bo, i kilometer. Noll betyder hela Sverige.
    val maxDistance: Int = 0
) {

    // Avgör om en person passar in på det användaren söker. home är orten där man själv bor.
    internal fun matches(person: Person, home: Place? = null): Boolean =
        person.age in minAge..maxAge && seeking.includes(person.gender) &&
                commonGoal(goal, person.goal) != null && isNear(person, home)

    // Utan en egen ort går avståndet inte att räkna ut, och då visas hela Sverige
    private fun isNear(person: Person, home: Place?): Boolean {
        if (maxDistance == 0 || home == null) return true
        val place = findPlace(person.city, person.county) ?: return false
        return kilometersBetween(home, place) <= maxDistance
    }
}

// Reglaget går från 1 till 50 mil. Längst till höger betyder hela Sverige.
private const val LONGEST_DISTANCE = 50
private const val WHOLE_SWEDEN = LONGEST_DISTANCE + 1

// Gör om reglagets läge till kilometer och tillbaka
internal fun distanceAt(position: Int): Int = if (position >= WHOLE_SWEDEN) 0 else position * 10

// Gör om kilometer till reglagets läge
internal fun positionOf(kilometers: Int): Int =
    if (kilometers == 0) WHOLE_SWEDEN else (kilometers / 10).coerceIn(1, LONGEST_DISTANCE)

// Avståndet i mil, till exempel "5 mil"
private fun distanceLabel(kilometers: Int): String =
    if (kilometers == 0) "Hela Sverige" else "${kilometers / 10} mil"

// Kort text för knapparna och menyn
private fun shortLabel(goal: RelationshipGoal): String = when (goal) {
    RelationshipGoal.Love -> "Kärlek"
    RelationshipGoal.Friendship -> "Vänskap"
    RelationshipGoal.Both -> "Båda"
}

// Sammanfattningen som visas i Min profil, till exempel "Kärlek, 60 till 75 år"
internal fun searchSummary(search: SearchPreferences): String {
    val goal = if (search.goal == RelationshipGoal.Both) "Kärlek och vänskap" else shortLabel(search.goal)
    val distance = if (search.maxDistance == 0) "hela Sverige" else "inom ${distanceLabel(search.maxDistance)}"
    return "$goal, ${search.minAge} till ${search.maxAge} år, $distance"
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

// Fälten för vad man söker, vem man vill träffa, ålder och hur långt bort andra får bo.
// home är orten från Om mig. Används både i Min profil och i filtret.
@Composable
internal fun SearchFields(
    search: SearchPreferences,
    onChange: (SearchPreferences) -> Unit,
    home: Place?,
    location: MutableState<Place?> = LocalSearchLocation.current
) {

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
        Text("Hur långt bort får andra bo?", color = RoseGold, fontSize = 18.sp)
        DistanceSlider(search.maxDistance) { currentOnChange(currentSearch.copy(maxDistance = it)) }
        val current = location.value
        val picker = LocalLocationPicker.current
        Text(
            when {
                current != null -> "Din ungefärliga plats · ${current.name}"
                home != null -> "Sök från ${home.name}"
                else -> "Välj en ort under Om mig för att söka på avstånd."
            },
            color = Cream, fontSize = 17.sp, lineHeight = 23.sp
        )
        if (picker != null) {
            Text(
                "Hämta din ungefärliga plats en gång. Den används bara här i appen och visas inte för andra.",
                color = DustyRose, fontSize = 16.sp, lineHeight = 22.sp
            )
            picker { latitude, longitude -> location.value = searchLocation(latitude, longitude) }
            if (LocalLocationSetting.current != null) {
                Text("Automatisk plats vid inloggning finns under Min profil → Inställningar.",
                    color = DustyRose, fontSize = 15.sp, lineHeight = 21.sp)
            }
        }
        if (current != null) {
            OutlineButton(if (home == null) "Sluta använda min plats" else "Sök från ${home.name} igen") {
                location.value = null
            }
        }
        Text(
            when {
                search.maxDistance == 0 -> "Hela Sverige är valt. Dra reglaget åt vänster för att begränsa avståndet."
                current == null && home == null -> "Hela Sverige visas tills du valt en utgångspunkt."
                else -> "Avståndet räknas fågelvägen till den andras ort."
            },
            color = DustyRose, fontSize = 16.sp, lineHeight = 22.sp
        )
    }
}

// Reglaget för avstånd. Dra åt vänster för nära och åt höger för längre bort.
@Composable
private fun DistanceSlider(kilometers: Int, onChange: (Int) -> Unit) {

    // Texten följer med medan man drar, men valet sparas först när man släpper
    var position by remember(kilometers) { mutableStateOf(positionOf(kilometers).toFloat()) }
    val currentOnChange by rememberUpdatedState(onChange)
    val chosen = distanceAt(position.roundToInt())

    Column {
        Text(
            if (chosen == 0) "Hela Sverige" else "Högst ${distanceLabel(chosen)}",
            color = Cream, fontSize = 20.sp, fontWeight = FontWeight.Bold
        )
        Slider(
            value = position,
            onValueChange = { position = it },
            onValueChangeFinished = { currentOnChange(distanceAt(position.roundToInt())) },
            valueRange = 1f..WHOLE_SWEDEN.toFloat(),
            modifier = Modifier.semantics { contentDescription = "Hur långt bort andra får bo" },
            colors = SliderDefaults.colors(
                thumbColor = RoseGold,
                activeTrackColor = RoseGold,
                inactiveTrackColor = DustyRose.copy(alpha = 0.4f)
            )
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("1 mil", color = DustyRose, fontSize = 15.sp)
            Text("Hela Sverige", color = DustyRose, fontSize = 15.sp)
        }
    }
}
