package com.example.match55plus

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlin.time.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

// Bara den nya sidan är aktiv. Den förra sidans knappar och lyssnare försvinner direkt.
@Composable
internal fun Modifier.pageEntrance(vararg keys: Any?): Modifier {
    val progress = remember(*keys) { Animatable(0f) }
    LaunchedEffect(progress) {
        progress.animateTo(1f, tween(240, easing = FastOutSlowInEasing))
    }
    return graphicsLayer {
        alpha = 0.35f + 0.65f * progress.value
        translationY = 10.dp.toPx() * (1f - progress.value)
    }
}

// Hälsningen efter tid på dygnet, till exempel "God kväll, Anna!"
internal fun personalGreeting(displayName: String, hour: Int): String {
    val name = displayName.trim().takeWhile { !it.isWhitespace() }
    if (name.isBlank() || '@' in name || name.length > 24) return "Välkommen!"
    val hello = when (hour) {
        in 5..9 -> "God morgon"
        in 18..23 -> "God kväll"
        else -> "Hej"
    }
    return "$hello, $name!"
}

// Hälsningen just nu
@Composable
internal fun welcomeText(name: String) = remember(name) {
    personalGreeting(name, Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).hour)
}
