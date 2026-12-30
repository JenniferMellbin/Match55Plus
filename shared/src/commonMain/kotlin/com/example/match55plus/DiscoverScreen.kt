
package com.example.match55plus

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
import androidx.compose.ui.text.style.TextOverflow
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
    )
)

// Visar en profil i taget. Användaren kan hoppa över eller välja vänskap eller kärlek.
@Composable
internal fun DiscoverScreen(
    people: List<Person>,
    store: DiscoveryStore,
    safety: SafetyStore,
    members: MemberStore,
    hasMatches: Boolean,
    search: SearchPreferences,
    onSearchChange: (SearchPreferences) -> Unit,
    own: OwnProfile,
    onHomeChange: (city: String, county: String) -> Unit,
    onChoose: (Person, RelationshipGoal?) -> Unit,
    onShowMatches: () -> Unit,
    onShowVisibility: () -> Unit,
    onBlock: (Person) -> Unit,
    onReport: (Person) -> Unit
) {

    var showFilters by remember { mutableStateOf(false) }

    // Alla som du inte har valt än, och de av dem som passar in på det du söker
    val remaining = people.filter { !store.hasChosen(it) && !safety.isBlocked(it) }
    val filteredProfiles = remaining.filter { search.matches(it, own.home) }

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
            .background(Burgundy)
            .safeDrawingPadding()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        // Sidans rubrik och filterknapp
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Upptäck",
                color = RoseGold,
                fontFamily = FontFamily.Serif,
                fontSize = 28.sp,
                modifier = Modifier.weight(1f)
            )

            TextButton(
                onClick = { showFilters = true }
            ) {
                Text(
                    text = "⚙ Filter",
                    color = RoseGold,
                    fontSize = 16.sp
                )
            }
        }

        // Den som inte visar sin egen profil kan inte heller se andra medlemmar
        if (!members.status.visible) {
            Surface(
                onClick = onShowVisibility,
                color = Bordeaux,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier.heightIn(min = 52.dp).padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Du syns inte för andra än. Visa din profil för att träffa medlemmar.",
                        color = Cream, fontSize = 15.sp, lineHeight = 21.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text("›", color = RoseGold, fontSize = 26.sp)
                }
            }
        }

        if (profile?.isExample == true) {
            Text(
                text = "Exempelprofil · Ingen riktig person",
                color = DustyRose,
                fontSize = 15.sp
            )
        }

        if (profile != null) {

            Surface(
                color = Bordeaux,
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

                    // Mörk toning för läsbar text
                    if (photoIndex == 0) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        0f to Color.Transparent,
                                        0.34f to Color.Transparent,
                                        0.62f to Burgundy.copy(alpha = 0.8f),
                                        1f to Burgundy.copy(alpha = 0.98f)
                                    )
                                )
                        )
                    }

                    // Tryck vänster/höger för bildbyte
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                bottom = if (photoIndex == 0) 230.dp else 0.dp
                            )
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

                    // Presentation endast på första bilden
                    if (photoIndex == 0) {

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                text = profile.nameAndAge,
                                color = Cream,
                                fontSize = 32.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold
                            )

                            if (profile.place.isNotEmpty()) {
                                Text(
                                    text = profile.place,
                                    color = Cream,
                                    fontSize = 20.sp
                                )
                            }

                            Text(
                                text = "Söker ${profile.goal.label.lowercase()}",
                                color = RoseGold,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Medium
                            )

                            if (profile.about.isNotBlank()) {
                                Text(
                                    text = profile.about,
                                    color = Cream,
                                    fontSize = 18.sp,
                                    lineHeight = 26.sp,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    showFullPresentation = true
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.5.dp, RoseGold)
                            ) {
                                Text(
                                    text = "Visa mer om ${profile.name}",
                                    color = RoseGold,
                                    fontSize = 17.sp
                                )
                            }
                        }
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
                        else -> "Du har sett alla profiler"
                    },
                    color = Cream,
                    fontSize = 22.sp,
                    lineHeight = 30.sp,
                    textAlign = TextAlign.Center
                )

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
                onFriendship = {
                    choose(RelationshipGoal.Friendship)
                },
                onLove = {
                    choose(RelationshipGoal.Love)
                },
                onBoth = {
                    choose(RelationshipGoal.Both)
                }
            )
        }
    }

    // Filterdialog
    if (showFilters) {

        // Ändringarna gäller först när man trycker på Visa profiler
        var draftSearch by remember { mutableStateOf(search) }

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
                    SearchFields(draftSearch, onChange = { draftSearch = it }, own.saved, onHomeChange)

                    TextButton(
                        onClick = {
                            draftSearch = SearchPreferences()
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
                    DiscoverButton("Vänskap") {
                        choose(RelationshipGoal.Friendship)
                    }
                    DiscoverButton("Kärlek") {
                        choose(RelationshipGoal.Love)
                    }
                    DiscoverButton("Båda") {
                        choose(RelationshipGoal.Both)
                    }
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
