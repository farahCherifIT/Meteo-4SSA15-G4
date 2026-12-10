// Teste de bout en bout chaque role RabbitMQ (producer / consumer) de chaque microservice.
// Tous les services, RabbitMQ, Eureka et la Gateway doivent tourner.
//
//   node docker/tester-rabbitmq.mjs                        (Gateway http://localhost:8085, RabbitMQ http://localhost:15672)
//   node docker/tester-rabbitmq.mjs http://host:8085 http://host:15672
//
// Le script cree une ville de test, un utilisateur abonne a cette ville, une regle de risque,
// puis declenche chaque evenement et verifie que le consumer a bien reagi.
// A la fin, il supprime ce qu'il a cree (la suppression de la ville est elle-meme un test).

const G = process.argv[2] ?? 'http://localhost:8085';
const MQ = process.argv[3] ?? 'http://localhost:15672';
const MQ_AUTH = 'Basic ' + Buffer.from('guest:guest').toString('base64');
const QUEUES = ['userCreatedQueue', 'measurementCreatedQueue', 'riskDetectedQueue',
  'airQualityDegradedQueue', 'cityDeletedQueue', 'severeForecastQueue'];

async function api(method, path, body) {
  const res = await fetch(G + path, {
    method, headers: { 'Content-Type': 'application/json' },
    body: body ? JSON.stringify(body) : undefined,
  });
  const text = await res.text();
  let data; try { data = JSON.parse(text); } catch { data = text; }
  if (!res.ok) throw new Error(`${method} ${path} -> ${res.status} ${text.slice(0, 200)}`);
  return data;
}
const list = async (p) => { const d = await api('GET', p); return Array.isArray(d) ? d : (d.content ?? []); };
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
/** Repete check() jusqu'a ce qu'il renvoie une valeur (consumer asynchrone), 15 s max. */
async function waitFor(check, ms = 15000) {
  const end = Date.now() + ms;
  while (Date.now() < end) { const v = await check().catch(() => null); if (v) return v; await sleep(500); }
  return null;
}
async function queues() {
  const res = await fetch(`${MQ}/api/queues/%2F`, { headers: { Authorization: MQ_AUTH } });
  const all = await res.json();
  return Object.fromEntries(all.map((q) => [q.name, { consumers: q.consumers, publish: q.message_stats?.publish ?? 0 }]));
}

const results = [];
function report(service, role, what, ok, detail) {
  results.push({ service, role, what, ok });
  console.log(`${ok ? 'OK  ' : 'ECHEC'} ${service.padEnd(21)} ${role.padEnd(9)} ${what}`);
  if (detail) console.log(`       ${detail}`);
}
const notifOf = (userId, type) => waitFor(async () =>
  (await list(`/notifications?userId=${userId}`)).find((n) => n.type === type));

// ---------------------------------------------------------------- 0. RabbitMQ
console.log(`Gateway ${G}   RabbitMQ ${MQ}\n`);
const before = await queues();
console.log('Queues et consumers :');
for (const q of QUEUES) {
  const s = before[q];
  console.log(`  ${q.padEnd(25)} ${s ? `consumers ${s.consumers}` : 'ABSENTE'}`);
}
console.log();

// ---------------------------------------------------------------- preparation
const tag = Date.now().toString().slice(-6);
const city = await api('POST', '/stations/cities',
  { name: `Ville Test ${tag}`, country: 'Tunisie', region: 'Test', latitude: 36.8, longitude: 10.2, timezone: 'Africa/Tunis' });
const station = await api('POST', '/stations', {
  code: `ST-TST-${tag}`, name: `Station Test ${tag}`, latitude: 36.8, longitude: 10.2,
  altitude: 10, status: 'ACTIVE', installedAt: '2024-01-15', cityId: city.id,
});
console.log(`Preparation : ville ${city.id} "${city.name}", station ${station.id}\n`);

// ---------------------------------------------------------------- 1. user-service -> notification
const user = await api('POST', '/users', {
  firstName: 'Test', lastName: `Rabbit${tag}`, email: `test.rabbit${tag}@meteo.tn`,
  phoneNumber: `9${tag}00`, role: 'USER', enabled: true,
});
const n1 = await notifOf(user.id, 'USER_CREATED');
report('user-service', 'Producer', 'UserCreatedEvent publie a la creation', !!n1,
  n1 ? `notification-service a cree : "${n1.message}"` : `aucune notification USER_CREATED pour l'utilisateur ${user.id}`);
// l'utilisateur suit la ville de test (necessaire pour recevoir les alertes)
await api('PUT', `/users/${user.id}/preference`, { temperatureUnit: 'CELSIUS', language: 'fr', notificationsEnabled: true });
await api('POST', `/users/${user.id}/favorites`, { cityId: city.id });

