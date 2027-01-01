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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Startsidan och sidorna under Min profil
enum class ProfilePage { Home, About, Search, Visibility, Preview, Settings, MyData, Feedback, Admin, Review, Suspensions, FeedbackList, Reports, DeleteAccount }

private val adminPages = setOf(ProfilePage.Review, ProfilePage.Reports, ProfilePage.Suspensions, ProfilePage.FeedbackList)

// Sidorna som öppnas från Inställningar
private val settingsPages = setOf(
    ProfilePage.MyData, ProfilePage.Feedback, ProfilePage.Admin,
    ProfilePage.DeleteAccount
)

// Min profil. Det som sparas här visas för andra först när medlemmen har sagt ja under Synlig för andra.
@Composable
internal fun ProfileScreen(
    userId: String,
    own: OwnProfile,
    members: MemberStore,
    admin: AdminService?,
    loadMember: suspend (String) -> Person?,
    page: ProfilePage,
    onPageChange: (ProfilePage) -> Unit,
    search: SearchPreferences,
    onSearchChange: (SearchPreferences) -> Unit,
    blocked: List<BlockedPerson>,
    onUnblock: (BlockedPerson) -> Unit,
    onReset: () -> Unit,
    onLogout: () -> Unit,
    loginProvider: SocialProvider? = null,
    onDeleteAccount: suspend (password: String) -> DeleteResult = { DeleteResult.NotFinished },
    backHandler: @Composable (Boolean, () -> Unit) -> Unit = { _, _ -> },
    photoPicker: PhotoPicker? = null,
    loadMyData: (suspend () -> DataExport)? = null,
    fileSaver: FileSaver? = null,
    notices: Notices? = null,
    onShowGuide: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()

    // draft är det som skrivs just nu och savedDraft det som är sparat
    val savedDraft = own.saved
    var draft by remember(savedDraft) { mutableStateOf(savedDraft) }
    var photoBusy by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var confirmLeave by remember { mutableStateOf(false) }

    // Det andra medlemmar får se
    val publicProfile = if (own.photoMissing) {
        members.status.published
    } else {
        savedDraft.publicProfile(userId, own.age, search.goal)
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
                own.save(profile)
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
            page in adminPages -> onPageChange(ProfilePage.Admin)
            page in settingsPages -> onPageChange(ProfilePage.Settings)
            else -> onPageChange(ProfilePage.Home)
        }
    }

    backHandler(page != ProfilePage.Home) { goBack() }

    val showLegalText = LocalShowLegalText.current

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
                    age = own.age,
                    search = search,
                    visibility = members.status,
                    isLoading = own.isLoading,
                    loadFailed = own.loadFailed,
                    notSynced = savedDraft.displayName.isNotBlank() && own.onlyOnPhone,
                    onRetry = { scope.launch { own.load() } },
                    onOpen = onPageChange
                )

                ProfilePage.About -> {
                    PageHeader("Om mig", onBack = { goBack() })

                    // Visas både här och vid knappen, så att det syns var man än är på sidan
                    ProfileError(error)
                    AboutFields(
                        draft = draft,
                        enabled = !isSaving,
                        photoPicker = photoPicker,
                        onPhotoBusy = { photoBusy = it },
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
                    SearchFields(search, onSearchChange, own.home)
                    ProfileNote(
                        "Valen sparas direkt. Andra ser om du söker kärlek eller vänskap, " +
                                "men inte vem du vill träffa, åldern eller avståndet du valt."
                    )
                }

                ProfilePage.Preview -> {
                    PageHeader("Så ser andra dig", onBack = { goBack() })
                    ProfilePreview(savedDraft, own.age, search.goal)
                    OutlineButton("Ändra Om mig", onClick = { onPageChange(ProfilePage.About) })
                    ProfileRow(
                        "Synlig för andra", visibilitySummary(members.status),
                        onClick = { onPageChange(ProfilePage.Visibility) }
                    )
                }

                ProfilePage.Visibility -> {
                    PageHeader("Synlig för andra", onBack = { goBack() })
                    VisibilityContent(
                        members = members,
                        profile = publicProfile,
                        photos = savedDraft.photos,
                        onEditProfile = { onPageChange(ProfilePage.About) },
                        onBusy = { isSaving = it }
                    )
                }

                ProfilePage.Settings -> {
                    PageHeader("Inställningar", onBack = { goBack() })
                    if (admin != null && members.status.admin) {
                        ProfileRow("Adminpanel", "Statistik, nya profiler och anmälningar") {
                            onPageChange(ProfilePage.Admin)
                        }
                    }
                    if (notices != null) NoticeRow(notices)
                    LoginLocationRow()
                    BlockedPeopleRow(blocked, onUnblock)
                    ProfileRow("Hjälp att komma igång", "Gå igenom din profil steg för steg", onClick = onShowGuide)
                    ProfileRow("Trygghet", "Råd när du träffar nya människor") { showLegalText(LegalText.Safety) }
                    ProfileRow(
                        "Berätta vad du tycker", "Hjälp oss att göra appen bättre",
                        onClick = { onPageChange(ProfilePage.Feedback) }
                    )
                    if (LocalAppFeatures.current.examples) ResetExamplesRow(onReset)
                    ProfileRow(
                        "Mina uppgifter", "Hämta en kopia, rätta eller ta bort",
                        onClick = { onPageChange(ProfilePage.MyData) }
                    )
                    LegalLink("Användarvillkor") { showLegalText(LegalText.Terms) }
                    LegalLink("Integritetspolicy") { showLegalText(LegalText.Privacy) }
                    ProfileRow(
                        "Radera konto", "Tar bort din profil och allt vi har sparat om dig",
                        onClick = { onPageChange(ProfilePage.DeleteAccount) }
                    )

                    // Ligger alltid längst ner, så att den är lätt att hitta
                    OutlineButton("Logga ut", onClick = onLogout)
                }

                ProfilePage.MyData -> {
                    PageHeader("Mina uppgifter", onBack = { goBack() }, backLabel = "Inställningar")
                    MyDataContent(loadMyData, fileSaver, onOpen = onPageChange, onBusy = { isSaving = it })
                }

                ProfilePage.Feedback -> {
                    PageHeader("Berätta vad du tycker", onBack = { goBack() }, backLabel = "Inställningar")
                    FeedbackContent(onSend = { members.sendFeedback(it) })
                }

                ProfilePage.Admin -> {
                    PageHeader("Adminpanel", onBack = { goBack() }, backLabel = "Inställningar")
                    if (admin != null && members.status.admin) AdminPanel(admin, onPageChange)
                }

                ProfilePage.Suspensions -> {
                    PageHeader("Avstängningar", onBack = { goBack() }, backLabel = "Adminpanel")
                    if (admin != null && members.status.admin) ReportsContent(admin, loadMember, suspensions = true)
                }

                ProfilePage.Review -> {
                    PageHeader("Nya profiler", onBack = { goBack() }, backLabel = "Adminpanel")
                    if (admin != null && members.status.admin) ReviewContent(admin)
                }

                ProfilePage.FeedbackList -> {
                    PageHeader("Synpunkter", onBack = { goBack() }, backLabel = "Adminpanel")
                    if (admin != null && members.status.admin) FeedbackList(admin)
                }

                ProfilePage.Reports -> {
                    PageHeader("Anmälningar", onBack = { goBack() }, backLabel = "Adminpanel")
                    if (admin != null && members.status.admin) ReportsContent(admin, loadMember)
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

// Startsidan med bild, namn och valen
@Composable
private fun ProfileHome(
    profile: ProfileDraft,
    age: Int?,
    search: SearchPreferences,
    visibility: MemberStatus,
    isLoading: Boolean,
    loadFailed: Boolean,
    notSynced: Boolean,
    onRetry: () -> Unit,
    onOpen: (ProfilePage) -> Unit
) {
    Text(if (isLoading || loadFailed || profile.displayName.isBlank()) "Min profil" else welcomeText(profile.displayName),
        color = RoseGold, fontFamily = FontFamily.Serif, fontSize = 30.sp, lineHeight = 38.sp)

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
            ProfileAvatar(profile.photos.firstOrNull(), onEdit = { onOpen(ProfilePage.About) })
            Spacer(Modifier.height(8.dp))
            Text(
                nameAndAge(profile.displayName.ifBlank { "Ditt namn" }, age),
                color = Cream, fontFamily = FontFamily.Serif, fontSize = 27.sp, textAlign = TextAlign.Center
            )
            val place = placeOf(profile)
            if (place.isNotEmpty()) Text(place, color = DustyRose, fontSize = 16.sp)
        }
        ProfileProgressCard(profile, onOpen = { onOpen(ProfilePage.About) })
        ProfileRow(
            "Om mig", "Bilder, namn, ort, presentation och intressen", profileIcon,
            onClick = { onOpen(ProfilePage.About) }
        )
    }

    ProfileRow("Vem jag söker", searchSummary(search), matchesIcon, onClick = { onOpen(ProfilePage.Search) })
    ProfileRow(
        "Synlig för andra", visibilitySummary(visibility), visibleIcon,
        onClick = { onOpen(ProfilePage.Visibility) }
    )
    ProfileRow(
        "Inställningar", "Notiser, trygghet och utloggning", settingsIcon,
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
private fun ProfileAvatar(photo: String?, onEdit: () -> Unit) {
    val image = rememberProfileImage(photo)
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
    photoPicker: PhotoPicker?,
    onPhotoBusy: (Boolean) -> Unit,
    onChange: (ProfileDraft) -> Unit
) {
    PhotoFields(draft.photos, enabled, photoPicker, onPhotoBusy) { onChange(draft.copy(photos = it)) }
    ProfileField("Namn", draft.displayName, 50, enabled) { onChange(draft.copy(displayName = it)) }
    Text(
        "Använd gärna bara ditt förnamn. Din e-postadress visas inte.",
        color = DustyRose, fontSize = 15.sp, lineHeight = 21.sp
    )
    Text("Jag är", color = RoseGold, fontSize = 18.sp)
    ChoiceRow(Gender.entries, draft.gender, { it.label }, enabled) { onChange(draft.copy(gender = it)) }
    Text("Var bor du?", color = RoseGold, fontSize = 18.sp)
    PlaceField(draft.city, draft.county, enabled) { city, county ->
        onChange(draft.copy(city = city, county = county))
    }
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
    Surface(color = Bordeaux, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
        Column {
            PhotoPager(
                profile.photos.size,
                Modifier.fillMaxWidth().aspectRatio(1f).background(Raspberry.copy(alpha = 0.35f))
            ) { index ->
                val image = rememberProfileImage(profile.photos.getOrNull(index))
                if (image != null) {
                    Image(
                        image, "Din bild ${index + 1}", Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop, alignment = Alignment.TopCenter
                    )
                } else {
                    Column(
                        Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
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
                val place = placeOf(profile)
                if (place.isNotEmpty()) Text(place, color = Cream, fontSize = 17.sp)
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

// Orten och länet, till exempel "Malmö, Skåne"
private fun placeOf(profile: ProfileDraft): String =
    listOf(profile.city, profile.county).filter { it.isNotBlank() }.distinct().joinToString(", ")

// Textfält med rubrik och räknare för antal tecken
@Composable
internal fun ProfileField(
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
