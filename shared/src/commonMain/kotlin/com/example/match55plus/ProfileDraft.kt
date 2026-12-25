package com.example.match55plus

// Intressena hålls åtskilda även när en person söker både kärlek och vänskap.
enum class RelationshipGoal(val label: String) {
    Love("Kärlek"),
    Friendship("Vänskap"),
    Both("Både kärlek och vänskap")
}

data class ProfileDraft(
    val displayName: String = "",
    val city: String = "",
    val introduction: String = "",
    val interests: String = "",
    val goal: RelationshipGoal? = null,
    val photoBase64: String? = null,
    val pendingSync: Boolean = false
) {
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
        goal == null -> "Välj om du söker kärlek, vänskap eller båda."
        else -> null
    }
}

// Utkast sparas per konto. Ingen profil publiceras genom denna tjänst.
interface ProfileDraftStore {
    suspend fun load(userId: String): ProfileDraft?
    suspend fun save(userId: String, draft: ProfileDraft)
    suspend fun loadResult(userId: String) = ProfileLoadResult(load(userId), ProfileSyncStatus.LocalOnly)
    suspend fun saveResult(userId: String, draft: ProfileDraft): ProfileSaveResult {
        save(userId, draft)
        return ProfileSaveResult(ProfileSyncStatus.LocalOnly)
    }
}

/** Status shown to the user; a local save is never reported as a cloud save. */
enum class ProfileSyncStatus { LocalOnly, CloudSaved }
data class ProfileLoadResult(val draft: ProfileDraft?, val status: ProfileSyncStatus)
data class ProfileSaveResult(val status: ProfileSyncStatus)
