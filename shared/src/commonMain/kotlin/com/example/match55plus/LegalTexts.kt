package com.example.match55plus

// Ändra till false när texterna är granskade och färdiga
internal const val LEGAL_TEXTS_ARE_DRAFTS = true

// Fyll i dessa två innan appen släpps. De används i alla texter nedanför.
private const val OWNER = "[namn eller företag]"
internal const val CONTACT_EMAIL = "[e-postadress]"

// Villkoren, integritetspolicyn och trygghetssidan. Varje del har en rubrik och en text.
// Höj TERMS_VERSION i MemberService.kt när något viktigt ändras.
internal enum class LegalText(val title: String, val sections: List<Pair<String, String>>) {

    Terms(
        "Användarvillkor",
        listOf(
            "Om Match55plus" to
                    "Match55plus är en mötesplats för dig som har fyllt 55 år och söker kärlek, vänskap eller " +
                    "gemenskap. Appen drivs av $OWNER.",
            "Vem som får vara med" to
                    "Du måste ha fyllt 55 år. Du får ha ett konto, det ska vara ditt eget och uppgifterna ska " +
                    "stämma. Använd bara bilder på dig själv.",
            "Så behandlar vi varandra" to
                    "Var vänlig och ärlig. Det är inte tillåtet att hota, trakassera eller sprida hat, låtsas vara " +
                    "någon annan, be om pengar, sälja saker, skicka sexuella bilder som den andra inte vill ha " +
                    "eller sprida andras uppgifter, bilder eller meddelanden.",
            "Barn" to
                    "Vi accepterar aldrig något som rör sexuella övergrepp mot barn. Det leder till att kontot " +
                    "stängs av och till polisanmälan. Läs mer på sidan Trygghet.",
            "Blockera och anmäl" to
                    "Du kan blockera och anmäla andra i appen. Vi läser anmälningarna och kan ta bort profiler " +
                    "och stänga av konton som bryter mot villkoren.",
            "Dina texter och bilder" to
                    "Du äger det du lägger upp. Vi får visa det för andra medlemmar så länge din profil är synlig, " +
                    "och för dina matchningar så länge ni är matchade.",
            "Vårt ansvar" to
                    "Vi kontrollerar inte medlemmarnas identitet eller bakgrund. Var försiktig och träffas på en " +
                    "allmän plats första gången. Appen kan ibland vara nere eller innehålla fel.",
            "Sluta använda appen" to
                    "Du kan radera ditt konto när du vill under Min profil, Inställningar, Radera konto.",
            "Ändringar" to
                    "Om vi ändrar något viktigt berättar vi det i appen innan ändringen börjar gälla.",
            "Kontakt" to "Frågor om villkoren skickas till $CONTACT_EMAIL."
        )
    ),

    Privacy(
        "Integritetspolicy",
        listOf(
            "Vem som ansvarar" to
                    "$OWNER är personuppgiftsansvarig. Du når oss på $CONTACT_EMAIL.",
            "Det här sparar vi" to
                    "Konto: din e-postadress och hur du loggar in.\n" +
                    "Ålder: ditt födelsedatum. Det visas aldrig för andra.\n" +
                    "Profil: namn, om du är kvinna, man eller annat, ort, län, presentation, intressen, bilder och " +
                    "om du söker kärlek eller vänskap.\n" +
                    "Sökning: vem du vill träffa, ålder och län.\n" +
                    "Användning: dina val i Upptäck, matchningar, meddelanden, träffar, blockeringar och anmälningar.\n" +
                    "Samtycke: när du sa ja och till vilken version av villkoren.",
            "Varför och med vilket stöd" to
                    "Kontot, matchningarna och meddelandena behövs för att appen ska fungera (avtal). Din profil " +
                    "visas för andra bara om du har sagt ja (samtycke). Anmälningar och avstängningar behövs för " +
                    "medlemmarnas trygghet (berättigat intresse).",
            "Känsliga uppgifter" to
                    "Vem du är och vem du vill träffa kan visa din sexuella läggning. Därför använder vi de " +
                    "uppgifterna bara om du uttryckligen har sagt ja. Du kan ta tillbaka ditt ja när du vill " +
                    "under Min profil, Synlig för andra.",
            "Vem som ser vad" to
                    "Andra medlemmar ser din profil när den är synlig. Bara du och din matchning ser era " +
                    "meddelanden i appen. Ordnar du en träff ser andra medlemmar den, och alla som ska med ser vilka " +
                    "som kommer och det som skrivs i gruppen. Den du väljer får veta det först när ni har valt varandra. En " +
                    "administratör läser anmälningar och kan då se den anmäldas profil. Den som driver appen har " +
                    "teknisk tillgång till databasen, men läser inte meddelanden om det inte krävs enligt lag " +
                    "eller för att utreda ett allvarligt fall.",
            "Var uppgifterna finns" to
                    "Vi använder Google Firebase. Databasen ligger i Stockholm. Inloggningen sköts av Firebase " +
                    "Authentication, som kan behandla uppgifter i USA. Loggar du in med Google, Facebook eller " +
                    "Apple gäller även deras villkor. Vi säljer inte dina uppgifter.",
            "Hur länge vi sparar" to
                    "Tills du raderar kontot. Då tas profil, bilder, val, matchningar, meddelanden, träffar och födelsedatum " +
                    "bort direkt. Anmälningar sparas i högst 12 månader.",
            "Dina rättigheter" to
                    "Du kan få veta vad vi har sparat, rätta det, få det raderat eller få ut en kopia. Skriv till " +
                    "$CONTACT_EMAIL. Är du inte nöjd kan du klaga hos Integritetsskyddsmyndigheten, imy.se."
        )
    ),

    Safety(
        "Trygghet",
        listOf(
            "Råd när du träffar nya människor" to
                    "Skicka aldrig pengar och lämna aldrig ut koder, BankID eller kortuppgifter.\n" +
                    "Skriv i appen tills du känner dig trygg.\n" +
                    "Träffas på en allmän plats första gången och berätta för någon vart du ska.\n" +
                    "Lita på magkänslan. Du får alltid säga nej.",
            "Om något känns fel" to
                    "Tryck på Mer i samtalet eller Visa mer om i Upptäck. Där kan du avmatcha, blockera och " +
                    "anmäla. Den andra får inte veta vem som har anmält. Ring 112 om det är akut och 114 14 till " +
                    "polisen om det inte är akut.",
            "Skydd av barn" to
                    "Match55plus är bara för personer som har fyllt 55 år. Vi förbjuder sexuella övergrepp mot " +
                    "barn, sexuellt utnyttjande av barn och allt material som visar det. Det gäller profiler, " +
                    "bilder och meddelanden.\n" +
                    "Vi tar bort sådant så snart vi får veta det, stänger av kontot och anmäler till polisen. Vi " +
                    "följer de lagar som gäller.",
            "Kontakt om barns säkerhet" to
                    "$OWNER, $CONTACT_EMAIL. Du kan också anmäla direkt i appen."
        )
    )
}
