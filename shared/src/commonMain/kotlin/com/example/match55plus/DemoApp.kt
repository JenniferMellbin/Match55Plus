package com.example.match55plus

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import match55plus.shared.generated.resources.Res
import match55plus.shared.generated.resources.match55_logo
import org.jetbrains.compose.resources.painterResource

// Provversionen som går att dela med andra. Den har inga konton och är aldrig i kontakt med Firebase.
@Composable
fun DemoApp(
    photoPicker: PhotoPicker? = null,
    fileSaver: FileSaver? = null,
    backHandler: @Composable (Boolean, () -> Unit) -> Unit = { _, _ -> }
) {
    var started by remember { mutableStateOf(false) }
    if (started) {
        TestModeApp(
            showReports = false,
            photoPicker = photoPicker,
            fileSaver = fileSaver,
            backHandler = backHandler,
            onExit = { started = false }
        )
    } else {
        DemoWelcome(onStart = { started = true })
    }
}

// Första sidan i provversionen
@Composable
private fun DemoWelcome(onStart: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Image(
            painterResource(Res.drawable.match55_logo),
            contentDescription = "Match55+ Kärlek, vänskap och gemenskap",
            modifier = Modifier.fillMaxWidth().height(230.dp)
        )
        Text("Provversion", color = RoseGold, fontFamily = FontFamily.Serif, fontSize = 30.sp)
        Text(
            "Här kan du prova Match55+ utan att skapa ett konto. Alla personer är påhittade.",
            color = Cream, fontSize = 18.sp, lineHeight = 26.sp, textAlign = TextAlign.Center
        )
        GoldButton("Prova appen", onClick = onStart)
        Text(
            "Inget du skriver skickas till någon, och allt försvinner när du stänger appen.",
            color = DustyRose, fontSize = 16.sp, lineHeight = 23.sp, textAlign = TextAlign.Center
        )
    }
}
