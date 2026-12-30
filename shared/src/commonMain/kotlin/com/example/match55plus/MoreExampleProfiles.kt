package com.example.match55plus

import match55plus.shared.generated.resources.Res
import match55plus.shared.generated.resources.profile_amina_1
import match55plus.shared.generated.resources.profile_annika_1
import match55plus.shared.generated.resources.profile_bengt_1
import match55plus.shared.generated.resources.profile_goran_1
import match55plus.shared.generated.resources.profile_gunilla_1
import match55plus.shared.generated.resources.profile_hakan_1
import match55plus.shared.generated.resources.profile_johan_1
import match55plus.shared.generated.resources.profile_karin_1
import match55plus.shared.generated.resources.profile_kjell_1
import match55plus.shared.generated.resources.profile_lena_1
import match55plus.shared.generated.resources.profile_margareta_1
import match55plus.shared.generated.resources.profile_monica_1
import match55plus.shared.generated.resources.profile_per_1
import match55plus.shared.generated.resources.profile_samir_1
import match55plus.shared.generated.resources.profile_solveig_1
import match55plus.shared.generated.resources.profile_stig_1
import match55plus.shared.generated.resources.profile_tomas_1
import match55plus.shared.generated.resources.profile_ulla_1

// Fler påhittade personer med bilder som ChatGPT har gjort, så att det går att testa längre i Upptäck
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
    ),
    ExampleProfile(
        "Solveig", 66, "Göteborg",
        "Har sålt min båt men inte min längtan till havet. Jag fikar gärna på en brygga, även när det regnar.",
        "Hav · Fika · Fotografering",
        RelationshipGoal.Both,
        listOf(Res.drawable.profile_solveig_1),
        likesYouFor = RelationshipGoal.Both,
        gender = Gender.Woman
    ),
    ExampleProfile(
        "Kjell", 70, "Borås",
        "Lagar gamla klockor och radioapparater. De flesta fungerar efteråt. Söker någon att lyssna på sommarprogram med.",
        "Hantverk · Radio · Loppisar",
        RelationshipGoal.Friendship,
        listOf(Res.drawable.profile_kjell_1),
        likesYouFor = RelationshipGoal.Friendship,
        gender = Gender.Man
    ),
    ExampleProfile(
        "Monica", 59, "Stockholm",
        "Balkongen är min djungel och teatern mitt andra hem. Jag skrattar högt och ofta på fel ställen.",
        "Teater · Blommor · Promenader",
        RelationshipGoal.Love,
        listOf(Res.drawable.profile_monica_1),
        likesYouFor = RelationshipGoal.Love,
        gender = Gender.Woman
    ),
    ExampleProfile(
        "Samir", 62, "Södertälje",
        "Min linssoppa har fått grannar att flytta närmare. Kom hungrig och berätta något om dig själv.",
        "Matlagning · Schack · Musik",
        RelationshipGoal.Both,
        listOf(Res.drawable.profile_samir_1),
        likesYouFor = RelationshipGoal.Friendship,
        gender = Gender.Man
    ),
    ExampleProfile(
        "Gunilla", 73, "Uppsala",
        "Pensionerad bibliotekarie som fortfarande tystar folk på bio. Jag vill gärna ha någon att diskutera böcker med.",
        "Böcker · Film · Museer",
        RelationshipGoal.Friendship,
        listOf(Res.drawable.profile_gunilla_1),
        likesYouFor = null,
        gender = Gender.Woman
    ),
    ExampleProfile(
        "Per", 65, "Örebro",
        "Läser historia, promenerar långsamt och lyssnar noga. Drömmer om att åka tåg genom Europa i sällskap.",
        "Historia · Tågresor · Böcker",
        RelationshipGoal.Love,
        listOf(Res.drawable.profile_per_1),
        likesYouFor = RelationshipGoal.Love,
        gender = Gender.Man
    ),
    ExampleProfile(
        "Annika", 56, "Umeå",
        "Skidor på vintern, myggmedel på sommaren. Jag söker en vän som tycker att dåligt väder är en utmaning.",
        "Skidåkning · Friluftsliv · Bastu",
        RelationshipGoal.Both,
        listOf(Res.drawable.profile_annika_1),
        likesYouFor = RelationshipGoal.Friendship,
        gender = Gender.Woman
    ),
    ExampleProfile(
        "Stig", 78, "Luleå",
        "Har kokat kaffe på samma sätt sedan 1965. Det finns alltid en kopp till dig och en historia om älgen i trädgården.",
        "Kaffe · Dragspel · Barnbarn",
        RelationshipGoal.Friendship,
        listOf(Res.drawable.profile_stig_1),
        likesYouFor = RelationshipGoal.Friendship,
        gender = Gender.Man
    ),
    ExampleProfile(
        "Margareta", 68, "Kalmar",
        "Äppelträden ger mer än jag hinner baka. Jag dansar gärna i köket medan kakan är i ugnen.",
        "Trädgård · Bakning · Dans",
        RelationshipGoal.Both,
        listOf(Res.drawable.profile_margareta_1),
        likesYouFor = RelationshipGoal.Both,
        gender = Gender.Woman
    ),
    ExampleProfile(
        "Johan", 61, "Visby",
        "Flyttade till ön för havets skull och stannade för lugnet. Söker någon som gillar långa strandpromenader på riktigt.",
        "Hav · Cykling · Gitarr",
        RelationshipGoal.Love,
        listOf(Res.drawable.profile_johan_1),
        likesYouFor = null,
        gender = Gender.Man
    )
)

// Visas exempelpersonerna i Upptäck? Ändra till false innan appen släpps.
internal const val SHOW_EXAMPLE_PROFILES = true

// Alla exempelprofiler i den ordning de visas i Upptäck
internal val exampleProfiles = firstExampleProfiles + moreExampleProfiles
