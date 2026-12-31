package com.example.match55plus

import androidx.compose.runtime.mutableStateListOf

// Så många val sparas på kontot
internal const val MAX_SAVED_CHOICES = 500

// Räknar ut vad två personer har gemensamt, eller null om det inte blir en matchning.
// Den som har valt båda matchar med både vänskap och kärlek.
internal fun commonGoal(mine: RelationshipGoal?, theirs: RelationshipGoal?): RelationshipGoal? = when {
    mine == null || theirs == null -> null
    mine == theirs -> mine
    mine == RelationshipGoal.Both -> theirs
    theirs == RelationshipGoal.Both -> mine
    else -> null
}

// Håller reda på valen i Upptäck. App.kt sparar dem på användarens konto.
// Exempelpersonernas egna val finns i likesYouFor. Matchningar med medlemmar finns i MemberStore.
internal class DiscoveryStore {

    private val choices = mutableStateListOf<SavedChoice>()

    // Matchningarna med exempelpersoner, den senaste först
    val matches: List<Match>
        get() = choices.mapNotNull { exampleMatch(it) }.asReversed()

    // Så många profiler har användaren tagit ställning till
    val choiceCount: Int
        get() = choices.size

    // Valen av medlemmar som inte har kommit fram än
    val unsentChoices: List<SavedChoice>
        get() = choices.filter { !it.sent && !it.unmatched }

    // Det blir en matchning bara när båda har valt varandra för samma sak
    private fun exampleMatch(choice: SavedChoice): Match? {
        if (choice.unmatched) return null
        val person = exampleProfiles.find { it.id == choice.id } ?: return null
        return commonGoal(choice.goal, person.example?.likesYouFor)?.let { Match(person, it) }
    }

    // Får personen visas igen? Inte matchningar och inte den man har avmatchat.
    private fun canReturn(choice: SavedChoice, matchedMembers: Set<String>): Boolean =
        !choice.unmatched && choice.id !in matchedMembers && exampleMatch(choice) == null

    // Finns det någon att visa igen?
    fun canStartOver(matchedMembers: Set<String> = emptySet()): Boolean =
        choices.any { canReturn(it, matchedMembers) }

    // Visar alla igen som det inte blev en matchning med
    fun startOver(matchedMembers: Set<String> = emptySet()) {
        choices.removeAll { canReturn(it, matchedMembers) }
    }

    // Kontrollerar om användaren redan har tagit ställning till profilen
    fun hasChosen(profile: Person): Boolean = choices.any { it.id == profile.id }

    // Sparar valet. Svarar direkt om det blev en matchning med en exempelperson.
    fun choose(profile: Person, goal: RelationshipGoal?): Match? {
        if (hasChosen(profile)) return null
        val choice = SavedChoice(profile.id, goal, sent = profile.isExample)
        choices.add(choice)
        return exampleMatch(choice)
    }

    // Svarar någon som har gillat dig. Ett tidigare val ändras. goal är null för Nej tack.
    fun answer(profile: Person, goal: RelationshipGoal?): Match? {
        if (hasUnmatched(profile.id)) return null
        choices.removeAll { it.id == profile.id }
        return choose(profile, goal)
    }

    // Väntar personen som har gillat dig fortfarande på svar?
    fun isWaitingForAnswer(like: Match): Boolean {
        val choice = choices.find { it.id == like.profile.id } ?: return true
        return when {
            choice.unmatched || like.profile.isExample -> false

            // Ett nej tack tar bort gillningen när det har skickats. Finns den kvar är den ny.
            choice.goal == null -> choice.sent

            // Har ni valt olika saker kan man ändra sig
            else -> commonGoal(choice.goal, like.goal) == null
        }
    }

    // Valet av en medlem har kommit fram
    fun markAsSent(choice: SavedChoice) {
        val index = choices.indexOf(choice)
        if (index >= 0) choices[index] = choice.copy(sent = true)
    }

    // Tar bort matchningen. Personen kommer inte tillbaka i Upptäck.
    fun unmatch(profile: Person) {
        val index = choices.indexOfFirst { it.id == profile.id }
        val unmatched = SavedChoice(profile.id, goal = null, unmatched = true, sent = true)
        if (index >= 0) choices[index] = unmatched else choices.add(unmatched)
    }

    // Har användaren avslutat matchningen med personen?
    fun hasUnmatched(id: String): Boolean = choices.any { it.id == id && it.unmatched }

    // Valen i den form som sparas på kontot. Blir de för många glöms de äldsta överhoppade först.
    fun savedChoices(): List<SavedChoice> {
        val tooMany = choices.size - MAX_SAVED_CHOICES
        if (tooMany <= 0) return choices.toList()
        val forgotten = choices.sortedBy { it.goal != null || it.unmatched }.take(tooMany).map { it.id }.toSet()
        return choices.filter { it.id !in forgotten }
    }

    // Glömmer valen av exempelpersoner. Valen av riktiga medlemmar ligger kvar.
    fun resetExamples() {
        choices.removeAll { choice -> exampleProfiles.any { it.id == choice.id } }
    }

    // Lägger tillbaka sparade val när användaren loggar in
    fun restore(saved: List<SavedChoice>) {
        choices.clear()
        choices.addAll(saved)
    }
}
