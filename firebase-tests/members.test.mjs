// Regler för riktiga medlemmar: vem som får se, välja, skriva, blockera och anmäla.
import { readFile } from 'node:fs/promises';
import { after, before, beforeEach, test } from 'node:test';
import assert from 'node:assert/strict';
import { initializeTestEnvironment, assertFails, assertSucceeds } from '@firebase/rules-unit-testing';
import {
  addDoc, collection, collectionGroup, deleteDoc, deleteField, doc, documentId, getDoc, getDocs, limit, orderBy,
  query, serverTimestamp, setDoc, setLogLevel, startAfter, updateDoc, where, writeBatch
} from 'firebase/firestore';

setLogLevel('silent');
let env;
const thisYear = new Date().getUTCFullYear();
const profile = (changes = {}) => ({
  displayName: 'Anna', age: thisYear - 1960, gender: 'Woman', city: 'Malmö', county: 'Skåne',
  introduction: 'Hej!', interests: 'Resor', goal: 'Both', photoIds: ['3-1'], thumb: 'abc', visible: true, updatedAt: serverTimestamp(), ...changes
});
const db = (uid, verified = true) => env.authenticatedContext(uid, { email_verified: verified }).firestore();
const nobody = () => env.unauthenticatedContext().firestore();
const pair = (a, b) => (a < b ? `${a}_${b}` : `${b}_${a}`);
const newMatch = (a, b, goal, by) => ({
  members: [a, b].sort(), goal, createdAt: serverTimestamp(), lastAt: serverTimestamp(),
  lastFrom: null, lastText: null, readAt: by ? { [by]: serverTimestamp() } : {}, closedBy: null
});
const like = (goal) => ({ goal, createdAt: serverTimestamp() });

// Lägger in data utan regler, som om det redan fanns
const seed = (write) => env.withSecurityRulesDisabled((context) => write(context.firestore()));
const seedMember = (uid, changes = {}) => seed(async (store) => {
  await setDoc(doc(store, `birthDates/${uid}`), { year: 1960, month: 5, day: 12 });
  await setDoc(doc(store, `consents/${uid}`), { version: '1', sensitive: true, acceptedAt: new Date() });
  await setDoc(doc(store, `members/${uid}`), profile({ updatedAt: new Date(), ...changes }));
  await setDoc(doc(store, `memberPhotos/${uid}/photos/0`), { image: 'abc', updatedAt: new Date() });
  await setDoc(doc(store, `approvals/${uid}`), { status: 'approved', createdAt: new Date() });
});
const seedMatch = (a, b, changes = {}) => seed((store) => setDoc(doc(store, `matches/${pair(a, b)}`), {
  members: [a, b].sort(), goal: 'Love', createdAt: new Date(), lastAt: new Date(),
  lastFrom: null, lastText: null, readAt: {}, closedBy: null, ...changes
}));

before(async () => {
  env = await initializeTestEnvironment({
    projectId: 'demo-match55plus-members',
    firestore: { rules: await readFile(new URL('../firestore.rules', import.meta.url), 'utf8') }
  });
});
beforeEach(() => env.clearFirestore());
after(async () => { await env?.cleanup(); });

