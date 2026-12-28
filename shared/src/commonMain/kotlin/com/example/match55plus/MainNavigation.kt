package com.example.match55plus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

private val homeIcon = ImageVector.Builder("Hem", 24.dp, 24.dp, 24f, 24f).apply {
    path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f) {
        moveTo(3f, 10f); lineTo(12f, 3f); lineTo(21f, 10f)
        moveTo(5f, 9f); lineTo(5f, 21f); lineTo(10f, 21f); lineTo(10f, 14f)
        lineTo(14f, 14f); lineTo(14f, 21f); lineTo(19f, 21f); lineTo(19f, 9f)
    }
}.build()
private val inboxIcon = ImageVector.Builder("Inkorg", 24.dp, 24.dp, 24f, 24f).apply {
    path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f) {
        moveTo(3f, 5f); lineTo(21f, 5f); lineTo(21f, 19f); lineTo(3f, 19f); close()
        moveTo(3f, 6f); lineTo(12f, 13f); lineTo(21f, 6f)
    }
}.build()
private val profileIcon = ImageVector.Builder("Min profil", 24.dp, 24.dp, 24f, 24f).apply {
    path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f) {
        moveTo(16f, 7f)
        curveTo(16f, 12.3f, 8f, 12.3f, 8f, 7f)
        curveTo(8f, 1.7f, 16f, 1.7f, 16f, 7f)
        close()
        moveTo(4f, 21f); curveTo(4f, 11f, 20f, 11f, 20f, 21f)
    }
}.build()

@Composable
fun MainNavigation(selected: AppScreen, onSelect: (AppScreen) -> Unit) {
    Column(Modifier.background(Burgundy)) {
        HorizontalDivider(color = RoseGold.copy(alpha = 0.2f))
        NavigationBar(containerColor = Burgundy, contentColor = RoseGold,
            windowInsets = WindowInsets.navigationBars) {
            listOf(
                Triple(AppScreen.Discover, "Hem", homeIcon),
                Triple(AppScreen.Inbox, "Inkorg", inboxIcon),
                Triple(AppScreen.Profile, "Min profil", profileIcon)
            ).forEach { (screen, label, icon) ->
                NavigationBarItem(
                    selected = selected == screen,
                    onClick = { if (selected != screen) onSelect(screen) },
                    icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp)) },
                    label = { Text(label) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoseGold, selectedTextColor = RoseGold,
                        indicatorColor = Bordeaux, unselectedIconColor = DustyRose,
                        unselectedTextColor = DustyRose
                    )
                )
            }
        }
    }
}
