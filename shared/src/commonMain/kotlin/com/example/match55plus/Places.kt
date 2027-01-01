package com.example.match55plus

import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

// En ort i Sverige med ungefärligt läge. Räcker för att räkna avstånd i mil.
internal data class Place(val name: String, val county: String, val latitude: Double, val longitude: Double) {
    val label: String get() = if (name == county) name else "$name, $county"
}

// Länets större orter: namn, latitud och longitud. Den första orten är residensstaden.
// De mindre orterna finns i SmallPlaces.kt.
private val placesByCounty = mapOf(
    "Blekinge" to "Karlskrona 56.16 15.59, Karlshamn 56.17 14.86, Olofström 56.28 14.53, Ronneby 56.21 15.28, " +
            "Sölvesborg 56.05 14.58",
    "Dalarna" to "Falun 60.61 15.63, Avesta 60.15 16.17, Borlänge 60.49 15.44, Djurås 60.56 15.13, " +
            "Hedemora 60.28 15.99, Leksand 60.73 15.00, Ludvika 60.15 15.19, Malung 60.69 13.72, Mora 61.00 14.54, " +
            "Orsa 61.12 14.62, Rättvik 60.89 15.12, Smedjebacken 60.14 15.41, Säter 60.35 15.75, " +
            "Vansbro 60.51 14.22, Älvdalen 61.23 14.04",
    "Gotland" to "Visby 57.64 18.30, Hemse 57.24 18.37, Slite 57.71 18.80",
    "Gävleborg" to "Gävle 60.67 17.14, Bollnäs 61.35 16.39, Edsbyn 61.38 15.82, Hofors 60.55 16.29, " +
            "Hudiksvall 61.73 17.10, Bergsjö 61.98 17.06, Ljusdal 61.83 16.09, Ockelbo 60.89 16.72, " +
            "Sandviken 60.62 16.78, Söderhamn 61.30 17.06",
    "Halland" to "Halmstad 56.67 12.86, Falkenberg 56.91 12.49, Hyltebruk 57.00 13.24, Kungsbacka 57.49 12.08, " +
            "Laholm 56.51 13.04, Varberg 57.11 12.25",
    "Jämtland" to "Östersund 63.18 14.64, Bräcke 62.75 15.42, Hammarstrand 63.11 16.36, Hoting 64.12 16.20, " +
            "Krokom 63.33 14.45, Strömsund 63.85 15.56, Sveg 62.03 14.36, Svenstavik 62.77 14.44, Åre 63.40 13.08",
    "Jönköping" to "Jönköping 57.78 14.16, Aneby 57.84 14.81, Eksjö 57.67 14.97, Gislaved 57.30 13.54, " +
            "Gnosjö 57.36 13.74, Habo 57.91 14.07, Huskvarna 57.79 14.30, Mullsjö 57.92 13.88, Nässjö 57.65 14.70, " +
            "Sävsjö 57.40 14.66, Tranås 58.04 14.98, Vaggeryd 57.50 14.15, Vetlanda 57.43 15.08, Värnamo 57.19 14.04",
    "Kalmar" to "Kalmar 56.66 16.36, Borgholm 56.88 16.66, Emmaboda 56.63 15.54, Hultsfred 57.49 15.84, " +
            "Högsby 57.17 16.03, Mönsterås 57.04 16.44, Mörbylånga 56.52 16.39, Nybro 56.74 15.91, " +
            "Oskarshamn 57.26 16.45, Torsås 56.41 16.00, Vimmerby 57.67 15.86, Västervik 57.76 16.64",
    "Kronoberg" to "Växjö 56.88 14.81, Alvesta 56.90 14.56, Lessebo 56.75 15.27, Ljungby 56.83 13.94, " +
            "Markaryd 56.46 13.60, Tingsryd 56.52 14.98, Åseda 57.17 15.35, Älmhult 56.55 14.14",
    "Norrbotten" to "Luleå 65.58 22.15, Arjeplog 66.05 17.89, Arvidsjaur 65.59 19.17, Boden 65.83 21.69, " +
            "Gällivare 67.13 20.66, Haparanda 65.84 24.14, Jokkmokk 66.61 19.82, Kalix 65.85 23.16, Kiruna 67.86 20.23, " +
            "Pajala 67.21 23.37, Piteå 65.32 21.48, Älvsbyn 65.68 21.00, Överkalix 66.33 22.84, Övertorneå 66.39 23.65",
    "Skåne" to "Malmö 55.60 13.00, Bjuv 56.08 12.92, Broby 56.25 14.08, Bromölla 56.07 14.47, Burlöv 55.64 13.08, " +
            "Båstad 56.43 12.85, Eslöv 55.84 13.30, Helsingborg 56.05 12.70, Hässleholm 56.16 13.77, " +
            "Höganäs 56.20 12.56, Hörby 55.85 13.66, Höör 55.94 13.54, Klippan 56.13 13.13, Kristianstad 56.03 14.16, " +
            "Kävlinge 55.79 13.11, Landskrona 55.87 12.83, Lomma 55.67 13.07, Lund 55.70 13.19, Osby 56.38 13.99, " +
            "Perstorp 56.14 13.39, Simrishamn 55.56 14.35, Sjöbo 55.63 13.70, Skurup 55.48 13.50, " +
            "Staffanstorp 55.64 13.21, Svalöv 55.91 13.11, Svedala 55.51 13.24, Tomelilla 55.54 13.95, " +
            "Trelleborg 55.38 13.16, Vellinge 55.47 13.02, Ystad 55.43 13.82, Åstorp 56.13 12.94, " +
            "Ängelholm 56.24 12.86, Örkelljunga 56.28 13.28",
    "Stockholm" to "Stockholm 59.33 18.07, Botkyrka 59.20 17.83, Danderyd 59.40 18.03, Ekerö 59.29 17.81, " +
            "Gustavsberg 59.33 18.39, Handen 59.17 18.14, Huddinge 59.24 17.98, Jakobsberg 59.42 17.83, " +
            "Lidingö 59.37 18.13, Märsta 59.62 17.86, Nacka 59.31 18.16, Norrtälje 59.76 18.70, " +
            "Nykvarn 59.18 17.43, Nynäshamn 58.90 17.95, Salem 59.20 17.77, Sigtuna 59.62 17.72, " +
            "Sollentuna 59.43 17.95, Solna 59.36 18.00, Sundbyberg 59.36 17.97, Södertälje 59.20 17.63, " +
            "Tyresö 59.24 18.23, Täby 59.44 18.07, Upplands Väsby 59.52 17.91, Vallentuna 59.53 18.08, " +
            "Vaxholm 59.40 18.35, Åkersberga 59.48 18.30, Kungsängen 59.48 17.75",
    "Södermanland" to "Nyköping 58.75 17.01, Eskilstuna 59.37 16.51, Flen 59.06 16.59, Gnesta 59.05 17.31, " +
            "Katrineholm 59.00 16.21, Oxelösund 58.67 17.10, Strängnäs 59.38 17.03, Trosa 58.90 17.55, " +
            "Vingåker 59.04 15.87",
    "Uppsala" to "Uppsala 59.86 17.64, Bålsta 59.57 17.53, Enköping 59.64 17.08, Heby 59.94 16.86, " +
            "Knivsta 59.73 17.79, Tierp 60.34 17.51, Älvkarleby 60.57 17.45, Östhammar 60.26 18.37",
    "Värmland" to "Karlstad 59.38 13.50, Arvika 59.65 12.59, Charlottenberg 59.89 12.30, Filipstad 59.71 14.17, " +
            "Forshaga 59.53 13.48, Grums 59.35 13.11, Hagfors 60.03 13.69, Hammarö 59.33 13.52, Kil 59.50 13.32, " +
            "Kristinehamn 59.31 14.11, Munkfors 59.84 13.54, Storfors 59.53 14.27, Sunne 59.84 13.14, " +
            "Säffle 59.13 12.93, Torsby 60.14 13.00, Årjäng 59.39 12.13",
    "Västerbotten" to "Umeå 63.83 20.26, Bjurholm 63.93 19.21, Dorotea 64.26 16.41, Lycksele 64.60 18.67, " +
            "Malå 65.18 18.74, Nordmaling 63.57 19.50, Norsjö 64.91 19.48, Robertsfors 64.19 20.85, " +
            "Skellefteå 64.75 20.95, Sorsele 65.53 17.53, Storuman 65.10 17.11, Vilhelmina 64.62 16.66, " +
            "Vindeln 64.20 19.72, Vännäs 63.91 19.75, Åsele 64.16 17.35",
    "Västernorrland" to "Härnösand 62.63 17.94, Kramfors 62.93 17.78, Sollefteå 63.17 17.27, Sundsvall 62.39 17.31, " +
            "Timrå 62.49 17.33, Ånge 62.52 15.66, Örnsköldsvik 63.29 18.72",
    "Västmanland" to "Västerås 59.61 16.55, Arboga 59.39 15.84, Fagersta 60.00 15.79, Hallstahammar 59.61 16.23, " +
            "Kungsör 59.42 16.10, Köping 59.51 15.99, Norberg 60.07 15.93, Sala 59.92 16.61, " +
            "Skinnskatteberg 59.83 15.69, Surahammar 59.71 16.22",
    "Västra Götaland" to "Göteborg 57.71 11.97, Alingsås 57.93 12.53, Bengtsfors 59.03 12.22, Bollebygd 57.67 12.57, " +
            "Borås 57.72 12.94, Ed 58.91 11.93, Falköping 58.17 13.55, Färgelanda 58.57 11.99, Grästorp 58.33 12.68, " +
            "Götene 58.53 13.49, Herrljunga 58.08 13.03, Hjo 58.30 14.29, Karlsborg 58.54 14.51, Kinna 57.51 12.69, " +
            "Kungälv 57.87 11.98, Lerum 57.77 12.27, Lidköping 58.50 13.16, Lilla Edet 58.13 12.13, Lysekil 58.27 11.44, " +
            "Mariestad 58.71 13.82, Mellerud 58.70 12.46, Munkedal 58.47 11.68, Mölndal 57.66 12.01, " +
            "Mölnlycke 57.66 12.12, Nödinge 57.89 12.05, Partille 57.74 12.11, Skara 58.39 13.44, Skövde 58.39 13.85, " +
            "Smögen 58.35 11.22, Stenungsund 58.07 11.82, Strömstad 58.94 11.17, Svenljunga 57.50 13.11, " +
            "Tanumshede 58.72 11.32, Tibro 58.42 14.16, Tidaholm 58.18 13.96, Henån 58.24 11.68, Tranemo 57.49 13.35, " +
            "Trollhättan 58.28 12.29, Töreboda 58.71 14.13, Uddevalla 58.35 11.94, Ulricehamn 57.79 13.42, " +
            "Vara 58.26 12.95, Vårgårda 58.03 12.81, Vänersborg 58.38 12.32, Åmål 59.05 12.70, Öckerö 57.71 11.65",
    "Örebro" to "Örebro 59.27 15.21, Askersund 58.88 14.90, Degerfors 59.24 14.43, Hallsberg 59.07 15.11, " +
            "Hällefors 59.78 14.52, Karlskoga 59.33 14.52, Kumla 59.13 15.14, Laxå 58.99 14.62, " +
            "Lekeberg 59.17 14.87, Lindesberg 59.59 15.23, Nora 59.52 15.04, Kopparberg 59.87 15.00",
    "Östergötland" to "Linköping 58.41 15.62, Boxholm 58.20 15.05, Finspång 58.71 15.77, Kisa 57.99 15.63, " +
            "Mjölby 58.33 15.13, Motala 58.54 15.04, Norrköping 58.59 16.18, Söderköping 58.48 16.32, " +
            "Vadstena 58.45 14.89, Valdemarsvik 58.20 16.60, Ydre 57.86 15.28, Åtvidaberg 58.20 16.00, " +
            "Ödeshög 58.23 14.65"
)

