package com.example.match55plus

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal val friendshipIcon = ImageVector.Builder("Friendship", 32.dp, 32.dp, 24f, 24f).apply {
    path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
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

// De två knapparna under bilden i Upptäck: hoppa över och visa intresse
@Composable
internal fun DiscoveryActions(onSkip: () -> Unit, onInterest: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = 56.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(onClick = onSkip, modifier = Modifier.weight(1f).heightIn(min = 52.dp),
            contentPadding = PaddingValues(6.dp), border = BorderStroke(1.dp, RoseGold)) {
            Text("Hoppa över", color = Cream, fontFamily = FontFamily.Serif, fontSize = 18.sp)
        }
        Button(onClick = onInterest, modifier = Modifier.weight(1.25f).heightIn(min = 52.dp)
                .background(Brush.verticalGradient(listOf(Color(0xFFFFF1C6), RoseGold, Color(0xFFFFDC91))), CircleShape),
            contentPadding = PaddingValues(6.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Burgundy)) {
            Icon(matchesIcon, null)
            Spacer(Modifier.width(5.dp))
            Text("Visa intresse", fontFamily = FontFamily.Serif, fontSize = 18.sp)
        }
    }
}

// Knapparna för vänskap, kärlek och båda
@Composable
internal fun InterestChoices(onChoose: (RelationshipGoal) -> Unit) {
    for (goal in listOf(RelationshipGoal.Friendship, RelationshipGoal.Love, RelationshipGoal.Both)) {
        Button(
            onClick = { onChoose(goal) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RoseGold, contentColor = Burgundy)
        ) {
            GoalIcons(goal)
            Spacer(Modifier.width(10.dp))
            Text(if (goal == RelationshipGoal.Both) "Båda" else goal.label,
                fontSize = 18.sp, lineHeight = 24.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        }
    }
}

// Mikrofonen vid Spela in röstmeddelande
internal val microphoneIcon = ImageVector.Builder("Mikrofon", 24.dp, 24.dp, 24f, 24f).apply {
    path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
        moveTo(9f, 5f)
        curveTo(9f, 1f, 15f, 1f, 15f, 5f)
        lineTo(15f, 11f)
        curveTo(15f, 15f, 9f, 15f, 9f, 11f)
        close()
        moveTo(5f, 10f)
        curveTo(5f, 21f, 19f, 21f, 19f, 10f)
        moveTo(12f, 18f)
        lineTo(12f, 22f)
    }
}.build()
