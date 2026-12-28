package com.example.match55plus

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import match55plus.shared.generated.resources.*

private data class ExampleMatch(val name: String, val goal: String, val portrait: DrawableResource)
private val exampleMatches = listOf(
    ExampleMatch("Eva", "Vänskap", Res.drawable.profile_eva),
    ExampleMatch("Lars", "Vänskap", Res.drawable.profile_lars),
    ExampleMatch("Maria", "Kärlek", Res.drawable.profile_maria),
    ExampleMatch("Anders", "Kärlek", Res.drawable.profile_anders)
)

@Composable
fun InboxScreen() {
    var selected by remember { mutableStateOf<ExampleMatch?>(null) }
    Column(
        Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding()
            .verticalScroll(rememberScrollState()).padding(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text("Inkorg", color = RoseGold, fontSize = 28.sp, fontFamily = FontFamily.Serif,
            modifier = Modifier.padding(horizontal = 24.dp))
        Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Matchningar", color = Cream, fontSize = 22.sp, fontFamily = FontFamily.Serif)
            Text("Förhandsvisning med AI-profiler – inga riktiga matchningar ännu.", color = DustyRose, fontSize = 13.sp)
        }
        LazyRow(contentPadding = PaddingValues(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(exampleMatches, key = { it.name }) { match ->
                Column(
                    Modifier.width(92.dp).clip(RoundedCornerShape(16.dp))
                        .clickable(role = Role.Button, onClickLabel = "Visa ${match.name}") { selected = match }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Image(painterResource(match.portrait), contentDescription = null,
                        contentScale = ContentScale.Crop, alignment = Alignment.TopCenter,
                        modifier = Modifier.size(84.dp).clip(CircleShape).border(2.dp, RoseGold, CircleShape))
                    Text(match.name, color = Cream, fontSize = 16.sp)
                    Text(match.goal, color = DustyRose, fontSize = 12.sp)
                }
            }
        }
        HorizontalDivider(Modifier.padding(horizontal = 24.dp), color = RoseGold.copy(alpha = 0.2f))
        Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Meddelanden", color = Cream, fontSize = 22.sp, fontFamily = FontFamily.Serif)
            Surface(color = Bordeaux, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Inga samtal ännu", color = RoseGold, fontSize = 20.sp)
                    Text("Här kommer dina samtal att visas. Meddelanden är inte aktiverade ännu.", color = DustyRose, fontSize = 16.sp)
                }
            }
        }
    }
    selected?.let { match ->
        AlertDialog(
            onDismissRequest = { selected = null }, containerColor = Bordeaux,
            title = { Text(match.name, color = RoseGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Image(painterResource(match.portrait), contentDescription = "AI-porträtt av ${match.name}",
                        contentScale = ContentScale.Crop, alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(16.dp)))
                    Text("${match.goal} · Exempelmatchning", color = Cream)
                    Text("Det här visar hur en matchning kan se ut. Ingen riktig matchning har skapats och chatt är inte aktiverad ännu.", color = DustyRose)
                }
            },
            confirmButton = { TextButton(onClick = { selected = null }) { Text("Stäng", color = RoseGold) } }
        )
    }
}
