package com.example.match55plus

import androidx.compose.runtime.mutableStateListOf

// Ett val i Upptäck. goal är null när profilen hoppades över.
private data class DiscoveryChoice(val profile: ExampleProfile, val goal: RelationshipGoal?)

// Håller reda på valen i Upptäck medan appen är igång.
// Alla exempelprofiler du väljer blir matchningar direkt.
internal class DiscoveryStore {

    private val choices = mutableStateListOf<DiscoveryChoice>()

    // Den senaste matchningen först
    val matches: List<ExampleMatch>
        get() = choices.mapNotNull { choice ->
            choice.goal?.let { ExampleMatch(choice.profile, it) }
        }.asReversed()

    val hasSkipped: Boolean
        get() = choices.any { it.goal == null }

    fun hasChosen(profile: ExampleProfile): Boolean =
        choices.any { it.profile.name == profile.name }

    // Sparar valet och returnerar matchningen, eller null om profilen hoppades över
    fun choose(profile: ExampleProfile, goal: RelationshipGoal?): ExampleMatch? {
        if (hasChosen(profile)) return null
        choices.add(DiscoveryChoice(profile, goal))
        return goal?.let { ExampleMatch(profile, it) }
    }

    // Visar överhoppade profiler igen. Matchningarna behålls.
    fun showSkippedAgain() {
        choices.removeAll { it.goal == null }
    }
}
