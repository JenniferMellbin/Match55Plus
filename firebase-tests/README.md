# Private profiles on Spark

The project remains on Firebase Spark. No billing upgrade is needed for this
implementation. Firestore is used within the plan's quotas; profile photos
remain in the app's private local draft storage and are never uploaded.

## Production configuration

- Project: `match55plus`.
- Standard Firestore `(default)` in `europe-north2` (Stockholm).
- Owner-only rules from `firestore.rules` were published on 2026-12-25.
- Storage is not activated or included in `firebase.json` deployment targets.
  The unused `storage.rules` file denies all access as a defensive default.
- `privateProfiles/{uid}` contains text and a server timestamp. `photoPath` is
  always null for compatibility with the deployed schema. No image bytes or
  download URLs are written to Firestore.

- `memberActivity/{uid}` contains the member's own Discover choices, blocked
  profiles and their search
  preferences (`goal`, `seeking`, `minAge`, `maxAge`). The profile copy of `goal`
  is updated when Om mig is saved. Its owner-only rule was published on 2026-12-29. Matches are
  calculated from the choices.
- `memberChats/{uid}` contains the member's own example chats, at most the 100
  latest messages in each. Its owner-only rule was published on 2026-12-29.
  Real chats between two members need a different, shared structure.

## Deleting an account

Radera konto confirms the member again, removes the documents in
`privateProfiles`, `memberActivity`, `memberChats` and `birthDates` in one
transaction, then the local draft and last the Authentication account. Add new
collections to `FirebaseAccountDataStore` when the app starts to save more.
The delete rule for `birthDates` has to be published for this to work.

## Behavior

Save writes a local draft with a durable pending marker before attempting the
Firestore transaction. A successful cloud save confirms profile text only.
Failures retain the local draft; save again to retry. Existing local drafts
are uploaded only when the user presses Save.

Refreshing cloud text preserves the local image for the same account. Another
device receives text without an image. Removing or changing a local image
does not change pictures on other devices. A missing cloud record preserves
an existing local draft. If both cloud access and a local copy are unavailable,
the UI shows a retry error instead of presenting a misleading empty profile.

Concurrent saves on different devices use last-commit-wins for profile text.
iOS authentication/profile integration remains a separate task.

## Tests

Install dependencies in this directory with `pnpm install --frozen-lockfile`.
From the repository root:

```
./gradlew :shared:testAndroidHostTest
./firebase-tests/node_modules/.bin/firebase emulators:exec --project demo-match55plus --only firestore 'node --test firebase-tests/rules.test.mjs'
```

Rules tests use an isolated demo project, never production. Coordinator tests
cover retry, cancellation, account isolation, fresh-device text restore and
preservation/removal of local images. To manually verify production, save in
the app, confirm that it reports profile text saved on the account, then check
that a second device restores the text without the first device's picture.
Do not clear the original device's data during this test.