test('a profile can only be published with verified email, birth date and consent', async () => {
  const write = (uid, verified = true) => setDoc(doc(db(uid, verified), `members/${uid}`), profile({ visible: false }));
  await assertFails(write('anna'));
  await seed((store) => setDoc(doc(store, 'birthDates/anna'), { year: 1960, month: 5, day: 12 }));
  await assertFails(write('anna'));
  await assertSucceeds(setDoc(doc(db('anna'), 'consents/anna'), { version: '1', sensitive: true, acceptedAt: serverTimestamp() }));
  await assertFails(write('anna', false));
  await assertSucceeds(write('anna'));
});
test('consent has to be given by the person, and has to be a yes', async () => {
  const consent = (changes = {}) => ({ version: '1', sensitive: true, acceptedAt: serverTimestamp(), ...changes });
  await assertFails(setDoc(doc(db('bo'), 'consents/anna'), consent()));
  await assertFails(setDoc(doc(db('anna'), 'consents/anna'), consent({ sensitive: false })));
  await assertFails(setDoc(doc(db('anna'), 'consents/anna'), consent({ acceptedAt: new Date(0) })));
  await assertSucceeds(setDoc(doc(db('anna'), 'consents/anna'), consent()));
  await assertFails(getDoc(doc(db('bo'), 'consents/anna')));
  await assertSucceeds(deleteDoc(doc(db('anna'), 'consents/anna')));
});
test('the public profile has to be true and complete', async () => {
  await seedMember('anna');
  const target = doc(db('anna'), 'members/anna');
  await assertSucceeds(setDoc(target, profile()));
  await assertSucceeds(setDoc(target, profile({ age: thisYear - 1961 })));
  for (const change of [{ age: thisYear - 1960 - 5 }, { age: thisYear - 1960 + 1 }, { age: '66' }, { displayName: '' },
    { displayName: 'x'.repeat(51) }, { gender: 'X' }, { goal: 'X' }, { introduction: 'x'.repeat(501) },
    { visible: 'ja' }, { thumb: 'x'.repeat(20001) }, { photoIds: 'x' }, { photoIds: ['x'.repeat(41)] }, { photoIds: ['1', '2', 3] }, { photoIds: ['1', '2', '3', '4'] }, { email: 'anna@example.com' }, { birthDate: '1960-05-12' }, { updatedAt: new Date(0) }]) {
    await assertFails(setDoc(target, profile(change)));
  }
  await assertFails(setDoc(doc(db('bo'), 'members/anna'), profile()));
});
test('only visible members can browse, and only visible profiles are found', async () => {
  await seedMember('anna');
  await seedMember('bo');
  await seedMember('cia', { visible: false });
  const browse = (store, changes = {}) => getDocs(query(collection(store, 'members'),
    where('visible', '==', changes.visible ?? true), limit(changes.limit ?? 50)));
  const found = await assertSucceeds(browse(db('anna')));
  assert.deepEqual(found.docs.map((it) => it.id).sort(), ['anna', 'bo']);
  await assertSucceeds(getDocs(query(collection(db('anna'), 'members'),
    where('visible', '==', true), where('gender', '==', 'Man'), limit(50))));
  // Nästa sida i appen: samma fråga som börjar efter den sista på förra sidan
  const next = await assertSucceeds(getDocs(query(collection(db('anna'), 'members'),
    where('visible', '==', true), orderBy(documentId()), startAfter('anna'), limit(50))));
  assert.deepEqual(next.docs.map((it) => it.id), ['bo']);
  await assertFails(getDoc(doc(db('anna'), 'members/finnsinte')));
  await assertFails(browse(db('anna'), { visible: false }));
  await assertFails(browse(db('anna'), { limit: 51 }));
  await assertFails(getDocs(collection(db('anna'), 'members')));
  await assertFails(browse(db('cia')));
  await assertFails(browse(db('dan')));
  await assertFails(browse(db('anna', false)));
  await assertFails(browse(nobody()));
});
test('a hidden profile can only be seen by its owner and matches', async () => {
  await seedMember('anna');
  await seedMember('bo', { visible: false });
  for (const path of [(uid) => `members/${uid}`, (uid) => `memberPhotos/${uid}/photos/0`]) {
    await assertFails(getDoc(doc(db('anna'), path('bo'))));
    await assertSucceeds(getDoc(doc(db('bo'), path('bo'))));
    await assertFails(getDoc(doc(nobody(), path('anna'))));
    await assertFails(getDoc(doc(db('dan'), path('anna'))));
    await assertSucceeds(getDoc(doc(db('bo'), path('anna'))));
  }
  await seedMatch('anna', 'bo');
  await assertSucceeds(getDoc(doc(db('anna'), 'members/bo')));
  await assertSucceeds(getDoc(doc(db('anna'), 'memberPhotos/bo/photos/0')));
  await seedMatch('anna', 'bo', { closedBy: 'bo' });
  await assertFails(getDoc(doc(db('anna'), 'members/bo')));
});
test('profile and photo can be published together, and only by the owner', async () => {
  await seed(async (store) => {
    await setDoc(doc(store, 'birthDates/anna'), { year: 1960, month: 5, day: 12 });
    await setDoc(doc(store, 'consents/anna'), { version: '1', sensitive: true, acceptedAt: new Date() });
  });
  const photo = (changes = {}) => ({ image: 'x'.repeat(1000), updatedAt: serverTimestamp(), ...changes });
  await assertFails(setDoc(doc(db('anna'), 'memberPhotos/anna/photos/0'), photo()));
  const store = db('anna');
  const batch = writeBatch(store);
  batch.set(doc(store, 'members/anna'), profile({ visible: false }));
  batch.set(doc(store, 'memberPhotos/anna/photos/0'), photo());
  await assertSucceeds(batch.commit());
  await assertFails(setDoc(doc(db('anna'), 'memberPhotos/anna/photos/0'), photo({ image: 'x'.repeat(400001) })));
  await assertFails(setDoc(doc(db('anna'), 'memberPhotos/anna/photos/0'), photo({ image: '' })));
  await assertSucceeds(setDoc(doc(db('anna'), 'memberPhotos/anna/photos/2'), photo()));
  await assertFails(setDoc(doc(db('anna'), 'memberPhotos/anna/photos/3'), photo()));
  await assertFails(getDocs(collection(db('anna'), 'memberPhotos/anna/photos')));
  await seedMember('bo');
  await assertFails(setDoc(doc(db('bo'), 'memberPhotos/anna/photos/0'), photo()));
  await assertFails(deleteDoc(doc(db('bo'), 'memberPhotos/anna/photos/0')));
  await assertFails(deleteDoc(doc(db('bo'), 'members/anna')));
  await assertSucceeds(deleteDoc(doc(db('anna'), 'memberPhotos/anna/photos/0')));
  await assertSucceeds(deleteDoc(doc(db('anna'), 'members/anna')));
});
test('nobody can see who has chosen them', async () => {
  await seedMember('anna');
  await seedMember('bo');
  await assertSucceeds(setDoc(doc(db('anna'), 'likes/anna/sent/bo'), like('Love')));
  await assertSucceeds(getDocs(collection(db('anna'), 'likes/anna/sent')));
  await assertFails(getDoc(doc(db('bo'), 'likes/anna/sent/bo')));
  await assertFails(getDocs(collection(db('bo'), 'likes/anna/sent')));
  await assertFails(getDocs(collectionGroup(db('bo'), 'sent')));
  await assertFails(setDoc(doc(db('bo'), 'likes/anna/sent/bo'), like('Love')));
  await assertFails(setDoc(doc(db('anna'), 'likes/anna/sent/anna'), like('Love')));
  await assertFails(setDoc(doc(db('anna'), 'likes/anna/sent/dan'), like('Love')));
  await assertFails(setDoc(doc(db('anna'), 'likes/anna/sent/bo'), like('Skip')));
});
test('only the person who was liked can see it, and it cannot be faked', async () => {
  for (const uid of ['anna', 'bo', 'cia']) await seedMember(uid);
  const choose = (uid, other, goal, shown = goal) => {
    const store = db(uid);
    const batch = writeBatch(store);
    batch.set(doc(store, `likes/${uid}/sent/${other}`), like(goal));
    batch.set(doc(store, `likedBy/${other}/from/${uid}`), like(shown));
    return batch.commit();
  };
  await assertFails(setDoc(doc(db('anna'), 'likedBy/bo/from/anna'), like('Love')));
  await assertFails(choose('anna', 'bo', 'Love', 'Friendship'));
  await assertSucceeds(choose('anna', 'bo', 'Love'));
  await assertSucceeds(choose('anna', 'bo', 'Both'));
  await assertFails(setDoc(doc(db('cia'), 'likedBy/bo/from/anna'), like('Both')));
  await assertFails(setDoc(doc(db('bo'), 'likedBy/bo/from/anna'), like('Both')));
  await assertFails(choose('dan', 'bo', 'Love'));

  await assertSucceeds(getDocs(collection(db('bo'), 'likedBy/bo/from')));
  for (const uid of ['anna', 'cia']) await assertFails(getDocs(collection(db(uid), 'likedBy/bo/from')));
  await assertFails(getDocs(collectionGroup(db('cia'), 'from')));

  // Båda kan ta bort den, men ingen annan
  await assertFails(deleteDoc(doc(db('cia'), 'likedBy/bo/from/anna')));
  await assertSucceeds(deleteDoc(doc(db('bo'), 'likedBy/bo/from/anna')));
  await assertSucceeds(choose('anna', 'bo', 'Love'));
  await assertSucceeds(deleteDoc(doc(db('anna'), 'likedBy/bo/from/anna')));

  // Den som är blockerad kan inte gilla
  await seed((store) => setDoc(doc(store, 'hidden/anna/from/bo'), { createdAt: new Date() }));
  await assertFails(choose('anna', 'bo', 'Love'));
});
test('it is only a match when both have chosen each other for the same thing', async () => {
  const cases = [['Love', 'Love', 'Love'], ['Love', 'Both', 'Love'], ['Both', 'Friendship', 'Friendship'],
    ['Both', 'Both', 'Both'], ['Love', 'Friendship', null]];
  for (const [mine, theirs, common] of cases) {
    await env.clearFirestore();
    await seedMember('anna');
    await seedMember('bo');
    const target = doc(db('anna'), 'matches/anna_bo');
    await assertSucceeds(setDoc(doc(db('anna'), 'likes/anna/sent/bo'), like(mine)));
    for (const goal of ['Love', 'Friendship', 'Both']) await assertFails(setDoc(target, newMatch('anna', 'bo', goal, 'anna')));
    await assertSucceeds(setDoc(doc(db('bo'), 'likes/bo/sent/anna'), like(theirs)));
    for (const goal of ['Love', 'Friendship', 'Both']) {
      if (goal !== common) await assertFails(setDoc(target, newMatch('anna', 'bo', goal, 'anna')));
    }
    if (common) await assertSucceeds(setDoc(target, newMatch('anna', 'bo', common, 'anna')));
  }
});
test('a match cannot be faked or created by someone else', async () => {
  for (const uid of ['anna', 'bo', 'cia']) await seedMember(uid);
  await seed(async (store) => {
    await setDoc(doc(store, 'likes/anna/sent/bo'), { goal: 'Love', createdAt: new Date() });
    await setDoc(doc(store, 'likes/bo/sent/anna'), { goal: 'Love', createdAt: new Date() });
  });
  const good = newMatch('anna', 'bo', 'Love', 'anna');
  await assertFails(setDoc(doc(db('cia'), 'matches/anna_bo'), newMatch('anna', 'bo', 'Love')));
  await assertFails(setDoc(doc(db('anna'), 'matches/bo_anna'), good));
  await assertFails(setDoc(doc(db('anna'), 'matches/anna_cia'), good));
  await assertFails(setDoc(doc(db('anna'), 'matches/anna_bo'), { ...good, members: ['bo', 'anna'] }));
  await assertFails(setDoc(doc(db('anna'), 'matches/anna_bo'), { ...good, members: ['anna', 'bo', 'cia'] }));
  await assertFails(setDoc(doc(db('anna'), 'matches/anna_bo'), { ...good, readAt: { bo: serverTimestamp() } }));
  await assertFails(setDoc(doc(db('anna'), 'matches/anna_bo'), { ...good, lastText: 'Hej', lastFrom: 'bo' }));
  await assertFails(setDoc(doc(db('anna'), 'matches/anna_bo'), { ...good, extra: true }));
  await assertSucceeds(setDoc(doc(db('anna'), 'matches/anna_bo'), good));
});
test('only the two members can find and read their match', async () => {
  for (const uid of ['anna', 'bo', 'cia']) await seedMember(uid);
  await seedMatch('anna', 'bo');
  const mine = (uid) => getDocs(query(collection(db(uid), 'matches'), where('members', 'array-contains', uid)));
  assert.equal((await assertSucceeds(mine('anna'))).size, 1);
  assert.equal((await assertSucceeds(mine('bo'))).size, 1);
  assert.equal((await assertSucceeds(mine('cia'))).size, 0);
  await assertFails(getDoc(doc(db('cia'), 'matches/anna_bo')));
  await assertFails(getDocs(collection(db('cia'), 'matches')));
  await assertFails(getDocs(query(collection(db('cia'), 'matches'), where('members', 'array-contains', 'anna'))));
});
const send = (store, matchId, from, text, changes = {}, consecutive = 1) => {
  const batch = writeBatch(store);
  const message = doc(collection(store, `matches/${matchId}/messages`));
  batch.set(message, { from, text, sentAt: serverTimestamp(), ...changes });
  batch.update(doc(store, `matches/${matchId}`), {
    lastMessageId: message.id, consecutive, lastAt: serverTimestamp(), lastFrom: from, lastText: text.slice(0, 200), [`readAt.${from}`]: serverTimestamp()
  });
  return batch.commit();
};
test('matched members can write to each other, and nobody else can read it', async () => {
  for (const uid of ['anna', 'bo', 'cia']) await seedMember(uid);
  await seedMatch('anna', 'bo');
  await assertSucceeds(send(db('anna'), 'anna_bo', 'anna', 'Hej Bo!'));
  await assertSucceeds(send(db('bo'), 'anna_bo', 'bo', 'Hej Anna!'));
  assert.equal((await assertSucceeds(getDocs(collection(db('bo'), 'matches/anna_bo/messages')))).size, 2);
  await assertFails(getDocs(collection(db('cia'), 'matches/anna_bo/messages')));
  await assertFails(getDocs(collectionGroup(db('cia'), 'messages')));
  await assertFails(send(db('cia'), 'anna_bo', 'cia', 'Hej'));
  await assertFails(send(db('anna'), 'anna_bo', 'bo', 'Låtsas vara Bo'));
  const messages = collection(db('anna'), 'matches/anna_bo/messages');
  await assertFails(addDoc(messages, { from: 'anna', text: '', sentAt: serverTimestamp() }));
  await assertFails(addDoc(messages, { from: 'anna', text: 'x'.repeat(1001), sentAt: serverTimestamp() }));
  await assertFails(addDoc(messages, { from: 'anna', text: 'Hej', sentAt: new Date(0) }));
  await assertFails(addDoc(messages, { from: 'anna', text: 'Hej', sentAt: serverTimestamp(), link: 'x' }));
});
test('messages cannot be changed, and not be removed while the match is open', async () => {
  await seedMember('anna');
  await seedMember('bo');
  await seedMatch('anna', 'bo');
  await seed((store) => setDoc(doc(store, 'matches/anna_bo/messages/m1'), { from: 'bo', text: 'Hej', sentAt: new Date() }));
  for (const uid of ['anna', 'bo']) {
    await assertFails(updateDoc(doc(db(uid), 'matches/anna_bo/messages/m1'), { text: 'Ändrat' }));
    await assertFails(deleteDoc(doc(db(uid), 'matches/anna_bo/messages/m1')));
    await assertFails(deleteDoc(doc(db(uid), 'matches/anna_bo')));
  }
});
test('each member can only mark their own reading', async () => {
  await seedMember('anna');
  await seedMember('bo');
  await seedMatch('anna', 'bo');
  const target = doc(db('anna'), 'matches/anna_bo');
  await assertSucceeds(updateDoc(target, { 'readAt.anna': serverTimestamp() }));
  await assertFails(updateDoc(target, { 'readAt.bo': serverTimestamp() }));
  await assertFails(updateDoc(target, { 'readAt.anna': new Date(0) }));
  await assertFails(updateDoc(target, { 'readAt.anna': deleteField() }));
  await assertFails(updateDoc(target, { goal: 'Both' }));
  await assertFails(updateDoc(target, { members: ['anna', 'cia'] }));
  await assertFails(updateDoc(target, { lastText: 'Hej', lastFrom: 'bo', lastAt: serverTimestamp() }));
});
test('closing a match hides it at once and lets the closer remove everything', async () => {
  await seedMember('anna');
  await seedMember('bo');
  await seedMatch('anna', 'bo');
  await seed((store) => setDoc(doc(store, 'matches/anna_bo/messages/m1'), { from: 'bo', text: 'Hej', sentAt: new Date() }));
  await assertFails(updateDoc(doc(db('anna'), 'matches/anna_bo'), { closedBy: 'bo' }));
  await assertSucceeds(updateDoc(doc(db('anna'), 'matches/anna_bo'), { closedBy: 'anna' }));
  await assertFails(updateDoc(doc(db('bo'), 'matches/anna_bo'), { closedBy: null }));
  await assertFails(updateDoc(doc(db('anna'), 'matches/anna_bo'), { closedBy: null }));
  await assertFails(send(db('bo'), 'anna_bo', 'bo', 'Hallå?'));
  await assertFails(send(db('anna'), 'anna_bo', 'anna', 'Hallå?'));
  await assertFails(getDocs(collection(db('bo'), 'matches/anna_bo/messages')));
  await assertFails(deleteDoc(doc(db('bo'), 'matches/anna_bo/messages/m1')));
  await assertFails(deleteDoc(doc(db('bo'), 'matches/anna_bo')));
  await assertSucceeds(getDocs(collection(db('anna'), 'matches/anna_bo/messages')));
  await assertSucceeds(deleteDoc(doc(db('anna'), 'matches/anna_bo/messages/m1')));
  await assertSucceeds(deleteDoc(doc(db('anna'), 'matches/anna_bo')));
});
test('a blocked person cannot see, choose or match the one who blocked', async () => {
  await seedMember('anna');
  await seedMember('bo');
  await assertSucceeds(setDoc(doc(db('bo'), 'likes/bo/sent/anna'), like('Love')));
  await assertFails(setDoc(doc(db('bo'), 'hidden/bo/from/anna'), { createdAt: serverTimestamp() }));
  await assertSucceeds(setDoc(doc(db('anna'), 'hidden/bo/from/anna'), { createdAt: serverTimestamp() }));
  await assertFails(getDoc(doc(db('bo'), 'members/anna')));
  await assertFails(getDoc(doc(db('bo'), 'memberPhotos/anna/photos/0')));
  await assertFails(setDoc(doc(db('bo'), 'likes/bo/sent/anna'), like('Both')));
  await assertFails(setDoc(doc(db('anna'), 'likes/anna/sent/bo'), like('Love')));
  await seed((store) => setDoc(doc(store, 'likes/anna/sent/bo'), { goal: 'Love', createdAt: new Date() }));
  await assertFails(setDoc(doc(db('bo'), 'matches/anna_bo'), newMatch('anna', 'bo', 'Love', 'bo')));
  await seedMatch('anna', 'bo');
  await assertFails(send(db('bo'), 'anna_bo', 'bo', 'Hallå?'));
  await assertSucceeds(updateDoc(doc(db('bo'), 'matches/anna_bo'), { 'readAt.bo': serverTimestamp() }));
  await assertSucceeds(getDocs(collection(db('bo'), 'hidden/bo/from')));
  await assertFails(getDocs(collection(db('anna'), 'hidden/bo/from')));
  await assertFails(deleteDoc(doc(db('bo'), 'hidden/bo/from/anna')));
  await assertSucceeds(deleteDoc(doc(db('anna'), 'hidden/bo/from/anna')));
  await assertSucceeds(getDoc(doc(db('bo'), 'members/anna')));
  await assertSucceeds(send(db('bo'), 'anna_bo', 'bo', 'Hej igen!'));
});
const report = (changes = {}) => ({
  from: 'anna', about: 'bo', aboutName: 'Bo', reason: 'Money', details: 'Bad om pengar.', status: 'new',
  createdAt: serverTimestamp(), ...changes
});
test('reports can be sent by members and only be read by an admin', async () => {
  await seedMember('anna');
  await seedMember('bo');
  await seed((store) => setDoc(doc(store, 'admins/jennifer'), { addedAt: new Date() }));
  const sending = (uid, id, changes) => setDoc(doc(db(uid), `reports/${id}`), report(changes));
  await assertFails(addDoc(collection(db('anna'), 'reports'), report()));
  await assertSucceeds(sending('anna', 'anna_bo_1'));
  await assertFails(sending('anna', 'anna_bo_1'));
  const sent = doc(db('anna'), 'reports/anna_bo_1');
  for (const change of [{ from: 'bo' }, { about: 'anna' }, { reason: 'X' }, { details: 'x'.repeat(1001) },
    { status: 'closed' }, { createdAt: new Date(0) }, { extra: 1 }]) {
    const { from, about } = report(change);
    await assertFails(sending('anna', `${from}_${about}_2`, change));
  }
  await assertFails(sending('dan', 'dan_bo_1', { from: 'dan' }));

  // Högst tre om samma person, och aldrig om någon som inte finns
  await assertFails(sending('anna', 'anna_okand_1', { about: 'okand' }));
  await assertSucceeds(sending('anna', 'anna_bo_2'));
  await assertSucceeds(sending('anna', 'anna_bo_3'));
  await assertFails(sending('anna', 'anna_bo_4'));

  // En bedragare som raderar sitt konto går fortfarande att anmäla
  await seed((store) => setDoc(doc(store, 'likes/anna/sent/borta'), { goal: 'Love', createdAt: new Date() }));
  await assertSucceeds(sending('anna', 'anna_borta_1', { about: 'borta' }));

  // Den som har skickat en anmälan får läsa sin egen, men inget annat
  await assertSucceeds(getDoc(sent));
  await assertSucceeds(getDocs(query(collection(db('anna'), 'reports'), where('from', '==', 'anna'))));
  await assertFails(getDocs(query(collection(db('bo'), 'reports'), where('about', '==', 'bo'))));
  for (const uid of ['anna', 'bo']) {
    if (uid !== 'anna') await assertFails(getDoc(doc(db(uid), `reports/${sent.id}`)));
    await assertFails(getDocs(collection(db(uid), 'reports')));
    await assertFails(deleteDoc(doc(db(uid), `reports/${sent.id}`)));
  }
  await assertSucceeds(getDocs(query(collection(db('jennifer'), 'reports'), where('status', '==', 'new'))));
  await assertFails(getDocs(collection(db('jennifer', false), 'reports')));
  const target = doc(db('jennifer'), `reports/${sent.id}`);
  await assertFails(updateDoc(target, { details: 'Ändrat' }));
  await assertSucceeds(updateDoc(target, { status: 'closed', handledAt: serverTimestamp() }));
});
test('an admin can close an account, and then it cannot do anything', async () => {
  await seedMember('anna');
  await seedMember('bo');
  await seedMatch('anna', 'bo');
  await seed((store) => setDoc(doc(store, 'admins/jennifer'), { addedAt: new Date() }));
  const closing = { reason: 'Bad om pengar', createdAt: serverTimestamp() };
  await assertFails(setDoc(doc(db('anna'), 'suspended/bo'), closing));
  await assertFails(setDoc(doc(db('jennifer'), 'suspended/jennifer'), closing));
  const store = db('jennifer');
  const batch = writeBatch(store);
  batch.set(doc(store, 'suspended/bo'), closing);
  batch.delete(doc(store, 'members/bo'));
  batch.delete(doc(store, 'memberPhotos/bo/photos/0'));
  await assertSucceeds(batch.commit());
  await assertSucceeds(setDoc(doc(store, 'suspended/bo'), closing));
  await assertSucceeds(getDoc(doc(db('bo'), 'suspended/bo')));
  await assertFails(getDoc(doc(db('anna'), 'suspended/bo')));
  await assertFails(deleteDoc(doc(db('bo'), 'suspended/bo')));
  await assertFails(setDoc(doc(db('bo'), 'members/bo'), profile()));
  await assertFails(send(db('bo'), 'anna_bo', 'bo', 'Hej'));
  await assertFails(setDoc(doc(db('bo'), 'likes/bo/sent/anna'), like('Love')));
  await assertFails(getDoc(doc(db('bo'), 'members/anna')));
});
test('a birth date cannot be swapped while the account is in use', async () => {
  await seedMember('anna');
  await seed((store) => setDoc(doc(store, 'privateProfiles/anna'), { displayName: 'Anna' }));
  const mine = db('anna');
  await assertFails(deleteDoc(doc(mine, 'birthDates/anna')));
  await assertSucceeds(deleteDoc(doc(mine, 'members/anna')));
  await assertFails(deleteDoc(doc(mine, 'birthDates/anna')));

  // När hela kontot raderas försvinner allt på en gång
  const batch = writeBatch(mine);
  batch.delete(doc(mine, 'privateProfiles/anna'));
  batch.delete(doc(mine, 'birthDates/anna'));
  await assertSucceeds(batch.commit());
});
test('a new profile is hidden until an admin approves it', async () => {
  await seed(async (store) => {
    await setDoc(doc(store, 'birthDates/eva'), { year: 1960, month: 5, day: 12 });
    await setDoc(doc(store, 'consents/eva'), { version: '1', sensitive: true, acceptedAt: new Date() });
    await setDoc(doc(store, 'admins/jennifer'), { addedAt: new Date() });
  });
  await seedMember('bo');
  const mine = doc(db('eva'), 'members/eva');
  const answer = doc(db('eva'), 'approvals/eva');
  const waiting = { status: 'waiting', createdAt: serverTimestamp() };
  await assertFails(setDoc(mine, profile()));
  await assertSucceeds(setDoc(mine, profile({ visible: false })));
  await assertFails(setDoc(answer, { ...waiting, status: 'approved' }));
  await assertFails(setDoc(doc(db('bo'), 'approvals/eva'), waiting));
  await assertSucceeds(setDoc(answer, waiting));
  await assertFails(updateDoc(mine, { visible: true, updatedAt: serverTimestamp() }));
  await assertFails(getDoc(doc(db('bo'), 'members/eva')));
  await assertFails(getDocs(collection(db('bo'), 'approvals')));

  const store = db('jennifer');
  await assertSucceeds(getDocs(query(collection(store, 'approvals'), where('status', '==', 'waiting'))));
  await assertSucceeds(getDoc(doc(store, 'members/eva')));
  await assertFails(updateDoc(doc(store, 'members/eva'), { visible: true }));
  await assertSucceeds(updateDoc(doc(store, 'approvals/eva'), { status: 'denied', handledAt: serverTimestamp() }));
  await assertSucceeds(setDoc(answer, waiting));
  const approve = writeBatch(store);
  approve.update(doc(store, 'approvals/eva'), { status: 'approved', handledAt: serverTimestamp() });
  approve.update(doc(store, 'members/eva'), { visible: true });
  await assertSucceeds(approve.commit());
  await assertFails(updateDoc(doc(store, 'members/eva'), { displayName: 'Ändrat' }));
  await assertSucceeds(getDoc(doc(db('bo'), 'members/eva')));

  // Den som är godkänd kan dölja och visa sig själv, men inte ta bort svaret så länge profilen finns
  await assertSucceeds(updateDoc(mine, { visible: false, updatedAt: serverTimestamp() }));
  await assertSucceeds(updateDoc(mine, { visible: true, updatedAt: serverTimestamp() }));
  await assertFails(deleteDoc(answer));
  await assertSucceeds(deleteDoc(mine));
  await assertSucceeds(deleteDoc(answer));
});
test('feedback can only be read by the sender and an admin', async () => {
  await seed((store) => setDoc(doc(store, 'admins/jennifer'), { addedAt: new Date() }));
  const text = (changes = {}) => ({ from: 'anna', text: 'Bra app!', createdAt: serverTimestamp(), ...changes });
  const target = doc(db('anna'), 'feedback/anna_7');
  for (const change of [{ from: 'bo' }, { text: '' }, { text: 'x'.repeat(1001) }, { extra: 1 }]) {
    await assertFails(setDoc(target, text(change)));
  }
  await assertFails(setDoc(doc(db('anna'), 'feedback/anna_100'), text()));
  await assertFails(setDoc(doc(db('anna'), 'feedback/bo_1'), text()));
  await assertSucceeds(setDoc(target, text()));
  await assertFails(setDoc(target, text()));
  await assertFails(getDoc(doc(db('bo'), 'feedback/anna_7')));
  await assertFails(getDocs(collection(db('bo'), 'feedback')));
  await assertSucceeds(getDocs(collection(db('jennifer'), 'feedback')));
  await assertSucceeds(getDocs(query(collection(db('anna'), 'feedback'), where('from', '==', 'anna'))));
  await assertSucceeds(deleteDoc(target));
});
test('nobody can make themselves an admin', async () => {
  await seedMember('anna');
  await assertFails(setDoc(doc(db('anna'), 'admins/anna'), { addedAt: serverTimestamp() }));
  await seed((store) => setDoc(doc(store, 'admins/jennifer'), { addedAt: new Date() }));
  await assertFails(setDoc(doc(db('jennifer'), 'admins/anna'), { addedAt: serverTimestamp() }));
  await assertFails(getDoc(doc(db('anna'), 'admins/jennifer')));
  await assertSucceeds(getDoc(doc(db('anna'), 'admins/anna')));
});
test('a member who leaves can remove everything of their own', async () => {
  await seedMember('anna');
  await seedMember('bo');
  await seedMatch('anna', 'bo');
  await seed(async (store) => {
    await setDoc(doc(store, 'likes/anna/sent/bo'), { goal: 'Love', createdAt: new Date() });
    await setDoc(doc(store, 'hidden/cia/from/anna'), { createdAt: new Date() });
    await setDoc(doc(store, 'matches/anna_bo/messages/m1'), { from: 'bo', text: 'Hej', sentAt: new Date() });
  });
  const mine = db('anna');
  await assertSucceeds(updateDoc(doc(mine, 'matches/anna_bo'), { closedBy: 'anna' }));
  for (const path of ['matches/anna_bo/messages/m1', 'matches/anna_bo', 'likes/anna/sent/bo', 'hidden/cia/from/anna',
    'memberPhotos/anna/photos/0', 'members/anna', 'consents/anna', 'birthDates/anna']) {
    await assertSucceeds(deleteDoc(doc(mine, path)));
  }
});

