package com.example.match55plus

// Intressena hålls åtskilda även när en person söker både kärlek och vänskap.
enum class RelationshipGoal(val label: String) {
    Love("Kärlek"),
    Friendship("Vänskap"),
    Both("Både kärlek och vänskap")
}

// Så många bilder får man ha i sin profil. Samma gräns finns i firestore.rules.
const val MAX_PHOTOS = 3

// Den egna profilen så som man fyller i den under Om mig
data class ProfileDraft(
    val displayName: String = "",
    val city: String = "",
    val introduction: String = "",
    val interests: String = "",
    val goal: RelationshipGoal? = null,
    // Högst tre bilder. Den första är profilbilden.
    val photos: List<String> = emptyList(),
    val pendingSync: Boolean = false,
    val gender: Gender? = null,
    val county: String = ""
) {
    // Tar bort onödiga mellanslag i början och slutet av texterna
    fun normalized() = copy(
        displayName = displayName.trim(),
        city = city.trim(),
        introduction = introduction.trim(),
        interests = interests.trim()
    )

    // Gränserna gäller även vid sparande, inte bara i textfälten.
    fun validationError(): String? = when {
        displayName.isBlank() -> "Ange namnet du vill visa i din profil."
        displayName.length > 50 -> "Profilnamnet får innehålla högst 50 tecken."
        city.length > 80 -> "Orten får innehålla högst 80 tecken."
        introduction.length > 500 -> "Presentationen får innehålla högst 500 tecken."
        interests.length > 200 -> "Intressena får innehålla högst 200 tecken."
        photos.size > MAX_PHOTOS -> "Du kan ha högst $MAX_PHOTOS bilder."
        goal == null -> "Välj om du söker kärlek, vänskap eller båda."
        else -> null
    }
}

// Utkast sparas per konto. Det andra ser publiceras i MemberService.
interface ProfileDraftStore {
    // Hämtar användarens utkast, eller null om det inte finns något
    suspend fun load(userId: String): ProfileDraft?

    // Sparar användarens utkast
    suspend fun save(userId: String, draft: ProfileDraft)

    // Hämtar utkastet och berättar om det kommer från kontot eller telefonen
    suspend fun loadResult(userId: String) = ProfileLoadResult(load(userId), ProfileSyncStatus.LocalOnly)

    // Sparar utkastet och berättar var det sparades
    suspend fun saveResult(userId: String, draft: ProfileDraft): ProfileSaveResult {
        save(userId, draft)
        return ProfileSaveResult(ProfileSyncStatus.LocalOnly)
    }

    // Tar bort utkastet från telefonen vid utloggning. Det som bara finns på telefonen ligger kvar.
    suspend fun forget(userId: String, photosAreOnAccount: Boolean) = Unit
}

// Var profilen är sparad. Det som bara finns på telefonen visas aldrig som sparat på kontot.
enum class ProfileSyncStatus { LocalOnly, CloudSaved }

// Det hämtade utkastet och varifrån det kom
data class ProfileLoadResult(val draft: ProfileDraft?, val status: ProfileSyncStatus)

// Var utkastet sparades: på kontot eller bara på telefonen
data class ProfileSaveResult(val status: ProfileSyncStatus)
