
package com.example.match55plus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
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

internal data class ExampleProfile(
    val name: String,
    val age: Int,
    val city: String,
    val about: String,
    val interests: String,
    val goal: RelationshipGoal,
    val photos: List<DrawableResource>,

    // Exempelpersonens eget val: vänskap, kärlek, båda eller null om hen inte valde dig
    val likesYouFor: RelationshipGoal?,
    val gender: Gender
)

private enum class DiscoveryFilter {
    ALL, LOVE, FRIENDSHIP
}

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
    store: DiscoveryStore,
    safety: SafetyStore,
    seeking: Seeking,
    onSeekingChange: (Seeking) -> Unit,
    onMatch: (ExampleMatch) -> Unit,
    onShowMatches: () -> Unit,
    onReport: (ExampleProfile) -> Unit,
    onReset: () -> Unit
) {

    // Aktiva sökfilter
    var minAge by remember { mutableIntStateOf(55) }
    var maxAge by remember { mutableIntStateOf(85) }
    var selectedFilter by remember {
        mutableStateOf(DiscoveryFilter.ALL)
    }

    var showFilters by remember { mutableStateOf(false) }

    // Profiler som matchar sökfiltret och som du inte har valt än
    val filteredProfiles = exampleProfiles.filter { profile ->
        val ageMatches = profile.age in minAge..maxAge

        val goalMatches = when (selectedFilter) {
            DiscoveryFilter.ALL -> true
            DiscoveryFilter.LOVE ->
                profile.goal == RelationshipGoal.Love ||
                        profile.goal == RelationshipGoal.Both
            DiscoveryFilter.FRIENDSHIP ->
                profile.goal == RelationshipGoal.Friendship ||
                        profile.goal == RelationshipGoal.Both
        }

        ageMatches && goalMatches && seeking.includes(profile.gender) &&
                !store.hasChosen(profile) && !safety.isBlocked(profile)
    }

    // Den första i listan visas. När du väljer försvinner den och nästa kommer fram.
    val profile = filteredProfiles.firstOrNull()
    val profileName = profile?.name

    var photoIndex by remember(profileName, minAge, maxAge, selectedFilter) {
        mutableIntStateOf(0)
    }

    var drag by remember(profileName, minAge, maxAge, selectedFilter) {
        mutableFloatStateOf(0f)
    }

    var showSwipeChoice by remember(profileName, minAge, maxAge, selectedFilter) {
        mutableStateOf(false)
    }

    var showFullPresentation by remember(profileName, minAge, maxAge, selectedFilter) {
        mutableStateOf(false)
    }

    var showSafety by remember(profileName, minAge, maxAge, selectedFilter) {
        mutableStateOf(false)
    }

    val threshold = with(LocalDensity.current) {
        90.dp.toPx()
    }

    // Sparar valet och går till nästa profil. Meddelar appen om det blev en matchning.
    fun choose(interest: RelationshipGoal?) {
        if (profile == null) return

        drag = 0f
        showSwipeChoice = false
        store.choose(profile, interest)?.let(onMatch)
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

        Text(
            text = "Exempelprofiler · Inga riktiga personer",
            color = DustyRose,
            fontSize = 15.sp
        )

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
                    .pointerInput(profileName, minAge, maxAge, selectedFilter) {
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

                    val currentPhoto =
                        profile.photos.getOrNull(photoIndex)
                            ?: profile.photos.first()

                    Image(
                        painter = painterResource(currentPhoto),
                        contentDescription = "Bild ${photoIndex + 1} av ${profile.name}",
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize()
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
                                    if (photoIndex < profile.photos.lastIndex) {
                                        photoIndex++
                                    }
                                }
                        )
                    }

                    // Strecken visar hur många bilder som finns och vilken som visas
                    if (profile.photos.size > 1) {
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
                            profile.photos.indices.forEach { imageIndex ->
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
                                text = "${profile.name}, ${profile.age}",
                                color = Cream,
                                fontSize = 32.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = profile.city,
                                color = Cream,
                                fontSize = 20.sp
                            )

                            Text(
                                text = "Söker ${profile.goal.label.lowercase()}",
                                color = RoseGold,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Medium
                            )

                            Text(
                                text = profile.about,
                                color = Cream,
                                fontSize = 18.sp,
                                lineHeight = 26.sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )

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
                val hiddenByFilter = exampleProfiles.any {
                    !store.hasChosen(it) && !safety.isBlocked(it)
                }

                Text(
                    text = if (hiddenByFilter) {
                        "Inga fler profiler matchar dina filter"
                    } else {
                        "Du har sett alla profiler"
                    },
                    color = Cream,
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center
                )

                if (hiddenByFilter) {
                    DiscoverButton("Ändra filter") { showFilters = true }
                }

                if (store.matches.any { !safety.isBlocked(it.profile) }) {
                    DiscoverButton("Se dina matchningar", onClick = onShowMatches)
                }

                if (store.hasSkipped) {
                    TextButton(
                        onClick = { store.showSkippedAgain() },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = "Visa överhoppade igen",
                            color = RoseGold,
                            fontSize = 17.sp
                        )
                    }
                }

                // Börjar om från början när alla profiler är slut
                if (!hiddenByFilter) {
                    ResetExamplesButton(onReset, label = "Börja om igen")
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

        var draftMinAge by remember {
            mutableFloatStateOf(minAge.toFloat())
        }

        var draftMaxAge by remember {
            mutableFloatStateOf(maxAge.toFloat())
        }

        var draftFilter by remember {
            mutableStateOf(selectedFilter)
        }

        var draftSeeking by remember { mutableStateOf(seeking) }

        AlertDialog(
            onDismissRequest = { showFilters = false },
            containerColor = Bordeaux,
            title = {
                Text(
                    text = "Sökpreferenser",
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

                    Text(
                        text = "Ålder",
                        color = Cream,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Från ${draftMinAge.toInt()} år",
                        color = RoseGold
                    )

                    Slider(
                        value = draftMinAge,
                        onValueChange = {
                            draftMinAge = it.coerceAtMost(draftMaxAge)
                        },
                        valueRange = 55f..100f,
                        steps = 44,
                        colors = SliderDefaults.colors(
                            thumbColor = RoseGold,
                            activeTrackColor = RoseGold,
                            inactiveTrackColor = DustyRose
                        )
                    )

                    Text(
                        text = "Till ${draftMaxAge.toInt()} år",
                        color = RoseGold
                    )

                    Slider(
                        value = draftMaxAge,
                        onValueChange = {
                            draftMaxAge = it.coerceAtLeast(draftMinAge)
                        },
                        valueRange = 55f..100f,
                        steps = 44,
                        colors = SliderDefaults.colors(
                            thumbColor = RoseGold,
                            activeTrackColor = RoseGold,
                            inactiveTrackColor = DustyRose
                        )
                    )

                    HorizontalDivider(
                        color = DustyRose.copy(alpha = 0.3f)
                    )

                    Text(
                        text = "Vad söker du?",
                        color = Cream,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    FilterChoice(
                        label = "❤️ Kärlek",
                        selected = draftFilter == DiscoveryFilter.LOVE,
                        onClick = {
                            draftFilter = DiscoveryFilter.LOVE
                        }
                    )

                    FilterChoice(
                        label = "🤝 Vänskap",
                        selected = draftFilter == DiscoveryFilter.FRIENDSHIP,
                        onClick = {
                            draftFilter = DiscoveryFilter.FRIENDSHIP
                        }
                    )

                    FilterChoice(
                        label = "💕 Båda",
                        selected = draftFilter == DiscoveryFilter.ALL,
                        onClick = {
                            draftFilter = DiscoveryFilter.ALL
                        }
                    )

                    HorizontalDivider(
                        color = DustyRose.copy(alpha = 0.3f)
                    )

                    // Samma inställning som i Min profil
                    Text(
                        text = "Vem vill du träffa?",
                        color = Cream,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    SeekingChoice(draftSeeking, onSelect = { draftSeeking = it })

                    HorizontalDivider(
                        color = DustyRose.copy(alpha = 0.3f)
                    )

                    Text(
                        text = "Avstånd",
                        color = Cream,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Kommer snart när platsuppgifter finns tillgängliga.",
                        color = DustyRose,
                        fontSize = 13.sp
                    )

                    TextButton(
                        onClick = {
                            draftMinAge = 55f
                            draftMaxAge = 85f
                            draftFilter = DiscoveryFilter.ALL
                            draftSeeking = Seeking.Both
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
                        minAge = draftMinAge.toInt()
                        maxAge = draftMaxAge.toInt()
                        selectedFilter = draftFilter
                        onSeekingChange(draftSeeking)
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
                Text(
                    "${profile.name}, ${profile.age}",
                    color = RoseGold
                )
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
                        text = profile.about,
                        color = Cream,
                        fontSize = 18.sp,
                        lineHeight = 26.sp
                    )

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

                    Text(
                        text = "Exempelprofil, ingen riktig person.",
                        color = DustyRose,
                        fontSize = 15.sp
                    )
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
                safety.block(profile)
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

// Ett val i filterrutan, med en bock när det är valt
@Composable
private fun FilterChoice(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = if (selected) RoseGold else Burgundy,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = if (selected) Burgundy else Cream,
                modifier = Modifier.weight(1f),
                fontSize = 16.sp
            )

            if (selected) {
                Text(
                    text = "✓",
                    color = Burgundy,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
