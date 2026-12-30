package com.example.match55plus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Så många saker visas samtidigt, så att sidan inte blir för lång
private const val MAX_VISIBLE_STEPS = 3

// Det som gör en profil komplett, i den ordning det visas
internal enum class ProfileStep(val label: String) {
    Name("Skriv ditt namn"),
    Gender("Välj kvinna, man eller annat"),
    Photo("Lägg till en bild"),
    City("Skriv var du bor"),
    Introduction("Skriv några rader om dig"),
    Interests("Välj dina intressen")
}

// Räknar ut vad som saknas i den sparade profilen. En tom lista betyder att allt är klart.
internal fun ProfileDraft.missingSteps(): List<ProfileStep> = ProfileStep.entries.filter { step ->
    when (step) {
        ProfileStep.Name -> displayName.isBlank()
        ProfileStep.Gender -> gender == null
        ProfileStep.Photo -> photoBase64.isNullOrBlank()
        ProfileStep.City -> city.isBlank() && county.isBlank()
        ProfileStep.Introduction -> introduction.isBlank()
        ProfileStep.Interests -> parseInterests(interests).isEmpty()
    }
}

// Rutan "Gör klart din profil". Den visas bara så länge något saknas.
@Composable
internal fun ProfileProgressCard(profile: ProfileDraft, onOpen: () -> Unit) {
    val missing = profile.missingSteps()
    if (missing.isEmpty()) return

    val total = ProfileStep.entries.size
    val done = total - missing.size

    Surface(
        color = Bordeaux.copy(alpha = 0.55f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.dp, RoseGold),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Gör klart din profil",
                    color = Cream, fontSize = 19.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text("$done av $total klart", color = RoseGold, fontSize = 15.sp)
            }
            ProgressSteps(done, total, Modifier.padding(top = 12.dp, bottom = 6.dp))

            missing.take(MAX_VISIBLE_STEPS).forEachIndexed { index, step ->
                if (index > 0) HorizontalDivider(color = DustyRose.copy(alpha = 0.2f))
                MissingStepRow(step.label, onOpen)
            }
        }
    }
}

// Ett streck för varje sak. De som är klara fylls med guld.
@Composable
private fun ProgressSteps(done: Int, total: Int, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(total) { index ->
            Box(
                Modifier.weight(1f).height(8.dp).background(
                    if (index < done) RoseGold else DustyRose.copy(alpha = 0.27f),
                    RoundedCornerShape(4.dp)
                )
            )
        }
    }
}

// En sak som saknas. Ett tryck öppnar Om mig.
@Composable
private fun MissingStepRow(label: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 52.dp).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(30.dp).background(Raspberry, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(plusIcon, contentDescription = null, tint = Cream, modifier = Modifier.size(20.dp))
        }
        Text(label, color = Cream, fontSize = 17.sp, modifier = Modifier.weight(1f))
        Text("›", color = RoseGold, fontSize = 26.sp)
    }
}
