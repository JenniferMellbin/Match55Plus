package com.example.match55plus

import androidx.compose.runtime.mutableStateListOf

// Orsakerna man kan välja när man anmäler någon
enum class ReportReason(val label: String) {
    FakeProfile("Falsk profil"),
    Money("Ber om pengar"),
    Threat("Otrevlig eller hotfull"),
    Pictures("Olämpliga bilder"),
    Underage("Under 55 år"),
    Other("Något annat")
}

// En blockerad person. Namnet sparas så att det går att ångra sig senare.
data class BlockedPerson(val id: String, val name: String)

// Håller reda på vilka användaren har blockerat. App.kt sparar listan på användarens konto.
internal class SafetyStore {

    private val blockedPeople = mutableStateListOf<BlockedPerson>()

    // Alla blockerade, den senaste först
    val blocked: List<BlockedPerson>
        get() = blockedPeople.asReversed().toList()

    // Listan i den form som sparas på kontot
    fun savedBlocks(): List<BlockedPerson> = blockedPeople.toList()

    // Lägger tillbaka sparade blockeringar när användaren loggar in
    fun restore(saved: List<BlockedPerson>) {
        blockedPeople.clear()
        blockedPeople.addAll(saved)
    }

    // Kontrollerar om en person är blockerad
    fun isBlocked(profile: Person): Boolean = blockedPeople.any { it.id == profile.id }

    // Döljer personen i hela appen
    fun block(profile: Person) {
        if (!isBlocked(profile)) blockedPeople.add(BlockedPerson(profile.id, profile.name))
    }

    // Visar personen igen. En matchning och ett samtal som fanns kommer tillbaka.
    fun unblock(person: BlockedPerson) {
        blockedPeople.removeAll { it.id == person.id }
    }
}
