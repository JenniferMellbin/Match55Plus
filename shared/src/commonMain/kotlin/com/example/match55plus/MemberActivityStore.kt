package com.example.match55plus

// Ett sparat val i Upptäck. goal är null när profilen hoppades över.
data class SavedChoice(
    val name: String,
    val goal: RelationshipGoal?,
    val unmatched: Boolean = false
)

// Allt som ska finnas kvar när appen stängs. Matchningarna räknas ut från valen.
data class MemberActivity(
    val choices: List<SavedChoice> = emptyList(),
    val blocked: List<String> = emptyList(),
    val seeking: Seeking = Seeking.Both
)

// Sparar valen, blockeringarna och vem man vill träffa privat på användarens konto
interface MemberActivityStore {

    // Hämtar det sparade. Ett nytt konto får tomma listor.
    suspend fun load(userId: String): MemberActivity

    // Ersätter det som var sparat tidigare
    suspend fun save(userId: String, activity: MemberActivity)
}
