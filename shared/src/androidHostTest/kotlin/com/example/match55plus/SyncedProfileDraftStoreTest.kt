package com.example.match55plus

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlin.test.*

class SyncedProfileDraftStoreTest {
    private val draft = ProfileDraft("Eva", goal = RelationshipGoal.Both, photoBase64 = "photo")

    @Test fun failedUploadSurvivesRestartAndDoesNotGetReplaced(): Unit = runBlocking {
        val local = MemoryStore()
        val remote = MemoryStore().apply { failSave = true; values["a"] = draft.copy(displayName = "Old") }
        val store = SyncedProfileDraftStore(local, remote)
        assertEquals(ProfileSyncStatus.LocalOnly, store.saveResult("a", draft).status)
        assertTrue(local.values.getValue("a").pendingSync)
        val restored = SyncedProfileDraftStore(local, remote).loadResult("a")
        assertEquals("Eva", restored.draft?.displayName)
        assertEquals("photo", restored.draft?.photoBase64)
        assertEquals(ProfileSyncStatus.LocalOnly, restored.status)
    }

    @Test fun retryConfirmsCloudAndNewDeviceRestoresImage(): Unit = runBlocking {
        val local = MemoryStore()
        val remote = MemoryStore().apply { failSave = true }
        val store = SyncedProfileDraftStore(local, remote)
        store.saveResult("a", draft)
        remote.failSave = false
        assertEquals(ProfileSyncStatus.CloudSaved, store.saveResult("a", draft).status)
        assertFalse(local.values.getValue("a").pendingSync)
        val restored = SyncedProfileDraftStore(MemoryStore(), remote).loadResult("a")
        assertEquals(draft, restored.draft)
        assertEquals(ProfileSyncStatus.CloudSaved, restored.status)
    }

    @Test fun oldLocalDraftIsRetainedWhenCloudIsEmpty(): Unit = runBlocking {
        val local = MemoryStore().apply { values["a"] = draft }
        val remote = MemoryStore()
        assertEquals(draft, SyncedProfileDraftStore(local, remote).loadResult("a").draft)
        assertTrue(remote.values.isEmpty())
    }

    @Test fun failedReadWithoutLocalCopyDoesNotShowBlankProfile(): Unit = runBlocking {
        val remote = MemoryStore().apply { failLoad = true }
        assertFailsWith<IllegalStateException> { SyncedProfileDraftStore(MemoryStore(), remote).loadResult("a") }
    }

    @Test fun failedReadUsesOnlyTheSameAccountsLocalCopy(): Unit = runBlocking {
        val local = MemoryStore().apply { values["a"] = draft }
        val remote = MemoryStore().apply { failLoad = true }
        val store = SyncedProfileDraftStore(local, remote)
        assertEquals(draft, store.loadResult("a").draft)
        assertFailsWith<IllegalStateException> { store.loadResult("b") }
    }

    @Test fun removingImageIsSavedRemotely(): Unit = runBlocking {
        val remote = MemoryStore().apply { values["a"] = draft }
        SyncedProfileDraftStore(MemoryStore(), remote).saveResult("a", draft.copy(photoBase64 = null))
        assertNull(remote.values.getValue("a").photoBase64)
    }

    @Test fun cancellationPreservesPendingDraft(): Unit = runBlocking {
        val local = MemoryStore()
        val remote = object : ProfileDraftStore {
            override suspend fun load(userId: String): ProfileDraft? = null
            override suspend fun save(userId: String, draft: ProfileDraft) { throw CancellationException() }
        }
        assertFailsWith<CancellationException> { SyncedProfileDraftStore(local, remote).saveResult("a", draft) }
        assertTrue(local.values.getValue("a").pendingSync)
    }

    private class MemoryStore : ProfileDraftStore {
        val values = mutableMapOf<String, ProfileDraft>()
        var failLoad = false
        var failSave = false
        override suspend fun load(userId: String): ProfileDraft? {
            check(!failLoad)
            return values[userId]
        }
        override suspend fun save(userId: String, draft: ProfileDraft) {
            check(!failSave)
            values[userId] = draft
        }
    }
}
