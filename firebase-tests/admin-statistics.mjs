// Run from the project owner's Mac. No service credentials are bundled with Android.
import { createRequire } from 'node:module';
import { pathToFileURL } from 'node:url';
const require = createRequire(import.meta.url);
const project = 'match55plus';

function count(n) {
  if (!/^\d+$/.test(String(n)) || !Number.isSafeInteger(Number(n))) throw Error('Invalid count');
  return { integerValue: String(n) };
}

export async function publishStatistics(store, identity, projectId) {
  const name = 'projects/' + projectId + '/databases/(default)/documents';
  const base = '/v1/' + name;
  const { body: accounts } = await identity.post('/v1/projects/' + projectId + '/accounts:query',
    { returnUserInfo: false });
  const fields = { accounts: count(accounts.recordsCount) };
  // Only database counts leave Firestore. Use the same read time across the three groups.
  let readTime;
  for (const goal of ['Love', 'Friendship', 'Both']) {
    const { body } = await store.post(base + ':runAggregationQuery', {
      ...(readTime ? {readTime} : {}),
      structuredAggregationQuery: {
        structuredQuery: {
          from: [{collectionId: 'matches'}],
          where: { compositeFilter: { op: 'AND', filters: [
            {unaryFilter: {field: {fieldPath: 'closedBy'}, op: 'IS_NULL'}},
            {fieldFilter: {field: {fieldPath: 'goal'}, op: 'EQUAL', value: {stringValue: goal}}}
          ] } }
        },
        aggregations: [{alias: 'total', count: {}}]
      }
    });
    const row = body.find(r => r.result);
    readTime ??= row.readTime;
    fields[goal.toLowerCase()] = count(row.result.aggregateFields.total.integerValue);
  }
  fields.updated = {timestampValue: readTime};
  const { body } = await store.post(base + ':runQuery', {structuredQuery: {
    from: [{collectionId: 'admins'}], select: {fields: [{fieldPath: '__name__'}]}
  }});
  const writes = body.filter(r => r.document).map(({document}) => ({
    update: {name: document.name, fields: {statistics: {mapValue: {fields}}}},
    updateMask: {fieldPaths: ['statistics']},
    // Never create a new admin or restore a removed one.
    currentDocument: {exists: true}
  }));
  if (!writes.length) throw Error('No administrators');
  await store.post(base + ':commit', {writes});
}

async function run() {
  const { getGlobalDefaultAccount } = require('firebase-tools/lib/auth');
  const { requireAuth } = require('firebase-tools/lib/requireAuth');
  const { Client } = require('firebase-tools/lib/apiv2');
  const account = getGlobalDefaultAccount();
  if (!account) throw Error('Firebase login required');
  await requireAuth({...account, project});
  await publishStatistics(new Client({urlPrefix:'https://firestore.googleapis.com'}),
    new Client({urlPrefix:'https://identitytoolkit.googleapis.com'}), project);
  console.log('Adminstatistiken är uppdaterad.');
}
if (process.argv[1] && import.meta.url === pathToFileURL(process.argv[1]).href) {
  run().catch(error => {
    console.error('Statistiken kunde inte uppdateras.', error.status ?? error.name);
    process.exitCode = 1;
  });
}
