package com.example.match55plus

import androidx.compose.runtime.staticCompositionLocalOf

// Styr vilka funktioner som visas i respektive version.
data class AppFeatures(

    // Påhittade personer i Upptäck
    val examples: Boolean = true,

    // Inloggningen med testanvändaren
    val testLogin: Boolean = true,

    // Låtsasreklamen efter var tionde profil
    val pretendAds: Boolean = true,

    // Knapparna för inloggning med andra tjänster. Lägg till en tjänst i Released när den är påslagen i Firebase.
    val providers: Set<SocialProvider> = SocialProvider.entries.toSet()
) {
    companion object {
        // Så som riktiga medlemmar ser appen
        val Released = AppFeatures(examples = false, testLogin = false, pretendAds = false, providers = setOf(SocialProvider.Google))

        // Betaversionen har även märkta exempelprofiler
        val Beta = Released.copy(examples = true)
    }
}

// Når funktionerna från vilken sida som helst
internal val LocalAppFeatures = staticCompositionLocalOf { AppFeatures() }