// ---------------------------------------------------------------- 2. measurement -> risque -> notification
const rule = await api('POST', '/risque/rules', {
  name: `Canicule test ${tag}`, riskType: 'HEATWAVE', measureType: 'TEMPERATURE', operator: 'GREATER_THAN',
  threshold: 40, level: 'HIGH', active: true, cityId: city.id, createdBy: user.id,
});
const measure = await api('POST', '/measurements', {
  stationId: station.id, cityId: city.id, timestamp: new Date().toISOString(),
  temperature: 46, humidity: 20, pressure: 1008, windSpeed: 10, windDirection: 180, rainfall: 0, source: 'SENSOR',
});
const risk = await waitFor(async () => (await list('/risque/risks')).find((r) => r.ruleId === rule.id));
report('measurement-service', 'Producer', 'MeasurementCreatedEvent publie (temperature 46)', !!risk,
  risk ? `mesure ${measure.id ?? ''} -> evenement recu par risque-service` : 'risque-service n\'a cree aucun risque');
report('risque-service', 'Consumer', 'consomme la mesure, la compare a la regle > 40', !!risk,
  risk ? `risque ${risk.id} cree : ${risk.riskType} ${risk.level}, valeur ${risk.measuredValue}` : null);
const n2 = await notifOf(user.id, 'RISK_DETECTED');
report('risque-service', 'Producer', 'RiskDetectedEvent publie', !!n2,
  n2 ? `notification-service a cree : "${n2.message}"` : 'aucune notification RISK_DETECTED');

// ---------------------------------------------------------------- 3. air-quality -> notification
await api('POST', '/api/air-quality/measurements', { city: city.name, aqi: 180, pm25: 90, pm10: 150, no2: 80, o3: 100 });
const n3 = await notifOf(user.id, 'AIR_QUALITY_DEGRADED');
report('air-quality-service', 'Producer', 'AirQualityDegradedEvent publie (AQI 180 > 150)', !!n3,
  n3 ? `notification-service a cree : "${n3.message}"` : 'aucune notification AIR_QUALITY_DEGRADED');

// ---------------------------------------------------------------- 4. forecast -> notification
const day = (n) => { const d = new Date(); d.setDate(d.getDate() + n); return d.toISOString().slice(0, 10); };
const fc1 = await api('POST', '/forecasts', {
  cityId: city.id, forecastDate: day(2), minTemp: 14, maxTemp: 20, humidity: 85, windSpeed: 75,
  precipitationProbability: 95, condition: 'STORMY', source: 'Test RabbitMQ',
});
await api('POST', '/forecasts', {
  cityId: city.id, forecastDate: day(3), minTemp: 12, maxTemp: 22, humidity: 50, windSpeed: 10,
  precipitationProbability: 5, condition: 'SUNNY', source: 'Test RabbitMQ',
});
const n4 = await notifOf(user.id, 'SEVERE_FORECAST');
report('forecast-service', 'Producer', 'SevereForecastEvent publie (prevision STORMY)', !!n4,
  n4 ? `notification-service a cree : "${n4.message}"` : `aucune notification SEVERE_FORECAST (prevision ${fc1.id})`);
await sleep(1500);
const severe = (await list(`/notifications?userId=${user.id}`)).filter((n) => n.type === 'SEVERE_FORECAST');
report('forecast-service', 'Producer', 'pas d\'evenement pour une prevision normale (SUNNY)', severe.length === 1,
  `${severe.length} notification(s) SEVERE_FORECAST (attendu : 1)`);

// ---------------------------------------------------------------- 5. notification-service : bilan consumer
const mine = await list(`/notifications?userId=${user.id}`);
const types = [...new Set(mine.map((n) => n.type))].sort();
report('notification-service', 'Consumer', 'ecoute 4 queues', types.length === 4,
  `types recus pour l'utilisateur de test : ${types.join(', ')}`);

// ---------------------------------------------------------------- 6. station -> forecast
const fcBefore = (await list(`/forecasts?cityId=${city.id}`)).length;
await api('DELETE', `/stations/${station.id}`);
await api('DELETE', `/stations/cities/${city.id}`);
const gone = await waitFor(async () => (await list(`/forecasts?cityId=${city.id}`)).length === 0);
report('station-service', 'Producer', 'CityDeletedEvent publie a la suppression de la ville', !!gone,
  `previsions de la ville ${city.id} : ${fcBefore} avant, ${gone ? 0 : 'toujours la'} apres`);
report('forecast-service', 'Consumer', 'consomme CityDeletedEvent et supprime les previsions', !!gone, null);

// ---------------------------------------------------------------- 7. RabbitMQ : messages publies
await sleep(6000); // les statistiques de RabbitMQ sont rafraichies toutes les 5 s
const after = await queues();
console.log('\nMessages passes par chaque queue pendant le test :');
for (const q of QUEUES) {
  const d = (after[q]?.publish ?? 0) - (before[q]?.publish ?? 0);
  console.log(`  ${q.padEnd(25)} +${d}   consumers ${after[q]?.consumers ?? 0}`);
}

// ---------------------------------------------------------------- nettoyage
for (const p of [`/risque/rules/${rule.id}`, `/users/${user.id}`]) await api('DELETE', p).catch(() => {});

const ko = results.filter((r) => !r.ok).length;
console.log(`\n${results.length - ko}/${results.length} verifications reussies${ko ? ` (${ko} en echec)` : ''}`);
process.exit(ko ? 1 : 0);
