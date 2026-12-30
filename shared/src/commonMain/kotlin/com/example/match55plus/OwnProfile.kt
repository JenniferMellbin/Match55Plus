package com.example.match55plus

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.time.Clock
import kotlinx.coroutines.CancellationException
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

// Den egna profilen så som den är sparad. Hämtas vid inloggningen och används på flera sidor.
internal class OwnProfile(
    private val userId: String,
    private val drafts: ProfileDraftStore?,
    private val birthDates: BirthDateStore?
) {
    // Det som är sparat just nu
    var saved by mutableStateOf(ProfileDraft())
        private set

    // Orten där man bor, eller null när den inte är vald
    val home: Place? get() = findPlace(saved.city, saved.county)

    // Åldern räknas ut från födelsedatumet. Utan datum visas bara namnet.
    var age by mutableStateOf<Int?>(null)
        private set

    var isLoading by mutableStateOf(drafts != null)
        private set
    var loadFailed by mutableStateOf(false)
        private set

    // Texten finns på telefonen men har inte kommit fram till kontot
    var onlyOnPhone by mutableStateOf(false)
        private set

    // Sant på en ny telefon när bilderna inte gick att hämta. Då får profilen inte publiceras utan dem.
    var photoMissing by mutableStateOf(false)
        private set

    // Hämtar profilen och åldern
    suspend fun load() {
        isLoading = true
        loadFailed = false
        try {
            val result = checkNotNull(drafts).loadResult(userId)
            saved = result.draft ?: ProfileDraft()
            onlyOnPhone = result.draft != null && result.status == ProfileSyncStatus.LocalOnly
            val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
            age = birthDates?.load(userId)?.let { calculateAge(it, today) }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            loadFailed = true
        } finally {
            isLoading = false
        }
    }

    // Sparar profilen. Kastar ett fel om den inte ens kunde sparas på telefonen.
    suspend fun save(profile: ProfileDraft) {
        val result = checkNotNull(drafts).saveResult(userId, profile)
        saved = profile
        onlyOnPhone = result.status == ProfileSyncStatus.LocalOnly
        photoMissing = false
    }

    // Hämtar tillbaka bilderna som andra ser, till exempel på en ny telefon
    suspend fun restorePhotos(loadPhotos: suspend () -> List<String>) {
        if (loadFailed || saved.photos.isNotEmpty() || saved.displayName.isBlank()) return
        photoMissing = true
        try {
            val photos = loadPhotos()
            if (photos.isEmpty()) photoMissing = false else save(saved.copy(photos = photos))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // Bilderna saknas tills nästa gång appen startar
        }
    }
}
