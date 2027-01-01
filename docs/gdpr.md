# GDPR i Match55plus

Det här är vårt register över hur appen hanterar personuppgifter, och en lista på vad som återstår.
Det är ett arbetsdokument och ersätter inte råd från en jurist.

## Register över behandlingar

| Behandling | Uppgifter | Rättslig grund | Hur länge |
| --- | --- | --- | --- |
| Konto och inloggning | e-postadress, inloggningssätt | avtal | tills kontot raderas |
| Ålderskontroll | födelsedatum | avtal | tills kontot raderas |
| Privat profilutkast | profiltext, visningsnamn, ort, län, kön, intressen och mål sparas på kontot. Bilder finns lokalt innan profilen skickas in | behöver bedömas före extern beta, se nedan | tills användaren ändrar uppgifterna eller raderar kontot |
| Plats för avstånd | ungefärlig position i minnet och ett lokalt val för automatisk hämtning | frivilligt val i appen och behörighet i Android | positionen försvinner vid utloggning eller när appen avslutas, inställningen sparas lokalt |
| Testchattar | exempelprofil, text och tid på medlemmens privata konto | avtal | tills exemplen återställs, samtalet tas bort eller kontot raderas |
| Profil som visas för andra | namn, ålder, kön, ort, bilder, presentation, intressen, vad man söker | uttryckligt samtycke, artikel 9.2 a | tills samtycket tas tillbaka |
| Matchning | val, vem man vill träffa, ålder och avstånd i filtret | uttryckligt samtycke | tills samtycket tas tillbaka eller kontot raderas |
| Meddelanden | texter, röstmeddelanden på högst en minut och tider | avtal | tills någon avslutar matchningen |
| Anmälningar | vem, om vem, orsak och beskrivning | berättigat intresse: trygghet | gallras i omgångar efter ett år när admin öppnar listan, pågående avstängningar undantas |
| Granskning av nya profiler | profilen och svaret | berättigat intresse: trygghet | så länge profilen finns |
| Synpunkter om appen | vem och vad man skrev | berättigat intresse: förbättra appen | tills kontot raderas |
| Avstängda konton | kontonummer och orsak | berättigat intresse: trygghet | så länge avstängningen gäller |
| Mejl om nya anmälningar | bara orsaken, aldrig namn | berättigat intresse | gallras i mejlkorgen |

Personuppgiftsbiträde: Google (Firebase Authentication och Cloud Firestore). Databasen ligger i Stockholm.
Inloggningen kan behandlas i USA. Googles villkor för databehandling ska vara godkända i Firebase.

## Det här finns i appen

| Rättighet eller krav | Var |
| --- | --- |
| Tydlig information | Integritetspolicyn, före registrering och under Inställningar |
| Villkor vid nytt konto | Tre tomma kryssrutor innan några uppgifter fylls i, även med Google. Tid och version sparas i `accountTerms`. |
| Samtycke | Två tomma kryssrutor under Synlig för andra. Tid och version sparas. |
| Nytt samtycke när villkoren ändras | Höj `TERMS_VERSION` i `MemberService.kt`, så frågas alla igen |
| Ta tillbaka samtycke | Synlig för andra, Ta tillbaka mitt samtycke |
| Få en kopia | Inställningar, Mina uppgifter, Hämta en kopia |
| Rätta | Min profil, Om mig |
| Radera | Inställningar, Radera konto |
| Så lite som möjligt | Exakt plats och telefonnummer efterfrågas inte. Notiser visar inga namn. |
| Gallring | Anmälningar äldre än ett år rensas i omgångar när en administratör öppnar Anmälningar. Pågående avstängningar undantas. |
| Säkerhet | `firestore.rules` med tester, inga säkerhetskopior, inga meddelanden som filer i telefonen |

## Om något går fel

1. Stoppa läckan, till exempel genom att stänga reglerna i Firestore.
2. Skriv ner vad som hände, när, vilka uppgifter det gäller och hur många som berörs.
3. Anmäl till Integritetsskyddsmyndigheten inom 72 timmar, om det inte är osannolikt att någon drabbas.
4. Berätta för medlemmarna om risken för dem är hög.

## Kvar innan appen släpps

- [x] Fyll i en kontaktadress i `LegalTexts.kt`
- [ ] Låt en jurist granska texterna och sätt sedan `LEGAL_TEXTS_ARE_DRAFTS` till `false`
- [ ] Kontrollera att det finns rätt stöd för synk av privata utkast och sökval före samtycke till publicering samt efter återkallat samtycke. Kontrollera även att texter om platstjänster och utlandsöverföringar stämmer med faktisk drift.
- [ ] Gör en konsekvensbedömning, eftersom appen hanterar uppgifter om sexuell läggning
- [ ] Bedöm om ett dataskyddsombud behövs
- [ ] Kontrollera att Googles villkor för databehandling är godkända i Firebase
- [ ] Bestäm hur länge konton som inte används ska finnas kvar
- [ ] Lägg ut integritetspolicyn och en sida om kontoradering på webben
- [x] Använd `AppFeatures.Released` i den släppta appen. Betan behåller märkta exempelprofiler.
