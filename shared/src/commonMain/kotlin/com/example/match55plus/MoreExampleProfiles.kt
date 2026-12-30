package com.example.match55plus

import match55plus.shared.generated.resources.Res
import match55plus.shared.generated.resources.profile_amina_1
import match55plus.shared.generated.resources.profile_bengt_1
import match55plus.shared.generated.resources.profile_goran_1
import match55plus.shared.generated.resources.profile_hakan_1
import match55plus.shared.generated.resources.profile_karin_1
import match55plus.shared.generated.resources.profile_lena_1
import match55plus.shared.generated.resources.profile_tomas_1
import match55plus.shared.generated.resources.profile_ulla_1

// Fler påhittade personer med AI-bilder, så att det går att testa längre i Upptäck
private val moreExampleProfiles = listOf(
    ExampleProfile(
        "Karin", 61, "Ystad",
        "Jag drejar skålar som sällan blir helt runda och trivs med det. Kom gärna förbi på en kopp te i verkstaden.",
        "Keramik · Te · Loppisar",
        RelationshipGoal.Both,
        listOf(Res.drawable.profile_karin_1),
        likesYouFor = RelationshipGoal.Friendship,
        gender = Gender.Woman
    ),
    ExampleProfile(
        "Göran", 69, "Simrishamn",
        "Pensionerad snickare som hellre är på sjön än i soffan. Jag bjuder på nyrökt fisk och dåliga skämt.",
        "Fiske · Båtliv · Snickeri",
        RelationshipGoal.Love,
        listOf(Res.drawable.profile_goran_1),
        likesYouFor = RelationshipGoal.Love,
        gender = Gender.Man
    ),
    ExampleProfile(
        "Lena", 57, "Landskrona",
        "Cykeln är mitt bästa färdmedel. Jag söker någon som vill trampa längs kusten och stanna för glass.",
        "Cykling · Hav · Glass",
        RelationshipGoal.Friendship,
        listOf(Res.drawable.profile_lena_1),
        likesYouFor = null,
        gender = Gender.Woman
    ),
    ExampleProfile(
        "Bengt", 72, "Kristianstad",
        "Sjunger bas i kören och lagar mat på känsla. Jag saknar någon att dela söndagsmiddagen med.",
        "Körsång · Matlagning · Historia",
        RelationshipGoal.Both,
        listOf(Res.drawable.profile_bengt_1),
        likesYouFor = RelationshipGoal.Both,
        gender = Gender.Man
    ),
    ExampleProfile(
        "Amina", 60, "Malmö",
        "Lärare med odlingslott och för många tomater. Jag tycker om långa samtal, god mat och nya språk.",
        "Odling · Språk · Matkultur",
        RelationshipGoal.Friendship,
        listOf(Res.drawable.profile_amina_1),
        likesYouFor = RelationshipGoal.Friendship,
        gender = Gender.Woman
    ),
    ExampleProfile(
        "Håkan", 58, "Eslöv",
        "Lyssnar på vinyl och mekar med en gammal motorcykel. Söker en vän till konserter och utflykter.",
        "Musik · Motorcyklar · Konserter",
        RelationshipGoal.Both,
        listOf(Res.drawable.profile_hakan_1),
        likesYouFor = RelationshipGoal.Love,
        gender = Gender.Man
    ),
    ExampleProfile(
        "Ulla", 75, "Höganäs",
        "Badar året om och löser korsord med bläck. Jag vill gärna ha sällskap på bryggan, helst någon som vågar doppa sig.",
        "Kallbad · Korsord · Barnbarn",
        RelationshipGoal.Friendship,
        listOf(Res.drawable.profile_ulla_1),
        likesYouFor = RelationshipGoal.Friendship,
        gender = Gender.Woman
    ),
    ExampleProfile(
        "Tomas", 63, "Ängelholm",
        "Går i skogen varje dag med hunden Saga. Hoppas träffa någon som gillar kängor, kaffe ur termos och lugna kvällar.",
        "Vandring · Hundar · Friluftsliv",
        RelationshipGoal.Love,
        listOf(Res.drawable.profile_tomas_1),
        likesYouFor = null,
        gender = Gender.Man
    )
)

// Visas exempelpersonerna i Upptäck? Ändra till false innan appen släpps.
internal const val SHOW_EXAMPLE_PROFILES = true

// Alla exempelprofiler i den ordning de visas i Upptäck
internal val exampleProfiles = firstExampleProfiles + moreExampleProfiles
