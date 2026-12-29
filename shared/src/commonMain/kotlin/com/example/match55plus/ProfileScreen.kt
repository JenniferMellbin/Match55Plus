package com.example.match55plus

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Första profilsteget. Utkastet är privat tills publicering har byggts.
@Composable
fun ProfileScreen(
    user: AuthUser,
    store: ProfileDraftStore?,
    photoContent: @Composable (String?, Boolean, (String?) -> Unit, (Boolean) -> Unit) -> Unit = { _, _, _, _ -> },
    onLogout: () -> Unit,
    onDiscover: () -> Unit = {},
    seekingContent: @Composable () -> Unit = {},
    safetyContent: @Composable () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    var draft by remember(user.uid) { mutableStateOf(ProfileDraft()) }
    var savedDraft by remember(user.uid) { mutableStateOf(ProfileDraft()) }
    var isLoading by remember(user.uid) { mutableStateOf(true) }
    var syncStatus by remember { mutableStateOf(ProfileSyncStatus.LocalOnly) }
    var photoBusy by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var loadFailed by remember { mutableStateOf(false) }
    var loadAttempt by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf("") }
    var preview by remember { mutableStateOf(false) }
    var confirmLogout by remember { mutableStateOf(false) }
    val enabled = !isLoading && !isSaving && !loadFailed && store != null

    LaunchedEffect(user.uid, store, loadAttempt) {
        isLoading = true
        loadFailed = false
        error = ""
        try {
            check(user.emailVerified)
            checkNotNull(store)
            val result = store.loadResult(user.uid)
            syncStatus = result.status
            val stored = result.draft ?: ProfileDraft()
            draft = stored
            savedDraft = stored
            preview = stored.validationError() == null
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            loadFailed = true
            error = "Det gick inte att läsa ditt profilutkast. Försök igen."
        } finally {
            isLoading = false
        }
    }

    // Uppdaterar formuläret och tar bort gamla felmeddelanden
    fun update(value: ProfileDraft) {
        draft = value
        error = ""
    }

    Column(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Burgundy, Bordeaux, Burgundy)))
            .safeContentPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Match55+", color = RoseGold, fontFamily = FontFamily.Serif, fontSize = 26.sp,
                modifier = Modifier.weight(1f))
            TextButton(
                enabled = !isSaving && !photoBusy,
                onClick = {
                    if (draft != savedDraft) confirmLogout = true else onLogout()
                }
            ) { Text("Logga ut", color = RoseGold) }
        }

        Text(
            if (preview) "Din profil" else "Skapa din profil",
            color = RoseGold, fontFamily = FontFamily.Serif, fontSize = 30.sp
        )
        Text(
            "Berätta lite om dig själv och vilka möten du längtar efter.",
            color = Cream, fontSize = 16.sp
        )
        HorizontalDivider(color = RoseGold.copy(alpha = 0.3f))

        // Kvinnor, män eller båda
        seekingContent()
        HorizontalDivider(color = RoseGold.copy(alpha = 0.3f))

        if (isLoading) {
            CircularProgressIndicator(color = RoseGold, modifier = Modifier.align(Alignment.CenterHorizontally))
            Text("Hämtar ditt utkast…", color = Cream)
        } else if (loadFailed) {
            Text(error, color = Color(0xFFFFAAAA))
            Button(onClick = { loadAttempt++ }) { Text("Försök igen") }
        } else if (preview) {
            // Endast användarens eget sparade utkast visas, utan kontaktknappar.
            Surface(
                color = Color.White.copy(alpha = 0.06f),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    photoContent(savedDraft.photoBase64, false, {}, {})
                    Text(savedDraft.displayName, color = Cream, fontFamily = FontFamily.Serif, fontSize = 28.sp)
                    if (savedDraft.city.isNotBlank()) Text(savedDraft.city, color = DustyRose)
                    Text("Söker: ${savedDraft.goal?.label.orEmpty()}", color = RoseGold, fontSize = 17.sp)
                    if (savedDraft.introduction.isNotBlank()) Text(savedDraft.introduction, color = Cream, fontSize = 16.sp)
                    if (savedDraft.interests.isNotBlank()) {
                        Text("Mina intressen", color = RoseGold, fontSize = 18.sp)
                        Text(savedDraft.interests, color = Cream, fontSize = 16.sp)
                    }
                }
            }
            Text(
                if (syncStatus == ProfileSyncStatus.CloudSaved)
                    "Profiltexten är sparad på ditt konto. Profilbilden finns bara på den här enheten. Profilen är privat."
                else
                    "Utkastet finns på den här enheten men är inte bekräftat sparat på ditt konto. Välj Redigera profil och spara igen för att försöka på nytt.",
                color = DustyRose
            )
            Button(
                onClick = { preview = false },
                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoseGold, contentColor = Burgundy)
            ) { Text("Redigera profil", fontSize = 17.sp) }
            OutlinedButton(
                onClick = onDiscover,
                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
            ) { Text("Upptäck profiler", color = RoseGold, fontSize = 17.sp) }
        } else {
            photoContent(draft.photoBase64, enabled, { update(draft.copy(photoBase64 = it)) }, { photoBusy = it })
            ProfileField("Profilnamn", draft.displayName, 50, enabled) { update(draft.copy(displayName = it)) }
            Text("Använd gärna ditt förnamn. Din e-postadress visas inte i profilen.", color = DustyRose, fontSize = 13.sp)
            ProfileField("Ort (valfritt)", draft.city, 80, enabled) { update(draft.copy(city = it)) }

            Text("Vad söker du?", color = RoseGold, fontSize = 20.sp)
            RelationshipGoal.entries.forEach { goal ->
                FilterChip(
                    selected = draft.goal == goal,
                    onClick = { update(draft.copy(goal = goal)) },
                    enabled = enabled,
                    label = { Text(goal.label, fontSize = 16.sp) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.White.copy(alpha = 0.05f),
                        labelColor = Cream,
                        selectedContainerColor = RoseGold,
                        selectedLabelColor = Burgundy
                    )
                )
            }
            ProfileField("Om mig (valfritt)", draft.introduction, 500, enabled, multiline = true) {
                update(draft.copy(introduction = it))
            }
            ProfileField("Intressen (valfritt)", draft.interests, 200, enabled, multiline = true) {
                update(draft.copy(interests = it))
            }
            Text("Till exempel promenader, matlagning, djur eller resor.", color = DustyRose, fontSize = 13.sp)
            Text(
                "Profiltexten sparas på ditt konto när du är ansluten. Bilden sparas bara på den här enheten och följer inte med om du byter telefon. Profilen är privat.",
                color = DustyRose
            )
            if (error.isNotEmpty()) Text(error, color = Color(0xFFFFAAAA))
            Button(
                enabled = enabled && !photoBusy,
                onClick = {
                    if (!enabled || photoBusy) return@Button
                    val profile = draft.normalized()
                    val validationError = profile.validationError()
                    if (validationError != null) {
                        error = validationError
                    } else {
                        isSaving = true
                        error = ""
                        scope.launch {
                            try {
                                val result = checkNotNull(store).saveResult(user.uid, profile)
                                syncStatus = result.status
                                draft = profile
                                savedDraft = profile
                                preview = true
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (_: Exception) {
                                error = "Utkastet kunde inte sparas. Dina uppgifter finns kvar här. Försök igen."
                            } finally {
                                isSaving = false
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoseGold, contentColor = Burgundy)
            ) { Text(if (isSaving) "Sparar…" else "Spara och förhandsgranska", fontSize = 17.sp) }
        }

        // Blockerade personer
        safetyContent()
    }

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            containerColor = Bordeaux,
            title = { Text("Logga ut?", color = RoseGold) },
            text = { Text("Dina osparade ändringar försvinner om du loggar ut nu.", color = Cream) },
            confirmButton = { TextButton(onClick = onLogout) { Text("Logga ut", color = RoseGold) } },
            dismissButton = {
                TextButton(onClick = { confirmLogout = false }) { Text("Stanna kvar", color = Cream) }
            }
        )
    }
}

// Textfält med rubrik och räknare för antal tecken
@Composable
private fun ProfileField(
    label: String,
    value: String,
    limit: Int,
    enabled: Boolean,
    multiline: Boolean = false,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = { if (it.length <= limit) onChange(it) },
        enabled = enabled,
        label = { Text(label) },
        supportingText = { Text("${value.length}/$limit", color = DustyRose) },
        singleLine = !multiline,
        minLines = if (multiline) 3 else 1,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Cream, unfocusedTextColor = Cream,
            focusedLabelColor = RoseGold, unfocusedLabelColor = DustyRose,
            focusedBorderColor = RoseGold, unfocusedBorderColor = DustyRose.copy(alpha = 0.6f),
            cursorColor = RoseGold,
            focusedContainerColor = Color.White.copy(alpha = 0.05f),
            unfocusedContainerColor = Color.White.copy(alpha = 0.05f)
        )
    )
}
