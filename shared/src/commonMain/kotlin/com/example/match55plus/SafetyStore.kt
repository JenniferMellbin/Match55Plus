package com.example.match55plus

import androidx.compose.runtime.mutableStateListOf

// Orsakerna man kan välja när man anmäler någon
internal enum class ReportReason(val label: String) {
    FakeProfile("Falsk profil"),
    Money("Ber om pengar"),
    Threat("Otrevlig eller hotfull"),
    Pictures("Olämpliga bilder"),
    Underage("Under 55 år"),
    Other("Något annat")
}

// Håller reda på blockerade exempelprofiler. App.kt sparar dem på användarens konto.
// Anmälningar skickas inte ännu.
internal class SafetyStore {

    private val blockedProfiles = mutableStateListOf<ExampleProfile>()

    // Alla blockerade, den senaste först
    val blocked: List<ExampleProfile>
        get() = blockedProfiles.asReversed().toList()

    // Namnen i den form som sparas på kontot
    fun savedNames(): List<String> = blockedProfiles.map { it.name }

    // Lägger tillbaka sparade blockeringar när användaren loggar in
    fun restore(names: List<String>) {
        blockedProfiles.clear()
        blockedProfiles.addAll(names.mapNotNull { name -> exampleProfiles.find { it.name == name } })
    }

    // Kontrollerar om en person är blockerad
    fun isBlocked(profile: ExampleProfile): Boolean =
        blockedProfiles.any { it.name == profile.name }

    // Döljer personen i hela appen
    fun block(profile: ExampleProfile) {
        if (!isBlocked(profile)) blockedProfiles.add(profile)
    }

    // Visar personen igen. En matchning och ett samtal som fanns kommer tillbaka.
    fun unblock(profile: ExampleProfile) {
        blockedProfiles.removeAll { it.name == profile.name }
    }
}
