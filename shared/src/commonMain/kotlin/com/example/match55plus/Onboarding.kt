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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Stegen för en ny medlem
internal enum class GuideStep(val title: String, val text: String) {
    You("Välkommen! Vem är du?", "Börja med ditt namn och gärna en bild. Ett förnamn räcker."),
    Place("Var bor du?", "Välj först län och sedan ort för att hitta människor i närheten."),
    About("Berätta lite om dig", "Några rader gör det lättare för andra att börja ett samtal."),
    Search("Vem vill du träffa?", "Du kan ändra det här när du vill."),
    Visible("Ska andra se dig?", "Du bestämmer själv. Tills du säger ja syns du inte för någon.");

    // Det som måste vara ifyllt för att gå vidare, eller null när allt är klart
    fun missing(draft: ProfileDraft): String? = when {
        this != You -> null
        draft.displayName.isBlank() -> "Skriv ditt namn först."
        draft.gender == null -> "Välj kvinna, man eller annat."
        else -> null
    }
}

// Hjälp i början. Visar ett steg i taget och sparar efter varje.
@Composable
internal fun OnboardingScreen(
    userId: String,
    own: OwnProfile,
    members: MemberStore,
    search: SearchPreferences,
    onSearchChange: (SearchPreferences) -> Unit,
    photoPicker: PhotoPicker?,
    notices: Notices?,
    backHandler: @Composable (Boolean, () -> Unit) -> Unit,
    onDone: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var step by remember { mutableStateOf(GuideStep.You) }
    var draft by remember { mutableStateOf(own.saved) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    // Uppdaterar uppgifterna och tar bort gamla felmeddelanden
    fun update(value: ProfileDraft) {
        draft = value
        error = ""
    }

    // Går till ett annat steg
    fun open(next: GuideStep) {
        error = ""
        step = next
    }

    // Sparar och går till nästa steg
    fun next() {
        if (busy) return
        val following = GuideStep.entries.getOrNull(step.ordinal + 1)
        val profile = draft.normalized().copy(goal = search.goal)
        val problem = step.missing(profile) ?: profile.validationError()
        when {
            following == null -> onDone()
            problem != null -> error = problem
            profile == own.saved -> open(following)
            else -> {
                busy = true
                scope.launch {
                    try {
                        own.save(profile)
                        draft = profile
                        open(following)
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        error = "Det gick inte att spara. Försök igen."
                    } finally {
                        busy = false
                    }
                }
            }
        }
    }

    // Telefonens tillbakaknapp går ett steg bakåt
    backHandler(true) { if (!busy && step.ordinal > 0) open(GuideStep.entries[step.ordinal - 1]) }

    // Varje steg börjar högst upp
    key(step) {
        Column(
            Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Steg ${step.ordinal + 1} av ${GuideStep.entries.size}",
                    color = DustyRose, fontSize = 16.sp, modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onDone, enabled = !busy, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(
                        if (step == GuideStep.Visible) "Stäng" else "Hoppa över",
                        color = RoseGold, fontSize = 17.sp
                    )
                }
            }
            StepBar(step.ordinal)
            Text(step.title, color = RoseGold, fontFamily = FontFamily.Serif, fontSize = 29.sp, lineHeight = 37.sp)
            Text(step.text, color = Cream, fontSize = 17.sp, lineHeight = 25.sp)

            when (step) {
                GuideStep.You -> {
                    ProfileField("Namn", draft.displayName, 50, !busy) { update(draft.copy(displayName = it)) }
                    Text("Jag är", color = RoseGold, fontSize = 18.sp)
                    ChoiceRow(Gender.entries, draft.gender, { it.label }, !busy) { update(draft.copy(gender = it)) }
                    PhotoFields(draft.photos, !busy, photoPicker, { busy = it }) { update(draft.copy(photos = it)) }
                }
                GuideStep.Place -> {
                    PlaceField(draft.city, draft.county, !busy) { city, county ->
                        update(draft.copy(city = city, county = county))
                    }
                    LoginLocationRow()
                }
                GuideStep.About -> {
                    ProfileField("Presentation (valfritt)", draft.introduction, 500, !busy, multiline = true) {
                        update(draft.copy(introduction = it))
                    }
                    Text("Intressen, välj upp till fem", color = RoseGold, fontSize = 18.sp)
                    InterestPicker(draft.interests, !busy) { update(draft.copy(interests = it)) }
                }
                GuideStep.Search -> SearchFields(search, onSearchChange, own.home)
                GuideStep.Visible -> {
                    VisibilityContent(
                        members = members,
                        profile = if (own.photoMissing) members.status.published
                        else own.saved.publicProfile(userId, own.age, search.goal),
                        photos = own.saved.photos,
                        onEditProfile = { open(GuideStep.You) },
                        onBusy = { busy = it }
                    )
                    if (notices != null) NoticeRow(notices)
                }
            }

            ProfileError(error)
            if (step != GuideStep.Visible) {
                GoldButton(if (busy) "Vänta…" else "Fortsätt", enabled = !busy, onClick = { next() })
            } else {
                val label = when {
                    members.status.visible -> "Börja titta"
                    members.status.review == ReviewStatus.Waiting -> "Klar"
                    else -> "Inte nu"
                }
                OutlineButton(label) { if (!busy) onDone() }
            }
        }
    }
}

// Visar hur långt man har kommit
@Composable
private fun StepBar(current: Int) {
    Row(
        Modifier.fillMaxWidth().clearAndSetSemantics { },
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        repeat(GuideStep.entries.size) { index ->
            Box(
                Modifier.weight(1f).height(7.dp)
                    .background(if (index <= current) RoseGold else Raspberry.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
            )
        }
    }
}