test('admin statistics exclude closed matches and expose only counts to the administrator', async () => {
  const { publishStatistics } = await import('./admin-statistics.mjs');
  const { getCountFromServer } = await import('firebase/firestore');
  await seed(store => setDoc(doc(store, 'admins/jennifer'), { existing: true }));
  await seedMatch('a','b');
  await seedMatch('a','c',{goal:'Both'});
  await seedMatch('b','c',{goal:'Both',closedBy:'b'});
  const store = {async post(path, data) {
    const response = await fetch('http://' + process.env.FIRESTORE_EMULATOR_HOST + path, {
      method:'POST', headers:{authorization:'Bearer owner','content-type':'application/json'}, body:JSON.stringify(data)
    });
    const body = await response.json();
    assert.ok(response.ok,JSON.stringify(body));
    return {body};
  }};
  const identity = {async post(path, request) {
    assert.equal(request.returnUserInfo,false);
    return {body:{recordsCount:'3'}};
  }};
  await publishStatistics(store,identity,'demo-match55plus-members');
  const admin = db('jennifer');
  const result = (await getDoc(doc(admin,'admins/jennifer'))).data();
  assert.equal(result.existing,true);
  const {updated,...stats} = result.statistics;
  assert.ok(updated.toMillis());
  assert.deepEqual(stats,{accounts:3,love:1,friendship:0,both:1});
  await assertFails(getDoc(doc(db('a'),'admins/jennifer')));
  await assertFails(updateDoc(doc(admin,'admins/jennifer'),{statistics:{}}));
  await assertFails(getDocs(collection(admin,'matches')));
  for (const path of ['approvals','reports','suspended']) {
    await assertSucceeds(getCountFromServer(collection(admin,path)));
    await assertFails(getCountFromServer(collection(db('a'),path)));
  }
});

