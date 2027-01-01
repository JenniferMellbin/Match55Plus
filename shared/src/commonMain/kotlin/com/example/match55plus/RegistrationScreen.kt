package com.example.match55plus

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import match55plus.shared.generated.resources.Res
import match55plus.shared.generated.resources.match55_logo
import kotlin.time.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Appens registreringsskärm
@Composable
fun RegistrationScreen(
    onBack: () -> Unit,
    backHandler: @Composable (Boolean, () -> Unit) -> Unit = { _, _ -> }
) {

    // Hämtar appens autentiseringstjänst
    val authService = LocalAuthService.current
    val birthDateStore = LocalBirthDateStore.current
    val termsStore = LocalTermsStore.current
    val coroutineScope = rememberCoroutineScope()

    // Dagens datum
    val today = Clock.System.todayIn(
        TimeZone.currentSystemDefault()
    )

    // Användarens registreringsuppgifter
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    val passwordState = remember { TextFieldState() }
    val password = passwordState.text.toString()
    val confirmPasswordState = remember { TextFieldState() }
    val confirmPassword = confirmPasswordState.text.toString()

    // Användarens födelsedatum
    var birthYear by remember { mutableStateOf<Int?>(null) }
    var birthMonth by remember { mutableStateOf<Int?>(null) }
    var birthDay by remember { mutableStateOf<Int?>(null) }

    // Inställningar för formuläret
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    val termsChoices = remember { TermsChoices() }
    var errorMessage by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf("") }

    // Registreringens status
    var isLoading by remember { mutableStateOf(false) }
    var registrationComplete by remember { mutableStateOf(false) }

    val formEnabled = !isLoading && !registrationComplete

    // Frågar först om något redan är ifyllt, så att det inte försvinner av misstag
    var confirmLeave by remember { mutableStateOf(false) }
    val hasInput = !registrationComplete && (
            firstName.isNotBlank() || lastName.isNotBlank() || email.isNotBlank() ||
                    password.isNotEmpty() || birthYear != null
            )

    // Går tillbaka till sidan innan
    fun leave() {
        if (isLoading) return
        if (hasInput) confirmLeave = true else onBack()
    }

    backHandler(true) { leave() }

    if (confirmLeave) {
        AlertDialog(
            onDismissRequest = { confirmLeave = false },
            containerColor = Bordeaux,
            title = { Text("Vill du lämna sidan?", color = RoseGold, fontFamily = FontFamily.Serif) },
            text = { Text("Det du har skrivit försvinner.", color = Cream, fontSize = 17.sp) },
            confirmButton = {
                TextButton(onClick = { confirmLeave = false }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Stanna kvar", color = RoseGold, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        confirmLeave = false
                        onBack()
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Lämna", color = RoseGold, fontSize = 17.sp) }
            }
        )
    }

    // Skapar ett giltigt födelsedatum
    val birthDate = createBirthDate(
        birthYear,
        birthMonth,
        birthDay
    )

    // Beräknar användarens ålder
    val age = birthDate?.let {
        calculateAge(it, today)
    }

    // Antal dagar i vald månad
    val daysInMonth = getDaysInMonth(
        birthYear,
        birthMonth
    )

    val months = listOf(
        "Januari",
        "Februari",
        "Mars",
        "April",
        "Maj",
        "Juni",
        "Juli",
        "Augusti",
        "September",
        "Oktober",
        "November",
        "December"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Burgundy,
                        Bordeaux,
                        Burgundy
                    )
                )
            )
            .safeContentPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(8.dp))

        // Tillbaka till föregående skärm
        TextButton(
            onClick = { leave() },
            enabled = !isLoading,
            modifier = Modifier.align(Alignment.Start)
        ) {
            Text(
                text = "‹ Tillbaka",
                color = RoseGold,
                fontSize = 17.sp
            )
        }

        // Appens logotyp
        Image(
            painter = painterResource(
                Res.drawable.match55_logo
            ),
            contentDescription = "Match55+",
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Skapa ditt konto",
            color = RoseGold,
            fontSize = 30.sp,
            lineHeight = 39.sp,
            fontFamily = FontFamily.Serif,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Din väg till nya relationer börjar här.",
            color = Cream,
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        HorizontalDivider(
            color = RoseGold.copy(alpha = 0.3f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Förnamn
        RegistrationField(
            value = firstName,
            onValueChange = { firstName = it },
            label = "Förnamn",
            enabled = formEnabled
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Efternamn
        RegistrationField(
            value = lastName,
            onValueChange = { lastName = it },
            label = "Efternamn",
            enabled = formEnabled
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Rubrik för födelsedatum
        Text(
            text = "Födelsedatum",
            color = RoseGold,
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Välj födelseår
        BirthDateDropdown(
            label = "År",
            selectedValue = birthYear?.toString(),
            options = (today.year downTo 1900).map {
                it.toString()
            },
            enabled = formEnabled,
            onSelected = {
                birthYear = it.toInt()
                birthDay = null
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Välj födelsemånad
        BirthDateDropdown(
            label = "Månad",
            selectedValue = birthMonth?.let {
                months[it - 1]
            },
            options = months,
            enabled = formEnabled && birthYear != null,
            onSelected = {
                birthMonth = months.indexOf(it) + 1
                birthDay = null
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Välj födelsedag
        BirthDateDropdown(
            label = "Dag",
            selectedValue = birthDay?.toString(),
            options = (1..daysInMonth).map {
                it.toString()
            },
            enabled = formEnabled &&
                    birthYear != null &&
                    birthMonth != null,
            onSelected = {
                birthDay = it.toInt()
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Du måste vara minst 55 år för att bli medlem.",
            color = DustyRose,
            fontSize = 15.sp,
            modifier = Modifier.fillMaxWidth()
        )

        // Visar resultatet av ålderskontrollen
        if (age != null) {

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = when {
                    birthDate > today ->
                        "Födelsedatumet kan inte ligga i framtiden."

                    age < 55 ->
                        "Du måste vara minst 55 år för att registrera dig."

                    else ->
                        "Din ålder: $age år"
                },
                color = if (age >= 55) {
                    Color(0xFFB8E6B8)
                } else {
                    Color(0xFFFFAAAA)
                },
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // E-postadress
        RegistrationField(
            value = email,
            onValueChange = { email = it },
            label = "E-postadress",
            keyboardType = KeyboardType.Email,
            enabled = formEnabled
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Lösenord
        RegistrationPasswordField(
            state = passwordState,
            label = "Lösenord",
            passwordVisible = passwordVisible,
            enabled = formEnabled,
            onTogglePassword = {
                passwordVisible = !passwordVisible
            }
        )

        Text(
            text = "Lösenordet ska innehålla minst 8 tecken.",
            color = DustyRose,
            fontSize = 15.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Bekräfta lösenord
        RegistrationPasswordField(
            state = confirmPasswordState,
            label = "Bekräfta lösenord",
            passwordVisible = confirmPasswordVisible,
            enabled = formEnabled,
            onTogglePassword = {
                confirmPasswordVisible =
                    !confirmPasswordVisible
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Godkännande av villkoren
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TermsCheckboxes(termsChoices, enabled = formEnabled)
        }

        // Visar felmeddelanden
        if (errorMessage.isNotEmpty()) {

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = errorMessage,
                color = Color(0xFFFFAAAA),
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
        }

        // Visar resultatet av registreringen
        if (successMessage.isNotEmpty()) {

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFB8E6B8)
                        .copy(alpha = 0.12f)
                )
            ) {

                Text(
                    text = successMessage,
                    color = Color(0xFFB8E6B8),
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Visar registreringsknappen tills kontot skapats
        if (!registrationComplete) {

            Button(
                onClick = {

                    if (!isLoading) {

                        successMessage = ""

                        val currentDate = Clock.System.todayIn(
                            TimeZone.currentSystemDefault()
                        )

                        // Kontrollerar formulärets uppgifter
                        errorMessage = when {

                            firstName.isBlank() ->
                                "Ange ditt förnamn."

                            lastName.isBlank() ->
                                "Ange ditt efternamn."

                            birthDate == null ->
                                "Välj ditt fullständiga födelsedatum."

                            birthDate > currentDate ->
                                "Födelsedatumet kan inte ligga i framtiden."

                            calculateAge(birthDate, currentDate) < 55 ->
                                "Du måste vara minst 55 år för att bli medlem."

                            !Regex("""[^\s@]+@[^\s@]+\.[^\s@]+""")
                                .matches(email.trim()) ->
                                "Ange en giltig e-postadress."

                            password.length < 8 ->
                                "Lösenordet måste innehålla minst 8 tecken."

                            password != confirmPassword ->
                                "Lösenorden matchar inte."

                            !termsChoices.allAccepted ->
                                "Kryssa i alla tre rutorna för att skapa kontot."

                            authService == null ->
                                "Registrering är inte tillgänglig på den här enheten ännu."

                            else -> ""
                        }

                        // Registrerar användaren i Firebase
                        if (
                            errorMessage.isEmpty() &&
                            authService != null
                        ) {

                            isLoading = true

                            coroutineScope.launch {

                                try {

                                    val result = authService.register(
                                        email = email.trim(),
                                        password = password
                                    )

                                    if (result.isSuccess) {

                                        registrationComplete = true

                                        // Rensar lösenorden från formuläret
                                        passwordState.clearText()
                                        confirmPasswordState.clearText()
                                        passwordVisible = false
                                        confirmPasswordVisible = false

                                        // Skickar verifieringsmejl
                                        val verificationResult =
                                            authService.sendEmailVerification()

                                        if (verificationResult.isSuccess) {

                                            successMessage =
                                                "Ditt konto har skapats!\n\n" +
                                                        "Vi har skickat ett verifieringsmejl till ${email.trim()}.\n\n" +
                                                        "Öppna mejlet och klicka på länken för att verifiera din e-postadress. " +
                                                        "Kontrollera även skräpposten."

                                        } else {

                                            successMessage =
                                                "Ditt konto har skapats."

                                            errorMessage =
                                                "Verifieringsmejlet kunde inte skickas. " +
                                                        "Du behöver inte skapa ett nytt konto."
                                        }

                                        // Sparar födelsedatumet privat på kontot.
                                        // Misslyckas det frågar appen igen efter inloggningen.
                                        val newUser = result.getOrNull()

                                        if (newUser != null && birthDate != null) {
                                            try {
                                                birthDateStore?.save(newUser.uid, birthDate)
                                            } catch (cancelled: CancellationException) {
                                                throw cancelled
                                            } catch (_: Exception) {
                                                // Kontot är skapat, så registreringen är ändå klar.
                                            }
                                        }

                                        // Sparar att villkoren är ikryssade.
                                        // Misslyckas det visas rutorna igen efter inloggningen.
                                        if (newUser != null) {
                                            try {
                                                termsStore?.accept(newUser.uid)
                                            } catch (cancelled: CancellationException) {
                                                throw cancelled
                                            } catch (_: Exception) {
                                                // Kontot är skapat, så registreringen är ändå klar.
                                            }
                                        }

                                        // Loggar ut användaren efter registreringen
                                        authService.logout()

                                    } else {

                                        errorMessage =
                                            getRegistrationError(
                                                result.exceptionOrNull()
                                            )
                                    }

                                } finally {

                                    isLoading = false
                                }
                            }
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoseGold,
                    contentColor = Burgundy,
                    disabledContainerColor =
                        RoseGold.copy(alpha = 0.6f),
                    disabledContentColor = Burgundy
                )
            ) {

                if (isLoading) {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.Center
                    ) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Burgundy,
                            strokeWidth = 2.dp
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = "Skapar konto...",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                } else {

                    Text(
                        text = "Skapa konto",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

        } else {

            // Tillbaka när registreringen är klar
            Button(
                onClick = { leave() },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoseGold,
                    contentColor = Burgundy
                )
            ) {

                Text(
                    text = "Tillbaka",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Tillbaka för befintliga användare
        if (!registrationComplete) {

            OutlinedButton(
                onClick = { leave() },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, RoseGold)
            ) {

                Text(
                    text = "Jag har redan ett konto",
                    color = RoseGold,
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

// Översätter vanliga registreringsfel till svenska
private fun getRegistrationError(
    exception: Throwable?
): String {

    val message = exception?.message
        ?.lowercase()
        .orEmpty()

    return when {

        "already in use" in message ||
                "already exists" in message ||
                "email_already_in_use" in message ->
            "Det gick inte att skapa kontot. Prova att logga in eller återställa ditt lösenord."

        "network" in message ||
                "timeout" in message ||
                "connection" in message ->
            "Kontrollera din internetanslutning och försök igen."

        "weak password" in message ||
                "weak_password" in message ||
                "password should" in message ->
            "Lösenordet är för svagt. Välj ett starkare lösenord."

        "invalid email" in message ||
                "invalid_email" in message ||
                "badly formatted" in message ->
            "Ange en giltig e-postadress."

        "too many" in message ||
                "too_many_requests" in message ->
            "För många försök. Vänta en stund och försök igen."

        "operation_not_allowed" in message ||
                "not enabled" in message ->
            "Registrering med e-post är inte tillgänglig just nu."

        else ->
            "Det gick inte att skapa kontot. Försök igen senare."
    }
}

// Rullgardinsmeny för födelsedatum
@Composable
fun BirthDateDropdown(
    label: String,
    selectedValue: String?,
    options: List<String>,
    enabled: Boolean = true,
    onSelected: (String) -> Unit
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {

        OutlinedButton(
            onClick = {
                expanded = true
            },
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(
                1.dp,
                if (enabled) {
                    DustyRose.copy(alpha = 0.6f)
                } else {
                    DustyRose.copy(alpha = 0.2f)
                }
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor =
                    Color.White.copy(alpha = 0.05f),
                contentColor = Cream,
                disabledContentColor =
                    DustyRose.copy(alpha = 0.4f)
            )
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = selectedValue ?: "Välj $label",
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "▼",
                    color = RoseGold,
                    fontSize = 15.sp
                )
            }
        }

        DropdownMenu(
            expanded = expanded && enabled,
            onDismissRequest = {
                expanded = false
            },
            modifier = Modifier
                .widthIn(min = 180.dp)
                .heightIn(max = 320.dp),
            containerColor = Bordeaux
        ) {

            options.forEach { option ->

                DropdownMenuItem(
                    text = {

                        Text(
                            text = option,
                            color = Cream,
                            fontSize = 17.sp
                        )
                    },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

// Skapar ett giltigt födelsedatum
fun createBirthDate(
    year: Int?,
    month: Int?,
    day: Int?
): LocalDate? {

    if (year == null || month == null || day == null) {
        return null
    }

    return runCatching {
        LocalDate(year, month, day)
    }.getOrNull()
}

// Beräknar användarens faktiska ålder
fun calculateAge(
    birthDate: LocalDate,
    today: LocalDate
): Int {

    var age = today.year - birthDate.year

    val birthdayHasNotOccurred =
        today.month < birthDate.month ||
                (
                        today.month == birthDate.month &&
                                today.day < birthDate.day
                        )

    if (birthdayHasNotOccurred) {
        age--
    }

    return age
}

// Beräknar antalet dagar i vald månad
fun getDaysInMonth(
    year: Int?,
    month: Int?
): Int {

    if (year == null || month == null) {
        return 31
    }

    return when (month) {

        4, 6, 9, 11 -> 30

        2 -> {

            // Kontrollerar om året är ett skottår
            val isLeapYear =
                year % 400 == 0 ||
                        (
                                year % 4 == 0 &&
                                        year % 100 != 0
                                )

            if (isLeapYear) 29 else 28
        }

        else -> 31
    }
}

// Gemensamma färger för formulärens inmatningsfält.
@Composable
private fun registrationFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Cream,
    unfocusedTextColor = Cream,
    disabledTextColor = Cream.copy(alpha = 0.7f),
    focusedBorderColor = RoseGold,
    unfocusedBorderColor =
        DustyRose.copy(alpha = 0.6f),
    disabledBorderColor =
        DustyRose.copy(alpha = 0.3f),
    focusedLabelColor = RoseGold,
    unfocusedLabelColor = DustyRose,
    disabledLabelColor =
        DustyRose.copy(alpha = 0.6f),
    focusedPlaceholderColor = DustyRose,
    unfocusedPlaceholderColor = DustyRose,
    cursorColor = RoseGold,
    focusedContainerColor =
        Color.White.copy(alpha = 0.05f),
    unfocusedContainerColor =
        Color.White.copy(alpha = 0.05f)
)

// Återanvändbart inmatningsfält
@Composable
fun RegistrationField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(text = label) },
        placeholder = { Text(text = placeholder) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = registrationFieldColors()
    )
}

// Lösenordsfält med Compose-komponenten för säker textinmatning.
@Composable
fun RegistrationPasswordField(
    state: TextFieldState,
    label: String,
    passwordVisible: Boolean,
    onTogglePassword: () -> Unit,
    enabled: Boolean = true
) {
    OutlinedSecureTextField(
        state = state,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(text = label) },
        shape = RoundedCornerShape(14.dp),
        textObfuscationMode = if (passwordVisible) {
            TextObfuscationMode.Visible
        } else {
            TextObfuscationMode.Hidden
        },
        trailingIcon = {
            TextButton(onClick = onTogglePassword, enabled = enabled) {
                Text(
                    text = if (passwordVisible) "Dölj" else "Visa",
                    color = RoseGold,
                    fontSize = 15.sp
                )
            }
        },
        colors = registrationFieldColors()
    )
}
