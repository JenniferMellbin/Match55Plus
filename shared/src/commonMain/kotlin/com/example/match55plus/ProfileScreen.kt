package com.example.match55plus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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

// Startsidan och sidorna under Min profil
enum class ProfilePage { Home, About, Search, Preview, Settings, DeleteAccount }

// Min profil. Texten sparas privat på kontot tills appen får riktiga medlemmar.
@Composable
internal fun ProfileScreen(
    user: AuthUser,
    store: ProfileDraftStore?,
    page: ProfilePage,
    onPageChange: (ProfilePage) -> Unit,
    search: SearchPreferences,
    onSearchChange: (SearchPreferences) -> Unit,
    safety: SafetyStore,
    onReset: () -> Unit,
    onLogout: () -> Unit,
    loginProvider: SocialProvider? = null,
    onDeleteAccount: suspend (password: String) -> DeleteResult = { DeleteResult.NotFinished },
    backHandler: @Composable (Boolean, () -> Unit) -> Unit = { _, _ -> },
    photoContent: @Composable (String?, Boolean, (String?) -> Unit, (Boolean) -> Unit) -> Unit = { _, _, _, _ -> }
) {
    val scope = rememberCoroutineScope()
    val birthDateStore = LocalBirthDateStore.current

    // draft är det som skrivs just nu och savedDraft det som är sparat
    var draft by remember(user.uid) { mutableStateOf(ProfileDraft()) }
    var savedDraft by remember(user.uid) { mutableStateOf(ProfileDraft()) }
    var age by remember(user.uid) { mutableStateOf<Int?>(null) }
    var syncStatus by remember { mutableStateOf(ProfileSyncStatus.LocalOnly) }
    var isLoading by remember(user.uid) { mutableStateOf(true) }
    var loadFailed by remember { mutableStateOf(false) }
    var loadAttempt by remember { mutableIntStateOf(0) }
    var photoBusy by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var confirmLeave by remember { mutableStateOf(false) }

    // Hämtar profiltexten och bilden
    LaunchedEffect(user.uid, store, loadAttempt) {
        isLoading = true
        loadFailed = false
        try {
            check(user.emailVerified)
            val result = checkNotNull(store).loadResult(user.uid)
            syncStatus = result.status
            savedDraft = result.draft ?: ProfileDraft()
            draft = savedDraft
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            loadFailed = true
        } finally {
            isLoading = false
        }
    }

    // Räknar ut åldern från födelsedatumet. Utan datum visas bara namnet.
    LaunchedEffect(user.uid, birthDateStore) {
        try {
            val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
            age = birthDateStore?.load(user.uid)?.let { calculateAge(it, today) }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            age = null
        }
    }

    // Uppdaterar formuläret och tar bort gamla felmeddelanden
    fun update(value: ProfileDraft) {
        draft = value
        error = ""
    }

    // Sparar Om mig och går tillbaka till startsidan
    fun save() {
        if (isSaving || photoBusy) return

        // Vad man söker väljs på en egen sida och följer med när profilen sparas
        val profile = draft.normalized().copy(goal = search.goal)
        val validationError = profile.validationError()
        if (validationError != null) {
            error = validationError
            return
        }
        isSaving = true
        error = ""
        scope.launch {
            try {
                syncStatus = checkNotNull(store).saveResult(user.uid, profile).status
                draft = profile
                savedDraft = profile
                onPageChange(ProfilePage.Home)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = "Det gick inte att spara. Dina uppgifter finns kvar här. Försök igen."
            } finally {
                isSaving = false
            }
        }
    }

    // Går tillbaka, men frågar först om något inte är sparat
    fun goBack() {
        when {
            isSaving || photoBusy -> Unit
            page == ProfilePage.About && draft != savedDraft -> confirmLeave = true
            page == ProfilePage.DeleteAccount -> onPageChange(ProfilePage.Settings)
            else -> onPageChange(ProfilePage.Home)
        }
    }

    backHandler(page != ProfilePage.Home) { goBack() }

    // Varje sida börjar högst upp
    key(page) {
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Burgundy)
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (page) {
                ProfilePage.Home -> ProfileHome(
                    profile = savedDraft,
                    age = age,
                    search = search,
                    isLoading = isLoading,
                    loadFailed = loadFailed,
                    notSynced = savedDraft.displayName.isNotBlank() && syncStatus == ProfileSyncStatus.LocalOnly,
                    onRetry = { loadAttempt++ },
                    onOpen = onPageChange
                )

                ProfilePage.About -> {
                    PageHeader("Om mig", onBack = { goBack() })

                    // Visas både här och vid knappen, så att det syns var man än är på sidan
                    ProfileError(error)
                    AboutFields(
                        draft = draft,
                        enabled = !isSaving,
                        photoContent = { photoContent(draft.photoBase64, !isSaving, { update(draft.copy(photoBase64 = it)) }, { photoBusy = it }) },
                        onChange = { update(it) }
                    )
                    ProfileError(error)
                    GoldButton(
                        if (isSaving) "Sparar…" else "Spara",
                        enabled = !isSaving && !photoBusy,
                        onClick = { save() }
                    )
                }

                ProfilePage.Search -> {
                    PageHeader("Vem jag söker", onBack = { goBack() })
                    SearchFields(search, onSearchChange)
                    ProfileNote(
                        "Valen sparas direkt. Andra ser om du söker kärlek eller vänskap, " +
                                "men inte vem du vill träffa eller åldern du valt."
                    )
                }

                ProfilePage.Preview -> {
                    PageHeader("Så ser andra dig", onBack = { goBack() })
                    ProfilePreview(savedDraft, age, search.goal)
                    OutlineButton("Ändra Om mig", onClick = { onPageChange(ProfilePage.About) })
                    Text(
                        "Din profil är privat och visas inte för någon ännu.",
                        color = DustyRose, fontSize = 15.sp, lineHeight = 21.sp
                    )
                }

                ProfilePage.Settings -> {
                    PageHeader("Inställningar", onBack = { goBack() })
                    BlockedPeopleRow(safety)
                    ResetExamplesRow(onReset)
                    OutlineButton("Logga ut", onClick = onLogout)
                    ProfileRow(
                        "Radera konto", "Tar bort din profil och allt vi har sparat om dig",
                        onClick = { onPageChange(ProfilePage.DeleteAccount) }
                    )
                }

                ProfilePage.DeleteAccount -> {
                    PageHeader("Radera konto", onBack = { goBack() }, backLabel = "Inställningar")
                    DeleteAccountContent(
                        provider = loginProvider,
                        onDelete = onDeleteAccount,
                        onBusy = { isSaving = it }
                    )
                }
            }
        }
    }

    if (confirmLeave) {
        AlertDialog(
            onDismissRequest = { confirmLeave = false },
            containerColor = Bordeaux,
            title = { Text("Vill du spara?", color = RoseGold, fontFamily = FontFamily.Serif) },
            text = { Text("Du har ändrat något som inte är sparat.", color = Cream, fontSize = 17.sp) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmLeave = false
                        save()
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Spara", color = RoseGold, fontSize = 17.sp) }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        confirmLeave = false
                        update(savedDraft)
                        onPageChange(ProfilePage.Home)
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Spara inte", color = RoseGold, fontSize = 17.sp) }
            }
        )
    }
}

