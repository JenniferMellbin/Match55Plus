/**
 * Skickar ett mejl när någon har gjort en anmälan i Match55plus.
 *
 * Skriptet ligger på script.google.com och körs av Google var femte minut, även när datorn är avstängd.
 * Det läser bara anmälningarna och ändrar ingenting. Mejlet innehåller aldrig det som medlemmen har skrivit.
 */

// Fyll i adressen i skriptet på script.google.com. Den ska inte ligga på GitHub.
const MAIL_TO = 'DIN E-POSTADRESS';

const PROJECT = 'match55plus';
const REASONS = {
  FakeProfile: 'Falsk profil',
  Money: 'Ber om pengar',
  Threat: 'Otrevlig eller hotfull',
  Pictures: 'Olämpliga bilder',
  Underage: 'Under 55 år',
  Other: 'Något annat'
};

/** Kör den här en gång. Den startar schemat och skickar ett testmejl. */
function starta() {
  ScriptApp.getProjectTriggers().forEach(trigger => ScriptApp.deleteTrigger(trigger));
  ScriptApp.newTrigger('kontrolleraAnmalningar').timeBased().everyMinutes(5).create();
  PropertiesService.getScriptProperties().setProperty('senaste', new Date().toISOString());
  const antal = hamtaAnmalningar('2020-01-01T00:00:00Z').length;
  MailApp.sendEmail(MAIL_TO, 'Match55plus: mejl om anmälningar är igång',
    'Du får ett mejl hit när någon anmäler en medlem.\n\nAnmälningar i databasen just nu: ' + antal);
}

/** Körs var femte minut och mejlar bara om det finns något nytt. */
function kontrolleraAnmalningar() {
  const minne = PropertiesService.getScriptProperties();
  const nya = hamtaAnmalningar(minne.getProperty('senaste') || new Date().toISOString());
  if (nya.length === 0) return;

  const rader = nya.map(it => '• ' + (REASONS[it.reason] || 'Något annat') + ', gäller ' + it.aboutName);
  MailApp.sendEmail(MAIL_TO,
    nya.length === 1 ? 'Match55plus: ny anmälan' : 'Match55plus: ' + nya.length + ' nya anmälningar',
    rader.join('\n') + '\n\nÖppna appen och gå till Min profil, Inställningar, Anmälningar.');
  minne.setProperty('senaste', nya[nya.length - 1].createdAt);
}

/** Hämtar anmälningar som kom in efter en viss tid, den äldsta först. */
function hamtaAnmalningar(efter) {
  const svar = UrlFetchApp.fetch(
    'https://firestore.googleapis.com/v1/projects/' + PROJECT + '/databases/(default)/documents:runQuery', {
      method: 'post',
      contentType: 'application/json',
      headers: { Authorization: 'Bearer ' + ScriptApp.getOAuthToken(), 'X-Goog-User-Project': PROJECT },
      payload: JSON.stringify({
        structuredQuery: {
          from: [{ collectionId: 'reports' }],
          select: { fields: [{ fieldPath: 'reason' }, { fieldPath: 'aboutName' }, { fieldPath: 'createdAt' }] },
          where: {
            fieldFilter: {
              field: { fieldPath: 'createdAt' }, op: 'GREATER_THAN', value: { timestampValue: efter }
            }
          },
          orderBy: [{ field: { fieldPath: 'createdAt' }, direction: 'ASCENDING' }],
          limit: 50
        }
      })
    });
  return JSON.parse(svar.getContentText()).filter(it => it.document).map(it => {
    const falt = it.document.fields;
    return {
      reason: falt.reason.stringValue,
      aboutName: falt.aboutName.stringValue,
      createdAt: falt.createdAt.timestampValue
    };
  });
}
