package com.example.match55plus

// Ändra till false när texterna är granskade och färdiga
internal const val LEGAL_TEXTS_ARE_DRAFTS = true

// Offentliga kontaktuppgifter som används i appen.
private const val OWNER = "Jennifer Mellbin"
internal const val CONTACT_EMAIL = "mellbin_@hotmail.com"

// Villkoren, integritetspolicyn och trygghetssidan. Varje del har en rubrik och en text.
// Höj TERMS_VERSION i MemberService.kt när något viktigt ändras.
internal enum class LegalText(val title: String, val sections: List<Pair<String, String>>) {

    Terms(
        "Användarvillkor",
        listOf(
            "Om Match55plus" to
                    "Match55plus är en mötesplats för dig som har fyllt 55 år och söker kärlek, vänskap eller " +
                    "gemenskap. Appen drivs av $OWNER.",
            "Exempelprofiler" to
                    "Profiler märkta med Exempel är påhittade. Du kan få en testmatchning och prova chatten. " +
                    "Ingen annan medlem får dina meddelanden i en sådan chatt.",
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
                    "Sökning: vem du vill träffa, ålder och avstånd.\n" +
                    "Användning: dina val i Upptäck, matchningar, meddelanden, röstmeddelanden, blockeringar och anmälningar.\n" +
                    "Samtycke: när du sa ja och till vilken version av villkoren.\n" +
                    "Mikrofonen används bara när du själv spelar in ett röstmeddelande.",
            "Utkast och sökval" to
                    "När du sparar uppgifter i Om mig eller ändrar dina sökval kan de sparas på ditt konto redan " +
                    "innan du visar profilen. Bilder i utkastet finns på telefonen. När du skickar in profilen " +
                    "kan en administratör granska texten och bilderna.",
            "Synpunkter och testchattar" to
                    "För att förbättra appen sparar vi dina synpunkter, ditt användar-ID och tidpunkten tills du " +
                    "raderar kontot. Administratörer kan läsa synpunkterna. Vi stödjer detta på vårt berättigade " +
                    "intresse av att få veta vad som fungerar och rätta fel. Undvik att skriva känsliga uppgifter. " +
                    "Testchattar med exempelprofiler sparas privat på ditt konto tills du återställer exemplen eller " +
                    "raderar kontot. Meddelandena skickas inte till någon annan medlem.",
            "Frivillig platstjänst" to
                    "Om du väljer att hämta din plats använder appen telefonens ungefärliga position för att " +
                    "räkna avstånd till andra medlemmars orter. Positionen används lokalt i minnet, sparas inte på " +
                    "kontot och visas inte för andra. Slår du på Plats vid inloggning hämtas platsen när du loggar in " +
                    "eller när appen återställer din inloggning. Bara valet på eller av sparas på telefonen. " +
                    "Du kan stänga av det under Min profil, Inställningar.",
            "Varför och med vilket stöd" to
                    "Kontot, matchningarna och meddelandena behövs för att appen ska fungera (avtal). Din profil " +
                    "visas för andra bara om du har sagt ja (samtycke). Anmälningar och avstängningar behövs för " +
                    "medlemmarnas trygghet (berättigat intresse).",
            "Känsliga uppgifter" to
                    "Vem du är och vem du vill träffa kan visa din sexuella läggning. Därför använder vi de " +
                    "uppgifterna för att visa din profil och matcha dig med andra medlemmar efter ditt uttryckliga " +
                    "samtycke. Under Min profil, Synlig för andra kan du ta tillbaka ditt ja. Då tar vi bort den " +
                    "publicerade profilen, matchningarna och samtalen med medlemmar. Kontot, ditt privata " +
                    "profilutkast och dina sökval finns kvar.",
            "Vem som ser vad" to
                    "Andra medlemmar ser din profil när den är synlig. En administratör " +
                    "tittar på nya profiler innan de visas. Bara du och din matchning ser era " +
                    "meddelanden i appen. Den du väljer ser att du har gillat henne eller honom, och " +
                    "om du valde kärlek, vänskap eller båda. Hoppar du över någon får personen inte veta det. En " +
                    "administratör läser anmälningar och kan då se den anmäldas profil. Den som driver appen har " +
                    "teknisk tillgång till databasen, men läser inte meddelanden om det inte krävs enligt lag " +
                    "eller för att utreda ett allvarligt fall.",
            "Var uppgifterna finns" to
                    "Vi använder Google Firebase. Databasen ligger i Stockholm. Inloggningen sköts av Firebase " +
                    "Authentication, som kan behandla uppgifter i USA. Loggar du in med Google, Facebook eller " +
                    "Apple gäller även deras villkor. Vi säljer inte dina uppgifter.",
            "Hur länge vi sparar" to
                    "Vi sparar dina kontouppgifter tills du raderar kontot. Då tar vi bort profil, bilder, val, " +
                    "matchningar, meddelanden och födelsedatum. Avslutar du en matchning raderas samtalet för er båda. " +
                    "Vi sparar granskningsbeslutet så länge profilen finns. När en administratör öppnar listan över " +
                    "anmälningar rensas anmälningar äldre än ett år i omgångar. Anmälningar som ligger till grund " +
                    "för en pågående avstängning sparas så länge avstängningen gäller.",
            "Automatiska beslut" to
                    "Appen väljer vilka profiler du ser efter det du själv har valt, till exempel ålder och avstånd. " +
                    "Varningen för bedrägeri letar efter vissa ord direkt i din telefon och skickar inget vidare. " +
                    "Bara en människa kan stänga av ett konto.",
            "I din telefon" to
                    "Meddelanden och andras profiler sparas inte som filer i telefonen. Ditt eget utkast kan ligga " +
                    "kvar i appen om det inte hann skickas eller om bilderna inte finns på kontot. Slår du på notiser " +
                    "minns telefonen när den senast tittade efter nytt.",
            "Dina rättigheter" to
                    "Under Min profil, Inställningar, Mina uppgifter kan du hämta en kopia av dina uppgifter eller " +
                    "radera kontot. Du kan rätta din profil under Om mig och ta tillbaka samtycket under Synlig för " +
                    "andra. Du kan också be oss att rätta eller radera uppgifter, begränsa hur vi " +
                    "använder uppgifterna eller invända mot det. Skriv till $CONTACT_EMAIL, så svarar vi inom en " +
                    "månad. Är du inte nöjd kan du klaga hos Integritetsskyddsmyndigheten, imy.se."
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
            "Vad betyder bocken?" to
                    "E-post verifierad betyder att medlemmen bekräftat sin e-postadress och att profilen " +
                    "har godkänts för visning. Identiteten är inte kontrollerad. Profilen kan ha ändrats efter granskningen.",
            "I chatten" to
                    "Du kan skicka högst $MAX_UNANSWERED meddelanden i rad till en matchning. När personen svarar kan du skriva igen. " +
                    "Varningar visas för vissa ord och länkar. Även meddelanden utan varning kan vara bedrägeriförsök.",
            "Om något känns fel" to
                    "Högst upp i samtalet och under Visa mer om i Upptäck kan du blockera och " +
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