internal val counties = placesByCounty.keys.sortedBy { swedishOrder(it) }

// Gör om texten till orter
private fun Map<String, String>.toPlaces(): List<Place> = flatMap { (county, text) ->
    text.split(", ").map { entry ->
        val parts = entry.split(' ')
        Place(parts.dropLast(2).joinToString(" "), county, parts[parts.size - 2].toDouble(), parts.last().toDouble())
    }
}

// Alla orter i bokstavsordning. Heter flera likadant kommer den större först.
internal val places: List<Place> =
    (placesByCounty.toPlaces() + smallPlacesByCounty.toPlaces()).sortedBy { swedishOrder(it.name) }

// Gör det snabbt att slå upp en ort, även när många profiler ska jämföras
private val placesByName = places.groupBy { it.name.lowercase() }

// Å, Ä och Ö kommer sist i det svenska alfabetet
private fun swedishOrder(name: String): String =
    name.lowercase().replace('å', '{').replace('ä', '|').replace('ö', '}')

// Hittar orten i listan, i första hand i rätt län. Finns bara länet används residensstaden.
internal fun findPlace(city: String, county: String): Place? {
    val sameName = placesByName[city.trim().lowercase()].orEmpty()
    return sameName.find { it.county == county } ?: sameName.firstOrNull()
        ?: placesByCounty[county]?.substringBefore(',')?.let { first -> places.find { first.startsWith("${it.name} ") } }
}

