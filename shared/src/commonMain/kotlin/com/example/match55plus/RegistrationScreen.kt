package com.example.match55plus

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import match55plus.shared.generated.resources.Res
import match55plus.shared.generated.resources.match55_logo
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

// Appens registreringsskärm
@Composable
fun RegistrationScreen(onBack: () -> Unit) {

    // Dagens datum
    val today = Clock.System.todayIn(
        TimeZone.currentSystemDefault()
    )

    // Användarens registreringsuppgifter
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    // Användarens födelsedatum
    var birthYear by remember { mutableStateOf<Int?>(null) }
    var birthMonth by remember { mutableStateOf<Int?>(null) }
    var birthDay by remember { mutableStateOf<Int?>(null) }

    // Inställningar för formuläret
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var acceptedTerms by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf("") }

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

        // Tillbaka till inloggningsskärmen
        TextButton(
            onClick = onBack,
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
            painter = painterResource(Res.drawable.match55_logo),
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
            fontFamily = FontFamily.Serif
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
            label = "Förnamn"
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Efternamn
        RegistrationField(
            value = lastName,
            onValueChange = { lastName = it },
            label = "Efternamn"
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
            enabled = birthYear != null,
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
            enabled = birthYear != null &&
                    birthMonth != null,
            onSelected = {
                birthDay = it.toInt()
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Du måste vara minst 55 år för att bli medlem.",
            color = DustyRose,
            fontSize = 13.sp,
            modifier = Modifier.fillMaxWidth()
        )

        // Visar resultatet av ålderskontrollen
        if (age != null) {

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = when {
                    birthDate != null && birthDate > today ->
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
                fontSize = 14.sp,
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
            keyboardType = KeyboardType.Email
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Lösenord
        RegistrationField(
            value = password,
            onValueChange = { password = it },
            label = "Lösenord",
            keyboardType = KeyboardType.Password,
            isPassword = true,
            passwordVisible = passwordVisible,
            onTogglePassword = {
                passwordVisible = !passwordVisible
            }
        )

        Text(
            text = "Lösenordet ska innehålla minst 8 tecken.",
            color = DustyRose,
            fontSize = 13.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Bekräfta lösenord
        RegistrationField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = "Bekräfta lösenord",
            keyboardType = KeyboardType.Password,
            isPassword = true,
            passwordVisible = confirmPasswordVisible,
            onTogglePassword = {
                confirmPasswordVisible =
                    !confirmPasswordVisible
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Godkännande av användarvillkor
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = acceptedTerms,
                onCheckedChange = {
                    acceptedTerms = it
                },
                colors = CheckboxDefaults.colors(
                    checkedColor = RoseGold,
                    uncheckedColor = RoseGold,
                    checkmarkColor = Burgundy
                )
            )

            Text(
                text = "Jag godkänner användarvillkoren och integritetspolicyn.",
                color = Cream,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }

        // Visar felmeddelanden
        if (errorMessage.isNotEmpty()) {

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = errorMessage,
                color = Color(0xFFFFAAAA),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        }

        // Visar godkänt formulär
        if (successMessage.isNotEmpty()) {

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = successMessage,
                color = Color(0xFFB8E6B8),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Kontrollerar registreringsuppgifterna
        Button(
            onClick = {

                successMessage = ""

                val currentDate = Clock.System.todayIn(
                    TimeZone.currentSystemDefault()
                )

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

                    !acceptedTerms ->
                        "Du måste godkänna användarvillkoren."

                    else -> ""
                }

                if (errorMessage.isEmpty()) {
                    successMessage =
                        "Dina uppgifter är godkända. Registreringen är ännu inte aktiverad."
                }
            },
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
                text = "Skapa konto",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Tillbaka för befintliga användare
        OutlinedButton(
            onClick = onBack,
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

        Spacer(modifier = Modifier.height(32.dp))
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
                containerColor = Color.White.copy(alpha = 0.05f),
                contentColor = Cream,
                disabledContentColor = DustyRose.copy(alpha = 0.4f)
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
                    fontSize = 14.sp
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
        today.monthNumber < birthDate.monthNumber ||
                (
                        today.monthNumber == birthDate.monthNumber &&
                                today.dayOfMonth < birthDate.dayOfMonth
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

// Återanvändbart inmatningsfält
@Composable
fun RegistrationField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: () -> Unit = {}
) {

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = {
            Text(text = label)
        },
        placeholder = {
            Text(text = placeholder)
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),
        visualTransformation =
            if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
        trailingIcon = {

            if (isPassword) {

                TextButton(
                    onClick = onTogglePassword
                ) {
                    Text(
                        text = if (passwordVisible) {
                            "Dölj"
                        } else {
                            "Visa"
                        },
                        color = RoseGold,
                        fontSize = 13.sp
                    )
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Cream,
            unfocusedTextColor = Cream,
            focusedBorderColor = RoseGold,
            unfocusedBorderColor = DustyRose.copy(alpha = 0.6f),
            focusedLabelColor = RoseGold,
            unfocusedLabelColor = DustyRose,
            focusedPlaceholderColor = DustyRose,
            unfocusedPlaceholderColor = DustyRose,
            cursorColor = RoseGold,
            focusedContainerColor = Color.White.copy(alpha = 0.05f),
            unfocusedContainerColor = Color.White.copy(alpha = 0.05f)
        )
    )
}