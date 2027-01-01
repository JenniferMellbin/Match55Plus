package com.example.match55plus

import android.content.Context
import android.util.AtomicFile
import android.util.Base64
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

// Sparar den egna profilen som en fil i appens privata mapp på telefonen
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
            photos = readPhotos(json),
            pendingSync = json.optBoolean("pendingSync", false),
            // Äldre utkast saknar de här två
            gender = Gender.entries.find { it.name == json.optString("gender") },
            county = json.optString("county")
        )
    }

    // Äldre utkast har bara en bild och den ligger i photoBase64
    private fun readPhotos(json: JSONObject): List<String> {
        val photos = json.optJSONArray("photos")
        return if (photos != null) {
            List(photos.length()) { photos.getString(it) }
        } else {
            listOfNotNull(json.optString("photoBase64").takeIf { it.isNotBlank() })
        }
    }

    // Tar bort utkastet och bilderna från telefonen
    suspend fun delete(userId: String) = withContext(Dispatchers.IO) {
        fileFor(userId).delete()
    }

    // Tar bort utkastet vid utloggning. Här spelar det ingen roll om bilderna finns på kontot.
    override suspend fun forget(userId: String, photosAreOnAccount: Boolean) {
        delete(userId)
    }

    // Kontrollerar utkastet och sparar det på telefonen
    override suspend fun save(userId: String, draft: ProfileDraft) = withContext(Dispatchers.IO) {
        val profile = draft.normalized()
        require(profile.validationError() == null)
        check(directory.isDirectory || directory.mkdirs())
        val json = JSONObject()
            .put("pendingSync", profile.pendingSync)
            .put("photos", JSONArray(profile.photos))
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
