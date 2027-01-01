package com.example.match55plus

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Innehållet på sidan Anmälningar. Den syns bara för den som är administratör i Firebase.
@Composable
internal fun ReportsContent(admin: AdminService, loadMember: suspend (String) -> Person?, suspensions: Boolean = false) {
    val scope = rememberCoroutineScope()
    var reports by remember { mutableStateOf<List<MemberReport>?>(null) }
    var failed by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var attempt by remember { mutableIntStateOf(0) }
    var toSuspend by remember { mutableStateOf<MemberReport?>(null) }
    var showHandled by remember { mutableStateOf(false) }

    // Hämtar anmälningarna, även efter varje ändring
    LaunchedEffect(attempt) {
        failed = false
        try {
            reports = admin.loadReports()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failed = true
        }
    }

    // Gör en ändring och hämtar listan igen
    fun handle(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        scope.launch {
            try {
                action()
                attempt++
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                failed = true
            } finally {
                busy = false
            }
        }
    }

    if (failed) {
        ProfileError("Det gick inte. Kontrollera anslutningen och försök igen.")
        OutlineButton("Försök igen") { attempt++ }
    }
    val loaded = reports
    if (loaded == null) {
        if (!failed) CircularProgressIndicator(color = RoseGold)
        return
    }

    if (suspensions) {
        val active = loaded.filter { it.status == ReportStatus.Suspended }
        if (active.isEmpty()) ProfileNote("Inga avstängda konton.")
        active.forEach { report ->
            key(report.id) {
                ReportCard(report, loadMember) {
                    OutlineButton("Öppna kontot igen") { handle { admin.liftSuspension(report) } }
                }
            }
        }
        return
    }
    val new = loaded.filter { it.status == ReportStatus.New }
    val handled = loaded.filter { it.status == ReportStatus.Closed }
    if (new.isEmpty()) ProfileNote("Det finns inga nya anmälningar.")
    new.forEach { report ->
        key(report.id) {
            ReportCard(report, loadMember) {
                GoldButton("Stäng av kontot", enabled = !busy) { toSuspend = report }
                OutlineButton("Ingen åtgärd") { handle { admin.closeReport(report) } }
            }
        }
    }
    if (handled.isNotEmpty()) {
        TextButton(onClick = { showHandled = !showHandled }, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(
                if (showHandled) "Dölj hanterade" else "Visa hanterade (${handled.size})",
                color = RoseGold, fontSize = 17.sp
            )
        }
    }
    if (showHandled) {
        handled.forEach { report ->
            key(report.id) {
                ReportCard(report, loadMember) {}
            }
        }
    }

    toSuspend?.let { report ->
        AlertDialog(
            onDismissRequest = { toSuspend = null },
            containerColor = Bordeaux,
            title = { Text("Stänga av ${report.aboutName}?", color = RoseGold, fontFamily = FontFamily.Serif) },
            text = {
                Text(
                    "Profilen och bilden tas bort och personen kan inte skriva till någon. " +
                            "Du kan öppna kontot igen under Avstängningar.",
                    color = Cream, fontSize = 17.sp, lineHeight = 25.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        toSuspend = null
                        handle { admin.suspendMember(report) }
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Stäng av", color = RoseGold, fontSize = 17.sp) }
            },
            dismissButton = {
                TextButton(onClick = { toSuspend = null }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Avbryt", color = RoseGold, fontSize = 17.sp)
                }
            }
        )
    }
}

// En anmälan med den anmäldas profil och knapparna i buttons
@Composable
private fun ReportCard(
    report: MemberReport,
    loadMember: suspend (String) -> Person?,
    buttons: @Composable () -> Unit
) {
    var person by remember { mutableStateOf<Person?>(null) }
    LaunchedEffect(report.aboutId) {
        person = try {
            loadMember(report.aboutId)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
    }

    Surface(color = Bordeaux, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(report.reason.label, color = RoseGold, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(
                "Gäller ${report.aboutName} · ${ChatMessage("", report.createdAt).timeLabel()}",
                color = DustyRose, fontSize = 15.sp
            )
            if (report.details.isNotBlank()) {
                Text(report.details, color = Cream, fontSize = 17.sp, lineHeight = 25.sp)
            }
            val profile = person
            if (profile == null) {
                Text("Profilen visas inte längre.", color = DustyRose, fontSize = 15.sp)
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PersonPhoto(
                        profile, contentDescription = "Bild av ${profile.name}",
                        modifier = Modifier.size(96.dp).clip(RoundedCornerShape(14.dp))
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(profile.nameAndAge, color = Cream, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(profile.place, color = Cream, fontSize = 16.sp)
                    }
                }
                if (profile.about.isNotBlank()) {
                    Text(profile.about, color = Cream, fontSize = 16.sp, lineHeight = 24.sp)
                }
            }
            when (report.status) {
                ReportStatus.New -> Unit
                ReportStatus.Closed -> Text("Ingen åtgärd", color = DustyRose, fontSize = 15.sp)
                ReportStatus.Suspended -> Text("Kontot är avstängt", color = DustyRose, fontSize = 15.sp)
            }
            buttons()
        }
    }
}
