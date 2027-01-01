package com.example.match55plus

import kotlinx.coroutines.CancellationException

/** Keep unfinished uploads on disk, including across app restarts. */
class SyncedProfileDraftStore(
    private val local: ProfileDraftStore,
    private val remote: ProfileDraftStore
) : ProfileDraftStore {
    // Hämtar bara själva utkastet
    override suspend fun load(userId: String) = loadResult(userId).draft

    // Sparar utkastet utan att lämna besked om var
    override suspend fun save(userId: String, draft: ProfileDraft) { saveResult(userId, draft) }

    // Hämtar från kontot när det går, annars från telefonen
    override suspend fun loadResult(userId: String): ProfileLoadResult {
        val cached = local.load(userId)
        // En nyare ändring på telefonen får aldrig ersättas av en äldre från kontot
        if (cached?.pendingSync == true) return ProfileLoadResult(cached, ProfileSyncStatus.LocalOnly)
        return try {
            val cloud = remote.load(userId)
            if (cloud == null) {
                ProfileLoadResult(cached, ProfileSyncStatus.LocalOnly)
            } else {
                val merged = cloud.copy(photos = cached?.photos.orEmpty(), pendingSync = false)
                local.save(userId, merged)
                ProfileLoadResult(merged, ProfileSyncStatus.CloudSaved)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            if (cached == null) throw error
            ProfileLoadResult(cached, ProfileSyncStatus.LocalOnly)
        }
    }

    // Sparar först på telefonen och sedan på kontot
    override suspend fun saveResult(userId: String, draft: ProfileDraft): ProfileSaveResult {
        val pending = draft.normalized().copy(pendingSync = true)
        local.save(userId, pending)
        return try {
            remote.save(userId, pending.copy(photos = emptyList(), pendingSync = false))
            local.save(userId, pending.copy(pendingSync = false))
            ProfileSaveResult(ProfileSyncStatus.CloudSaved)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            ProfileSaveResult(ProfileSyncStatus.LocalOnly)
        }
    }

    // Ändringar som inte är skickade och bilder som inte finns på kontot skulle annars gå förlorade
    override suspend fun forget(userId: String, photosAreOnAccount: Boolean) {
        val cached = local.load(userId) ?: return
        if (cached.pendingSync || (cached.photos.isNotEmpty() && !photosAreOnAccount)) return
        local.forget(userId, photosAreOnAccount)
    }
}