// Orter som passar det man skriver. De som börjar på samma bokstäver kommer först.
internal fun searchPlaces(text: String, county: String? = null): List<Place> {
    val options = if (county == null) places else places.filter { it.county == county }
    val query = text.trim()
    if (query.isEmpty()) return options
    val (starts, rest) = options.partition { it.name.startsWith(query, ignoreCase = true) }
    return starts + rest.filter { it.name.contains(query, ignoreCase = true) || (county == null && it.county.startsWith(query, ignoreCase = true)) }
}

// Avståndet fågelvägen i kilometer
internal fun kilometersBetween(a: Place, b: Place): Int {
    // Gör om grader till radianer, som sinus och cosinus räknar med
    fun radians(degrees: Double) = degrees * PI / 180
    val latitude = sin(radians(b.latitude - a.latitude) / 2).pow(2)
    val longitude = sin(radians(b.longitude - a.longitude) / 2).pow(2)
    val part = latitude + cos(radians(a.latitude)) * cos(radians(b.latitude)) * longitude
    return (2 * 6371 * asin(sqrt(part))).roundToInt()
}

// Behåll telefonens ungefärliga läge som utgångspunkt. Ortsnamnet är bara en ledtråd.
internal fun searchLocation(latitude: Double, longitude: Double): Place {
    val point = Place("", "", latitude, longitude)
    val nearest = places.minBy { kilometersBetween(point, it) }
    val distance = kilometersBetween(point, nearest)
    val label = when {
        distance <= 5 -> "Nära ${nearest.name}"
        distance <= 100 -> "Cirka $distance km från ${nearest.name}"
        else -> "Utanför appens ortslista"
    }
    return point.copy(name = label)
}
