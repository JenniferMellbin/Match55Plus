# Firebase in Match55plus

The project remains on Firebase Spark. No billing upgrade is needed: there is no
server code, no Cloud Storage and no push notifications. `firestore.rules` is
what keeps members safe, so every change there needs a test in this directory.

## What members share

Nothing is shared until the member has said yes under Synlig för andra.

| Path | Content | Who can read it |
| --- | --- | --- |
| `members/{uid}` | The public profile. Never email or birth date. | Members, when `visible` is true or they are matched |
| `memberPhotos/{uid}` | The photo as base64, at most 400 000 characters | Same as the profile |
| `consents/{uid}` | When and to which version of the terms the member said yes | The member |
| `likes/{uid}/sent/{other}` | Who the member has chosen | Only the member who chose |
| `matches/{uidA_uidB}` | The match, the latest message and when each has read it | The two members |
| `matches/{id}/messages/{id}` | The messages | The two members |
| `hidden/{viewer}/from/{blocker}` | Blocks | The two involved; the app never tells the viewer |
| `reports/{id}` | Reports | Admins |
| `suspended/{uid}` | Closed accounts | The member and admins |
| `admins/{uid}` | Who is an admin. Added by hand in the console. | The admin |

There is no server that compares choices. When a member chooses someone, the app
tries to create the match and the rules only allow it if the other person has
chosen the same thing. A denied attempt tells the app nothing more than "not yet".
A blocked member can't open the blocker's profile, choose them or write to them.
Lists can't be filtered per person in the rules, so the app hides blockers itself.

`tools/anmalningar-till-mejl` contains the Google Apps Script that sends an email
when a report comes in. It only reads the reason and the name.

## Production configuration

- Project: `match55plus`.
- Standard Firestore `(default)` in `europe-north2` (Stockholm).
- Owner-only rules from `firestore.rules` were published on 2026-12-25.
- Storage is not activated or included in `firebase.json` deployment targets.
  The unused `storage.rules` file denies all access as a defensive default.
- `privateProfiles/{uid}` contains the member's own draft: text and a server
  timestamp. `photoPath` is always null for compatibility with the first schema.

- `memberActivity/{uid}` contains the member's own Discover choices, blocked
  profiles and their search
  preferences (`goal`, `seeking`, `minAge`, `maxAge`). The profile copy of `goal`
  is updated when Om mig is saved. Its owner-only rule was published on 2026-12-29. Matches are
  calculated from the choices.
- `memberChats/{uid}` contains the member's own chats with the example people, at
  most the 100 latest messages in each. Its rule was published on 2026-12-29.

## Deleting an account

Radera konto confirms the member again and then removes, in this order: the
blocks, everything under "What members share" (reports are kept), the documents
in `privateProfiles`, `memberActivity`, `memberChats` and `birthDates`, the local
draft and last the Authentication account. Add new collections to
`FirebaseAccountDataStore` when the app starts to save more.

## Behavior

Save writes a local draft with a durable pending marker before attempting the
Firestore transaction. A successful cloud save confirms profile text only.
Failures retain the local draft; save again to retry. Existing local drafts
are uploaded only when the user presses Save.

Refreshing cloud text preserves the local image for the same account. A new
device gets the image from `memberPhotos` if the profile has been published,
otherwise only the text. A missing cloud record preserves
an existing local draft. If both cloud access and a local copy are unavailable,
the UI shows a retry error instead of presenting a misleading empty profile.

Concurrent saves on different devices use last-commit-wins for profile text.
iOS authentication/profile integration remains a separate task.

## Tests

Install dependencies in this directory with `pnpm install --frozen-lockfile`.
From the repository root:

```
./gradlew :shared:testAndroidHostTest
./firebase-tests/node_modules/.bin/firebase emulators:exec --project demo-match55plus --only firestore 'node --test firebase-tests/*.test.mjs'
```

Rules tests use an isolated demo project, never production. Coordinator tests
cover retry, cancellation, account isolation, fresh-device text restore and
preservation/removal of local images. To manually verify production, save in
the app, confirm that it reports profile text saved on the account, then check
that a second device restores the text without the first device's picture.
Do not clear the original device's data during this test.

## Adminpanel

Under Min profil → Inställningar → Adminpanel hämtas antalet väntande
profiler, öppna anmälningar och avstängda konton direkt från Firestore.
Bara administratörer ser panelen.

Kör `node firebase-tests/admin-statistics.mjs` från projektroten på
projektägarens dator efter inloggning i Firebase CLI. Vid behov används
`firebase-tests/node_modules/.bin/firebase login --interactive` med
projektägarens Google-konto. Använd aldrig projektägarens behörigheter i appen.

Skriptet begär bara antalet Firebase Authentication-konton (även overifierade
och avstängda) och räknar öppna par per kategori i Firestore. Testmatchningar
ingår inte. Endast fältet `statistics` på befintliga administratörsdokument
uppdateras. Inga matchningar, meddelanden eller kontouppgifter kopieras dit.
Senaste mättid visas i panelen. Knappen hämtar senaste sparade mätning och
läser om granskningskön. Den startar inte själv en ny mätning.

På projektägarens Mac kör användarjobbet `se.match55plus.admin-statistics`
skriptet kl. 09.00 lokal tid. Det behöver en giltig Firebase CLI-inloggning
och att projektet, Node och firebase-tests/node_modules ligger kvar.
Kontrollera jobbet med `launchctl print gui/$(id -u)/se.match55plus.admin-statistics`.
