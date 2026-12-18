package com.example.match55plus

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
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

// Inloggningsskärm för befintliga användare
@Composable
fun EmailLoginScreen(
    onBack: () -> Unit,
    onRegisterClick: () -> Unit
) {

    // Användarens inloggningsuppgifter
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Inställningar för formuläret
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var infoMessage by remember { mutableStateOf("") }

    // Återställning av lösenord
    var showResetDialog by remember { mutableStateOf(false) }
    var resetEmail by remember { mutableStateOf("") }
    var resetError by remember { mutableStateOf("") }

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

        // Tillbaka till startskärmen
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
                .height(200.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Välkommen tillbaka",
            color = RoseGold,
            fontSize = 30.sp,
            fontFamily = FontFamily.Serif,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Logga in på ditt konto",
            color = Cream,
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        HorizontalDivider(
            color = RoseGold.copy(alpha = 0.3f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // E-postadress
        RegistrationField(
            value = email,
            onValueChange = {
                email = it
                errorMessage = ""
                infoMessage = ""
            },
            label = "E-postadress",
            keyboardType = KeyboardType.Email
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Lösenord
        RegistrationField(
            value = password,
            onValueChange = {
                password = it
                errorMessage = ""
                infoMessage = ""
            },
            label = "Lösenord",
            keyboardType = KeyboardType.Password,
            isPassword = true,
            passwordVisible = passwordVisible,
            onTogglePassword = {
                passwordVisible = !passwordVisible
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Öppnar dialogen för glömt lösenord
        TextButton(
            onClick = {
                resetEmail = email
                resetError = ""
                showResetDialog = true
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(
                text = "Glömt lösenord?",
                color = RoseGold,
                fontSize = 15.sp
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

        // Visar information
        if (infoMessage.isNotEmpty()) {

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = infoMessage,
                color = DustyRose,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Kontrollerar inloggningsuppgifterna
        Button(
            onClick = {

                infoMessage = ""

                errorMessage = when {

                    email.isBlank() ->
                        "Ange din e-postadress."

                    !Regex("""[^\s@]+@[^\s@]+\.[^\s@]+""")
                        .matches(email.trim()) ->
                        "Ange en giltig e-postadress."

                    password.isBlank() ->
                        "Ange ditt lösenord."

                    else -> ""
                }

                if (errorMessage.isEmpty()) {
                    infoMessage =
                        "Inloggningen är ännu inte aktiverad."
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
                text = "Logga in",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Avdelare
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = RoseGold.copy(alpha = 0.4f)
            )

            Text(
                text = "Ny här?",
                color = RoseGold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = RoseGold.copy(alpha = 0.4f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Öppnar registreringsskärmen
        OutlinedButton(
            onClick = onRegisterClick,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, RoseGold)
        ) {
            Text(
                text = "Skapa ett konto",
                color = RoseGold,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "En mötesplats för dig som är 55+",
            color = RoseGold,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Dialog för återställning av lösenord
    if (showResetDialog) {

        AlertDialog(
            onDismissRequest = {
                showResetDialog = false
            },
            containerColor = Bordeaux,
            title = {
                Text(
                    text = "Glömt lösenord?",
                    color = RoseGold,
                    fontSize = 24.sp,
                    fontFamily = FontFamily.Serif
                )
            },
            text = {

                Column {

                    Text(
                        text = "Ange e-postadressen som är kopplad till ditt konto.",
                        color = Cream,
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    RegistrationField(
                        value = resetEmail,
                        onValueChange = {
                            resetEmail = it
                            resetError = ""
                        },
                        label = "E-postadress",
                        keyboardType = KeyboardType.Email
                    )

                    if (resetError.isNotEmpty()) {

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = resetError,
                            color = Color(0xFFFFAAAA),
                            fontSize = 13.sp
                        )
                    }
                }
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        if (
                            !Regex("""[^\s@]+@[^\s@]+\.[^\s@]+""")
                                .matches(resetEmail.trim())
                        ) {

                            resetError =
                                "Ange en giltig e-postadress."

                        } else {

                            showResetDialog = false
                            errorMessage = ""

                            infoMessage =
                                "Återställning av lösenord är ännu inte aktiverad."
                        }
                    }
                ) {
                    Text(
                        text = "Skicka länk",
                        color = RoseGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        showResetDialog = false
                    }
                ) {
                    Text(
                        text = "Avbryt",
                        color = Cream
                    )
                }
            }
        )
    }
}