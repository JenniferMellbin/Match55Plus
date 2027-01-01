package com.example.match55plus

// En del av filen med de egna uppgifterna, till exempel "Profil". Varje rad har ett namn och ett värde.
data class ExportSection(val title: String, val rows: List<Pair<String, String>>)

// Ett röstmeddelande. Ljudet är MPEG-4 som text.
data class ExportSound(val title: String, val sound: String)

// Allt som är sparat om medlemmen. Bilderna är JPEG som text.
data class DataExport(
    val sections: List<ExportSection>,
    val photos: List<String>,
    val sounds: List<ExportSound> = emptyList()
)

// Släpper bara igenom bilder och ljud som är rätt kodade
private fun isBase64(text: String): Boolean = text.all { it.isLetterOrDigit() || it in "+/=" }

// Tecken som annars skulle kunna bli kod i filen, till exempel i ett meddelande från någon annan
private fun escaped(text: String): String = text
    .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    .replace("\"", "&quot;").replace("'", "&#39;")

// Gör en fil som går att läsa i vilken webbläsare som helst. Tabellerna går också att läsa in i andra program.
internal fun DataExport.toHtml(createdAt: String): String = buildString {
    append("<!DOCTYPE html><html lang=\"sv\"><head><meta charset=\"utf-8\">")
    append("<meta name=\"viewport\" content=\"width=device-width\">")

    // Inget i filen får köras eller hämtas från nätet
    append("<meta http-equiv=\"Content-Security-Policy\" ")
    append("content=\"default-src 'none'; img-src data:; media-src data:; style-src 'unsafe-inline'\">")
    append("<title>Mina uppgifter i Match55plus</title><style>")
    append("body{font:18px/1.5 sans-serif;max-width:760px;margin:24px auto;padding:0 16px;color:#350D20}")
    append("table{border-collapse:collapse;width:100%}td,th{border:1px solid #E5B5AA;padding:8px;")
    append("text-align:left;vertical-align:top;white-space:pre-wrap;overflow-wrap:anywhere}th{width:35%}")
    append("img{max-width:220px;margin:0 12px 12px 0}</style></head><body>")
    append("<h1>Mina uppgifter i Match55plus</h1><p>Skapad ${escaped(createdAt)}</p>")
    photos.filter(::isBase64).forEachIndexed { index, photo ->
        append("<img alt=\"Bild ${index + 1}\" src=\"data:image/jpeg;base64,$photo\">")
    }
    sections.forEach { section ->
        append("<h2>${escaped(section.title)}</h2>")
        if (section.rows.isEmpty()) {
            append("<p>Inget sparat.</p>")
        } else {
            append("<table>")
            section.rows.forEach { (name, value) ->
                append("<tr><th>${escaped(name)}</th><td>${escaped(value)}</td></tr>")
            }
            append("</table>")
        }
    }
    val playable = sounds.filter { isBase64(it.sound) }
    if (playable.isNotEmpty()) append("<h2>Röstmeddelanden</h2>")
    playable.forEach {
        append("<p>${escaped(it.title)}<br><audio controls src=\"data:audio/mp4;base64,${it.sound}\"></audio></p>")
    }
    append("</body></html>")
}