test('only a real reply resets the consecutive message limit', async () => {
  const max = 10;
  for (const uid of ['anna','bo']) await seedMember(uid);
  await seedMatch('anna','bo');
  const a = db('anna'), b = db('bo'), id = 'anna_bo';
  const write = n => send(a,id,'anna','Hej',{},n);
  await assertFails(write(2));
  await assertSucceeds(write(1));
  await assertFails(write(1));
  for(let n=2; n<=max; n++) await assertSucceeds(write(n));
  await assertSucceeds(updateDoc(doc(b,'matches/anna_bo'), {'readAt.bo':serverTimestamp()}));
  await assertFails(write(max+1));
  await assertFails(write(1));
  await assertFails(updateDoc(doc(a,'matches/anna_bo'), {consecutive:0}));
  await assertFails(addDoc(collection(a,'matches/anna_bo/messages'),{from:'anna',text:'Fler',sentAt:serverTimestamp()}));
  await assertSucceeds(send(b,id,'bo','Hej tillbaka'));
  await assertSucceeds(write(1));
  assert.equal((await getDocs(collection(a,'matches/anna_bo/messages'))).size,max+2);
});

test('one preview cannot deliver two messages or a preview without a message', async () => {
  for (const uid of ['anna','bo']) await seedMember(uid);
  await seedMatch('anna','bo');
  const a = db('anna'), match = doc(a,'matches/anna_bo'), messages = collection(match,'messages');
  const first = doc(messages);
  const preview = {lastMessageId:first.id, consecutive:1, lastFrom:'anna', lastAt:serverTimestamp(),lastText:'Hej'};
  await assertFails(updateDoc(match,preview));
  const batch = writeBatch(a);
  for (const ref of [first,doc(messages)]) batch.set(ref,{from:'anna',text:'Hej',sentAt:serverTimestamp()});
  batch.update(match,preview);
  await assertFails(batch.commit());
  await assertFails(send(a,'anna_bo','anna','Hej',{from:'bo'}));
});
test('a voice message can only be heard by the two members and follows the same limits', async () => {
  const { Bytes } = await import('firebase/firestore');
  for (const uid of ['anna', 'bo', 'cia']) await seedMember(uid);
  await seedMatch('anna', 'bo');
  const sound = (size = 1000) => ({ sound: Bytes.fromUint8Array(new Uint8Array(size)) });
  const speak = (uid, consecutive, { seconds = 60, audio = sound(), from = uid } = {}) => {
    const store = db(uid);
    const batch = writeBatch(store);
    const message = doc(collection(store, 'matches/anna_bo/messages'));
    batch.set(message, { from, text: 'Röstmeddelande', sentAt: serverTimestamp(), ...(seconds === null ? {} : { seconds }) });
    if (audio) batch.set(doc(store, `matches/anna_bo/audio/${message.id}`), audio);
    batch.update(doc(store, 'matches/anna_bo'), {
      lastMessageId: message.id, consecutive, lastAt: serverTimestamp(), lastFrom: uid, lastText: 'Röstmeddelande',
      [`readAt.${uid}`]: serverTimestamp()
    });
    return batch.commit().then(() => message.id);
  };
  for (const wrong of [{ seconds: 61 }, { seconds: 0 }, { seconds: '5' }, { seconds: null }, { audio: null },
    { audio: sound(240001) }, { audio: { sound: 'text' } }, { audio: { ...sound(), extra: 1 } }, { from: 'bo' }]) {
    await assertFails(speak('anna', 1, wrong));
  }
  await assertFails(speak('cia', 1));
  const id = await assertSucceeds(speak('anna', 1, { audio: sound(240000) }));
  await assertFails(speak('anna', 1));
  await assertSucceeds(speak('anna', 2));
  for (const uid of ['anna', 'bo']) await assertSucceeds(getDoc(doc(db(uid), `matches/anna_bo/audio/${id}`)));
  await assertFails(getDoc(doc(db('cia'), `matches/anna_bo/audio/${id}`)));

  // Ljudet går inte att byta, lägga till i efterhand eller ta bort så länge matchningen finns
  await assertFails(setDoc(doc(db('anna'), `matches/anna_bo/audio/${id}`), sound()));
  await assertFails(setDoc(doc(db('anna'), 'matches/anna_bo/audio/annat'), sound()));
  await assertFails(deleteDoc(doc(db('anna'), `matches/anna_bo/audio/${id}`)));
  await assertSucceeds(updateDoc(doc(db('bo'), 'matches/anna_bo'), { closedBy: 'bo' }));
  await assertFails(getDoc(doc(db('anna'), `matches/anna_bo/audio/${id}`)));
  await assertSucceeds(deleteDoc(doc(db('bo'), `matches/anna_bo/audio/${id}`)));
});

test('a new account saves that the terms were accepted, even before the e-mail is verified', async () => {
  const accepted = (changes = {}) => ({ version: '1', sensitive: true, acceptedAt: serverTimestamp(), ...changes });
  const mine = doc(db('anna', false), 'accountTerms/anna');
  for (const wrong of [{ sensitive: false }, { version: '' }, { acceptedAt: new Date(0) }, { extra: 1 }]) {
    await assertFails(setDoc(mine, accepted(wrong)));
  }
  await assertFails(setDoc(doc(db('bo'), 'accountTerms/anna'), accepted()));
  await assertSucceeds(setDoc(mine, accepted()));
  await assertSucceeds(getDoc(mine));
  await assertFails(getDoc(doc(db('bo'), 'accountTerms/anna')));
  await assertFails(getDocs(collection(db('anna'), 'accountTerms')));
  await assertSucceeds(deleteDoc(mine));
});
