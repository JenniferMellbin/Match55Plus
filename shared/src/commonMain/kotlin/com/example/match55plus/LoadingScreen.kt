package com.example.match55plus

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import match55plus.shared.generated.resources.Res
import match55plus.shared.generated.resources.match55_logo
import org.jetbrains.compose.resources.painterResource

// Den enda laddningssidan. Den ser likadan ut hela vägen från start till Upptäck.
@Composable
internal fun LoadingScreen() {
    // Texten visas bara när det tar tid, så att den inte blinkar förbi
    var slow by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(4_000)
        slow = true
    }

    Box(Modifier.fillMaxSize().background(Burgundy), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(Res.drawable.match55_logo),
            contentDescription = "Match55plus laddar",
            modifier = Modifier.width(260.dp)
        )
        Column(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 120.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(color = RoseGold)
            Text(
                if (slow) "Hämtar dina uppgifter…" else "",
                color = Cream, fontSize = 17.sp, textAlign = TextAlign.Center
            )
        }
    }
}
