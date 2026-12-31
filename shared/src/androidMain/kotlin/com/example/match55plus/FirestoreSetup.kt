package com.example.match55plus

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MemoryCacheSettings

// Gör så att profiler och meddelanden bara ligger i minnet och aldrig sparas som filer i telefonen.
// Då finns inget kvar att läsa när någon har loggat ut eller lånar telefonen.
object FirestoreSetup {
    private var done = false

    // Måste köras innan något hämtas från Firestore
    @Synchronized
    fun configure(context: Context) {
        if (done) return
        done = true

        // Tar bort filen som äldre versioner av appen sparade
        context.databaseList().filter { it.startsWith("firestore.") }.forEach { context.deleteDatabase(it) }

        FirebaseFirestore.getInstance().firestoreSettings = FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build())
            .build()
    }
}
