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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

// Sidorna under fliken Träffar
sealed interface MeetupPage {
    data object List : MeetupPage
    data object Create : MeetupPage
    data class Detail(val id: String) : MeetupPage
    data class Chat(val id: String) : MeetupPage
}

// Fliken Träffar. isHidden säger om en person är blockerad åt något håll.
@Composable
internal fun MeetupsScreen(
    store: MeetupStore,
    status: MemberStatus,
    ownCity: String,
    ownCounty: String,
    page: MeetupPage,
    onPageChange: (MeetupPage) -> Unit,
    isHidden: (memberId: String) -> Boolean,
    loadMember: suspend (String) -> Person?,
    onShowVisibility: () -> Unit,
    onBlock: (Person) -> Unit,
    onReport: (Person) -> Unit,
    backHandler: @Composable (Boolean, () -> Unit) -> Unit
) {
    // Namnet som visas i träffar och grupper. Det finns när profilen är publicerad.
    val ownName = status.published?.name.orEmpty()

    fun goBack() = onPageChange(if (page is MeetupPage.Chat) MeetupPage.Detail(page.id) else MeetupPage.List)
    backHandler(page != MeetupPage.List) { goBack() }

    when (page) {
        MeetupPage.List -> MeetupList(store, status, ownCounty, isHidden, onPageChange, onShowVisibility)

        MeetupPage.Create -> MeetupForm(
            initial = MeetupDraft(city = ownCity, county = ownCounty),
            onSave = {
                store.create(ownName, it)
                onPageChange(MeetupPage.List)
            },
            onBack = { goBack() }
        )

        is MeetupPage.Detail -> {
            val meetup = store.find(page.id)?.takeIf { !isHidden(it.ownerId) }
            if (meetup == null) {
                // Träffen är borttagen eller hör till någon som är blockerad
                LaunchedEffect(page) { onPageChange(MeetupPage.List) }
            } else {
                MeetupDetail(
                    meetup = meetup,
                    store = store,
                    ownName = ownName,
                    canJoin = status.visible,
                    isHidden = isHidden,
                    loadMember = loadMember,
                    onOpenChat = { onPageChange(MeetupPage.Chat(meetup.id)) },
                    onShowVisibility = onShowVisibility,
                    onReport = onReport,
                    onBack = { goBack() }
                )
            }
        }

        is MeetupPage.Chat -> {
            val meetup = store.find(page.id)
            if (meetup == null || !store.isGoing(meetup) || isHidden(meetup.ownerId)) {
                LaunchedEffect(page) { onPageChange(MeetupPage.List) }
            } else {
                MeetupChat(meetup, store, ownName, isHidden, onBlock, onReport, onBack = { goBack() })
            }
        }
    }
}

// Listan med träffarna du ska på och andra som är på gång
@Composable
private fun MeetupList(
    store: MeetupStore,
    status: MemberStatus,
    ownCounty: String,
    isHidden: (String) -> Boolean,
    onOpen: (MeetupPage) -> Unit,
    onShowVisibility: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var onlyOwnCounty by remember { mutableStateOf(false) }

    // Listan hämtas på nytt varje gång fliken öppnas
    LaunchedEffect(status.visible) { if (status.visible) store.refresh() }

    val mine = store.mine.filter { !isHidden(it.ownerId) }
    val upcoming = store.upcoming.filter {
        !isHidden(it.ownerId) && (!onlyOwnCounty || it.county == ownCounty)
    }

    Column(
        Modifier.fillMaxSize().background(Burgundy).safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Träffar", color = RoseGold, fontFamily = FontFamily.Serif, fontSize = 30.sp)
        Text(
            "Gör något tillsammans, till exempel en promenad eller en fika.",
            color = DustyRose, fontSize = 16.sp, lineHeight = 23.sp
        )

        if (!store.isAvailable) {
            ProfileNote("Träffar finns inte på den här telefonen än.")
            return@Column
        }

        if (mine.isNotEmpty()) {
            Text("Du ska på", color = RoseGold, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            mine.forEach { meetup ->
                MeetupCard(meetup, unread = store.isUnread(meetup)) { onOpen(MeetupPage.Detail(meetup.id)) }
            }
        }

        // Bara medlemmar med synlig profil kan se och ordna träffar
        if (!status.visible) {
            ProfileNote("Visa din profil för att se och ordna träffar. De andra ska kunna se vem som kommer.")
            GoldButton("Visa min profil", onClick = onShowVisibility)
            return@Column
        }

        GoldButton("Ordna en träff", onClick = { onOpen(MeetupPage.Create) })
        Text("Kommande", color = RoseGold, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        if (ownCounty.isNotBlank()) {
            ChoiceRow(listOf(false, true), onlyOwnCounty, { if (it) ownCounty else "Hela Sverige" }) {
                onlyOwnCounty = it
            }
        }
        when {
            store.loadFailed -> {
                ProfileNote("Det gick inte att hämta träffarna. Kontrollera anslutningen och försök igen.")
                OutlineButton("Försök igen", onClick = { scope.launch { store.refresh() } })
            }
            upcoming.isNotEmpty() -> upcoming.forEach { meetup ->
                MeetupCard(meetup, unread = false) { onOpen(MeetupPage.Detail(meetup.id)) }
            }
            store.isLoading -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RoseGold)
            }
            else -> ProfileNote("Det finns inga träffar här just nu. Ordna gärna den första.")
        }
    }
}

// En träff i listan
@Composable
private fun MeetupCard(meetup: Meetup, unread: Boolean, onClick: () -> Unit) {
    Surface(onClick = onClick, color = Bordeaux, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                if (meetup.cancelled) "Inställd" else meetup.timeLabel(),
                color = RoseGold, fontSize = 16.sp, fontWeight = FontWeight.Bold
            )
            Text(meetup.title, color = Cream, fontSize = 20.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold)
            Text("${meetup.kind.label} · ${meetup.place}", color = Cream, fontSize = 16.sp, lineHeight = 23.sp)
            Text(
                "${meetup.participants.size} av ${meetup.maxPeople} ska med · Ordnas av ${meetup.ownerName}",
                color = DustyRose, fontSize = 15.sp, lineHeight = 21.sp
            )
            if (unread) {
                Text("Nytt i gruppen", color = RoseGold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
