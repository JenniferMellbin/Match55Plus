package com.example.match55plus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException

// Hämtar valen och blockeringarna innan Upptäck visas.
// Därför kan en blockerad person inte synas ens en kort stund.
@Composable
internal fun LoadActivityScreen(
    userId: String,
    store: MemberActivityStore,
    onLoaded: (MemberActivity) -> Unit,
    onLogout: () -> Unit
) {
    var attempt by remember { mutableIntStateOf(0) }
    var failed by remember { mutableStateOf(false) }

    LaunchedEffect(userId, attempt) {
        failed = false
        try {
            onLoaded(store.load(userId))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failed = true
        }
    }

    Column(
        Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (failed) {
            BirthDateMessage(
                title = "Något gick fel",
                text = "Vi kunde inte hämta dina val. Kontrollera anslutningen och försök igen."
            )
            BirthDatePrimaryButton("Försök igen") { attempt++ }
            BirthDateSecondaryButton("Logga ut", onClick = onLogout)
        } else {
            CircularProgressIndicator(color = RoseGold)
            Text("Hämtar dina val…", color = Cream, fontSize = 17.sp)
        }
    }
}

// Visas ovanför menyn när det senaste valet inte har sparats
@Composable
internal fun ActivityNotSavedBar(onRetry: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Bordeaux).padding(start = 20.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "Dina senaste val är inte sparade än.",
            color = Cream, fontSize = 15.sp, modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onRetry, modifier = Modifier.heightIn(min = 48.dp)) {
            Text("Försök igen", color = RoseGold, fontSize = 16.sp)
        }
    }
}
