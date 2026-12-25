# Private profile storage

Android stores private profile text in `privateProfiles/{uid}` and JPEG files
in `privateProfilePhotos/{uid}/{imageId}.jpg`. No public download URLs are saved.
Only the matching, email-verified account can access these paths under the rules
in this repository. Other collections and paths are denied by these rules.

## Production setup (Firestore rules deployed; Storage pending)

1. Sign in to Firebase project `match55plus` with an administrator account.
2. Inspect existing deployed rules before replacing them: merge any unrelated
   rules that the project already needs.
3. Enable Cloud Firestore and Cloud Storage if missing. Choose the intended EU
   location before creating resources. Any billing upgrade requires the owner's
   approval and must be completed by the owner.
4. From the repository root, deploy the reviewed rules with Firebase CLI:
   `firebase deploy --only firestore:rules,storage --project match55plus`.
5. Save a profile in the Android app and verify the message says it was saved on
   the account. Sign in on a second emulator/device and check text and image.
   Do not clear the original device's app data to simulate this test.

## Local checks

Install this directory's dependencies using `pnpm install --frozen-lockfile`.
From the repository root, run:

```
./firebase-tests/node_modules/.bin/firebase emulators:exec --project demo-match55plus --only firestore,storage 'node --test firebase-tests/rules.test.mjs'
```

This uses an isolated demo project, never the production project.
Kotlin coordinator tests run with `./gradlew :shared:testAndroidHostTest`.

## Save and recovery behavior

- Save the local draft with a durable pending marker before uploading.
- Upload the image before changing the profile document. Each upload uses a new
  immutable object, so a failed save cannot change the image in the old profile.
- Confirm cloud success only after Firestore acknowledges its transaction.
- On error/timeout, keep the pending draft and show local-only status. The user
  retries by saving again. Pending local edits win over downloaded data.
- Existing local drafts migrate only when the user presses Save.
- A fresh device with no cached draft shows a retry error if the server cannot
  be read, rather than incorrectly presenting a blank account.
- Text and image must both load successfully before replacing a local copy.
- Simultaneous successful saves on different devices use last-commit-wins.
- Uploaded images from replaced profiles or interrupted saves remain private in
  Storage. Automated orphan cleanup and account deletion are not implemented;
  deleting the picture in the profile removes its reference, not historical
  Storage objects. Add retention cleanup before public release.

The implementation is Android-only; iOS still needs its authentication and
profile service integration.

## Verification on 2026-12-25

- Android debug build, shared metadata compilation and Android lint passed.
- Seven sync coordinator tests passed; the existing test suite also passed.
- Six Firestore/Storage emulator rule tests passed, including denial of other
  accounts and unverified users, size limits and immutable image writes.
- Storage activation/rules deployment and a real second-device round trip
  remain pending verification of the billing setup and Storage configuration. Emulator tests do not establish production
  configuration or permissions.

## Firebase console progress

- Created the `(default)` Standard Firestore database in `europe-north2`
  (Stockholm) in production mode. The owner-only Firestore rules were published after explicit approval.
- Published `firestore.rules` in the Firebase console on 2026-12-25 (console
  version Today, 9:05 PM). Verified users can access only their own profile.
- The user reports that the Blaze upgrade is complete. This has not yet been
  verified in the console. Storage activation and rules deployment remain
  pending; no end-to-end production photo sync has been confirmed.
- Do not claim that production profile or photo synchronization is working yet.
