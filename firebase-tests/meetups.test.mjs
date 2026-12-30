// Regler för träffar: vem som får föreslå, vara med, skriva, ta bort någon och ställa in.
import { readFile } from 'node:fs/promises';
import { after, before, beforeEach, test } from 'node:test';
import assert from 'node:assert/strict';
import { initializeTestEnvironment, assertFails, assertSucceeds } from '@firebase/rules-unit-testing';
import {
  addDoc, arrayRemove, arrayUnion, collection, deleteDoc, doc, getDoc, getDocs, limit, orderBy, query,
  serverTimestamp, setDoc, setLogLevel, updateDoc, where, writeBatch
} from 'firebase/firestore';

setLogLevel('silent');
let env;
const day = 24 * 60 * 60 * 1000;
const inDays = (days) => new Date(Date.now() + days * day);
const names = { anna: 'Anna', bo: 'Bo', cia: 'Cia', dan: 'Dan' };
const db = (uid) => env.authenticatedContext(uid, { email_verified: true }).firestore();
const seed = (write) => env.withSecurityRulesDisabled((context) => write(context.firestore()));
const seedMember = (uid, visible = true) =>
  seed((store) => setDoc(doc(store, `members/${uid}`), { displayName: names[uid], visible }));
const meetup = (changes = {}) => ({
  owner: 'anna', ownerName: 'Anna', title: 'Promenad längs havet', kind: 'Walk', description: 'Lugnt tempo.',
  city: 'Malmö', county: 'Skåne', startsAt: inDays(3), maxPeople: 3, participants: ['anna'], removed: [],
  cancelled: false, createdAt: serverTimestamp(), lastAt: serverTimestamp(), lastFrom: null, readAt: {}, ...changes
});
const seedMeetup = (changes = {}) => seed((store) => setDoc(doc(store, 'meetups/m1'),
  meetup({ createdAt: new Date(), lastAt: new Date(), ...changes })));
const target = (uid) => doc(db(uid), 'meetups/m1');

before(async () => {
  env = await initializeTestEnvironment({
    projectId: 'demo-match55plus-meetups',
    firestore: { rules: await readFile(new URL('../firestore.rules', import.meta.url), 'utf8') }
  });
});
beforeEach(async () => {
  await env.clearFirestore();
  for (const uid of Object.keys(names)) await seedMember(uid, uid !== 'dan');
});
after(async () => { await env?.cleanup(); });

