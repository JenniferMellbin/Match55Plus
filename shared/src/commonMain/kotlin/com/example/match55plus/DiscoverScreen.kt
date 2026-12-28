package com.example.match55plus

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import match55plus.shared.generated.resources.Res
import match55plus.shared.generated.resources.profile_eva
import match55plus.shared.generated.resources.profile_lars
import match55plus.shared.generated.resources.profile_maria
import match55plus.shared.generated.resources.profile_anders
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class ExampleProfile(
    val name: String, val age: Int, val city: String,
    val about: String, val interests: String, val goal: RelationshipGoal, val portrait: DrawableResource
)

private val exampleProfiles = listOf(
    ExampleProfile("Eva", 59, "Malmö", "En promenad vid havet och en god kopp kaffe gör min dag. Jag träffar gärna någon att dela små och stora äventyr med.", "Havspromenader · Matlagning · Resor", RelationshipGoal.Both, Res.drawable.profile_eva),
    ExampleProfile("Lars", 64, "Lund", "Jag gillar trädgård, utflykter och samtal som får ta sin tid. Söker nya vänner att upptäcka Skåne med.", "Trädgård · Natur · Utflykter", RelationshipGoal.Friendship, Res.drawable.profile_lars),
    ExampleProfile("Maria", 62, "Trelleborg", "Nyfiken på livet och på dig. Jag tycker om att dansa, laga middag tillsammans och skratta åt vardagen.", "Dans · Middagar · Kultur", RelationshipGoal.Love, Res.drawable.profile_maria),
    ExampleProfile("Anders", 67, "Helsingborg", "Kameran följer ofta med på mina promenader. Det vore fint att hitta sällskap till både konserter och vardagskaffet.", "Foto · Konserter · Promenader", RelationshipGoal.Both, Res.drawable.profile_anders)
)

@Composable
fun DiscoverScreen(onBack: () -> Unit) {
    val profiles = exampleProfiles
    var index by remember { mutableIntStateOf(0) }
    var showSwipeChoice by remember(index) { mutableStateOf(false) }
    val likedGoals = remember { mutableStateListOf<RelationshipGoal>() }
    var drag by remember(index) { mutableFloatStateOf(0f) }
    var showDetails by remember(index) { mutableStateOf(false) }
    val threshold = with(LocalDensity.current) { 90.dp.toPx() }
    val profile = profiles.getOrNull(index)
    // Demo interests stay in memory; no real matches or remote writes are created.
    fun choose(interest: RelationshipGoal?) {
        if (profile == null) return
        if (interest != null) likedGoals.add(interest)
        drag = 0f
        index++
    }

    Column(
        Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Upptäck", color = RoseGold, fontFamily = FontFamily.Serif,
                fontSize = 28.sp, modifier = Modifier.weight(1f))
            TextButton(onClick = onBack) { Text("Min profil", color = RoseGold) }
        }
        Text("AI-exempelprofiler · Dina val sparas inte", color = DustyRose, fontSize = 12.sp)
        if (profile != null) {
            Surface(
                color = Bordeaux, shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth().weight(1f)
                    .graphicsLayer { translationX = drag; rotationZ = (drag / threshold * 6f).coerceIn(-12f, 12f) }
                    .pointerInput(index) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                when {
                                    drag > threshold -> { drag = 0f; showSwipeChoice = true }
                                    drag < -threshold -> choose(null)
                                    else -> drag = 0f
                                }
                            },
                            onDragCancel = { drag = 0f },
                            onHorizontalDrag = { change, amount ->
                                change.consume(); drag += amount
                            }
                        )
                    }
            ) {
                Box(Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(DustyRose, Raspberry, Bordeaux))
                )) {
                    Image(
                        painter = painterResource(profile.portrait),
                        contentDescription = "AI-genererat porträtt av exempelprofilen ${profile.name}",
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(Modifier.matchParentSize().background(Brush.verticalGradient(
                        0f to Burgundy.copy(alpha = 0.12f),
                        0.45f to androidx.compose.ui.graphics.Color.Transparent,
                        0.72f to Burgundy.copy(alpha = 0.65f),
                        1f to Burgundy.copy(alpha = 0.95f)
                    )))
                    Text("${index + 1} / ${profiles.size}", color = Cream,
                        modifier = Modifier.align(Alignment.TopEnd).padding(20.dp))
                    if (kotlin.math.abs(drag) > threshold) {
                        Surface(color = Burgundy, shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.align(Alignment.TopStart).padding(20.dp)) {
                            Text(if (drag > 0) "VÄLJ INTRESSE" else "HOPPA ÖVER",
                                color = RoseGold, modifier = Modifier.padding(12.dp))
                        }
                    }
                    Column(
                        Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                            .padding(20.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("${profile.name}, ${profile.age}", fontSize = 30.sp,
                            fontFamily = FontFamily.Serif, color = Cream)
                        Text(profile.city, color = Cream, fontSize = 18.sp)
                        Text("Söker ${profile.goal.label.lowercase()}", color = DustyRose, fontSize = 14.sp)
                        TextButton(onClick = { showDetails = true }, contentPadding = PaddingValues(0.dp)) {
                            Text("Om ${profile.name}  ⓘ", color = RoseGold)
                        }
                    }
                }
            }
        } else {
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Du har sett alla exempelprofiler", color = Cream, fontSize = 24.sp)
                Spacer(Modifier.height(12.dp))
                Text("Gillade för vänskap: ${likedGoals.count { it == RelationshipGoal.Friendship }}", color = DustyRose)
                Text("Gillade för kärlek: ${likedGoals.count { it == RelationshipGoal.Love }}", color = DustyRose)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { index = 0; likedGoals.clear() },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseGold, contentColor = Burgundy)) {
                    Text("Börja om")
                }
            }
        }
        if (profile != null) {
            DiscoveryActions(
                onSkip = { choose(null) },
                onFriendship = { choose(RelationshipGoal.Friendship) },
                onLove = { choose(RelationshipGoal.Love) }
            )
        }
    }
    if (showSwipeChoice && profile != null) {
        AlertDialog(
            onDismissRequest = { showSwipeChoice = false }, containerColor = Bordeaux,
            title = { Text("Intresse för ${profile.name}", color = RoseGold) },
            text = { Text("Vill du visa intresse för vänskap eller kärlek?", color = Cream) },
            confirmButton = {
                TextButton(onClick = { choose(RelationshipGoal.Love) }) { Text("Kärlek", color = RoseGold) }
            },
            dismissButton = {
                TextButton(onClick = { choose(RelationshipGoal.Friendship) }) { Text("Vänskap", color = RoseGold) }
            }
        )
    }
    if (showDetails && profile != null) {
        AlertDialog(
            onDismissRequest = { showDetails = false }, containerColor = Bordeaux,
            title = { Text("${profile.name}, ${profile.age}", color = RoseGold) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(profile.about, color = Cream, fontSize = 18.sp)
                    Text(profile.interests, color = DustyRose)
                    Text("Exempelprofil – ingen riktig person.", color = DustyRose)
                }
            },
            confirmButton = { TextButton(onClick = { showDetails = false }) { Text("Stäng", color = RoseGold) } }
        )
    }
}
