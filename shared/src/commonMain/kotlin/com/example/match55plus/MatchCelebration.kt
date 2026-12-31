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
import androidx.compose.ui.graphics.drawscope.withTransform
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
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Så lång tid tar det innan bild, text och knappar har kommit fram, i millisekunder
private const val INTRO_LENGTH = 1000L

// Klockan i animationen. Allt har kommit fram vid 1800 och de sista hjärtana slutar vid 7000.
private const val CLOCK_INTRO = 1800
private const val CLOCK_END = 7000

// Så länge matchningen visas efter det, innan Upptäck kommer tillbaka
private const val VISIBLE_TIME = 2000L

// Ett hjärta eller en konfettiprick
private data class Particle(
    val position: Float,
    val size: Float,
    val delay: Float,
    val duration: Float,
    val color: Color
)

// Visas när båda har valt varandra och går sedan tillbaka till Upptäck av sig själv
@Composable
internal fun MatchCelebration(
    match: Match,
    onMessage: () -> Unit,
    onContinue: () -> Unit
) {
    if (match.profile.isExample) {
        ExampleMatch(match.profile, onMessage, onContinue)
        return
    }

    // Har båda valt Båda visas hjärtan och konfetti samtidigt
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
        if (showLove) RisingHearts { clock.value }
        if (showFriendship) Confetti { clock.value }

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

                    // Ringen sprider sig två gånger
                    Box(
                        Modifier.matchParentSize().graphicsLayer {
                            val first = phase(600f, 1300f)
                            val ring = if (first < 1f) first else phase(1900f, 1300f)
                            scaleX = 1f + 0.5f * ring
                            scaleY = scaleX
                            alpha = if (ring == 0f || ring == 1f) 0f else 0.8f * (1f - ring)
                        }.border(3.dp, RoseGold, CircleShape)
                    )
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
                                    translationX = (1f - overshoot(progress)) * 170.dp.toPx()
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
private fun ExampleMatch(profile: Person, onMessage: () -> Unit, onContinue: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding()
            .verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)
    ) {
        Text("Testmatchning", color = RoseGold, fontFamily = FontFamily.Serif,
            fontSize = 28.sp, lineHeight = 36.sp, textAlign = TextAlign.Center)
        PersonPhoto(profile, null, Modifier.size(120.dp).clip(CircleShape))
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
    return if (beat > 1f) 1f else 1f + 0.2f * sin(beat * PI.toFloat())
}

// Kärlek: små hjärtan som stiger uppåt
@Composable
private fun RisingHearts(time: () -> Float) {
    val hearts = remember {
        val random = Random(4)
        List(16) {
            Particle(
                position = 0.05f + random.nextFloat() * 0.9f,
                size = 18f + random.nextFloat() * 18f,
                delay = 500f + random.nextFloat() * 2000f,
                duration = 3000f + random.nextFloat() * 1500f,
                color = listOf(RoseGold, Raspberry, DustyRose)[it % 3]
            )
        }
    }
    val heart = remember {
        Path().apply {
            moveTo(12f, 21f)
            cubicTo(10f, 19f, 2f, 13f, 2f, 7.5f)
            cubicTo(2f, 2f, 9f, 1f, 12f, 6f)
            cubicTo(15f, 1f, 22f, 2f, 22f, 7.5f)
            cubicTo(22f, 13f, 14f, 19f, 12f, 21f)
            close()
        }
    }
    Canvas(Modifier.fillMaxSize()) {
        hearts.forEach { particle ->
            val progress = (time() - particle.delay) / particle.duration
            if (progress > 0f && progress < 1f) {
                val heartScale = particle.size.dp.toPx() / 24f
                val start = size.height + 40.dp.toPx()
                withTransform({
                    translate(particle.position * size.width, start * (1f - progress))
                    scale(heartScale, heartScale, Offset.Zero)
                }) {
                    // Tonar ut när hjärtat närmar sig toppen
                    drawPath(heart, particle.color, alpha = (1f - progress).coerceAtMost(0.7f))
                }
            }
        }
    }
}

// Vänskap: färgglada prickar som sprids från bilden
@Composable
private fun Confetti(time: () -> Float) {
    val dots = remember {
        val random = Random(4)
        List(24) {
            Particle(
                position = it / 24f,
                size = 160f + random.nextFloat() * 130f,
                delay = 700f + random.nextFloat() * 200f,
                duration = 2400f,
                color = listOf(RoseGold, Raspberry, DustyRose, Cream)[it % 4]
            )
        }
    }
    Canvas(Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height * 0.34f)
        dots.forEach { particle ->
            val progress = (time() - particle.delay) / particle.duration
            if (progress > 0f && progress < 1f) {
                val eased = 1f - (1f - progress) * (1f - progress)
                val angle = particle.position * 2f * PI.toFloat()
                val distance = particle.size.dp.toPx() * eased
                drawCircle(
                    particle.color,
                    radius = 6.5.dp.toPx(),
                    center = center + Offset(cos(angle) * distance, sin(angle) * distance),
                    alpha = ((1f - progress) * 4f).coerceAtMost(1f)
                )
            }
        }
    }
}
