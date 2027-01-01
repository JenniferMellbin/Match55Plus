package com.example.match55plus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Råden som visas när ett meddelande liknar ett försök till bedrägeri. Den allvarligaste står först.
internal enum class ScamWarning(val text: String) {
    Codes("Lämna aldrig ut koder, lösenord, BankID eller kortuppgifter. Ingen ärlig person behöver dem."),
    Money("Skicka aldrig pengar till någon du inte har träffat. Bedragare bygger ofta upp ett förtroende först."),
    Link("Öppna inte länkar från någon du inte känner. De kan leda till falska sidor."),
    OtherApp("Skriv gärna kvar här i appen tills ni har träffats. Då kan du blockera och anmäla om något känns fel.")
}

// Särskrivna namn och kortlänkar som ofta saknar https i meddelandet.
private val spacedPayment = Regex("""\bs[ .-]*w[ .-]*i[ .-]*s[ .-]*h(a|ar)?\b""")
private val shortLink = Regex("""\b(bit\.ly|tinyurl\.com|t\.co|is\.gd|qrco\.de)/\S+""")

private val codeWords = setOf(
    "engångskod", "engångskoden", "pinkod", "pinkoden", "säkerhetskod", "säkerhetskoden", "verifieringskod",
    "verifieringskoden", "lösenord", "lösenordet", "kortnummer", "kortnumret", "personnummer", "personnumret",
    "smskod", "smskoden", "bankdosa", "bankdosan", "lösenkod", "cvc", "cvv", "password", "legitimera"
)
private val moneyWords = setOf(
    "swish", "swisha", "swishar", "swishnummer", "kontonummer", "kontonumret", "bankgiro", "plusgiro", "iban",
    "paysafecard", "usdt", "ethereum", "moneygram", "presentkort", "presentkortet", "bitcoin", "krypto", "kryptovaluta", "crypto", "investera",
    "investering", "investeringar", "investment", "paypal", "revolut", "forex"
)
private val otherAppWords = setOf(
    "whatsapp", "whatsap", "telegram", "hangouts", "hangout", "snapchat", "skype", "viber", "wechat", "messenger"
)

// Ord som var för sig är vanliga men som tillsammans betyder att någon vill ha pengar
private val askingWords = setOf(
    "låna", "lånar", "skicka", "skickar", "överföra", "överför", "betala", "sätta", "behöver", "hjälpa", "hjälp",
    "ge", "send", "lend", "transfer", "borrow", "need"
)
private val amountWords = setOf(
    "pengar", "pengarna", "kronor", "kr", "sek", "euro", "dollar", "dollars", "money", "lån", "summa"
)
private val billWords = setOf(
    "flygbiljett", "flygbiljetten", "räkning", "räkningen", "räkningar", "hyra", "hyran", "tull", "tullen",
    "visum", "visumet", "operation", "operationen", "sjukhuset", "advokat", "arv", "arvet"
)

// Delar upp texten i ord med små bokstäver, utan skiljetecken
private fun wordsIn(text: String): List<String> =
    text.lowercase().map { if (it.isLetterOrDigit()) it else ' ' }.joinToString("").split(' ').filter { it.isNotEmpty() }

// Letar efter ord som är vanliga i bedrägerier. Allt sker i telefonen och inget skickas någonstans.
internal fun scamWarningFor(text: String): ScamWarning? {
    val lower = text.lowercase().filterNot { it in '\u200B'..'\u200D' || it == '\uFEFF' }
    val words = wordsIn(lower)

    // "2000kr" skrivs ofta ihop
    fun hasAmount() = words.any { it in amountWords || (it.first().isDigit() && it.endsWith("kr")) }

    // Finns alla orden med i meddelandet?
    fun has(vararg pair: String) = pair.all { it in words }

    return when {
        words.any { it in codeWords || it.startsWith("bankid") } || "bank id" in words.zipWithNext { x, y -> "$x $y" } ||
                ("sms" in words && ("kod" in words || "koden" in words)) ||
                (words.any { it == "kod" || it == "koden" || it == "code" } &&
                        words.any { it == "skicka" || it == "ge" || it == "läs" || it == "säg" || it == "send" || it == "fick" }) ->
            ScamWarning.Codes

        spacedPayment.containsMatchIn(lower) || words.any { it in moneyWords } || has("western", "union") || has("gift", "card") || has("gift", "cards") ||
                (hasAmount() && words.any { it in askingWords }) ||
                ("betala" in words && words.any { it in billWords }) ->
            ScamWarning.Money

        shortLink.containsMatchIn(lower) || "http://" in lower || "https://" in lower || "www." in lower || "t.me/" in lower || "wa.me/" in lower ->
            ScamWarning.Link

        has("whats", "app") || words.any { it in otherAppWords } || lower.split(' ', '\n').any { '@' in it && '.' in it.substringAfter('@') } ->
            ScamWarning.OtherApp

        else -> null
    }
}

