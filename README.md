<p align="center">
  <img src="shared/src/commonMain/composeResources/drawable/match55_logo.png" alt="Match55+ Kärlek, vänskap och gemenskap" width="320">
</p>

# Match55plus

En svensk app för dig som har fyllt 55 och vill hitta kärlek, vänskap eller någon att göra saker med.
Texten är stor, stegen är få och tryggheten kommer först.

> Appen är under utveckling och är inte släppt än. Profilerna som är märkta som exempel är påhittade.

## Det här finns i appen

- **Upptäck:** titta på profiler och välj vänskap, kärlek eller båda
- **Har gillat dig:** se vilka som har gillat dig och gilla tillbaka
- **Matchningar:** ni kan skriva till varandra först när båda har valt samma sak
- **Min profil:** upp till tre bilder, intressen och en presentation
- **Hjälp i början:** ett steg i taget för nya medlemmar
- **Notiser:** säger till om något nytt, utan att visa namn

## Trygghet

- Din profil visas för andra först när du själv har sagt ja och en administratör har godkänt den
- Appen varnar för meddelanden om pengar, koder och misstänkta länkar
- Du kan avmatcha, blockera och anmäla
- Du kan hämta en kopia av dina uppgifter, ta tillbaka ditt samtycke och radera kontot i appen
- Hur appen följer GDPR står i `docs/gdpr.md`
- En guide för den som vill lära sig koden finns i `docs/koden.md`
- Reglerna i `firestore.rules` bestämmer vem som får läsa och ändra vad

## Tekniken

| Del | Används till |
| --- | --- |
| Kotlin Multiplatform | samma kod för Android och iPhone |
| Compose Multiplatform | alla skärmar |
| Firebase Authentication | inloggning |
| Cloud Firestore | profiler, matchningar och meddelanden |
| WorkManager | notiser på Android |

Android är längst framme. På iPhone öppnas provversionen, eftersom inloggningen inte är kopplad där än.

## Så är projektet uppdelat

- `shared/src/commonMain`: skärmar och logik som är gemensamma
- `shared/src/androidMain`: kopplingen till Firebase på Android
- `shared/src/iosMain`: starten på iPhone
- `androidApp` och `iosApp`: själva apparna
- `firebase-tests`: tester av säkerhetsreglerna
- `tools`: hjälpmedel, till exempel mejl om anmälningar

## Ladda ner och prova på Android

Öppna [provversionen](https://github.com/JenniferMellbin/Match55Plus/releases/tag/provversion) på telefonen och hämta
`Match55plus-prov.apk`. Du behöver inget konto, alla personer är påhittade och inget skickas till Firebase.

## Kör appen

1. Öppna projektet i Android Studio.
2. Välj `androidApp` och tryck på Run.

`Betaversion` i samma lista bygger appen för inbjudna testare, med riktiga konton och tydligt märkta exempelpersoner.
Filen hamnar i `androidApp/build/outputs/apk/beta`.

Testerna körs med:

```
./gradlew :shared:testAndroidHostTest
```

## Om projektet

Match55plus byggs av Jennifer Mellbin.
