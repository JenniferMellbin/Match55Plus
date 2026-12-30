package com.example.match55plus

// Ett val i Upptäck. goal är null när profilen hoppades över.
data class SavedChoice(
    val id: String,
    val goal: RelationshipGoal?,
    val unmatched: Boolean = false,

    // Har valet kommit fram? Gäller bara riktiga medlemmar.
    val sent: Boolean = true
)

// Allt som ska finnas kvar när appen stängs
data class MemberActivity(
    val choices: List<SavedChoice> = emptyList(),
    val blocked: List<BlockedPerson> = emptyList(),
    val search: SearchPreferences = SearchPreferences()
)

// Sparar valen, blockeringarna och vem man söker privat på användarens konto
interface MemberActivityStore {

    // Hämtar det sparade. Ett nytt konto får tomma listor.
    suspend fun load(userId: String): MemberActivity

    // Ersätter det som var sparat tidigare
    suspend fun save(userId: String, activity: MemberActivity)
}
