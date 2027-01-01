package com.example.match55plus

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

// Det som väntar på administratören och statistiken över konton och matchningar
@Composable
internal fun AdminPanel(admin: AdminService, open: (ProfilePage) -> Unit) {
    var data by remember(admin) { mutableStateOf<AdminOverview?>(null) }
    var attempt by remember { mutableIntStateOf(0) }
    var failed by remember { mutableStateOf(false) }
    LaunchedEffect(admin, attempt) {
        data = null
        failed = false
        try {
            data = admin.overview()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failed = true
        }
    }
    val overview = data
    if (failed) ProfileError("Antalen kunde inte hämtas. Försök igen.")
    if (!failed && overview == null) CircularProgressIndicator(color = RoseGold)
    ProfileRow("Nya profiler", overview?.let { "${it.waiting} väntar på granskning" } ?: "Granska profiler") {
        open(ProfilePage.Review)
    }
    ProfileRow("Anmälningar", overview?.let { "${it.reports} att hantera" } ?: "Hantera anmälningar") {
        open(ProfilePage.Reports)
    }
    ProfileRow("Avstängningar", overview?.let { "Avstängda konton  ·  ${it.suspended}" } ?: "Hantera avstängningar") {
        open(ProfilePage.Suspensions)
    }
    ProfileRow("Synpunkter", "Läs vad medlemmarna tycker") { open(ProfilePage.FeedbackList) }
    if (overview != null) {
        val stats = overview.stats
        if (stats == null) {
            ProfileNote("Statistik över konton och matchningar saknas ännu.")
        } else {
            Surface(color = Bordeaux, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Registrerade konton", color = Cream, fontSize = 18.sp)
                    Text(stats.accounts.toString(), color = RoseGold, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    HorizontalDivider(color = DustyRose)
                    Text("Aktiva matchningar", color = Cream, fontSize = 18.sp)
                    Text(stats.matches.toString(), color = RoseGold, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    for ((label, count) in listOf("Kärlek" to stats.love, "Vänskap" to stats.friendship, "Båda" to stats.both)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(label, color = Cream, modifier = Modifier.weight(1f), fontSize = 17.sp)
                            Text(count.toString(), color = RoseGold, fontSize = 17.sp)
                        }
                    }
                    val time = stats.updated.toLocalDateTime(TimeZone.currentSystemDefault())
                    Text("Statistik från ${time.date} kl. ${time.hour}.${time.minute.toString().padStart(2, '0')}",
                        color = DustyRose, fontSize = 15.sp)
                    Text("Varje par räknas en gång. Exempelprofiler ingår inte.", color = Cream, fontSize = 15.sp)
                }
            }
        }
    }
    if (failed || overview != null) OutlineButton("Hämta senaste uppgifter") { attempt++ }
}
