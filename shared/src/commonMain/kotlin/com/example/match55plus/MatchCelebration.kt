package com.example.match55plus

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Så lång tid tar det innan bild, text och knappar har kommit fram, i millisekunder
private const val INTRO_LENGTH = 1000L

// Klockan i animationen. Allt har kommit fram vid 1800 och guldet tonar ut vid 4200.
private const val CLOCK_INTRO = 1800
private const val CLOCK_END = 4200

// Så länge matchningen visas efter det, innan Upptäck kommer tillbaka
private const val VISIBLE_TIME = 2000L

// Visas när båda har valt varandra och går sedan tillbaka till Upptäck av sig själv
@Composable
internal fun MatchCelebration(
    match: Match,
    onMessage: () -> Unit,
    onContinue: () -> Unit
) {
    if (match.profile.isExample) {
        ExampleMatch(match, onMessage, onContinue)
        return
    }

    // Har båda valt Båda visas båda symbolerna
    val showLove = match.goal != RelationshipGoal.Friendship
    val showFriendship = match.goal != RelationshipGoal.Love
    val profile = match.profile
    val scope = rememberCoroutineScope()

    // En klocka som styr alla delar av animationen
    val clock = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        clock.animateTo(
            CLOCK_END.toFloat(),
            // Klockan går så fort att 1800 nås när INTRO_LENGTH har gått
            tween((CLOCK_END * INTRO_LENGTH / CLOCK_INTRO).toInt(), easing = LinearEasing)
        )
    }

    // Hur långt en del av animationen har kommit, från 0 till 1
    fun phase(start: Float, duration: Float): Float =
        ((clock.value - start) / duration).coerceIn(0f, 1f)

    // Skärmen följer fingret åt vänster
    var offsetX by remember { mutableFloatStateOf(0f) }
    var screenWidth by remember { mutableIntStateOf(0) }

    // Går tillbaka av sig själv. Den som har valt längre tid i telefonens
    // hjälpmedelsinställningar får längre tid på sig att trycka på en knapp.
    val accessibility = LocalAccessibilityManager.current
    LaunchedEffect(Unit) {
        val visibleTime = accessibility?.calculateRecommendedTimeoutMillis(
            VISIBLE_TIME,
            containsText = true,
            containsControls = true
        ) ?: VISIBLE_TIME
        delay(INTRO_LENGTH + visibleTime)
        animate(offsetX, -screenWidth.toFloat(), animationSpec = tween(300)) { value, _ ->
            offsetX = value
        }
        onContinue()
    }

    Box(
        Modifier.fillMaxSize()
            .onSizeChanged { screenWidth = it.width }
            .graphicsLayer { translationX = offsetX }
            .background(Burgundy)
            .pointerInput(Unit) {
                val threshold = 90.dp.toPx()
                detectHorizontalDragGestures(
                    onDragEnd = {
                        scope.launch {
                            if (offsetX < -threshold) {
                                animate(offsetX, -size.width.toFloat(), animationSpec = tween(200)) { value, _ ->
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
                        offsetX = (offsetX + amount).coerceAtMost(0f)
                    }
                )
            }
    ) {

        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 28.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Spacer(Modifier.height(50.dp))
                Box(Modifier.size(200.dp)) {

                    GoldHalo(Modifier.matchParentSize()) { phase(300f, 3800f) }
                    PersonPhoto(
                        profile,
                        contentDescription = null,
                        modifier = Modifier.matchParentSize()
                            .graphicsLayer {
                                scaleX = overshoot(phase(0f, 700f))
                                scaleY = scaleX
                            }
                            .clip(CircleShape)
                            .border(4.dp, RoseGold, CircleShape)
                    )
                    if (showFriendship) {
                        CelebrationBadge(
                            icon = friendshipIcon,
                            color = Bordeaux,
                            iconColor = RoseGold,
                            modifier = Modifier.align(Alignment.BottomEnd)
                                .offset(x = if (showLove) (-54).dp else 0.dp)
                                .graphicsLayer {
                                    // Vännerna glider in från sidan
                                    val progress = phase(500f, 700f)
                                    translationX = (1f - progress) * 22.dp.toPx()
                                    alpha = progress
                                }
                        )
                    }
                    if (showLove) {
                        CelebrationBadge(
                            icon = loveIcon,
                            color = RoseGold,
                            iconColor = Burgundy,
                            modifier = Modifier.align(Alignment.BottomEnd)
                                .graphicsLayer {
                                    // Hjärtat växer fram och slår sedan tre gånger
                                    scaleX = overshoot(phase(500f, 500f)) * heartbeat(clock.value)
                                    scaleY = scaleX
                                }
                        )
                    }
                }
                Spacer(Modifier.height(54.dp))

                Column(
                    Modifier.graphicsLayer {
                        val progress = phase(800f, 500f)
                        alpha = progress
                        translationY = (1f - progress) * 22.dp.toPx()
                    }.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Det är en match!",
                        color = RoseGold, fontSize = 34.sp, lineHeight = 42.sp,
                        fontFamily = FontFamily.Serif, textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Du och ${profile.name} har valt varandra för ${match.goal.label.lowercase()}.",
                        color = Cream, fontSize = 19.sp, lineHeight = 28.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                Modifier.fillMaxWidth().graphicsLayer { alpha = phase(1300f, 500f) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = onMessage,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoseGold,
                        contentColor = Burgundy
                    )
                ) {
                    Text("Skicka meddelande", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onContinue, modifier = Modifier.heightIn(min = 52.dp)) {
                    Text("Fortsätt titta", color = RoseGold, fontSize = 18.sp)
                }
                Text(
                    "‹ Du kan också svepa åt vänster",
                    color = DustyRose, fontSize = 15.sp, textAlign = TextAlign.Center
                )
            }
        }
    }
}

// En övning ligger kvar tills användaren väljer nästa steg.
@Composable
private fun ExampleMatch(match: Match, onMessage: () -> Unit, onContinue: () -> Unit) {
    val profile = match.profile
    val progress = remember { Animatable(0f) }
    LaunchedEffect(match) { progress.animateTo(1f, tween(2100, easing = LinearEasing)) }
    Column(
        Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding()
            .verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)
    ) {
        Text("Testmatchning", color = RoseGold, fontFamily = FontFamily.Serif,
            fontSize = 28.sp, lineHeight = 36.sp, textAlign = TextAlign.Center)
        Box(Modifier.size(140.dp), contentAlignment = Alignment.Center) {
            GoldHalo(Modifier.size(120.dp)) { progress.value }
            PersonPhoto(profile, null, Modifier.size(120.dp).clip(CircleShape).border(2.dp, RoseGold, CircleShape))
        }
        GoalBadge(match.goal)
        Text("${profile.name} är en påhittad profil. Du kan prova chatten utan att någon tar emot dina meddelanden.",
            color = Cream, fontSize = 18.sp, lineHeight = 26.sp, textAlign = TextAlign.Center)
        GoldButton("Prova chatten", onClick = onMessage)
        OutlineButton("Fortsätt titta", onClick = onContinue)
    }
}

