package com.example.match55plus

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class ExampleProfile(
    val name: String, val age: Int, val city: String,
    val about: String, val interests: String, val goal: RelationshipGoal
)

private val exampleProfiles = listOf(
    ExampleProfile("Eva", 59, "Malmö", "En promenad vid havet och en god kopp kaffe gör min dag. Jag träffar gärna någon att dela små och stora äventyr med.", "Havspromenader · Matlagning · Resor", RelationshipGoal.Both),
    ExampleProfile("Lars", 64, "Lund", "Jag gillar trädgård, utflykter och samtal som får ta sin tid. Söker nya vänner att upptäcka Skåne med.", "Trädgård · Natur · Utflykter", RelationshipGoal.Friendship),
    ExampleProfile("Maria", 62, "Trelleborg", "Nyfiken på livet och på dig. Jag tycker om att dansa, laga middag tillsammans och skratta åt vardagen.", "Dans · Middagar · Kultur", RelationshipGoal.Love),
    ExampleProfile("Anders", 67, "Helsingborg", "Kameran följer ofta med på mina promenader. Det vore fint att hitta sällskap till både konserter och vardagskaffet.", "Foto · Konserter · Promenader", RelationshipGoal.Both)
)

@Composable
fun DiscoverScreen(onBack: () -> Unit) {
    var goal by remember { mutableStateOf(RelationshipGoal.Friendship) }
    val profiles = remember(goal) { exampleProfiles.filter { it.goal == goal || it.goal == RelationshipGoal.Both } }
    var index by remember(goal) { mutableIntStateOf(0) }
    var likes by remember(goal) { mutableIntStateOf(0) }
    var drag by remember(goal, index) { mutableFloatStateOf(0f) }
    val threshold = with(LocalDensity.current) { 90.dp.toPx() }
    fun choose(like: Boolean) {
        if (index >= profiles.size) return
        if (like) likes++
        drag = 0f
        index++
    }

    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Burgundy, Bordeaux, Burgundy)))
            .safeContentPadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onBack) { Text("Min profil", color = RoseGold) }
        Text("Upptäck", color = RoseGold, fontFamily = FontFamily.Serif, fontSize = 32.sp)
        Text("Vad längtar du efter?", color = Cream, fontSize = 18.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(RelationshipGoal.Friendship, RelationshipGoal.Love).forEach { option ->
                FilterChip(
                    selected = goal == option,
                    onClick = { goal = option },
                    label = { Text(option.label, fontSize = 18.sp) },
                    modifier = Modifier.weight(1f).heightIn(min = 54.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Bordeaux, labelColor = Cream,
                        selectedContainerColor = RoseGold, selectedLabelColor = Burgundy
                    )
                )
            }
        }
        Text("Exempelprofiler – inga riktiga personer. Dina val sparas inte och skickas inte till någon.", color = DustyRose, fontSize = 14.sp)
        if (index < profiles.size) {
            val profile = profiles[index]
            Text("${index + 1} av ${profiles.size}", color = DustyRose)
            Surface(
                color = Cream, shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
                    .graphicsLayer { translationX = drag; rotationZ = (drag / threshold * 6f).coerceIn(-12f, 12f) }
                    .pointerInput(goal, index) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                when {
                                    drag > threshold -> choose(true)
                                    drag < -threshold -> choose(false)
                                    else -> drag = 0f
                                }
                            },
                            onDragCancel = { drag = 0f },
                            onHorizontalDrag = { change, amount -> change.consume(); drag += amount }
                        )
                    }
            ) {
                Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Surface(color = DustyRose, shape = CircleShape, modifier = Modifier.size(100.dp).align(Alignment.CenterHorizontally)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(profile.name.take(1), fontSize = 44.sp, fontFamily = FontFamily.Serif, color = Burgundy)
                        }
                    }
                    Text("${profile.name}, ${profile.age}", fontSize = 28.sp, fontFamily = FontFamily.Serif, color = Burgundy)
                    Text(profile.city, color = Bordeaux, fontSize = 18.sp)
                    Text("Söker ${profile.goal.label.lowercase()}", color = Bordeaux)
                    Text(profile.about, color = Burgundy, fontSize = 18.sp, lineHeight = 27.sp)
                    Text(profile.interests, color = Bordeaux)
                    Text(if (drag > threshold) "Gilla →" else if (drag < -threshold) "← Hoppa över" else "Svep vänster för att hoppa över, höger för att gilla", color = Burgundy)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { choose(false) }, modifier = Modifier.weight(1f).heightIn(min = 56.dp)) {
                    Text("Hoppa över", color = Cream)
                }
                Button(onClick = { choose(true) }, modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoseGold, contentColor = Burgundy)) {
                    Text("Gilla")
                }
            }
        } else {
            Text("Du har sett alla exempelprofiler", color = Cream, fontSize = 24.sp)
            Text("Du gillade $likes profiler i den här förhandsvisningen.", color = DustyRose)
            Button(onClick = { index = 0; likes = 0 }, colors = ButtonDefaults.buttonColors(containerColor = RoseGold, contentColor = Burgundy)) {
                Text("Börja om")
            }
        }
    }
}
