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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import match55plus.shared.generated.resources.Res
import match55plus.shared.generated.resources.match55_logo
import match55plus.shared.generated.resources.google_logo
import match55plus.shared.generated.resources.apple_logo
import match55plus.shared.generated.resources.facebook_logo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

// Appens gemensamma färgtema
val Burgundy = Color(0xFF350D20)
val Bordeaux = Color(0xFF54162F)
val DustyRose = Color(0xFFE5B5AA)
val Cream = Color(0xFFFFF2EC)
val RoseGold = Color(0xFFE9B77D)
val Raspberry = Color(0xFFA54F69)

// Gör autentiseringen tillgänglig för appens skärmar
val LocalAuthService = staticCompositionLocalOf<AuthService?> {
    null
}

// Appens olika skärmar
enum class AppScreen {
    Welcome,
    Registration,
    EmailLogin,
    Profile,
    Discover,
    Likes,
    Matches,
    Chat,
    Report
}

// Förhandsvisning av appen
@Composable
@Preview
fun AppPreview() {
    App()
}

// Startpunkt och navigation för Android och iPhone
@Composable
fun App(
    features: AppFeatures = AppFeatures(),
    authService: AuthService? = null,
    socialSignIn: (suspend (SocialProvider) -> AuthUser)? = null,
    confirmSocialSignIn: (suspend (SocialProvider) -> Unit)? = null,
    accountDataStore: AccountDataStore? = null,
    profileDraftStore: ProfileDraftStore? = null,
    birthDateStore: BirthDateStore? = null,
    termsStore: TermsStore? = null,
    activityStore: MemberActivityStore? = null,
    memberChatStore: MemberChatStore? = null,
    memberService: MemberService? = null,
    adminService: AdminService? = null,
    backHandler: @Composable (Boolean, () -> Unit) -> Unit = { _, _ -> },
    photoPicker: PhotoPicker? = null,
    fileSaver: FileSaver? = null,
    notices: Notices? = null,
    // Sidan som en notis vill öppna. onPageOpened anropas när den är öppnad.
    openPage: AppScreen? = null,
    onPageOpened: () -> Unit = {},
    // Sidan som öppnas när en sparad inloggning gäller. Bara skärmbilderna för iPhone ändrar den.
    startScreen: AppScreen = AppScreen.Discover
) {
    // Testläget är en egen kopia av appen, helt skild från Firebase och det riktiga kontot
    var testMode by remember { mutableStateOf(false) }
    if (testMode) {
        TestModeApp(photoPicker = photoPicker, fileSaver = fileSaver, backHandler = backHandler, onExit = { testMode = false })
        return
    }

    var currentScreen by remember {
        mutableStateOf(AppScreen.Welcome)
    }

    var signedInUser by remember { mutableStateOf<AuthUser?>(null) }

    // Arbete som ska fortsätta även när man byter sida, till exempel att skicka ett meddelande
    val scope = rememberCoroutineScope()

    // Villkoren, integritetspolicyn eller trygghetssidan när någon av dem är öppen
    var legalText by remember { mutableStateOf<LegalText?>(null) }

    // Töms när användaren loggar ut. Allt finns kvar på kontot.
    val discoveryStore = remember(signedInUser?.uid) { DiscoveryStore() }
    val chatStore = remember(signedInUser?.uid) { ChatStore() }
    var chatMatch by remember(signedInUser?.uid) { mutableStateOf<Match?>(null) }
    var newMatch by remember(signedInUser?.uid) { mutableStateOf<Match?>(null) }
    val safetyStore = remember(signedInUser?.uid) { SafetyStore() }
    val memberStore = remember(signedInUser?.uid) { MemberStore(memberService, signedInUser?.uid.orEmpty()) }
    // Hjälpen för nya medlemmar visas tills namnet är ifyllt eller man hoppar över den
    var showGuide by remember(signedInUser?.uid) { mutableStateOf(false) }

    val ownProfile = remember(signedInUser?.uid) {
        OwnProfile(signedInUser?.uid.orEmpty(), profileDraftStore, birthDateStore)
    }
    val memberPhotos = remember(signedInUser?.uid) { MemberPhotos(scope) { id, slot -> memberService?.loadPhoto(id, slot) } }
    // Sparade val ska vara hämtade innan nya får sparas
    var activityLoaded by remember(signedInUser?.uid) {
        mutableStateOf(activityStore == null && memberChatStore == null)
    }
    // Vem användaren söker. Ändras i Min profil eller i filtret.
    val searchLocation = remember(signedInUser?.uid) { mutableStateOf<Place?>(null) }
    var search by remember(signedInUser?.uid) { mutableStateOf(SearchPreferences()) }

    // Den öppna sidan under Min profil
    var profilePage by remember(signedInUser?.uid) { mutableStateOf(ProfilePage.Home) }
    var activityNotSaved by remember(signedInUser?.uid) { mutableStateOf(false) }
    var saveAttempt by remember(signedInUser?.uid) { mutableIntStateOf(0) }

    var chatsNotSaved by remember(signedInUser?.uid) { mutableStateOf(false) }

    // Sparar på kontot varje gång ett val, en blockering eller ett samtal ändras
    signedInUser?.uid?.let { userId ->
        key(userId) {
            if (activityStore != null) {
                SaveOnChange(
                    ready = activityLoaded,
                    attempt = saveAttempt,
                    current = {
                        MemberActivity(discoveryStore.savedChoices(), safetyStore.savedBlocks(), search)
                    },
                    save = { activityStore.save(userId, it) },
                    onResult = { activityNotSaved = !it }
                )
            }
            if (memberChatStore != null) {
                SaveOnChange(
                    ready = activityLoaded,
                    attempt = saveAttempt,
                    current = { chatStore.savedChats() },
                    save = { memberChatStore.save(userId, it) },
                    onResult = { chatsNotSaved = !it }
                )
            }
        }
    }
    // Låtsasreklamen efter var tionde profil
    var showAd by remember(signedInUser?.uid) { mutableStateOf(false) }
    key(signedInUser?.uid) {
        AdBreakTrigger(
            ready = signedInUser != null && activityLoaded,
            choiceCount = { discoveryStore.choiceCount },
            onAd = { if (features.pretendAds) showAd = true }
        )
    }
    // Alla som kan visas i Upptäck. Riktiga medlemmar kommer först.
    val people = memberStore.people + if (features.examples) exampleProfiles else emptyList()

    // Alla matchningar med det senaste meddelandet, utom blockerade och avmatchade
    val exampleMatches = if (features.examples) discoveryStore.matches else emptyList()
    val conversations = (memberStore.conversations + exampleMatches.map { chatStore.conversationWith(it) })
        .filter { !safetyStore.isBlocked(it.match.profile) && !discoveryStore.hasUnmatched(it.id) }

    // De som har gillat användaren och väntar på svar
    val exampleLikes = if (features.examples) {
        exampleProfiles.mapNotNull { person -> person.example?.likesYouFor?.let { Match(person, it) } }
    } else emptyList()
    val likes = (memberStore.likes + exampleLikes)
        .filter { !safetyStore.isBlocked(it.profile) && discoveryStore.isWaitingForAnswer(it) }

    var reportProfile by remember(signedInUser?.uid) { mutableStateOf<Person?>(null) }
    var reportPreviousScreen by remember { mutableStateOf(AppScreen.Matches) }
    var chatPreviousScreen by remember { mutableStateOf(AppScreen.Matches) }

    // Öppnar ett samtal och minns vilken flik man kom från
    fun openChat(match: Match) {
        chatPreviousScreen = currentScreen
        chatMatch = match
        currentScreen = AppScreen.Chat
    }

    // Öppnar anmälan och minns var man kom ifrån
    fun openReport(profile: Person) {
        reportPreviousScreen = currentScreen
        reportProfile = profile
        currentScreen = AppScreen.Report
    }

    // Tar bort matchningen och hela samtalet. En riktig matchning avslutas av KeepMembersUpdated.
    fun unmatch(profile: Person) {
        discoveryStore.unmatch(profile)
        chatStore.delete(profile.id)
        currentScreen = AppScreen.Matches
    }

    // Blockerar en person. En medlem kan sedan varken se dig eller skriva till dig.
    fun block(profile: Person) {
        safetyStore.block(profile)
        if (!profile.isExample) scope.launch { memberStore.block(profile.id) }
    }

    // Ångrar blockeringen
    fun unblock(person: BlockedPerson) {
        safetyStore.unblock(person)
        if (exampleProfiles.none { it.id == person.id }) scope.launch { memberStore.unblock(person.id) }
    }

    // Tömmer val, matchningar och samtal med exempelpersonerna och visar Upptäck från början.
    // Blockeringarna ligger kvar tills användaren själv avblockerar någon.
    fun resetExamples() {
        discoveryStore.resetExamples()
        chatStore.clear()
        profilePage = ProfilePage.Home
        currentScreen = AppScreen.Discover
    }

    // Kontot som har klarat ålderskontrollen
    var ageConfirmedFor by remember { mutableStateOf<String?>(null) }

    // Kontot som har kryssat i villkoren
    var termsAcceptedFor by remember { mutableStateOf<String?>(null) }

    // Håller kontakten med andra medlemmar så länge användaren är inloggad
    signedInUser?.uid?.takeIf { activityLoaded && ageConfirmedFor == it }?.let { userId ->
        key(userId) {
            KeepMembersUpdated(
                userId = userId,
                members = memberStore,
                discovery = discoveryStore,
                own = ownProfile,
                search = search,
                scope = scope,
                peopleLeft = {
                    memberStore.people.count {
                        !discoveryStore.hasChosen(it) && !safetyStore.isBlocked(it) && search.matches(it, searchLocation.value ?: ownProfile.home)
                    }
                }
            )

            // Öppnar sidan som man tryckte på i en notis
            LaunchedEffect(openPage) {
                if (openPage != null) {
                    currentScreen = openPage
                    onPageOpened()
                }
            }

            // Firar nya matchningar, en i taget och bara en gång, på huvudflikarna
            val celebrated = remember { mutableStateListOf<String>() }
            val unseen = conversations.firstOrNull { it.isNew && it.lastMessage == null && it.id !in celebrated }
            LaunchedEffect(unseen?.id, currentScreen, newMatch, showAd, showGuide) {
                val canCelebrate = currentScreen in listOf(AppScreen.Discover, AppScreen.Likes, AppScreen.Matches)
                if (unseen != null && !showGuide && canCelebrate && newMatch == null && !showAd) {
                    celebrated.add(unseen.id)
                    newMatch = unseen.match
                    scope.launch { memberStore.markAsRead(unseen.id) }
                }
            }
        }
    }

    // Loggar ut och går tillbaka till välkomstskärmen
    fun logout() {
        val userId = signedInUser?.uid
        val photosAreOnAccount = memberStore.hasPublished(ownProfile.saved.photos)
        if (userId != null) scope.launch {
            try {
                profileDraftStore?.forget(userId, photosAreOnAccount)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Utkastet ligger kvar i appens egen mapp, som andra appar inte kommer åt
            }
        }
        authService?.logout()
        signedInUser = null
        ageConfirmedFor = null
        termsAcceptedFor = null
        currentScreen = AppScreen.Welcome
    }

    // Visar ett besked på välkomstskärmen när kontot är borta
    var accountDeleted by remember { mutableStateOf(false) }

    // Bekräftar att det är rätt person och raderar sedan uppgifterna och kontot
    suspend fun deleteAccount(user: AuthUser, password: String): DeleteResult {
        val auth = authService ?: return DeleteResult.NotFinished
        val data = accountDataStore ?: return DeleteResult.NotFinished
        val provider = auth.socialProvider()
        val result = deleteMyAccount(user.uid, auth, data) {
            if (provider == null) auth.confirmPassword(password).getOrThrow()
            else checkNotNull(confirmSocialSignIn).invoke(provider)
        }
        if (result == DeleteResult.Done) {
            accountDeleted = true
            logout()
        }
        return result
    }

    var registrationPreviousScreen by remember {
        mutableStateOf(AppScreen.Welcome)
    }

    var restoringSession by remember(authService) {
        mutableStateOf(authService?.getCurrentUser() != null)
    }

    // Har ett värde när inloggningen inte kunde kontrolleras vid starten
    var startProblem by remember { mutableStateOf<StartResult?>(null) }
    var restoreAttempt by remember { mutableIntStateOf(0) }

    // Kontrollera en sparad inloggning mot Firebase innan profilen öppnas igen.
    LaunchedEffect(authService, restoreAttempt) {
        if (restoringSession && authService != null) {
            when (val result = restoreSession(authService)) {
                is StartResult.SignedIn -> {
                    signedInUser = result.user
                    currentScreen = startScreen
                }
                StartResult.LoginNeeded -> currentScreen = AppScreen.EmailLogin
                // Inloggningen finns kvar, så användaren får försöka igen
                StartResult.NoConnection, StartResult.NoAnswer -> startProblem = result
            }
            restoringSession = false
        }
    }

    // En hämtning vid ny eller återställd inloggning, oberoende av vilken flik som visas.
    val loginLocation = LocalLoginLocation.current
    val verifiedUser = signedInUser?.takeIf { it.emailVerified }?.uid
    val locationSetting = if (verifiedUser != null && loginLocation != null) {
        key(verifiedUser) {
            loginLocation(verifiedUser) { point ->
                searchLocation.value = point?.let { searchLocation(it.first, it.second) }
            }
        }
    } else null

    // Delar autentiseringen med appens skärmar
    CompositionLocalProvider(
        LocalAuthService provides authService,
        LocalBirthDateStore provides birthDateStore,
        LocalTermsStore provides termsStore,
        LocalMemberPhotos provides memberPhotos,
        LocalShowLegalText provides { legalText = it },
        LocalSearchLocation provides searchLocation,
        LocalLocationSetting provides locationSetting,
        LocalAppFeatures provides features
    ) {

        MaterialTheme {

            startProblem?.let { problem ->
                StartProblemScreen(
                    noConnection = problem == StartResult.NoConnection,
                    onRetry = {
                        startProblem = null
                        restoringSession = true
                        restoreAttempt++
                    },
                    onLogout = {
                        startProblem = null
                        logout()
                    }
                )
                return@MaterialTheme
            }

            if (restoringSession) {
                LoadingScreen()
                return@MaterialTheme
            }

            // Inloggad användare på en av appens medlemsskärmar
            val member = signedInUser?.takeIf {
                it.emailVerified && currentScreen in listOf(
                    AppScreen.Profile,
                    AppScreen.Discover,
                    AppScreen.Likes,
                    AppScreen.Matches,
                    AppScreen.Chat,
                    AppScreen.Report
                )
            }

            // Medlemsskärmarna öppnas först när åldern är kontrollerad
            val needsAgeCheck = member != null && ageConfirmedFor != member.uid
            // Reklamen väntar tills en eventuell matchning har visats klart
            val adVisible = showAd && memberStore.status.termsAccepted && !showGuide && newMatch == null && member != null &&
                    !needsAgeCheck && activityLoaded && currentScreen == AppScreen.Discover
            // Villkoren har ändrats sedan medlemmen sa ja
            val needsNewConsent = member != null && !needsAgeCheck && activityLoaded &&
                    memberStore.status.published != null && !memberStore.status.termsAccepted
            val showNavigation = member != null && !needsNewConsent && !showGuide && !needsAgeCheck && activityLoaded && !memberStore.status.suspended &&
                    currentScreen != AppScreen.Likes && currentScreen != AppScreen.Chat &&
                    currentScreen != AppScreen.Report && newMatch == null && !adVisible &&
                    (currentScreen != AppScreen.Profile || profilePage == ProfilePage.Home)

            // Ett avstängt konto kan bara raderas eller loggas ut
            val showSuspended = member != null && !needsAgeCheck && activityLoaded && memberStore.status.suspended &&
                    !(currentScreen == AppScreen.Profile && profilePage == ProfilePage.DeleteAccount)

            Box(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().background(Burgundy)) {
            Box(Modifier.weight(1f).fillMaxWidth()
                .pageEntrance(currentScreen, profilePage, needsAgeCheck, activityLoaded, showGuide, needsNewConsent)
                .then(
                if (showNavigation) Modifier.consumeWindowInsets(WindowInsets.navigationBars) else Modifier
            )) {
            if (member != null && needsAgeCheck && termsStore != null && termsAcceptedFor != member.uid) {
                // Villkoren kommer först, innan några uppgifter sparas
                key(member.uid) {
                    AccountTermsScreen(
                        userId = member.uid,
                        store = termsStore,
                        onAccepted = { termsAcceptedFor = member.uid },
                        onLogout = { logout() }
                    )
                }
            } else if (member != null && needsAgeCheck) {
                key(member.uid) {
                    BirthDateScreen(
                        user = member,
                        store = birthDateStore,
                        onConfirmed = { ageConfirmedFor = member.uid },
                        onLogout = { logout() }
                    )
                }
            } else if (member != null && !activityLoaded) {
                LoadActivityScreen(
                    userId = member.uid,
                    load = {
                        // Allt hämtas samtidigt, så att det går fortare
                        coroutineScope {
                            launch {
                                val activity = activityStore?.load(member.uid) ?: MemberActivity()
                                discoveryStore.restore(activity.choices)
                                safetyStore.restore(activity.blocked)
                                search = activity.search
                            }
                            launch { chatStore.restore(memberChatStore?.load(member.uid).orEmpty()) }
                            launch { ownProfile.load() }
                            launch { memberStore.loadStatus() }
                        }
                        if (!memberStore.status.published?.photoIds.isNullOrEmpty()) {
                            ownProfile.restorePhotos { memberStore.loadOwnPhotos() }
                        }
                        showGuide = profileDraftStore != null && !ownProfile.loadFailed &&
                                ownProfile.saved.displayName.isBlank()
                        activityLoaded = true
                    },
                    onLogout = { logout() }
                )
            } else if (showSuspended) {
                SuspendedScreen(
                    onDeleteAccount = {
                        profilePage = ProfilePage.DeleteAccount
                        currentScreen = AppScreen.Profile
                    },
                    onLogout = { logout() }
                )
            } else if (needsNewConsent) {
                NewTermsScreen(
                    onAccept = { memberStore.acceptTerms() },
                    onWithdraw = { memberStore.leave() },
                    onLogout = { logout() }
                )
            } else if (member != null && showGuide) {
                OnboardingScreen(
                    userId = member.uid,
                    own = ownProfile,
                    members = memberStore,
                    search = search,
                    onSearchChange = { search = it },
                    photoPicker = photoPicker,
                    notices = notices,
                    backHandler = backHandler,
                    onDone = { showGuide = false }
                )
            } else when (currentScreen) {

                // Visar välkomstskärmen
                AppScreen.Welcome -> {

                    LoginScreen(
                        socialSignIn = socialSignIn,
                        onLoginSuccess = { user ->
                            signedInUser = user
                            currentScreen = AppScreen.Discover
                        },
                        onRegisterClick = {
                            registrationPreviousScreen =
                                AppScreen.Welcome

                            currentScreen =
                                AppScreen.Registration
                        },
                        onEmailLoginClick = {
                            currentScreen =
                                AppScreen.EmailLogin
                        }
                    )
                }

                // Visar registreringsskärmen
                AppScreen.Registration -> {

                    RegistrationScreen(
                        onBack = {
                            currentScreen =
                                registrationPreviousScreen
                        },
                        backHandler = backHandler
                    )
                }

                // Visar inloggningsskärmen
                AppScreen.EmailLogin -> {

                    EmailLoginScreen(
                        onBack = {
                            currentScreen =
                                AppScreen.Welcome
                        },
                        onRegisterClick = {
                            registrationPreviousScreen =
                                AppScreen.EmailLogin

                            currentScreen =
                                AppScreen.Registration
                        },
                        onLoginSuccess = { user ->
                            if (user.emailVerified) {
                                signedInUser = user
                                currentScreen = AppScreen.Discover
                            }
                        },
                        onTestLogin = { testMode = true },
                        backHandler = backHandler
                    )
                }
                AppScreen.Likes -> {
                    if (signedInUser?.emailVerified == true) {
                        val backToMatches = { currentScreen = AppScreen.Matches }
                        backHandler(true, backToMatches)
                        LikesScreen(
                            likes = likes,
                            onBack = backToMatches,
                            onAnswerLike = { person, goal ->
                                // Blir det en matchning med en medlem kommer den via KeepMembersUpdated
                                discoveryStore.answer(person, goal)?.let {
                                    chatStore.addExampleMessage(it)
                                    newMatch = it
                                }
                            },
                            onDiscover = { currentScreen = AppScreen.Discover },
                            onBlock = { block(it.profile) },
                            onReport = { openReport(it.profile) }
                        )
                    } else LaunchedEffect(Unit) { currentScreen = AppScreen.EmailLogin }
                }

                AppScreen.Matches -> {
                    if (signedInUser?.emailVerified == true) {
                        // Från flikarna går telefonens tillbakaknapp till Upptäck
                        backHandler(true) { currentScreen = AppScreen.Discover }
                        MatchesScreen(
                            likesCount = likes.size,
                            onShowLikes = { currentScreen = AppScreen.Likes },
                            conversations = conversations,
                            onOpenChat = { openChat(it) },
                            onDiscover = { currentScreen = AppScreen.Discover },
                            onUnmatch = { unmatch(it.profile) },
                            onBlock = { block(it.profile) },
                            onReport = { openReport(it.profile) }
                        )
                    } else LaunchedEffect(Unit) { currentScreen = AppScreen.EmailLogin }
                }

                AppScreen.Chat -> {
                    val match = chatMatch
                    if (signedInUser?.emailVerified == true && match != null) {
                        // Telefonens bakåtknapp går tillbaka till fliken man kom från
                        backHandler(true) { currentScreen = chatPreviousScreen }
                        val person = match.profile
                        var sendFailed by remember(person.id) { mutableStateOf(false) }

                        // Avslutar den andra matchningen stängs samtalet
                        val conversation = conversations.find { it.id == person.id }
                        LaunchedEffect(conversation == null) {
                            if (conversation == null) currentScreen = AppScreen.Matches
                        }
                        if (!person.isExample) LaunchedEffect(person.id) { memberStore.followChat(person.id) }

                        ChatScreen(
                            match = match,
                            messages = if (person.isExample) {
                                chatStore.messagesWith(person.id)
                            } else {
                                memberStore.messagesWith(person.id)
                            },
                            unread = conversation?.status == ChatStatus.Unread || conversation?.isNew == true,
                            sendFailed = sendFailed,
                            onSend = { text ->
                                when {
                                    person.isExample -> chatStore.send(person.id, text)
                                    text.isBlank() -> false
                                    else -> {
                                        sendFailed = false
                                        scope.launch { sendFailed = !memberStore.send(person.id, text) }
                                        true
                                    }
                                }
                            },
                            loadVoice = { note -> note.clip ?: memberStore.loadVoice(person.id, note) },
                            onVoice = { clip ->
                                if (person.isExample) {
                                    chatStore.tryVoice(person.id, clip)
                                } else {
                                    sendFailed = false
                                    scope.launch { sendFailed = !memberStore.send(person.id, VOICE_LABEL, clip) }
                                }
                            },
                            onRead = {
                                if (person.isExample) chatStore.markAsRead(person.id)
                                else scope.launch { memberStore.markAsRead(person.id) }
                            },
                            onBack = { currentScreen = chatPreviousScreen },
                            onUnmatch = { unmatch(person) },
                            onBlock = {
                                block(person)
                                currentScreen = AppScreen.Matches
                            },
                            onReport = { openReport(person) }
                        )
                    } else {
                        LaunchedEffect(Unit) { currentScreen = AppScreen.EmailLogin }
                    }
                }

                // Anmäler någon och går sedan tillbaka
                AppScreen.Report -> {
                    val profile = reportProfile
                    if (signedInUser?.emailVerified == true && profile != null) {
                        // Ett samtal med någon som är blockerad ska inte öppnas igen
                        val leaveReport = {
                            currentScreen = if (safetyStore.isBlocked(profile) &&
                                reportPreviousScreen == AppScreen.Chat
                            ) AppScreen.Matches else reportPreviousScreen
                        }
                        backHandler(true, leaveReport)
                        ReportScreen(
                            profile = profile,
                            onSend = { reason, details ->
                                if (!profile.isExample) memberStore.report(profile, reason, details)
                            },
                            onBack = leaveReport,
                            onBlock = { block(profile) },
                            onDone = leaveReport
                        )
                    } else {
                        LaunchedEffect(Unit) { currentScreen = AppScreen.EmailLogin }
                    }
                }

                AppScreen.Discover -> {
                    if (signedInUser?.emailVerified == true) {
                        DiscoverScreen(
                            displayName = ownProfile.saved.displayName,
                            people = people,
                            store = discoveryStore,
                            safety = safetyStore,
                            members = memberStore,
                            hasMatches = conversations.isNotEmpty(),
                            search = search,
                            onSearchChange = { search = it },
                            home = ownProfile.home,
                            onChoose = { person, goal ->
                                // En exempelperson svarar direkt. Valet av en medlem skickas av KeepMembersUpdated.
                                discoveryStore.choose(person, goal)?.let {
                                    chatStore.addExampleMessage(it)
                                    newMatch = it
                                }
                            },
                            onShowMatches = { currentScreen = AppScreen.Matches },
                            onShowVisibility = {
                                profilePage = ProfilePage.Visibility
                                currentScreen = AppScreen.Profile
                            },
                            onBlock = { block(it) },
                            onReport = { openReport(it) }
                        )
                    } else {
                        LaunchedEffect(Unit) { currentScreen = AppScreen.EmailLogin }
                    }
                }

                // Profilen öppnas först efter en lyckad verifieringskontroll.
                AppScreen.Profile -> {
                    val user = signedInUser
                    if (user != null && user.emailVerified) {
                        backHandler(profilePage == ProfilePage.Home) { currentScreen = AppScreen.Discover }
                        ProfileScreen(
                            userId = user.uid,
                            own = ownProfile,
                            members = memberStore,
                            admin = adminService,
                            loadMember = { memberService?.loadMember(it) },
                            page = profilePage,
                            onPageChange = { profilePage = it },
                            search = search,
                            onSearchChange = { search = it },
                            blocked = safetyStore.blocked,
                            onUnblock = { unblock(it) },
                            onReset = { resetExamples() },
                            onLogout = { logout() },
                            loginProvider = authService?.socialProvider(),
                            onDeleteAccount = { password -> deleteAccount(user, password) },
                            backHandler = backHandler,
                            photoPicker = photoPicker,
                            loadMyData = accountDataStore?.let { store -> { store.loadAll(user.uid) } },
                            fileSaver = fileSaver,
                            notices = notices,
                            onShowGuide = {
                                profilePage = ProfilePage.Home
                                showGuide = true
                            }
                        )
                    } else {
                        LaunchedEffect(Unit) { currentScreen = AppScreen.EmailLogin }
                    }
                }
            }

            if (accountDeleted) {
                AlertDialog(
                    onDismissRequest = { accountDeleted = false },
                    containerColor = Bordeaux,
                    title = { Text("Ditt konto är raderat", color = RoseGold, fontFamily = FontFamily.Serif) },
                    text = {
                        Text(
                            "Alla dina uppgifter är borttagna. Tack för den här tiden, du är alltid välkommen tillbaka.",
                            color = Cream, fontSize = 17.sp, lineHeight = 25.sp
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { accountDeleted = false }, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text("Okej", color = RoseGold, fontSize = 17.sp)
                        }
                    }
                )
            }

            // Reklamsidan ligger ovanpå Upptäck tills användaren går vidare
            if (adVisible) {
                backHandler(true) { showAd = false }
                AdBreakScreen(onContinue = { showAd = false })
            }

            // Firar matchningen ovanpå Upptäck
            newMatch?.takeIf { member != null && !needsAgeCheck && !needsNewConsent }?.let { match ->
                backHandler(true) { newMatch = null }
                key(match.profile.id) {
                    MatchCelebration(
                        match = match,
                        onMessage = {
                            newMatch = null
                            openChat(match)
                        },
                        onContinue = { newMatch = null }
                    )
                }
            }
            }
            if (showNavigation && (activityNotSaved || chatsNotSaved)) {
                ActivityNotSavedBar(onRetry = { saveAttempt++ })
            }
            if (showNavigation) {
                MainNavigation(
                    selected = currentScreen,
                    onSelect = { currentScreen = it },
                    unreadCount = conversations.count { it.status == ChatStatus.Unread || it.isNew }
                )
            }
            }

            // Ligger ovanpå allt annat, så att man kommer tillbaka till samma ställe
            legalText?.let {
                backHandler(true) { legalText = null }
                LegalScreen(it, onBack = { legalText = null })
            }
            }
        }
    }
}

