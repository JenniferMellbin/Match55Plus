package com.example.match55plus

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlinx.coroutines.launch

// Så många profiler visas mellan två reklamsidor
internal const val PROFILES_BETWEEN_ADS = 10

// Räknar hur många profiler man har tagit ställning till sedan den senaste reklamen.
// Räkningen fortsätter när man börjar om, även fast matchningarna ligger kvar.
internal class AdCounter(private var previousChoices: Int) {
    private var seen = previousChoices % PROFILES_BETWEEN_ADS

    // Tar emot antalet val och svarar om det är dags för reklam
    fun update(choices: Int): Boolean {
        if (choices > previousChoices) seen += choices - previousChoices
        previousChoices = choices
        if (seen < PROFILES_BETWEEN_ADS) return false
        seen -= PROFILES_BETWEEN_ADS
        return true
    }
}

// Meddelar när användaren har tagit ställning till tio profiler till
@Composable
internal fun AdBreakTrigger(ready: Boolean, choiceCount: () -> Int, onAd: () -> Unit) {
    LaunchedEffect(ready) {
        if (!ready) return@LaunchedEffect
        val counter = AdCounter(choiceCount())
        snapshotFlow(choiceCount).collect { count ->
            if (counter.update(count)) onAd()
        }
    }
}

// En låtsasreklam som visar hur en reklamsida kan se ut.
// Kaféet är påhittat, inget annonsnätverk används och inget skickas någonstans.
// Användaren går vidare med knappen eller genom att svepa åt vänster eller höger.
@Composable
internal fun AdBreakScreen(onContinue: () -> Unit) {
    val scope = rememberCoroutineScope()

    // Sidan följer fingret
    var offsetX by remember { mutableFloatStateOf(0f) }

    Column(
        Modifier.fillMaxSize()
            .graphicsLayer { translationX = offsetX }
            .background(Burgundy)
            .pointerInput(Unit) {
                val threshold = 90.dp.toPx()
                detectHorizontalDragGestures(
                    onDragEnd = {
                        scope.launch {
                            if (abs(offsetX) > threshold) {
                                // Glider ut åt samma håll som svepet
                                val end = if (offsetX < 0f) -size.width.toFloat() else size.width.toFloat()
                                animate(offsetX, end, animationSpec = tween(200)) { value, _ ->
                                    offsetX = value
                                }
                                onContinue()
                            } else {
                                animate(offsetX, 0f) { value, _ -> offsetX = value }
                            }
                        }
                    },
                    onDragCancel = {
                        scope.launch { animate(offsetX, 0f) { value, _ -> offsetX = value } }
                    },
                    onHorizontalDrag = { change, amount ->
                        change.consume()
                        offsetX += amount
                    }
                )
            }
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
        ) {
            Text("En kort paus", color = RoseGold, fontSize = 28.sp, fontFamily = FontFamily.Serif)
            ExampleAdCard()
            Text(
                "Det här är ett exempel. Kaféet är påhittat och ingen har betalat för reklamen.",
                color = DustyRose, fontSize = 15.sp, lineHeight = 22.sp, textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RoseGold, contentColor = Burgundy)
        ) {
            Text("Fortsätt titta", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "‹ Du kan också svepa förbi ›",
            color = DustyRose, fontSize = 15.sp, textAlign = TextAlign.Center
        )
    }
}

// Själva annonsen, tydligt märkt med ordet Reklam
@Composable
private fun ExampleAdCard() {
    Surface(
        color = Cream,
        contentColor = Burgundy,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = Color.Transparent,
                contentColor = Burgundy,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Burgundy),
                modifier = Modifier.align(Alignment.Start)
            ) {
                Text(
                    "Reklam", fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            CoffeeCup(Modifier.size(150.dp))
            Text(
                "Kafé Påhittat",
                fontSize = 30.sp, fontFamily = FontFamily.Serif, textAlign = TextAlign.Center
            )
            Text(
                "Första dejten? Vi bjuder på bullen.",
                fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                "Lugna bord, gott kaffe och ingen brådska.",
                fontSize = 17.sp, lineHeight = 25.sp, textAlign = TextAlign.Center
            )
        }
    }
}

// En ritad kaffekopp med ånga
@Composable
private fun CoffeeCup(modifier: Modifier) {
    Canvas(modifier) {
        val unit = size.width / 100f
        val line = Stroke(width = 5f * unit, cap = StrokeCap.Round)

        // Ångan
        listOf(36f, 50f, 64f).forEach { x ->
            drawArc(
                RoseGold, startAngle = 100f, sweepAngle = 160f, useCenter = false,
                topLeft = Offset((x - 4f) * unit, 8f * unit), size = Size(9f * unit, 13f * unit), style = line
            )
            drawArc(
                RoseGold, startAngle = -80f, sweepAngle = 160f, useCenter = false,
                topLeft = Offset((x - 5f) * unit, 21f * unit), size = Size(9f * unit, 13f * unit), style = line
            )
        }

        // Örat, koppen och fatet
        drawArc(
            Raspberry, startAngle = -90f, sweepAngle = 180f, useCenter = false,
            topLeft = Offset(64f * unit, 47f * unit), size = Size(22f * unit, 22f * unit), style = line
        )
        drawRoundRect(
            Raspberry, topLeft = Offset(24f * unit, 42f * unit), size = Size(52f * unit, 38f * unit),
            cornerRadius = CornerRadius(14f * unit)
        )
        drawRoundRect(
            Bordeaux, topLeft = Offset(14f * unit, 84f * unit), size = Size(72f * unit, 7f * unit),
            cornerRadius = CornerRadius(4f * unit)
        )
    }
}
