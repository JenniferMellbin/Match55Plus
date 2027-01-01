
package com.example.match55plus

import androidx.compose.ui.draw.paint
import androidx.compose.ui.layout.ContentScale
import org.jetbrains.compose.resources.painterResource
import match55plus.shared.generated.resources.rose_velvet
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import match55plus.shared.generated.resources.Res
import match55plus.shared.generated.resources.profile_eva_1
import match55plus.shared.generated.resources.profile_eva_2
import match55plus.shared.generated.resources.profile_eva_3
import match55plus.shared.generated.resources.profile_lars_1
import match55plus.shared.generated.resources.profile_lars_2
import match55plus.shared.generated.resources.profile_lars_3
import match55plus.shared.generated.resources.profile_maria_1
import match55plus.shared.generated.resources.profile_maria_2
import match55plus.shared.generated.resources.profile_maria_3
import match55plus.shared.generated.resources.profile_anders_1
import match55plus.shared.generated.resources.profile_anders_2
import match55plus.shared.generated.resources.profile_anders_3
import match55plus.shared.generated.resources.profile_birgitta_1
import match55plus.shared.generated.resources.profile_birgitta_2
import kotlin.math.abs

// De första exempelprofilerna. Resten finns i MoreExampleProfiles.kt.
internal val firstExampleProfiles = listOf(
    ExampleProfile(
        "Eva", 59, "Malmö",
        "En promenad vid havet och en god kopp kaffe gör min dag. Jag träffar gärna någon att dela små och stora äventyr med.",
        "Havspromenader · Matlagning · Resor",
        RelationshipGoal.Both,
        listOf(
            Res.drawable.profile_eva_1,
            Res.drawable.profile_eva_2,
            Res.drawable.profile_eva_3
        ),
        likesYouFor = RelationshipGoal.Both,
        gender = Gender.Woman
    ),
    ExampleProfile(
        "Lars", 64, "Lund",
        "Jag gillar trädgård, utflykter och samtal som får ta sin tid. Söker nya vänner att upptäcka Skåne med.",
        "Trädgård · Natur · Utflykter",
        RelationshipGoal.Friendship,
        listOf(
            Res.drawable.profile_lars_1,
            Res.drawable.profile_lars_2,
            Res.drawable.profile_lars_3
        ),
        likesYouFor = RelationshipGoal.Friendship,
        gender = Gender.Man
    ),
    ExampleProfile(
        "Maria", 62, "Trelleborg",
        "Nyfiken på livet och på dig. Jag tycker om att dansa, laga middag tillsammans och skratta åt vardagen.",
        "Dans · Middagar · Kultur",
        RelationshipGoal.Love,
        listOf(
            Res.drawable.profile_maria_1,
            Res.drawable.profile_maria_2,
            Res.drawable.profile_maria_3
        ),
        likesYouFor = RelationshipGoal.Love,
        gender = Gender.Woman
    ),
    ExampleProfile(
        "Anders", 67, "Helsingborg",
        "Kameran följer ofta med på mina promenader. Det vore fint att hitta sällskap till både konserter och vardagskaffet.",
        "Foto · Konserter · Promenader",
        RelationshipGoal.Both,
        listOf(
            Res.drawable.profile_anders_1,
            Res.drawable.profile_anders_2,
            Res.drawable.profile_anders_3
        ),
        likesYouFor = null,
        gender = Gender.Man
    ),
    ExampleProfile(
        "Ingela Fagerström", 58, "Trelleborg",
        "Jag gillar att prata med mina vänner på TikTok och bor med katten Gizmo. Varje dag rastar jag min tjur, och det finns alltid plats för en till på promenaden.",
        "TikTok · Katter · Promenader med tjuren",
        RelationshipGoal.Both,
        listOf(
            Res.drawable.profile_birgitta_1,
            Res.drawable.profile_birgitta_2
        ),
        likesYouFor = RelationshipGoal.Both,
        gender = Gender.Woman
    )
)