// Håller kontakten med andra medlemmar: lyssnar, skickar val och hämtar fler profiler
@Composable
private fun KeepMembersUpdated(
    userId: String,
    members: MemberStore,
    discovery: DiscoveryStore,
    own: OwnProfile,
    search: SearchPreferences,
    scope: CoroutineScope,
    peopleLeft: () -> Int
) {
    val currentPeopleLeft by rememberUpdatedState(peopleLeft)

    LaunchedEffect(Unit) { members.listen() }
    LaunchedEffect(Unit) { members.sendChoices({ discovery.unsentChoices }, discovery::markAsSent) }
    LaunchedEffect(Unit) { members.keepPeopleLoaded { currentPeopleLeft() < 5 } }

    // Andra ska se det senaste när profilen, åldern eller det man söker har ändrats
    val profile = own.saved.publicProfile(userId, own.age, search.goal)
    LaunchedEffect(profile, own.photoMissing, members.status) {
        if (!own.photoMissing) members.update(profile, own.saved.photos)
    }

    // Avslutar matchningar som användaren har tagit bort
    val unmatched = members.matchedIds.filter { discovery.hasUnmatched(it) }
    LaunchedEffect(unmatched) { unmatched.forEach { scope.launch { members.unmatch(it) } } }
}

// Visas när inloggningen inte kan kontrolleras vid starten. Användaren är fortfarande inloggad.
// Utan nät finns ingen Logga ut-knapp, för då går det inte att logga in igen.
@Composable
private fun StartProblemScreen(noConnection: Boolean, onRetry: () -> Unit, onLogout: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BirthDateMessage(
            title = if (noConnection) "Ingen internetanslutning" else "Vi får inget svar just nu",
            text = "Du är fortfarande inloggad. Kontrollera anslutningen och försök igen."
        )
        BirthDatePrimaryButton("Försök igen", onClick = onRetry)
        if (!noConnection) BirthDateSecondaryButton("Logga ut", onClick = onLogout)
    }
}