// Startsidan med bild, namn och de tre valen
@Composable
private fun ProfileHome(
    profile: ProfileDraft,
    age: Int?,
    search: SearchPreferences,
    isLoading: Boolean,
    loadFailed: Boolean,
    notSynced: Boolean,
    onRetry: () -> Unit,
    onOpen: (ProfilePage) -> Unit
) {
    Text("Min profil", color = RoseGold, fontFamily = FontFamily.Serif, fontSize = 30.sp)

    if (isLoading) {
        Box(Modifier.fillMaxWidth().height(230.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = RoseGold)
        }
    } else if (loadFailed) {
        ProfileNote("Det gick inte att hämta din profil. Kontrollera anslutningen och försök igen.")
        GoldButton("Försök igen", onClick = onRetry)
    } else {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ProfileAvatar(profile.photoBase64, onEdit = { onOpen(ProfilePage.About) })
            Spacer(Modifier.height(8.dp))
            Text(
                nameAndAge(profile.displayName.ifBlank { "Ditt namn" }, age),
                color = Cream, fontFamily = FontFamily.Serif, fontSize = 27.sp, textAlign = TextAlign.Center
            )
            if (profile.city.isNotBlank()) Text(profile.city, color = DustyRose, fontSize = 16.sp)
        }
        ProfileProgressCard(profile, onOpen = { onOpen(ProfilePage.About) })
        ProfileRow(
            "Om mig", "Bild, namn, ort, presentation och intressen", profileIcon,
            onClick = { onOpen(ProfilePage.About) }
        )
    }

    ProfileRow("Vem jag söker", searchSummary(search), matchesIcon, onClick = { onOpen(ProfilePage.Search) })
    ProfileRow(
        "Inställningar", "Blockerade personer och utloggning", settingsIcon,
        onClick = { onOpen(ProfilePage.Settings) }
    )

    if (!isLoading && !loadFailed) {
        if (notSynced) {
            ProfileNote("Profilen är inte sparad på ditt konto än. Öppna Om mig och spara igen.")
        }
        if (profile.displayName.isBlank()) {
            GoldButton("Fyll i Om mig", onClick = { onOpen(ProfilePage.About) })
        } else {
            GoldButton("Så ser andra dig", onClick = { onOpen(ProfilePage.Preview) })
        }
    }
}

