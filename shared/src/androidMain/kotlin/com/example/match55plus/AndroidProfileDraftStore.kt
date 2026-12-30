package com.example.match55plus

import android.content.Context
import android.util.AtomicFile
import android.util.Base64
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class AndroidProfileDraftStore(context: Context) : ProfileDraftStore {
    // Utkasten ligger privat i appen och tas inte med i Androids molnbackup.
    private val directory = File(context.applicationContext.noBackupFilesDir, "profile_drafts")

    // Tar fram filen där användarens profilutkast ligger
    private fun fileFor(userId: String): AtomicFile {
        require(userId.isNotBlank())
        val filename = Base64.encodeToString(
            userId.toByteArray(Charsets.UTF_8),
            Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
        )
        return AtomicFile(File(directory, "$filename.json"))
    }

    // Läser utkastet från telefonen, eller null om det inte finns något
    override suspend fun load(userId: String): ProfileDraft? = withContext(Dispatchers.IO) {
        val file = fileFor(userId)
        if (!file.baseFile.exists()) return@withContext null
        val json = JSONObject(file.openRead().bufferedReader(Charsets.UTF_8).use { it.readText() })
        ProfileDraft(
            displayName = json.getString("displayName"),
            city = json.getString("city"),
            introduction = json.getString("introduction"),
            interests = json.getString("interests"),
            goal = RelationshipGoal.valueOf(json.getString("goal")),
            photoBase64 = json.optString("photoBase64").takeIf { it.isNotBlank() },
            pendingSync = json.optBoolean("pendingSync", false),
            // Äldre utkast saknar de här två
            gender = Gender.entries.find { it.name == json.optString("gender") },
            county = json.optString("county")
        )
    }

    // Tar bort utkastet och bilden från telefonen
    suspend fun delete(userId: String) = withContext(Dispatchers.IO) {
        fileFor(userId).delete()
    }

    // Kontrollerar utkastet och sparar det på telefonen
    override suspend fun save(userId: String, draft: ProfileDraft) = withContext(Dispatchers.IO) {
        val profile = draft.normalized()
        require(profile.validationError() == null)
        check(directory.isDirectory || directory.mkdirs())
        val json = JSONObject()
            .put("pendingSync", profile.pendingSync)
            .put("photoBase64", profile.photoBase64)
            .put("displayName", profile.displayName)
            .put("city", profile.city)
            .put("introduction", profile.introduction)
            .put("interests", profile.interests)
            .put("goal", requireNotNull(profile.goal).name)
            .put("gender", profile.gender?.name)
            .put("county", profile.county)
        val file = fileFor(userId)
        val output = file.startWrite()
        try {
            output.write(json.toString().toByteArray(Charsets.UTF_8))
            file.finishWrite(output)
        } catch (error: Exception) {
            file.failWrite(output)
            throw error
        }
    }
}