test('visible members can suggest a meetup, but only in their own name', async () => {
  const add = (uid, changes) => addDoc(collection(db(uid), 'meetups'), meetup(changes));
  await assertSucceeds(add('anna'));
  await assertFails(add('bo'));
  await assertFails(add('dan', { owner: 'dan', ownerName: 'Dan', participants: ['dan'] }));
  for (const change of [{ ownerName: 'Bo' }, { title: '' }, { title: 'x'.repeat(81) }, { kind: 'Party' },
    { description: 'x'.repeat(501) }, { city: '' }, { startsAt: inDays(-1) }, { startsAt: inDays(400) },
    { startsAt: 'snart' }, { maxPeople: 1 }, { maxPeople: 21 }, { participants: ['anna', 'bo'] },
    { removed: ['bo'] }, { cancelled: true }, { createdAt: new Date(0) }, { readAt: { bo: new Date() } }, { phone: '070' }]) {
    await assertFails(add('anna', change));
  }
});
test('only visible members can look for meetups', async () => {
  await seedMeetup();
  const upcoming = (uid, count = 50) => getDocs(query(collection(db(uid), 'meetups'),
    where('startsAt', '>', new Date()), orderBy('startsAt'), limit(count)));
  assert.equal((await assertSucceeds(upcoming('bo'))).size, 1);
  await assertFails(upcoming('bo', 51));
  await assertFails(upcoming('dan'));
  await assertFails(getDocs(query(collection(env.unauthenticatedContext().firestore(), 'meetups'), limit(5))));
  await assertSucceeds(getDoc(target('bo')));
  await assertFails(getDoc(target('dan')));
});
test('members can join until it is full, and leave again', async () => {
  await seedMeetup({ maxPeople: 2 });
  const join = (uid) => updateDoc(target(uid), { participants: arrayUnion(uid) });
  await assertFails(updateDoc(target('bo'), { participants: arrayUnion('cia') }));
  await assertFails(updateDoc(target('bo'), { participants: ['bo'] }));
  await assertFails(join('dan'));
  await assertSucceeds(join('bo'));
  await assertFails(join('cia'));
  await assertFails(updateDoc(target('cia'), { participants: arrayRemove('bo') }));
  await assertSucceeds(updateDoc(target('bo'), { participants: arrayRemove('bo') }));
  await assertSucceeds(join('cia'));
  await assertFails(updateDoc(target('anna'), { participants: arrayRemove('anna') }));
});
test('nobody can join something that is over, cancelled or arranged by someone who blocked them', async () => {
  const join = () => updateDoc(target('bo'), { participants: arrayUnion('bo') });
  await seedMeetup({ startsAt: inDays(-1) });
  await assertFails(join());
  await seedMeetup({ cancelled: true });
  await assertFails(join());
  await seedMeetup();
  await seed((store) => setDoc(doc(store, 'hidden/bo/from/anna'), { createdAt: new Date() }));
  await assertFails(join());
  await assertFails(getDoc(target('bo')));
});
test('the owner can remove someone for good and cancel, but nobody else can', async () => {
  await seedMeetup({ participants: ['anna', 'bo', 'cia'] });
  const remove = (by, who) => updateDoc(target(by), { participants: arrayRemove(who), removed: arrayUnion(who) });
  await assertFails(remove('bo', 'cia'));
  await assertFails(remove('anna', 'anna'));
  await assertFails(updateDoc(target('anna'), { participants: ['anna'], removed: ['bo'] }));
  await assertSucceeds(remove('anna', 'bo'));
  await assertFails(updateDoc(target('bo'), { participants: arrayUnion('bo') }));
  await assertFails(updateDoc(target('cia'), { cancelled: true }));
  await assertSucceeds(updateDoc(target('anna'), { cancelled: true }));
  await assertFails(updateDoc(target('anna'), { cancelled: false }));
  await assertFails(updateDoc(target('anna'), { title: 'Något annat' }));
  await assertFails(deleteDoc(target('cia')));
  await assertSucceeds(deleteDoc(target('anna')));
});
const write = (uid, text, changes = {}) => {
  const store = db(uid);
  const batch = writeBatch(store);
  batch.set(doc(collection(store, 'meetups/m1/messages')), { from: uid, name: names[uid], text, sentAt: serverTimestamp(), ...changes });
  batch.update(doc(store, 'meetups/m1'), { lastAt: serverTimestamp(), lastFrom: uid, [`readAt.${uid}`]: serverTimestamp() });
  return batch.commit();
};
test('only those who are going can read and write in the group', async () => {
  await seedMeetup({ participants: ['anna', 'bo'] });
  await assertSucceeds(write('bo', 'Var ses vi?'));
  await assertFails(write('cia', 'Hej'));
  await assertFails(write('bo', 'Hej', { name: 'Anna' }));
  await assertFails(write('bo', 'Hej', { from: 'anna' }));
  await assertFails(write('bo', ''));
  const read = (uid) => getDocs(query(collection(db(uid), 'meetups/m1/messages'), orderBy('sentAt')));
  assert.equal((await assertSucceeds(read('anna'))).size, 1);
  await assertFails(read('cia'));
  await assertSucceeds(updateDoc(target('anna'), { 'readAt.anna': serverTimestamp() }));
  await assertFails(updateDoc(target('anna'), { 'readAt.bo': serverTimestamp() }));
  await assertFails(updateDoc(target('cia'), { 'readAt.cia': serverTimestamp() }));
});
test('a member who leaves the app can find and remove everything of their own', async () => {
  await seedMeetup({ participants: ['anna', 'bo'] });
  await seed(async (store) => {
    await setDoc(doc(store, 'meetups/m1/messages/a'), { from: 'anna', name: 'Anna', text: 'Hej', sentAt: new Date() });
    await setDoc(doc(store, 'meetups/m1/messages/b'), { from: 'bo', name: 'Bo', text: 'Hej', sentAt: new Date() });
  });
  const mine = (uid) => getDocs(query(collection(db(uid), 'meetups'), where('participants', 'array-contains', uid)));
  assert.equal((await assertSucceeds(mine('bo'))).size, 1);
  assert.equal((await assertSucceeds(getDocs(query(collection(db('bo'), 'meetups/m1/messages'), where('from', '==', 'bo'))))).size, 1);
  await assertFails(deleteDoc(doc(db('bo'), 'meetups/m1/messages/a')));
  await assertSucceeds(deleteDoc(doc(db('bo'), 'meetups/m1/messages/b')));
  await assertSucceeds(updateDoc(target('bo'), { participants: arrayRemove('bo') }));
  await assertSucceeds(deleteDoc(doc(db('anna'), 'meetups/m1/messages/a')));
  await assertSucceeds(deleteDoc(target('anna')));
});
test('an admin can look at and remove a meetup', async () => {
  await seedMeetup();
  await seed((store) => setDoc(doc(store, 'admins/jennifer'), { addedAt: new Date() }));
  await assertSucceeds(getDoc(target('jennifer')));
  await assertFails(updateDoc(target('jennifer'), { title: 'Ändrat' }));
  await assertSucceeds(deleteDoc(target('jennifer')));
});
test('closing an account cancels its meetups and removes it from others', async () => {
  await seedMeetup({ participants: ['anna', 'bo'] });
  await seed((store) => setDoc(doc(store, 'admins/jennifer'), { addedAt: new Date() }));
  const of = (uid, member) =>
    getDocs(query(collection(db(uid), 'meetups'), where('participants', 'array-contains', member)));
  assert.equal((await assertSucceeds(of('jennifer', 'bo'))).size, 1);
  await assertFails(of('cia', 'bo'));
  const remove = (uid, member) =>
    updateDoc(target(uid), { participants: arrayRemove(member), removed: arrayUnion(member) });
  await assertFails(remove('cia', 'bo'));
  await assertFails(remove('jennifer', 'anna'));
  await assertSucceeds(remove('jennifer', 'bo'));
  await assertFails(updateDoc(target('cia'), { cancelled: true }));
  await assertSucceeds(updateDoc(target('jennifer'), { cancelled: true }));
  await assertFails(updateDoc(target('jennifer'), { cancelled: false }));
  await assertFails(getDocs(collection(db('jennifer'), 'meetups/m1/messages')));
});