// Den runda symbolen i bildens nedre kant
@Composable
private fun CelebrationBadge(
    icon: ImageVector,
    color: Color,
    iconColor: Color,
    modifier: Modifier
) {
    Surface(
        shape = CircleShape,
        color = color,
        contentColor = iconColor,
        border = BorderStroke(4.dp, Burgundy),
        modifier = modifier.size(66.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(34.dp))
        }
    }
}

// Går lite för långt och studsar tillbaka
private fun overshoot(progress: Float): Float {
    val x = progress - 1f
    return 1f + 2.7f * x * x * x + 1.7f * x * x
}

// Tre lugna hjärtslag
private fun heartbeat(time: Float): Float {
    val sinceStart = time - 1100f
    if (sinceStart < 0f || sinceStart > 3000f) return 1f
    val beat = (sinceStart % 1000f) / 600f
    return if (beat > 1f) 1f else 1f + 0.08f * sin(beat * PI.toFloat())
}

// En tunn ljusbåge och små stjärnor runt fotot. Ingen upprepning över text eller knappar.
@Composable
private fun GoldHalo(modifier: Modifier, progress: () -> Float) {
    Canvas(modifier) {
        val t = progress()
        val radius = size.minDimension / 2f + 6.dp.toPx()
        val gold = Color(0xFFFFDC91)
        drawCircle(RoseGold, radius, alpha = .5f, style = Stroke(1.dp.toPx()))
        if (t <= 0f || t >= 1f) return@Canvas
        val glow = sin(PI.toFloat() * t)
        drawArc(gold, -145f + 300f * t, 64f, false,
            topLeft = center - Offset(radius, radius),
            size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
            alpha = glow, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
        repeat(12) { i ->
            val stage = ((t - (i * 7 % 12) * .04f) / .56f).coerceIn(0f, 1f)
            if (stage <= 0f || stage >= 1f) return@repeat
            val angle = (i + .4f) * PI.toFloat() / 6f
            val point = center + Offset(cos(angle), sin(angle)) * (radius + (5f + stage * 18f).dp.toPx())
            val opacity = sin(PI.toFloat() * stage)
            val r = (4 + (i % 3) * 2).dp.toPx() * opacity
            val star = Path().apply {
                moveTo(point.x, point.y - r)
                quadraticTo(point.x, point.y, point.x + .74f * r, point.y)
                quadraticTo(point.x, point.y, point.x, point.y + r)
                quadraticTo(point.x, point.y, point.x - .74f * r, point.y)
                quadraticTo(point.x, point.y, point.x, point.y - r)
                close()
            }
            drawPath(star, gold, alpha = opacity)
        }
    }
}
