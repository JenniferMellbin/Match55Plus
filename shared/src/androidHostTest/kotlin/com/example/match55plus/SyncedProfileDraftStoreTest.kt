package com.example.match55plus

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlin.test.*

class SyncedProfileDraftStoreTest {
    private val draft = ProfileDraft("Eva", goal = RelationshipGoal.Both, photos = listOf("photo"))

    @Test fun failedUploadSurvivesRestartAndDoesNotGetReplaced(): Unit = runBlocking {
        val local = MemoryStore()
        val remote = MemoryStore().apply { failSave = true; values["a"] = draft.copy(displayName = "Old") }
        val store = SyncedProfileDraftStore(local, remote)
        assertEquals(ProfileSyncStatus.LocalOnly, store.saveResult("a", draft).status)
        assertTrue(local.values.getValue("a").pendingSync)
        val restored = SyncedProfileDraftStore(local, remote).loadResult("a")
        assertEquals("Eva", restored.draft?.displayName)
        assertEquals(listOf("photo"), restored.draft?.photos)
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
        assertEquals(draft.copy(photos = emptyList()), restored.draft)
        assertEquals(listOf("photo"), local.values.getValue("a").photos)
        assertEquals(emptyList(), remote.values.getValue("a").photos)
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
        val remote = MemoryStore().apply { values["a"] = draft.copy(photos = emptyList()) }
        val local = MemoryStore().apply { values["a"] = draft }
        val store = SyncedProfileDraftStore(local, remote)
        store.saveResult("a", draft.copy(photos = emptyList()))
        assertEquals(emptyList(), store.loadResult("a").draft?.photos)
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
            values["a"] = draft.copy(displayName = "New name", photos = emptyList())
            values["b"] = draft.copy(photos = emptyList())
        }
        val store = SyncedProfileDraftStore(local, remote)
        val loaded = store.loadResult("a").draft
        assertEquals("New name", loaded?.displayName)
        assertEquals(listOf("photo"), loaded?.photos)
        assertEquals(loaded, local.values["a"])
        assertEquals(emptyList(), store.loadResult("b").draft?.photos)
    }

    @Test fun logoutOnlyRemovesWhatIsAlsoOnTheAccount(): Unit = runBlocking {
        val local = MemoryStore().apply { values["a"] = draft }
        val store = SyncedProfileDraftStore(local, MemoryStore())
        store.forget("a", photosAreOnAccount = false)
        assertEquals(draft, local.values["a"])
        local.values["a"] = draft.copy(pendingSync = true)
        store.forget("a", photosAreOnAccount = true)
        assertTrue("a" in local.values)
        local.values["a"] = draft
        store.forget("a", photosAreOnAccount = true)
        assertFalse("a" in local.values)
    }

    private class MemoryStore : ProfileDraftStore {
        override suspend fun forget(userId: String, photosAreOnAccount: Boolean) { values -= userId }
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