// Appens välkomstskärm
@Composable
fun LoginScreen(
    onRegisterClick: () -> Unit,
    onEmailLoginClick: () -> Unit,
    socialSignIn: (suspend (SocialProvider) -> AuthUser)? = null,
    onLoginSuccess: (AuthUser) -> Unit = {}
) {
    val auth = LocalAuthService.current
    val providers = LocalAppFeatures.current.providers
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var loginMessage by remember { mutableStateOf<String?>(null) }

    // Loggar in med Google, Apple eller Facebook och visar eventuella fel
    fun login(provider: SocialProvider) {
        if (busy) return
        if (auth == null || socialSignIn == null) {
            loginMessage = "${provider.label}-inloggning är inte tillgänglig på den här plattformen ännu."
            return
        }
        busy = true
        loginMessage = null
        scope.launch {
            try {
                onLoginSuccess(loginWithSocialProvider(auth, provider, socialSignIn))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: SocialLoginCancelledException) {
                // Användaren stängde fönstret själv, så det är inget fel
            } catch (error: SocialLoginException) {
                loginMessage = error.message
            } catch (_: Exception) {
                loginMessage = "Inloggningen kunde inte slutföras. Kontrollera anslutningen och försök igen."
            } finally {
                busy = false
            }
        }
    }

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
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(16.dp))

        // Appens logotyp
        Image(
            painter = painterResource(
                Res.drawable.match55_logo
            ),
            contentDescription =
                "Match55+ Kärlek, vänskap och gemenskap",
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(24.dp))

        HorizontalDivider(
            color = RoseGold.copy(alpha = 0.3f)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Välkomsttext
        Text(
            text = "Välkommen",
            color = RoseGold,
            fontSize = 30.sp,
            lineHeight = 39.sp,
            fontFamily = FontFamily.Serif,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Logga in eller skapa ditt konto",
            color = Cream,
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (SocialProvider.Google in providers) {
            // Inloggning med Google
            LoginButton(
                text = "Fortsätt med Google",
                backgroundColor = Color.White,
                textColor = Color(0xFF222222),
                logo = Res.drawable.google_logo,
                enabled = !busy,
                onClick = { login(SocialProvider.Google) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (SocialProvider.Apple in providers) {
            // Inloggning med Apple
            LoginButton(
                text = "Fortsätt med Apple",
                backgroundColor = Color.Black,
                textColor = Color.White,
                logo = Res.drawable.apple_logo,
                enabled = !busy,
                onClick = { login(SocialProvider.Apple) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (SocialProvider.Facebook in providers) {
            // Inloggning med Facebook
            LoginButton(
                text = "Fortsätt med Facebook",
                backgroundColor = Color(0xFF1877F2),
                textColor = Color.White,
                logo = Res.drawable.facebook_logo,
                enabled = !busy,
                onClick = { login(SocialProvider.Facebook) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (busy) {
            CircularProgressIndicator(color = RoseGold)
            Text("Väntar på inloggningen…", color = Cream)
        }
        loginMessage?.let { Text(it, color = Cream, textAlign = TextAlign.Center) }

        // Avdelaren behövs bara när det finns något ovanför den
        if (providers.isNotEmpty()) {
            // Avdelare mellan inloggningsalternativen
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = RoseGold.copy(alpha = 0.4f)
                )

                Text(
                    text = "eller",
                    color = RoseGold,
                    modifier = Modifier.padding(
                        horizontal = 16.dp
                    )
                )

                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = RoseGold.copy(alpha = 0.4f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Öppnar registreringsskärmen
        LoginButton(
            text = "Registrera med e-post",
            backgroundColor = RoseGold,
            textColor = Burgundy,
            enabled = !busy,
            onClick = onRegisterClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Öppnar inloggningsskärmen
        OutlinedButton(
            onClick = onEmailLoginClick,
            enabled = !busy,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, RoseGold)
        ) {

            Text(
                text = "Logga in med e-post",
                color = RoseGold,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Information om användarvillkor
        Text(
            text = "Du läser och godkänner villkoren när du skapar ditt konto.",
            color = DustyRose,
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )
        LegalLinks()

        Spacer(modifier = Modifier.height(16.dp))

        // Information om appens målgrupp
        Text(
            text = "En mötesplats för dig som är 55+",
            color = RoseGold,
            fontSize = 15.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// Återanvändbar knapp med valfri logotyp
@Composable
fun LoginButton(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    logo: DrawableResource? = null,
    enabled: Boolean = true,
    onClick: () -> Unit
) {

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = textColor
        )
    ) {

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {

            // Visar logotypen till vänster
            if (logo != null) {

                Image(
                    painter = painterResource(logo),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(24.dp),
                    contentScale = ContentScale.Fit
                )
            }

            // Centrerar knappens text
            Text(
                text = text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(
                    horizontal = if (logo != null) {
                        32.dp
                    } else {
                        0.dp
                    }
                )
            )
        }
    }
}
