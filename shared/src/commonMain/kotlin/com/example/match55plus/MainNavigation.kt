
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal val profileIcon = ImageVector.Builder(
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

internal val matchesIcon = ImageVector.Builder(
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

// Kalender, för Träffar
private val meetupsIcon = ImageVector.Builder(
    "Träffar", 24.dp, 24.dp, 24f, 24f
).apply {
    path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.8f
    ) {
        moveTo(3.5f, 5f); lineTo(20.5f, 5f); lineTo(20.5f, 21f); lineTo(3.5f, 21f); close()
        moveTo(3.5f, 10f); lineTo(20.5f, 10f)
        moveTo(8f, 2.5f); lineTo(8f, 7f)
        moveTo(16f, 2.5f); lineTo(16f, 7f)
    }
}.build()

// Den nedre menyn med appens fyra flikar
@Composable
fun MainNavigation(
    selected: AppScreen,
    onSelect: (AppScreen) -> Unit,
    unreadCount: Int = 0,
    unreadMeetups: Int = 0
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
                    AppScreen.Meetups,
                    "Träffar",
                    meetupsIcon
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
                )
            )

            // Med mycket stor text i telefonen skulle flikarnas namn inte få plats bredvid varandra
            val labelSize = (14f * minOf(1f, 1.1f / LocalDensity.current.fontScale)).sp

            tabs.forEach { (screen, label, icon) ->
                NavigationBarItem(
                    selected = selected == screen,
                    onClick = {
                        if (selected != screen) {
                            onSelect(screen)
                        }
                    },
                    icon = {
                        // Antalet olästa samtal visas på Matchningar och Träffar
                        val unread = when (screen) {
                            AppScreen.Matches -> unreadCount
                            AppScreen.Meetups -> unreadMeetups
                            else -> 0
                        }
                        BadgedBox(
                            badge = {
                                if (unread > 0) {
                                    Badge(containerColor = Raspberry, contentColor = Cream) {
                                        Text(if (unread > 9) "9+" else "$unread", fontSize = 13.sp)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = if (unread > 0) "$label, $unread olästa samtal" else label,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    },
                    label = {
                        Text(
                            text = label,
                            fontSize = labelSize,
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
