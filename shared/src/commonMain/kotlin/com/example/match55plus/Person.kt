package com.example.match55plus

import org.jetbrains.compose.resources.DrawableResource

// En person i Upptäck, bland matchningarna eller i ett samtal.
// En medlem har sitt konto som id. En exempelperson har sitt namn som id.
data class Person(
    val id: String,
    val name: String,
    val age: Int,
    val city: String,
    val about: String,
    val interests: String,
    val goal: RelationshipGoal,
    val gender: Gender,
    val county: String = "",

    // En kort text för varje bild. Den ändras när medlemmen byter bild.
    val photoIds: List<String> = emptyList(),

    // En mycket liten version av den första bilden, till listor
    val thumb: String = "",

    // Finns bara hos exempelpersonerna
    val example: ExampleDetails? = null,

    // Endast publicerade medlemsprofiler som lästs från Firebase.
    val approvedWithVerifiedEmail: Boolean = false
) {
    val showEmailBadge get() = approvedWithVerifiedEmail && !isExample && !hasLeft
    val isExample: Boolean get() = example != null

    // Så många bilder går det att bläddra mellan
    val photoCount: Int get() = example?.photos?.size ?: photoIds.size.coerceAtLeast(1)

    // Medlemmen har lämnat appen eller blivit avstängd. Då finns ingen ålder.
    val hasLeft: Boolean get() = age <= 0

    val nameAndAge: String get() = if (hasLeft) name else "$name, $age"

    // Orten och länet, till exempel "Malmö, Skåne"
    val place: String get() = listOf(city, county).filter { it.isNotBlank() }.distinct().joinToString(", ")
}

// Det som bara exempelpersonerna har, eftersom de är påhittade
data class ExampleDetails(
    val photos: List<DrawableResource>,

    // Exempelpersonens eget val: vänskap, kärlek, båda eller null om hen inte valde dig
    val likesYouFor: RelationshipGoal?
)

// Två personer som har valt varandra, och det de har gemensamt
data class Match(val profile: Person, val goal: RelationshipGoal)

// Skapar en exempelperson. Namnet används som id och måste därför vara unikt.
internal fun ExampleProfile(
    name: String,
    age: Int,
    city: String,
    about: String,
    interests: String,
    goal: RelationshipGoal,
    photos: List<DrawableResource>,
    likesYouFor: RelationshipGoal?,
    gender: Gender
) = Person(
    id = name,
    name = name,
    age = age,
    city = city,
    about = about,
    interests = interests,
    goal = goal,
    gender = gender,
    county = findPlace(city, "")?.county.orEmpty(),
    example = ExampleDetails(photos, likesYouFor)
)
