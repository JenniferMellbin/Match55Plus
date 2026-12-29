package com.example.match55plus

import androidx.compose.runtime.mutableStateListOf

// Ett val i Upptäck. goal är null när profilen hoppades över.
private data class DiscoveryChoice(
    val profile: ExampleProfile,
    val goal: RelationshipGoal?,
    val unmatched: Boolean = false
) {

    // Det blir en matchning bara när båda har valt varandra för samma sak
    val match: ExampleMatch?
        get() = if (unmatched) {
            null
        } else {
            commonGoal(goal, profile.likesYouFor)?.let { ExampleMatch(profile, it) }
        }
}

// Räknar ut vad två personer har gemensamt, eller null om det inte blir en matchning.
// Den som har valt båda matchar med både vänskap och kärlek.
internal fun commonGoal(mine: RelationshipGoal?, theirs: RelationshipGoal?): RelationshipGoal? = when {
    mine == null || theirs == null -> null
    mine == theirs -> mine
    mine == RelationshipGoal.Both -> theirs
    theirs == RelationshipGoal.Both -> mine
    else -> null
}

// Håller reda på valen i Upptäck medan appen är igång.
// Exempelprofilernas egna val finns i likesYouFor i DiscoverScreen.kt.
internal class DiscoveryStore {

    private val choices = mutableStateListOf<DiscoveryChoice>()

    // Den senaste matchningen först
    val matches: List<ExampleMatch>
        get() = choices.mapNotNull { it.match }.asReversed()

    val hasSkipped: Boolean
        get() = choices.any { it.goal == null }

    // Kontrollerar om användaren redan har tagit ställning till profilen
    fun hasChosen(profile: ExampleProfile): Boolean =
        choices.any { it.profile.name == profile.name }

    // Sparar valet och returnerar matchningen, eller null om det inte blev någon
    fun choose(profile: ExampleProfile, goal: RelationshipGoal?): ExampleMatch? {
        if (hasChosen(profile)) return null
        val choice = DiscoveryChoice(profile, goal)
        choices.add(choice)
        return choice.match
    }

    // Tar bort matchningen. Personen kommer inte tillbaka i Upptäck.
    fun unmatch(profile: ExampleProfile) {
        val index = choices.indexOfFirst { it.profile.name == profile.name }
        if (index >= 0) choices[index] = choices[index].copy(unmatched = true)
    }

    // Visar överhoppade profiler igen. Matchningarna behålls.
    fun showSkippedAgain() {
        choices.removeAll { it.goal == null }
    }
}
