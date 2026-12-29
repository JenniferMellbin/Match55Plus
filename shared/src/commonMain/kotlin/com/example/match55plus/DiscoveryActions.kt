package com.example.match55plus

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val skipIcon = ImageVector.Builder("Skip", 32.dp, 32.dp, 24f, 24f).apply {
    path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineCap = StrokeCap.Round) {
        moveTo(6f, 6f); lineTo(18f, 18f)
        moveTo(18f, 6f); lineTo(6f, 18f)
    }
}.build()
internal val friendshipIcon = ImageVector.Builder("Friendship", 32.dp, 32.dp, 24f, 24f).apply {
    path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.6f, strokeLineCap = StrokeCap.Round) {
        moveTo(10f, 6.5f)
        curveTo(10f, 10.5f, 4f, 10.5f, 4f, 6.5f)
        curveTo(4f, 2.5f, 10f, 2.5f, 10f, 6.5f); close()
        moveTo(20f, 6.5f)
        curveTo(20f, 10.5f, 14f, 10.5f, 14f, 6.5f)
        curveTo(14f, 2.5f, 20f, 2.5f, 20f, 6.5f); close()
        moveTo(2f, 20f); lineTo(2f, 17f)
        curveTo(2f, 11f, 12f, 11f, 12f, 17f); lineTo(12f, 20f)
        moveTo(14f, 13f); curveTo(18f, 11f, 22f, 13f, 22f, 17f); lineTo(22f, 20f)
    }
}.build()
internal val loveIcon = ImageVector.Builder("Love", 32.dp, 32.dp, 24f, 24f).apply {
    path(fill = SolidColor(Color.Black)) {
        moveTo(12f, 21f)
        curveTo(10f, 19f, 2f, 13f, 2f, 7.5f)
        curveTo(2f, 2f, 9f, 1f, 12f, 6f)
        curveTo(15f, 1f, 22f, 2f, 22f, 7.5f)
        curveTo(22f, 13f, 14f, 19f, 12f, 21f); close()
    }
}.build()

// Raden med de fyra runda knapparna i Upptäck
@Composable
fun DiscoveryActions(
    onSkip: () -> Unit,
    onFriendship: () -> Unit,
    onLove: () -> Unit,
    onBoth: () -> Unit
) {
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Top) {
        DiscoveryAction("Hoppa över", skipIcon, Color.Transparent, DustyRose.copy(alpha = 0.6f), RoseGold,
            Modifier.weight(1f), onSkip)
        DiscoveryAction("Vänskap", friendshipIcon, Bordeaux, RoseGold, RoseGold,
            Modifier.weight(1f), onFriendship)
        DiscoveryAction("Kärlek", loveIcon, RoseGold, RoseGold, Burgundy,
            Modifier.weight(1f), onLove)
        DiscoveryAction("Båda", friendshipIcon, Bordeaux, RoseGold, RoseGold,
            Modifier.weight(1f), onBoth, secondIcon = loveIcon)
    }
}

// En rund knapp med en eller två symboler och text. Den krymper lite när man trycker.
@Composable
private fun DiscoveryAction(
    label: String, icon: ImageVector, background: Color, border: Color, tint: Color,
    modifier: Modifier, onClick: () -> Unit, secondIcon: ImageVector? = null
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.93f else 1f, tween(120))
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = onClick, interactionSource = interaction,
            modifier = Modifier.size(64.dp).graphicsLayer { scaleX = scale; scaleY = scale },
            shape = CircleShape, contentPadding = PaddingValues(0.dp),
            border = BorderStroke(1.dp, border),
            colors = ButtonDefaults.buttonColors(containerColor = background, contentColor = tint),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp, pressedElevation = 1.dp)
        ) {
            if (secondIcon == null) {
                Icon(icon, contentDescription = label, modifier = Modifier.size(32.dp))
            } else {
                Icon(icon, contentDescription = label, modifier = Modifier.size(25.dp))
                Icon(secondIcon, contentDescription = null, modifier = Modifier.size(22.dp))
            }
        }
        Text(label, color = Cream, fontSize = 16.sp, textAlign = TextAlign.Center)
    }
}