// Var varningarna ska visas: vid det senaste meddelandet av varje sort, så att det inte blir för många
internal fun scamWarnings(messages: List<ChatMessage>): Map<Int, ScamWarning> {
    val latest = mutableMapOf<ScamWarning, Int>()
    messages.forEachIndexed { index, message ->
        if (!message.fromMe) scamWarningFor(message.text)?.let { latest[it] = index }
    }
    return latest.entries.associate { (warning, index) -> index to warning }
}

// Uppgifter man inte ska skicka till någon man har träffat på nätet
internal enum class SensitiveNumber(val label: String) {
    Card("ett kortnummer"),
    Personal("ett personnummer")
}

// Letar efter kortnummer och personnummer innan ett meddelande skickas
internal fun sensitiveNumberIn(text: String): SensitiveNumber? {
    // Siffror som hör ihop, även med mellanslag och bindestreck emellan
    val groups = mutableListOf<String>()
    var digits = ""
    for (char in text) {
        when {
            char.isDigit() -> digits += char
            (char == ' ' || char == '-') && digits.isNotEmpty() -> Unit
            else -> {
                groups += digits
                digits = ""
            }
        }
    }
    groups += digits
    return when {
        groups.any { it.length in 13..19 && hasValidChecksum(it) && !isPersonalNumber(it) } -> SensitiveNumber.Card
        groups.any { isPersonalNumber(it) } -> SensitiveNumber.Personal
        else -> null
    }
}

// Ett svenskt personnummer med 10 eller 12 siffror, till exempel 19600512 och fyra siffror till.
// Telefonnummer börjar på noll och räknas inte.
private fun isPersonalNumber(digits: String): Boolean {
    if (digits.length != 10 && digits.length != 12) return false
    if (digits.length == 12 && !digits.startsWith("19")) return false
    val short = digits.takeLast(10)
    val month = short.substring(2, 4).toInt()
    val day = short.substring(4, 6).toInt()
    return short.first() != '0' && month in 1..12 && (day in 1..31 || day in 61..91) && hasValidChecksum(short)
}

// Kontrollsiffran som finns i både kortnummer och personnummer
private fun hasValidChecksum(digits: String): Boolean =
    digits.reversed().mapIndexed { index, char ->
        val value = char.digitToInt() * if (index % 2 == 1) 2 else 1
        if (value > 9) value - 9 else value
    }.sum() % 10 == 0

// En sköld med utropstecken
private val warningIcon = ImageVector.Builder("Varning", 24.dp, 24.dp, 24f, 24f).apply {
    path(
        fill = null, stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round
    ) {
        moveTo(12f, 2f); lineTo(20f, 5f); lineTo(20f, 11f)
        curveTo(20f, 17f, 16f, 20f, 12f, 22f)
        curveTo(8f, 20f, 4f, 17f, 4f, 11f); lineTo(4f, 5f); close()
        moveTo(12f, 8f); lineTo(12f, 13f)
        moveTo(12f, 16.5f); lineTo(12f, 16.6f)
    }
}.build()

// Rutan under ett misstänkt meddelande
@Composable
internal fun ScamWarningCard(warning: ScamWarning, onAct: () -> Unit) {
    Surface(
        color = Raspberry.copy(alpha = 0.45f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.dp, RoseGold),
        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }
    ) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(warningIcon, contentDescription = null, tint = Cream, modifier = Modifier.size(26.dp))
                Text("Var försiktig", color = Cream, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
            Text(warning.text, color = Cream, fontSize = 17.sp, lineHeight = 25.sp)
            LegalLink("Blockera eller anmäl", onClick = onAct)
        }
    }
}

// Frågan innan ett kortnummer eller personnummer skickas
@Composable
internal fun SensitiveNumberDialog(number: SensitiveNumber, onSendAnyway: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Bordeaux,
        title = { Text("Vill du verkligen skicka det här?", color = RoseGold, fontFamily = FontFamily.Serif) },
        text = {
            Text(
                "Det ser ut som ${number.label}. Lämna aldrig ut sådant till någon du har träffat på nätet.",
                color = Cream, fontSize = 17.sp, lineHeight = 25.sp
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Ändra meddelandet", color = RoseGold, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onSendAnyway, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Skicka ändå", color = DustyRose, fontSize = 17.sp)
            }
        }
    )
}
