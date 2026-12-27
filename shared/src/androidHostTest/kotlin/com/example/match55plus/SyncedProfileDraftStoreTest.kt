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

    @Test fun retrySavesTextButKeepsImageOnlyOnOriginalDevice(): Unit = runBlocking {
        val local = MemoryStore()
        val remote = MemoryStore().apply { failSave = true }
        val store = SyncedProfileDraftStore(local, remote)
        store.saveResult("a", draft)
        remote.failSave = false
        assertEquals(ProfileSyncStatus.CloudSaved, store.saveResult("a", draft).status)
        assertFalse(local.values.getValue("a").pendingSync)
        val restored = SyncedProfileDraftStore(MemoryStore(), remote).loadResult("a")
        assertEquals(draft.copy(photoBase64 = null), restored.draft)
        assertEquals("photo", local.values.getValue("a").photoBase64)
        assertNull(remote.values.getValue("a").photoBase64)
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

    @Test fun removedLocalImageIsNotRestoredFromCloud(): Unit = runBlocking {
        val remote = MemoryStore().apply { values["a"] = draft.copy(photoBase64 = null) }
        val local = MemoryStore().apply { values["a"] = draft }
        val store = SyncedProfileDraftStore(local, remote)
        store.saveResult("a", draft.copy(photoBase64 = null))
        assertNull(store.loadResult("a").draft?.photoBase64)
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

    @Test fun refreshingTextPreservesOnlyThisAccountsLocalImage(): Unit = runBlocking {
        val local = MemoryStore().apply { values["a"] = draft }
        val remote = MemoryStore().apply {
            values["a"] = draft.copy(displayName = "New name", photoBase64 = null)
            values["b"] = draft.copy(photoBase64 = null)
        }
        val store = SyncedProfileDraftStore(local, remote)
        val loaded = store.loadResult("a").draft
        assertEquals("New name", loaded?.displayName)
        assertEquals("photo", loaded?.photoBase64)
        assertEquals(loaded, local.values["a"])
        assertNull(store.loadResult("b").draft?.photoBase64)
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
