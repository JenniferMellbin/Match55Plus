import { readFile } from 'node:fs/promises';
import { after, before, test } from 'node:test';
import { initializeTestEnvironment, assertFails, assertSucceeds } from '@firebase/rules-unit-testing';
import { doc, setDoc, getDoc, collection, getDocs, serverTimestamp } from 'firebase/firestore';
import { ref, uploadBytes, getBytes } from 'firebase/storage';

let env;
const profile = (changes = {}) => ({
  displayName: 'Eva', city: '', introduction: '', interests: '', goal: 'Both',
  photoPath: null, updatedAt: serverTimestamp(), ...changes
});
before(async () => {
  env = await initializeTestEnvironment({
    projectId: 'demo-match55plus',
    firestore: { rules: await readFile(new URL('../firestore.rules', import.meta.url), 'utf8') },
    storage: { rules: await readFile(new URL('../storage.rules', import.meta.url), 'utf8') }
  });
});
after(async () => { await env?.cleanup(); });
const owner = () => env.authenticatedContext('alice', { email_verified: true });

test('verified owner can write and read private profile', async () => {
  const target = doc(owner().firestore(), 'privateProfiles/alice');
  await assertSucceeds(setDoc(target, profile({ photoPath: "privateProfilePhotos/alice/sample.jpg" })));
  await assertSucceeds(getDoc(target));
});
test('other accounts, unverified accounts and anonymous visitors are denied', async () => {
  for (const context of [env.authenticatedContext('bob', { email_verified: true }),
    env.authenticatedContext('alice', { email_verified: false }), env.unauthenticatedContext()]) {
    const target = doc(context.firestore(), 'privateProfiles/alice');
    await assertFails(getDoc(target));
    await assertFails(setDoc(target, profile()));
  }
});
test('private profiles cannot be listed', async () => {
  await assertFails(getDocs(collection(owner().firestore(), 'privateProfiles')));
});
test('reject invalid fields, oversized text and another accounts photo path', async () => {
  for (const change of [{ displayName: '' }, { displayName: 'x'.repeat(51) },
    { introduction: 'x'.repeat(501) }, { goal: 'Invalid' }, { admin: true },
    { photoPath: 'privateProfilePhotos/bob/test.jpg' }, { updatedAt: null }]) {
    await assertFails(setDoc(doc(owner().firestore(), 'privateProfiles/alice'), profile(change)));
  }
});
test('owner can upload and read JPEG; other users cannot read or write it', async () => {
  const path = 'privateProfilePhotos/alice/sample.jpg';
  await assertSucceeds(uploadBytes(ref(owner().storage(), path), new Uint8Array([255, 216, 255, 217]), {contentType:'image/jpeg'}));
  await assertSucceeds(getBytes(ref(owner().storage(), path)));
  for (const context of [env.authenticatedContext('bob', {email_verified:true}),
    env.authenticatedContext('alice', {email_verified:false}), env.unauthenticatedContext()]) {
    await assertFails(getBytes(ref(context.storage(), path)));
    await assertFails(uploadBytes(ref(context.storage(), 'privateProfilePhotos/alice/other.jpg'), new Uint8Array([1]), {contentType:'image/jpeg'}));
  }
});
test('reject oversized images, wrong types and overwriting immutable photos', async () => {
  const storage = owner().storage();
  await assertFails(uploadBytes(ref(storage, 'privateProfilePhotos/alice/large.jpg'), new Uint8Array(1024 * 1024 + 1), {contentType:'image/jpeg'}));
  await assertFails(uploadBytes(ref(storage, 'privateProfilePhotos/alice/text.jpg'), new Uint8Array([1]), {contentType:'text/plain'}));
  await assertSucceeds(uploadBytes(ref(storage, 'privateProfilePhotos/alice/immutable.jpg'), new Uint8Array([1]), {contentType:'image/jpeg'}));
  await assertFails(uploadBytes(ref(storage, 'privateProfilePhotos/alice/immutable.jpg'), new Uint8Array([2]), {contentType:'image/jpeg'}));
});