// Rund profilbild med en penna som öppnar Om mig
@Composable
private fun ProfileAvatar(photoBase64: String?, onEdit: () -> Unit) {
    val image = rememberProfileImage(photoBase64)
    Box(Modifier.size(132.dp)) {
        Box(
            Modifier.matchParentSize().clip(CircleShape).background(Bordeaux)
                .border(3.dp, RoseGold, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (image != null) {
                Image(image, "Din profilbild", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Icon(profileIcon, contentDescription = null, tint = DustyRose, modifier = Modifier.size(64.dp))
            }
        }
        Box(
            Modifier.align(Alignment.BottomEnd).size(48.dp).clip(CircleShape)
                .background(RoseGold).clickable(onClickLabel = "Ändra bild och text", onClick = onEdit),
            contentAlignment = Alignment.Center
        ) {
            Icon(editIcon, contentDescription = "Ändra Om mig", tint = Burgundy, modifier = Modifier.size(24.dp))
        }
    }
}

// Alla fält på sidan Om mig
@Composable
private fun AboutFields(
    draft: ProfileDraft,
    enabled: Boolean,
    photoContent: @Composable () -> Unit,
    onChange: (ProfileDraft) -> Unit
) {
    photoContent()
    ProfileField("Namn", draft.displayName, 50, enabled) { onChange(draft.copy(displayName = it)) }
    Text(
        "Använd gärna bara ditt förnamn. Din e-postadress visas inte.",
        color = DustyRose, fontSize = 15.sp, lineHeight = 21.sp
    )
    ProfileField("Ort (valfritt)", draft.city, 80, enabled) { onChange(draft.copy(city = it)) }
    ProfileField("Presentation (valfritt)", draft.introduction, 500, enabled, multiline = true) {
        onChange(draft.copy(introduction = it))
    }
    Text("Intressen, välj upp till fem", color = RoseGold, fontSize = 18.sp)
    InterestPicker(draft.interests, enabled) { onChange(draft.copy(interests = it)) }
}

// Profilen i samma stil som korten i Upptäck
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfilePreview(profile: ProfileDraft, age: Int?, goal: RelationshipGoal) {
    val image = rememberProfileImage(profile.photoBase64)
    Surface(color = Bordeaux, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
        Column {
            Box(
                Modifier.fillMaxWidth().aspectRatio(1f).background(Raspberry.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                if (image != null) {
                    Image(
                        image, "Din profilbild", Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop, alignment = Alignment.TopCenter
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(profileIcon, contentDescription = null, tint = DustyRose, modifier = Modifier.size(96.dp))
                        Text("Din bild visas här", color = DustyRose, fontSize = 16.sp)
                    }
                }
            }
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    nameAndAge(profile.displayName, age),
                    color = Cream, fontFamily = FontFamily.Serif, fontSize = 27.sp
                )
                if (profile.city.isNotBlank()) Text(profile.city, color = Cream, fontSize = 17.sp)
                Text("Söker ${goal.label.lowercase()}", color = RoseGold, fontSize = 17.sp)
                if (profile.introduction.isNotBlank()) {
                    Text(profile.introduction, color = Cream, fontSize = 17.sp, lineHeight = 25.sp)
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    parseInterests(profile.interests).forEach { InterestChip(it) }
                }
            }
        }
    }
}

// Namnet med åldern efter, om den är känd
private fun nameAndAge(name: String, age: Int?): String = if (age == null) name else "$name, $age"

// Tillbaka och rubrik högst upp på undersidorna
@Composable
private fun PageHeader(title: String, onBack: () -> Unit, backLabel: String = "Min profil") {
    Column {
        TextButton(
            onClick = onBack,
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Text("‹ $backLabel", color = RoseGold, fontSize = 17.sp)
        }
        Text(title, color = RoseGold, fontFamily = FontFamily.Serif, fontSize = 30.sp)
    }
}

// Felmeddelande. Utan text visas ingenting.
@Composable
private fun ProfileError(text: String) {
    if (text.isNotEmpty()) Text(text, color = Color(0xFFFFAAAA), fontSize = 16.sp, lineHeight = 23.sp)
}

// Ruta med en kort förklaring
@Composable
private fun ProfileNote(text: String) {
    Surface(color = Bordeaux, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Text(text, color = DustyRose, fontSize = 16.sp, lineHeight = 23.sp, modifier = Modifier.padding(16.dp))
    }
}

// Guldfärgad huvudknapp
@Composable
private fun GoldButton(text: String, enabled: Boolean = true, onClick: () -> Unit) {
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

// Knapp med ram för det som inte är huvudvalet
@Composable
private fun OutlineButton(text: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, RoseGold)
    ) {
        Text(text, color = RoseGold, fontSize = 18.sp)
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
