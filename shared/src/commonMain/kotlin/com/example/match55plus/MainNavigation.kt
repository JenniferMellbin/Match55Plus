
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

private val profileIcon = ImageVector.Builder(
    "Min profil", 24.dp, 24.dp, 24f, 24f
).apply {
    path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.8f
    ) {
        moveTo(16f, 7f)
        curveTo(16f, 12.3f, 8f, 12.3f, 8f, 7f)
        curveTo(8f, 1.7f, 16f, 1.7f, 16f, 7f)
        close()
        moveTo(4f, 21f)
        curveTo(4f, 11f, 20f, 11f, 20f, 21f)
    }
}.build()

private val discoverIcon = ImageVector.Builder(
    "Upptäck", 24.dp, 24.dp, 24f, 24f
).apply {
    path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.8f
    ) {
        moveTo(12f, 2f)
        curveTo(17.5f, 2f, 22f, 6.5f, 22f, 12f)
        curveTo(22f, 17.5f, 17.5f, 22f, 12f, 22f)
        curveTo(6.5f, 22f, 2f, 17.5f, 2f, 12f)
        curveTo(2f, 6.5f, 6.5f, 2f, 12f, 2f)
        close()
        moveTo(15.5f, 8.5f)
        lineTo(13.5f, 13.5f)
        lineTo(8.5f, 15.5f)
        lineTo(10.5f, 10.5f)
        close()
    }
}.build()

private val matchesIcon = ImageVector.Builder(
    "Matchningar", 24.dp, 24.dp, 24f, 24f
).apply {
    path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.8f
    ) {
        moveTo(12f, 21f)
        lineTo(4f, 13f)
        curveTo(0f, 9f, 3f, 3f, 8f, 4f)
        curveTo(10f, 4f, 11f, 5f, 12f, 7f)
        curveTo(13f, 5f, 14f, 4f, 16f, 4f)
        curveTo(21f, 3f, 24f, 9f, 20f, 13f)
        close()
    }
}.build()

internal val messageIcon = ImageVector.Builder(
    "Meddelanden", 24.dp, 24.dp, 24f, 24f
).apply {
    path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.8f
    ) {
        moveTo(4f, 4f)
        lineTo(20f, 4f)
        lineTo(20f, 17f)
        lineTo(9f, 17f)
        lineTo(4f, 21f)
        close()
        moveTo(7f, 9f)
        lineTo(17f, 9f)
        moveTo(7f, 13f)
        lineTo(14f, 13f)
    }
}.build()

@Composable
fun MainNavigation(
    selected: AppScreen,
    onSelect: (AppScreen) -> Unit
) {
    Column(
        modifier = Modifier.background(Burgundy)
    ) {
        HorizontalDivider(
            color = RoseGold.copy(alpha = 0.2f)
        )

        NavigationBar(
            containerColor = Burgundy,
            contentColor = RoseGold,
            windowInsets = WindowInsets.navigationBars
        ) {
            val tabs = listOf(
                Triple(
                    AppScreen.Discover,
                    "Upptäck",
                    discoverIcon
                ),
                Triple(
                    AppScreen.Profile,
                    "Min profil",
                    profileIcon
                ),
                Triple(
                    AppScreen.Matches,
                    "Matchningar",
                    matchesIcon
                ),
                Triple(
                    AppScreen.Inbox,
                    "Meddelanden",
                    messageIcon
                )
            )

            tabs.forEach { (screen, label, icon) ->
                NavigationBarItem(
                    selected = selected == screen,
                    onClick = {
                        if (selected != screen) {
                            onSelect(screen)
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            text = label,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    alwaysShowLabel = true,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoseGold,
                        selectedTextColor = RoseGold,
                        indicatorColor = Bordeaux,
                        unselectedIconColor = DustyRose,
                        unselectedTextColor = DustyRose
                    )
                )
            }
        }
    }
}
