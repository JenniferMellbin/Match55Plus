package com.example.match55plus

import androidx.compose.foundation.text.input.clearText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import androidx.compose.foundation.text.input.TextFieldState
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
    onRegisterClick: () -> Unit,
    onLoginSuccess: (AuthUser) -> Unit,
    onTestLogin: () -> Unit = {},
    backHandler: @Composable (Boolean, () -> Unit) -> Unit = { _, _ -> }
) {

    val authService = LocalAuthService.current
    val testLogin = LocalAppFeatures.current.testLogin
    val coroutineScope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var loggedInUser by remember { mutableStateOf<AuthUser?>(null) }
    val formEnabled = !isLoading && loggedInUser == null

    // Telefonens tillbakaknapp gör samma sak som Tillbaka
    backHandler(true) { if (!isLoading) onBack() }

    // Användarens inloggningsuppgifter
    var email by remember { mutableStateOf("") }
    val passwordState = remember { TextFieldState() }
    val password = passwordState.text.toString()

    // Inställningar för formuläret
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var infoMessage by remember { mutableStateOf("") }

    var canResend by remember { mutableStateOf(false) }
    LaunchedEffect(password, email) {
        canResend = false
        if (loggedInUser == null) {
            errorMessage = ""
            infoMessage = ""
        }
    }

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
            lineHeight = 39.sp,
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
            keyboardType = KeyboardType.Email,
            enabled = formEnabled
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Lösenord
        RegistrationPasswordField(
            state = passwordState,
            enabled = formEnabled,
            label = "Lösenord",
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
            enabled = formEnabled,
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
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
        }

        if (canResend && authService != null) {
            TextButton(
                enabled = !isLoading,
                onClick = {
                    isLoading = true
                    coroutineScope.launch {
                        try {
                            resendVerification(authService, email, password)
                            canResend = false
                            errorMessage = ""
                            infoMessage = "Kontrollera din inkorg och skräppost. Logga in när adressen är verifierad."
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            errorMessage = "Kunde inte skicka verifieringsmejlet. Vänta en stund och försök igen."
                        } finally {
                            isLoading = false
                        }
                    }
                }
            ) { Text("Skicka nytt verifieringsmejl", color = RoseGold, fontSize = 16.sp, lineHeight = 23.sp) }
        }

        // Visar information
        if (infoMessage.isNotEmpty()) {

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = infoMessage,
                color = DustyRose,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Loggar in och hämtar aktuell verifieringsstatus från Firebase.
        Button(
            onClick = loginClick@{
                if (isLoading) return@loginClick
                if (loggedInUser != null) {
                    authService?.logout()
                    loggedInUser = null
                    errorMessage = ""
                    infoMessage = "Du har loggat ut."
                    return@loginClick
                }

                infoMessage = ""

                // Testanvändaren kommer direkt till testläget, utan Firebase
                if (testLogin && isTestLogin(email, password)) {
                    onTestLogin()
                    return@loginClick
                }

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
                    if (authService == null) {
                        errorMessage = "Inloggning är inte tillgänglig på den här plattformen ännu."
                    } else {
                        isLoading = true
                        coroutineScope.launch {
                            try {
                                loggedInUser = loginWithVerifiedEmail(
                                    authService,
                                    email.trim(),
                                    passwordState.text.toString()
                                )
                                passwordState.clearText()
                                passwordVisible = false
                                onLoginSuccess(requireNotNull(loggedInUser))
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (_: EmailNotVerifiedException) {
                                canResend = true
                                errorMessage = "Din e-postadress är inte verifierad ännu. " +
                                    "Klicka på länken i mejlet och tryck sedan på Logga in igen."
                            } catch (_: Exception) {
                                errorMessage = "Det gick inte att logga in eller kontrollera verifieringen. " +
                                    "Kontrollera e-postadress, lösenord och internetanslutning och försök igen."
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
                contentColor = Burgundy
            )
        ) {
            Text(
                text = when {
                    isLoading -> "Kontrollerar…"
                    loggedInUser != null -> "Logga ut"
                    else -> "Logga in"
                },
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
            enabled = formEnabled,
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
            fontSize = 15.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Dialog för återställning av lösenord
    if (showResetDialog) {

        AlertDialog(
            onDismissRequest = {
                if (!isLoading) showResetDialog = false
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

                Column(Modifier.verticalScroll(rememberScrollState())) {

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
                        keyboardType = KeyboardType.Email,
                        enabled = !isLoading
                    )

                    if (resetError.isNotEmpty()) {

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = resetError,
                            color = Color(0xFFFFAAAA),
                            fontSize = 15.sp
                        )
                    }
                }
            },
            confirmButton = {

                TextButton(
                    enabled = !isLoading,
                    onClick = {
                        if (isLoading) return@TextButton
                        resetError = ""
                        isLoading = true
                        coroutineScope.launch {
                            try {
                                requestResetLink(authService, resetEmail)
                                showResetDialog = false
                                errorMessage = ""
                                infoMessage = "Om adressen hör till ett konto får du en länk för att byta lösenord. Kontrollera även skräpposten."
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (_: InvalidResetAddress) {
                                resetError = "Ange en giltig e-postadress."
                            } catch (_: Exception) {
                                resetError = "Kunde inte skicka länken. Kontrollera anslutningen och försök igen om en stund."
                            } finally {
                                isLoading = false
                            }
                        }
                    }
                ) {
                    Text(
                        text = if (isLoading) "Skickar…" else "Skicka länk",
                        color = RoseGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {

                TextButton(
                    enabled = !isLoading,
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

// Lösenordet stämmer, men e-postadressen är inte bekräftad än
internal class EmailNotVerifiedException : Exception()

// En misslyckad kontroll får aldrig lämna en godkänd inloggning i appen.
internal suspend fun loginWithVerifiedEmail(
    authService: AuthService,
    email: String,
    password: String
): AuthUser {
    var verified = false
    try {
        val signedInUser = authService.login(email, password).getOrThrow()
        // Länken öppnas utanför appen, därför hämtas statusen på nytt.
        val user = authService.reloadUser().getOrThrow()
        check(user.uid == signedInUser.uid) { "Kontot ändrades under inloggningen." }
        if (!user.emailVerified) throw EmailNotVerifiedException()
        verified = true
        return user
    } finally {
        if (!verified) authService.logout()
    }
}

// Texten är inte en riktig e-postadress
internal class InvalidResetAddress : Exception()

// Kontrollerar adressen och skickar ett mejl för att byta lösenord
internal suspend fun requestResetLink(auth: AuthService?, address: String) {
    val email = address.trim()
    if (!Regex("""[^\s@]+@[^\s@]+\.[^\s@]+""").matches(email)) throw InvalidResetAddress()
    checkNotNull(auth).resetPassword(email).getOrThrow()
}

// En ny länk får bara skickas efter inloggning på det egna, ännu overifierade kontot.
internal suspend fun resendVerification(auth: AuthService, email: String, password: String) {
    try {
        val user = auth.login(email.trim(), password).getOrThrow()
        if (!user.emailVerified) auth.sendEmailVerification().getOrThrow()
    } finally {
        auth.logout()
    }
}
