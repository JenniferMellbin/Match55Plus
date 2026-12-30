import { readFile } from 'node:fs/promises';
import { after, before, test } from 'node:test';
import { initializeTestEnvironment, assertFails, assertSucceeds } from '@firebase/rules-unit-testing';
import { doc, setDoc, getDoc, deleteDoc, collection, getDocs, serverTimestamp } from 'firebase/firestore';

let env;
const profile = (changes = {}) => ({
  displayName: 'Eva', city: '', introduction: '', interests: '', goal: 'Both',
  photoPath: null, updatedAt: serverTimestamp(), ...changes
});
before(async () => {
  env = await initializeTestEnvironment({
    projectId: 'demo-match55plus',
    firestore: { rules: await readFile(new URL('../firestore.rules', import.meta.url), 'utf8') }
  });
  // Data från en tidigare körning får inte påverka testerna
  await env.clearFirestore();
});
after(async () => { await env?.cleanup(); });
const owner = () => env.authenticatedContext('alice', { email_verified: true });

test('verified owner can write and read private profile', async () => {
  const target = doc(owner().firestore(), 'privateProfiles/alice');
  await assertSucceeds(setDoc(target, profile({ photoPath: "privateProfilePhotos/alice/sample.jpg" })));
  await assertSucceeds(getDoc(target));
  await assertSucceeds(setDoc(target, profile({ gender: 'Woman', county: 'Skåne' })));
  await assertSucceeds(setDoc(target, profile({ gender: null })));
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
    { photoPath: 'privateProfilePhotos/bob/test.jpg' }, { updatedAt: null }, { gender: 'X' }, { county: 'x'.repeat(41) }]) {
    await assertFails(setDoc(doc(owner().firestore(), 'privateProfiles/alice'), profile(change)));
  }
});
const birthDate = (changes = {}) => ({ year: 1960, month: 5, day: 12, createdAt: serverTimestamp(), ...changes });
test('a new, unverified account can save its birth date once', async () => {
  const target = doc(env.authenticatedContext('carol', { email_verified: false }).firestore(), 'birthDates/carol');
  await assertSucceeds(getDoc(target));
  await assertSucceeds(setDoc(target, birthDate()));
  await assertSucceeds(getDoc(target));
  await assertFails(setDoc(target, birthDate({ year: 1950 })));
});
test('a member can delete everything saved about them, and nobody else can', async () => {
  const names = ['privateProfiles', 'memberActivity', 'memberChats', 'birthDates'];
  await env.withSecurityRulesDisabled(async (context) => {
    for (const name of names) await setDoc(doc(context.firestore(), `${name}/erin`), { saved: true });
  });
  const mine = env.authenticatedContext('erin', { email_verified: true }).firestore();
  const others = [env.authenticatedContext('bob', { email_verified: true }), env.unauthenticatedContext()];
  for (const name of names) {
    for (const context of others) await assertFails(deleteDoc(doc(context.firestore(), `${name}/erin`)));
    await assertSucceeds(deleteDoc(doc(mine, `${name}/erin`)));
  }
});
test('a leap day birth date is accepted', async () => {
  const target = doc(env.authenticatedContext('leap').firestore(), 'birthDates/leap');
  await assertSucceeds(setDoc(target, birthDate({ year: 1960, month: 2, day: 29 })));
});
test('birth dates are private and must be at least 55 years ago', async () => {
  for (const context of [env.authenticatedContext('bob'), env.unauthenticatedContext()]) {
    await assertFails(getDoc(doc(context.firestore(), 'birthDates/dave')));
    await assertFails(setDoc(doc(context.firestore(), 'birthDates/dave'), birthDate()));
  }
  const own = doc(env.authenticatedContext('dave').firestore(), 'birthDates/dave');
  for (const change of [{ year: new Date().getUTCFullYear() - 54 }, { year: '1960' }, { month: 13 }, { extra: true }]) {
    await assertFails(setDoc(own, birthDate(change)));
  }
});
const activity = (changes = {}) => ({
  choices: [{ name: 'Eva', goal: 'Both', unmatched: false }], blocked: ['Lars'],
  updatedAt: serverTimestamp(), ...changes
});
test('only the verified owner can read and change saved choices', async () => {
  const own = doc(owner().firestore(), 'memberActivity/alice');
  await assertSucceeds(getDoc(own));
  await assertSucceeds(setDoc(own, activity()));
  await assertSucceeds(setDoc(own, activity({ choices: [], blocked: [] })));
  await assertSucceeds(setDoc(own, activity({ seeking: 'Women' })));
  await assertFails(setDoc(own, activity({ seeking: 'Invalid' })));
  await assertSucceeds(setDoc(own, activity({ goal: 'Love', minAge: 60, maxAge: 75 })));
  await assertSucceeds(setDoc(own, activity({ maxDistance: 50, blocked: ['Eva', { id: 'bo', name: 'Bo' }] })));
  for (const change of [{ goal: 'Invalid' }, { minAge: 54 }, { maxAge: 101 }, { minAge: 80, maxAge: 70 }, { minAge: '60' }, { maxDistance: '50' }, { maxDistance: -1 }]) {
    await assertFails(setDoc(own, activity(change)));
  }
  for (const context of [env.authenticatedContext('bob', { email_verified: true }),
    env.authenticatedContext('alice', { email_verified: false }), env.unauthenticatedContext()]) {
    const target = doc(context.firestore(), 'memberActivity/alice');
    await assertFails(getDoc(target));
    await assertFails(setDoc(target, activity()));
  }
  for (const change of [{ choices: 'Eva' }, { blocked: Array(501).fill('x') }, { admin: true }, { updatedAt: null }]) {
    await assertFails(setDoc(own, activity(change)));
  }
});
const chats = (changes = {}) => ({
  chats: [{ name: 'Eva', unread: false, messages: [{ text: 'Hej!', sentAt: 1, fromMe: true }] }],
  updatedAt: serverTimestamp(), ...changes
});
test('only the verified owner can read and change saved chats', async () => {
  const own = doc(owner().firestore(), 'memberChats/alice');
  await assertSucceeds(setDoc(own, chats()));
  await assertSucceeds(getDoc(own));
  await assertSucceeds(setDoc(own, chats({ chats: [] })));
  for (const context of [env.authenticatedContext('bob', { email_verified: true }),
    env.authenticatedContext('alice', { email_verified: false }), env.unauthenticatedContext()]) {
    const target = doc(context.firestore(), 'memberChats/alice');
    await assertFails(getDoc(target));
    await assertFails(setDoc(target, chats()));
  }
  for (const change of [{ chats: 'Hej' }, { chats: Array(501).fill({}) }, { admin: true }, { updatedAt: null }]) {
    await assertFails(setDoc(own, chats(change)));
  }
});
