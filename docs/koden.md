# Lär dig koden

En guide till hur Match55plus är byggd. Öppna filerna i Android Studio med två snabba tryck på Skift och skriv filnamnet.

## Tre delar

| Mapp | Vad den gör |
|---|---|
| `shared/src/commonMain` | Nästan hela appen: alla sidor och all logik. Gemensam för Android och iPhone. |
| `shared/src/androidMain` | Pratar med Firebase från Android. |
| `androidApp` | Startar appen på Android och använder mikrofon, kamera, plats och notiser. |

`firestore.rules` bestämmer vem som får läsa och spara vad i databasen. Den gäller även om någon försöker lura appen.

## Läs i den här ordningen

1. `MainActivity.kt`: här startar appen.
2. `App.kt`: bestämmer vilken sida som visas. Leta efter `when (currentScreen)`.
3. `Person.kt`: en kort fil som visar hur en person beskrivs.
4. `DiscoveryStore.kt`: valen i Upptäck och när det blir en matchning.
5. `DiscoverScreen.kt`: hur sidan Upptäck ser ut.
6. `ChatScreen.kt` och `ChatStore.kt`: samtalen.
7. `MemberService.kt`: en lista över allt som appen kan göra med andra medlemmar.
8. `FirebaseMemberService.kt`: hur det sparas på riktigt.

## Namnen på filerna

| Slutar på | Betyder | Exempel |
|---|---|---|
| `Screen` | En hel sida | `ChatScreen.kt` |
| `Content` | Innehållet på en undersida i Min profil | `VisibilityContent.kt` |
| `Store` | Minns saker medan appen är igång | `DiscoveryStore.kt` |
| `Service` | Hämtar och sparar | `MemberService.kt` |
| `Firebase...` | Samma sak, men mot Firebase | `FirebaseMemberService.kt` |
| `Test` | Provar att koden gör rätt | `PlacesTest.kt` |

## Följ ett meddelande genom koden

1. Du trycker på Skicka i `ChatScreen.kt`.
2. `App.kt` tar emot texten i `onSend`.
3. `MemberStore.kt` kontrollerar att texten inte är tom och att du inte har skickat för många i rad.
4. `FirebaseMemberService.kt` sparar meddelandet i `send`.
5. `firestore.rules` säger ja eller nej.
6. Den andra telefonen lyssnar i `messages` och visar meddelandet.

## Ord du ser ofta

| Ord | Betyder |
|---|---|
| `fun` | En funktion, alltså något appen kan göra |
| `val` / `var` | Ett värde som inte kan bytas / som kan bytas |
| `String?` | Frågetecknet betyder att värdet kan saknas (`null`) |
| `@Composable` | Funktionen ritar något på skärmen |
| `remember` | Kom ihåg värdet när skärmen ritas om |
| `mutableStateOf` | Ett värde som får skärmen att ritas om när det ändras |
| `suspend` | Funktionen kan vänta, till exempel på nätet, utan att appen låser sig |
| `launch` | Startar något som får ta tid |
| `Flow` | Ett flöde som skickar ett nytt värde varje gång något ändras |
| `data class` | En samling uppgifter som hör ihop |
| `interface` | En lista på vad något ska kunna, utan att säga hur |
| `override` | Här är svaret på hur |
| `private` | Används bara i den här filen eller klassen |
| `internal` | Används bara i den här delen av projektet |

## Prova själv

Ändra en sak i taget och starta appen efteråt.

- Byt en färg högst upp i `App.kt`.
- Ändra hälsningen i `personalGreeting` i `PageMotion.kt`.
- Ändra en exempelperson i `MoreExampleProfiles.kt`.

Blir det fel ångrar du med Cmd + Z.
