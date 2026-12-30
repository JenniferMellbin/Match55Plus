package com.example.match55plus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Så många frågor visas samtidigt
private const val QUESTIONS_SHOWN = 3

// Frågor som passar den andras intressen. Orden är samma som i Interests.kt.
private val questionsByInterest = mapOf(
    "Promenader" to "Var går din bästa promenad?",
    "Matlagning" to "Vad lagar du helst när du får gäster?",
    "Resor" to "Vilken resa pratar du fortfarande om?",
    "Musik" to "Vilken låt får dig alltid på bra humör?",
    "Dans" to "Vilken musik får dig att dansa?",
    "Böcker" to "Vilken bok skulle du vilja läsa om för första gången?",
    "Trädgård" to "Vad är du mest stolt över i din trädgård?",
    "Djur" to "Vilka djur har du haft i ditt liv?",
    "Film" to "Vilken film kan du se hur många gånger som helst?",
    "Konst" to "Vilken sorts konst fastnar du framför?",
    "Hantverk" to "Vad har du skapat senast?",
    "Friluftsliv" to "Vad är ditt bästa minne från naturen?",
    "Träning" to "Vad får dig att komma iväg och röra på dig?",
    "Historia" to "Vilken tid i historien hade du velat besöka?",
    "Spel" to "Vilket spel är du svårslagen i?",
    "Fika" to "Vilket fikabröd kan du inte säga nej till?"
)

// Frågor som passar alla
private val generalQuestions = listOf(
    "Hur ser en riktigt bra söndag ut för dig?",
    "Vad har fått dig att skratta den här veckan?",
    "Vad ser du fram emot just nu?",
    "Vad är det bästa med platsen där du bor?",
    "Vad har du lärt dig på senare år som du är glad för?",
    "Kaffe eller te, och helst med vad till?"
)

// Alla frågor till en person. De om intressena kommer först.
internal fun questionsFor(person: Person): List<String> =
    parseInterests(person.interests).mapNotNull { questionsByInterest[it] } + generalQuestions

// Tre frågor i taget. När de är slut börjar det om.
internal fun questionsFor(person: Person, round: Int): List<String> {
    val all = questionsFor(person)
    return List(QUESTIONS_SHOWN) { all[(round * QUESTIONS_SHOWN + it) % all.size] }.distinct()
}

// Visas i ett tomt samtal. Ett tryck lägger frågan i skrivfältet, så att den går att ändra innan den skickas.
@Composable
internal fun FirstMessages(person: Person, onChoose: (String) -> Unit) {
    var round by remember(person.id) { mutableIntStateOf(0) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "Svårt att börja? Tryck på en fråga",
            color = RoseGold, fontSize = 18.sp, fontWeight = FontWeight.Bold
        )
        questionsFor(person, round).forEach { question ->
            Surface(
                onClick = { onChoose(question) },
                color = Color.Transparent,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, RoseGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    question, color = Cream, fontSize = 17.sp, lineHeight = 24.sp,
                    modifier = Modifier.heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 13.dp)
                )
            }
        }
        TextButton(
            onClick = { round++ },
            contentPadding = PaddingValues(4.dp),
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Text("Visa andra frågor", color = RoseGold, fontSize = 17.sp)
        }
    }
}
