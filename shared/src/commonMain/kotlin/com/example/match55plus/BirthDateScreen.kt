package com.example.match55plus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.time.Clock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

private val birthMonths = listOf(
    "Januari", "Februari", "Mars", "April", "Maj", "Juni",
    "Juli", "Augusti", "September", "Oktober", "November", "December"
)

// Skärmens olika lägen
private enum class BirthDateStep { Loading, LoadFailed, Form, TooYoung }

// Visas efter inloggning tills vi vet att användaren har fyllt 55 år
@Composable
fun BirthDateScreen(
    user: AuthUser,
    store: BirthDateStore?,
    onConfirmed: () -> Unit,
    onLogout: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())

    var step by remember { mutableStateOf(BirthDateStep.Loading) }
    var loadAttempt by remember { mutableIntStateOf(0) }
    var year by remember { mutableStateOf<Int?>(null) }
    var month by remember { mutableStateOf<Int?>(null) }
    var day by remember { mutableStateOf<Int?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    val birthDate = createBirthDate(year, month, day)

    // Kontrollerar om datumet redan finns på kontot
    LaunchedEffect(store, loadAttempt) {
        step = BirthDateStep.Loading
        try {
            val saved = checkNotNull(store).load(user.uid)
            when {
                saved == null -> step = BirthDateStep.Form
                isOldEnough(saved, today) -> onConfirmed()
                else -> step = BirthDateStep.TooYoung
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            step = BirthDateStep.LoadFailed
        }
    }

    // Kontrollerar datumet och sparar det om användaren har fyllt 55 år
    fun submit() {
        if (isSaving) return

        if (birthDate == null) {
            error = "Välj år, månad och dag."
            return
        }
        if (birthDate > today) {
            error = "Födelsedatumet kan inte ligga i framtiden."
            return
        }
        if (!isOldEnough(birthDate, today)) {
            // Datumet sparas inte för den som är för ung
            step = BirthDateStep.TooYoung
            return
        }

        isSaving = true
        error = ""
        scope.launch {
            try {
                checkNotNull(store).save(user.uid, birthDate)
                onConfirmed()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = "Datumet kunde inte sparas. Kontrollera anslutningen och försök igen."
            } finally {
                isSaving = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Burgundy, Bordeaux, Burgundy)))
            .safeContentPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Match55+", color = RoseGold, fontFamily = FontFamily.Serif, fontSize = 24.sp)

        when (step) {
            BirthDateStep.Loading -> {
                Spacer(Modifier.height(80.dp))
                CircularProgressIndicator(color = RoseGold)
            }

            BirthDateStep.LoadFailed -> {
                Spacer(Modifier.height(48.dp))
                BirthDateMessage(
                    title = "Något gick fel",
                    text = "Vi kunde inte hämta dina uppgifter. Kontrollera anslutningen och försök igen."
                )
                BirthDatePrimaryButton("Försök igen") { loadAttempt++ }
                BirthDateSecondaryButton("Logga ut", onClick = onLogout)
            }

            BirthDateStep.TooYoung -> {
                Spacer(Modifier.height(48.dp))
                Text("♥", color = RoseGold, fontSize = 32.sp)
                BirthDateMessage(
                    title = "Tack för ditt intresse",
                    text = "Match55+ är till för dig som har fyllt 55 år. Du är varmt välkommen tillbaka då."
                )
                BirthDateSecondaryButton("Jag valde fel datum") {
                    step = BirthDateStep.Form
                }
                BirthDatePrimaryButton("Logga ut", onClick = onLogout)
            }

            BirthDateStep.Form -> {
                BirthDateMessage(
                    title = "När är du född?",
                    text = "Match55+ är för dig som har fyllt 55 år."
                )

                BirthDateDropdown(
                    label = "år",
                    selectedValue = year?.toString(),
                    options = (today.year downTo 1900).map { it.toString() },
                    enabled = !isSaving,
                    onSelected = {
                        year = it.toInt()
                        day = null
                        error = ""
                    }
                )
                BirthDateDropdown(
                    label = "månad",
                    selectedValue = month?.let { birthMonths[it - 1] },
                    options = birthMonths,
                    enabled = !isSaving && year != null,
                    onSelected = {
                        month = birthMonths.indexOf(it) + 1
                        day = null
                        error = ""
                    }
                )
                BirthDateDropdown(
                    label = "dag",
                    selectedValue = day?.toString(),
                    options = (1..getDaysInMonth(year, month)).map { it.toString() },
                    enabled = !isSaving && year != null && month != null,
                    onSelected = {
                        day = it.toInt()
                        error = ""
                    }
                )

                Text(
                    "Ditt födelsedatum är privat och visas inte för andra. " +
                            "Kontrollera att det stämmer, det går inte att ändra i appen efteråt.",
                    color = DustyRose,
                    fontSize = 15.sp,
                    lineHeight = 22.sp
                )

                if (error.isNotEmpty()) {
                    Text(
                        error,
                        color = Color(0xFFFFAAAA),
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )
                }

                BirthDatePrimaryButton(
                    text = if (isSaving) "Sparar…" else "Fortsätt",
                    enabled = !isSaving,
                    onClick = { submit() }
                )
                TextButton(
                    onClick = onLogout,
                    enabled = !isSaving,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Logga ut", color = RoseGold, fontSize = 16.sp)
                }
            }
        }
    }
}

// Rubrik och text högst upp på skärmen
@Composable
internal fun BirthDateMessage(title: String, text: String) {
    Text(
        title,
        color = RoseGold,
        fontFamily = FontFamily.Serif,
        fontSize = 30.sp,
        lineHeight = 38.sp,
        textAlign = TextAlign.Center
    )
    Text(
        text,
        color = Cream,
        fontSize = 17.sp,
        lineHeight = 26.sp,
        textAlign = TextAlign.Center
    )
}

// Guldfärgad huvudknapp
@Composable
internal fun BirthDatePrimaryButton(
    text: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = RoseGold,
            contentColor = Burgundy,
            disabledContainerColor = RoseGold.copy(alpha = 0.6f),
            disabledContentColor = Burgundy
        )
    ) {
        Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

// Knapp med ram för det andra valet
@Composable
internal fun BirthDateSecondaryButton(text: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, RoseGold)
    ) {
        Text(text, color = RoseGold, fontSize = 17.sp)
    }
}
