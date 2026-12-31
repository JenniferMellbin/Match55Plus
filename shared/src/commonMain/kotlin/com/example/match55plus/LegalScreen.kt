package com.example.match55plus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Öppnar villkoren, integritetspolicyn eller trygghetssidan från vilken sida som helst
internal val LocalShowLegalText = staticCompositionLocalOf<(LegalText) -> Unit> { {} }

// Visar en av texterna i LegalTexts.kt
@Composable
internal fun LegalScreen(text: LegalText, onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PageHeader(text.title, onBack = onBack, backLabel = "Tillbaka")
        if (LEGAL_TEXTS_ARE_DRAFTS) {
            ProfileNote("Appen testas just nu. En jurist har inte granskat texten än, så den kan ändras innan appen släpps.")
        }
        text.sections.forEach { (heading, body) ->
            Text(heading, color = RoseGold, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(body, color = Cream, fontSize = 17.sp, lineHeight = 26.sp)
        }
        Spacer(Modifier.height(24.dp))
    }
}

// Länkarna till villkoren och integritetspolicyn, till exempel på startsidan
@Composable
internal fun LegalLinks() {
    val showLegalText = LocalShowLegalText.current
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally)
    ) {
        LegalLink("Användarvillkor") { showLegalText(LegalText.Terms) }
        LegalLink("Integritetspolicy") { showLegalText(LegalText.Privacy) }
    }
}

// Understruken länk till en av texterna
@Composable
internal fun LegalLink(label: String, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier.heightIn(min = 48.dp)
    ) {
        Text(label, color = RoseGold, fontSize = 16.sp, lineHeight = 23.sp,
            textAlign = TextAlign.Center, textDecoration = TextDecoration.Underline)
    }
}