// Visar en profil i taget. Användaren kan hoppa över eller välja vänskap eller kärlek.
@Composable
internal fun DiscoverScreen(
    displayName: String,
    people: List<Person>,
    store: DiscoveryStore,
    safety: SafetyStore,
    members: MemberStore,
    hasMatches: Boolean,
    search: SearchPreferences,
    onSearchChange: (SearchPreferences) -> Unit,
    home: Place?,
    onChoose: (Person, RelationshipGoal?) -> Unit,
    onShowMatches: () -> Unit,
    onShowVisibility: () -> Unit,
    onBlock: (Person) -> Unit,
    onReport: (Person) -> Unit
) {

    var showFilters by remember { mutableStateOf(false) }

    // Alla som du inte har valt än, och de av dem som passar in på det du söker
    val remaining = people.filter { !store.hasChosen(it) && !safety.isBlocked(it) }
    val location = LocalSearchLocation.current
    val origin = location.value ?: home
    val filteredProfiles = remaining.filter { search.matches(it, origin) }

    // Den första i listan visas. När du väljer försvinner den och nästa kommer fram.
    val profile = filteredProfiles.firstOrNull()
    val profileId = profile?.id

    // Nästa bild hämtas i förväg, så att den syns direkt
    val photos = LocalMemberPhotos.current
    val nextProfile = filteredProfiles.getOrNull(1)
    LaunchedEffect(nextProfile?.id) { nextProfile?.let { photos?.request(it) } }

    var photoIndex by remember(profileId, search) {
        mutableIntStateOf(0)
    }

    var drag by remember(profileId, search) {
        mutableFloatStateOf(0f)
    }

    var showSwipeChoice by remember(profileId, search) {
        mutableStateOf(false)
    }

    var showFullPresentation by remember(profileId, search) {
        mutableStateOf(false)
    }

    var showSafety by remember(profileId, search) {
        mutableStateOf(false)
    }

    val threshold = with(LocalDensity.current) {
        90.dp.toPx()
    }

    // Lämnar valet till appen, som sparar det. Nästa profil kommer fram direkt.
    fun choose(interest: RelationshipGoal?) {
        if (profile == null) return

        drag = 0f
        showSwipeChoice = false
        onChoose(profile, interest)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .paint(painterResource(Res.drawable.rose_velvet), sizeToIntrinsics = false,
                contentScale = ContentScale.FillBounds)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(Modifier.fillMaxWidth().heightIn(min = 60.dp)) {
            Column(Modifier.align(Alignment.Center).padding(horizontal = 54.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(matchesIcon, null, Modifier.size(23.dp), tint = RoseGold)
                    Spacer(Modifier.width(5.dp))
                    Text("Match55+", color = RoseGold, fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 23.sp)
                }
                Text(welcomeText(displayName), color = Cream, fontFamily = FontFamily.Serif,
                    fontSize = 21.sp, lineHeight = 26.sp, textAlign = TextAlign.Center,
                    maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
            TextButton(onClick = { showFilters = true }, modifier = Modifier.align(Alignment.CenterEnd),
                contentPadding = PaddingValues(0.dp)) {
                Text("Filter", color = Cream, fontSize = 16.sp)
            }
        }

        val autoLocation = LocalLocationSetting.current
        val locationInfo = when {
            location.value != null -> "Söker från din plats · ${location.value?.name}"
            autoLocation?.loading == true -> "Hämtar din plats…"
            autoLocation?.message != null -> if (home != null) "Plats saknas · Söker från ${home.name}"
                else "Plats saknas · Hela Sverige visas"
            else -> null
        }
        if (locationInfo != null) {
            Text(locationInfo, color = Cream, fontSize = 15.sp, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().clickable { showFilters = true })
        }

        // Den som inte visar sin egen profil kan inte heller se andra medlemmar
        if (!members.status.visible) {
            TextButton(onClick = onShowVisibility, modifier = Modifier.fillMaxWidth()) {
                Text(
                    when (members.status.review) {
                        ReviewStatus.Waiting -> "Vi tittar på din profil just nu  ›"
                        ReviewStatus.Denied -> "Din profil behöver ändras  ›"
                        else -> "Din profil är dold · Visa profil  ›"
                    },
                    color = Cream, fontSize = 16.sp
                )
            }
        }

        if (profile != null) {

            Surface(
                color = Bordeaux,
                border = BorderStroke(1.5.dp, RoseGold),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .graphicsLayer {
                        translationX = drag
                        rotationZ = (drag / threshold * 6f)
                            .coerceIn(-12f, 12f)
                    }
                    .pointerInput(profileId, search) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                when {
                                    drag > threshold -> {
                                        drag = 0f
                                        showSwipeChoice = true
                                    }
                                    drag < -threshold -> choose(null)
                                    else -> drag = 0f
                                }
                            },
                            onDragCancel = { drag = 0f },
                            onHorizontalDrag = { change, amount ->
                                change.consume()
                                drag += amount
                            }
                        )
                    }
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(DustyRose, Raspberry, Bordeaux)
                            )
                        )
                ) {

                    PersonPhoto(
                        person = profile,
                        contentDescription = "Bild ${photoIndex + 1} av ${profile.name}",
                        modifier = Modifier.fillMaxSize(),
                        index = photoIndex
                    )

                    // Tryck vänster/höger för bildbyte
                    Row(
                        modifier = Modifier
                            .fillMaxSize()

                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable {
                                    if (photoIndex > 0) photoIndex--
                                }
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable {
                                    if (photoIndex < profile.photoCount - 1) {
                                        photoIndex++
                                    }
                                }
                        )
                    }

                    // Strecken visar hur många bilder som finns och vilken som visas
                    if (profile.photoCount > 1) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter)
                                // Mörk toning så att strecken syns mot ljusa bilder
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Burgundy.copy(alpha = 0.6f),
                                            Color.Transparent
                                        )
                                    )
                                )
                                .padding(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 14.dp,
                                    bottom = 40.dp
                                ),
                            horizontalArrangement =
                                Arrangement.spacedBy(7.dp)
                        ) {
                            repeat(profile.photoCount) { imageIndex ->
                                val isCurrent = imageIndex == photoIndex
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .background(
                                            if (isCurrent) {
                                                RoseGold
                                            } else {
                                                Burgundy.copy(alpha = 0.6f)
                                            },
                                            RoundedCornerShape(8.dp)
                                        )
                                        .border(
                                            1.5.dp,
                                            if (isCurrent) RoseGold else Cream,
                                            RoundedCornerShape(8.dp)
                                        )
                                )
                            }
                        }
                    }

                    if (profile.isExample || profile.showEmailBadge) {
                        Text(if (profile.isExample) "Exempelprofil · Ingen riktig person" else "✓ E-post verifierad", color = Cream, fontSize = 14.sp,
                            modifier = Modifier.align(Alignment.BottomCenter)
                                .padding(8.dp).background(Burgundy.copy(alpha = .86f), RoundedCornerShape(16.dp))
                                .padding(horizontal = 12.dp, vertical = 4.dp))
                    }

                    if (abs(drag) > threshold) {
                        Surface(
                            color = Burgundy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(20.dp)
                        ) {
                            Text(
                                text = if (drag > 0) {
                                    "VÄLJ INTRESSE"
                                } else {
                                    "HOPPA ÖVER"
                                },
                                color = RoseGold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(profile.nameAndAge, color = Cream, fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold, fontSize = 29.sp, textAlign = TextAlign.Center)
                if (profile.place.isNotEmpty()) {
                    val destination = findPlace(profile.city, profile.county)
                    val distance = if (origin != null && destination != null &&
                        (search.maxDistance > 0 || location.value != null)) {
                        val km = kilometersBetween(origin, destination)
                        if (km < 5) " · inom 5 km" else " · ca $km km"
                    } else ""
                    Text(profile.place + distance, color = Cream, fontSize = 19.sp, textAlign = TextAlign.Center)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HorizontalDivider(Modifier.width(60.dp), color = RoseGold)
                    CompositionLocalProvider(LocalContentColor provides RoseGold) {
                        GoalIcons(profile.goal, Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                    }
                    HorizontalDivider(Modifier.width(60.dp), color = RoseGold)
                }
                Text("Söker ${profile.goal.label.lowercase()}", color = Cream,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, fontFamily = FontFamily.Serif, fontSize = 19.sp, textAlign = TextAlign.Center)
                TextButton(onClick = { showFullPresentation = true }) {
                    Text("Visa hela profilen  ›", color = RoseGold, fontSize = 17.sp)
                }
            }

        } else {

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(
                    16.dp,
                    Alignment.CenterVertically
                ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Finns det profiler kvar är det filtret som döljer dem
                val hiddenByFilter = remaining.isNotEmpty()

                if (members.loadingPeople) CircularProgressIndicator(color = RoseGold)
                Text(
                    text = when {
                        members.loadingPeople -> "Hämtar medlemmar…"
                        members.peopleFailed -> "Medlemmarna kunde inte hämtas. Kontrollera anslutningen."
                        hiddenByFilter -> "Inga fler profiler matchar dina filter"

                        // Utan exempelpersoner är det tomt tills den egna profilen visas
                        people.isEmpty() && members.status.review == ReviewStatus.Waiting ->
                            "Snart kan du se andra medlemmar. Vi tittar bara på din profil först."
                        people.isEmpty() && !members.status.visible ->
                            "Visa din profil för att se andra medlemmar"
                        people.isEmpty() -> "Det finns inga nya profiler just nu. Titta gärna in igen snart."
                        else -> "Du har sett alla profiler"
                    },
                    color = Cream,
                    fontSize = 22.sp,
                    lineHeight = 30.sp,
                    textAlign = TextAlign.Center
                )

                if (people.isEmpty() && !members.status.visible && members.status.review != ReviewStatus.Waiting) {
                    DiscoverButton("Visa min profil", onClick = onShowVisibility)
                }

                if (members.peopleFailed) {
                    DiscoverButton("Försök igen") { members.retryPeople() }
                }

                if (hiddenByFilter) {
                    DiscoverButton("Ändra filter") { showFilters = true }
                }

                if (hasMatches) {
                    DiscoverButton("Se dina matchningar", onClick = onShowMatches)
                }

                // Visar alla man inte har matchat med igen. Matchningarna ligger kvar.
                if (store.canStartOver(members.matchedIds)) {
                    DiscoverButton("Börja om igen") { store.startOver(members.matchedIds) }
                    Text(
                        text = "Visar alla du inte har matchat med. Dina matchningar och samtal ligger kvar.",
                        color = DustyRose,
                        fontSize = 16.sp,
                        lineHeight = 23.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        if (profile != null) {
            DiscoveryActions(
                onSkip = { choose(null) },
                onInterest = { showSwipeChoice = true }
            )
        }
    }

    // Filterdialog
    if (showFilters) {

        // Ändringarna gäller först när man trycker på Visa profiler
        var draftSearch by remember { mutableStateOf(search) }
        val draftLocation = remember(location.value) { mutableStateOf(location.value) }

        AlertDialog(
            onDismissRequest = { showFilters = false },
            containerColor = Bordeaux,
            title = {
                Text(
                    text = "Vem jag söker",
                    color = RoseGold,
                    fontFamily = FontFamily.Serif,
                    fontSize = 25.sp
                )
            },
            text = {

                Column(
                    modifier = Modifier.verticalScroll(
                        rememberScrollState()
                    ),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    // Samma val som under Vem jag söker i Min profil
                    SearchFields(draftSearch, { draftSearch = it }, home, draftLocation)

                    TextButton(
                        onClick = {
                            draftSearch = SearchPreferences()
                            draftLocation.value = null
                        }
                    ) {
                        Text(
                            text = "Återställ filter",
                            color = RoseGold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        location.value = draftLocation.value
                        onSearchChange(draftSearch)
                        showFilters = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoseGold,
                        contentColor = Burgundy
                    )
                ) {
                    Text("Visa profiler")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showFilters = false }
                ) {
                    Text("Avbryt", color = Cream)
                }
            }
        )
    }

    // Dialog för svep åt höger
    if (showSwipeChoice && profile != null) {
        AlertDialog(
            onDismissRequest = {
                showSwipeChoice = false
            },
            containerColor = Bordeaux,
            title = {
                Text(
                    "Intresse för ${profile.name}",
                    color = RoseGold
                )
            },
            text = {
                Text(
                    "Vad vill du visa intresse för?",
                    color = Cream,
                    fontSize = 17.sp
                )
            },
            confirmButton = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InterestChoices { choose(it) }
                }
            }
        )
    }

    // Fullständig presentation
    if (showFullPresentation && profile != null) {
        AlertDialog(
            onDismissRequest = {
                showFullPresentation = false
            },
            containerColor = Bordeaux,
            title = {
                Text(profile.nameAndAge, color = RoseGold)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(
                        rememberScrollState()
                    ),
                    verticalArrangement =
                        Arrangement.spacedBy(16.dp)
                ) {

                    VerificationNote(profile)
                    Text(
                        text = profile.about.ifBlank { "${profile.name} har inte skrivit något om sig än." },
                        color = Cream,
                        fontSize = 18.sp,
                        lineHeight = 26.sp
                    )

                    if (profile.interests.isNotBlank()) {
                        Text(
                            text = "Intressen",
                            color = RoseGold,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = profile.interests,
                            color = Cream,
                            fontSize = 17.sp,
                            lineHeight = 25.sp
                        )
                    }

                    if (profile.isExample) {
                        Text(
                            text = "Exempelprofil, ingen riktig person.",
                            color = DustyRose,
                            fontSize = 15.sp
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showFullPresentation = false
                    }
                ) {
                    Text("Stäng", color = RoseGold, fontSize = 17.sp)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showFullPresentation = false
                        showSafety = true
                    }
                ) {
                    Text("Blockera eller anmäl", color = RoseGold, fontSize = 17.sp)
                }
            }
        )
    }

    // Blockera eller anmäl utan att ha matchat
    if (showSafety && profile != null) {
        SafetyDialog(
            name = profile.name,
            onBlock = {
                showSafety = false
                onBlock(profile)
            },
            onReport = {
                showSafety = false
                onReport(profile)
            },
            onDismiss = { showSafety = false }
        )
    }
}

// Bred guldfärgad knapp, till exempel när profilerna är slut
@Composable
private fun DiscoverButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = RoseGold,
            contentColor = Burgundy
        )
    ) {
        Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

// Förklarar vad bocken vid en medlem betyder
@Composable
internal fun VerificationNote(profile: Person) {
    if (profile.showEmailBadge) {
        Text("✓ E-post verifierad", color = RoseGold, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Text("Medlemmen har bekräftat sin e-postadress och profilen har godkänts. Vi har inte kontrollerat personens identitet.",
            color = Cream, fontSize = 16.sp, lineHeight = 23.sp)
    }
}
