// Remplit chaque microservice avec 10 exemples, en passant par la Gateway.
// Les services (et Eureka / Gateway) doivent tourner.
//
//   node docker/remplir-donnees.mjs                 (Gateway sur http://localhost:8085)
//   node docker/remplir-donnees.mjs http://host:8085
//
// Relancable : ce qui existe deja (meme nom, code ou email) n'est pas recree.
// Les notifications sont creees toutes seules par les evenements RabbitMQ
// (creation d'utilisateur, risque detecte, AQI > 150).

const G = process.argv[2] ?? 'http://localhost:8085';
let ok = 0, ko = 0;

async function api(method, path, body) {
  const res = await fetch(G + path, {
    method,
    headers: { 'Content-Type': 'application/json' },
    body: body ? JSON.stringify(body) : undefined,
  });
  const text = await res.text();
  let data; try { data = JSON.parse(text); } catch { data = text; }
  if (!res.ok) throw new Error(`${method} ${path} -> ${res.status} ${text.slice(0, 200)}`);
  return data;
}
const list = async (path) => { const d = await api('GET', path); return Array.isArray(d) ? d : (d.content ?? []); };
async function create(label, path, body) {
  try { const d = await api('POST', path, body); ok++; return d; }
  catch (e) { ko++; console.log(`  ! ${label}: ${e.message}`); return null; }
}
const day = (n) => { const d = new Date(); d.setDate(d.getDate() + n); return d.toISOString().slice(0, 10); };
const hoursAgo = (h) => new Date(Date.now() - h * 3600e3).toISOString();

// ---------------- station-service : villes, stations, capteurs ----------------
const VILLES = [
  ['Sfax', 'Sfax', 34.7406, 10.7603], ['Sousse', 'Sahel', 35.8256, 10.6084],
  ['Bizerte', 'Nord', 37.2744, 9.8739], ['Ariana', 'Grand Tunis', 36.8665, 10.1647],
  ['Nabeul', 'Cap Bon', 36.4561, 10.7376], ['Kairouan', 'Centre', 35.6781, 10.0963],
  ['Gabes', 'Sud-Est', 33.8815, 10.0982], ['Monastir', 'Sahel', 35.7643, 10.8113],
  ['Gafsa', 'Sud-Ouest', 34.425, 8.7842], ['Tozeur', 'Sud-Ouest', 33.9197, 8.1335],
];
console.log('Villes...');
let cities = await list('/stations/cities');
for (const [name, region, lat, lon] of VILLES) {
  if (cities.some((c) => c.name.trim().toLowerCase() === name.toLowerCase())) continue;
  await create(`ville ${name}`, '/stations/cities',
    { name, country: 'Tunisie', region, latitude: lat, longitude: lon, timezone: 'Africa/Tunis' });
}
cities = await list('/stations/cities');
const ville = (name) => cities.find((c) => c.name.trim().toLowerCase() === name.toLowerCase());

console.log('Stations...');
let stations = await list('/stations');
const STATUTS = ['ACTIVE', 'ACTIVE', 'ACTIVE', 'MAINTENANCE', 'ACTIVE', 'ACTIVE', 'INACTIVE', 'ACTIVE', 'ACTIVE', 'ACTIVE'];
for (const [i, [name, , lat, lon]] of VILLES.entries()) {
  const code = `ST-${name.slice(0, 3).toUpperCase()}-0${i + 1}`;
  if (stations.some((s) => s.code === code) || !ville(name)) continue;
  await create(`station ${code}`, '/stations', {
    code, name: `Station ${name} Centre`, latitude: lat, longitude: lon,
    altitude: 5 + i * 37, status: STATUTS[i], installedAt: `20${15 + (i % 9)}-0${1 + (i % 9)}-15`,
    cityId: ville(name).id,
  });
}
stations = await list('/stations');
const stationDe = (name) => stations.find((s) => s.cityId === ville(name)?.id && s.code.startsWith('ST-'));

console.log('Capteurs...');
const sensors = await list('/stations/sensors');
const TYPES = [['TEMPERATURE', '°C', 'Vaisala HMP155'], ['HUMIDITY', '%', 'Vaisala HMP155'],
  ['PRESSURE', 'hPa', 'Vaisala PTB330'], ['WIND', 'm/s', 'Gill WindSonic'], ['RAINFALL', 'mm', 'Campbell TE525']];
for (const [i, [name]] of VILLES.entries()) {
  const st = stationDe(name);
  if (!st || sensors.some((s) => s.stationId === st.id)) continue;
  const [type, unit, model] = TYPES[i % TYPES.length];
  await create(`capteur ${name}`, '/stations/sensors', {
    type, model, unit, status: i === 6 ? 'OFFLINE' : i === 3 ? 'FAULTY' : 'WORKING',
    installedAt: `2023-0${1 + (i % 9)}-10`, stationId: st.id,
  });
}

// ---------------- user-service : utilisateurs, preferences, favoris ----------------
console.log('Utilisateurs...');
const PERSONNES = [['Amine', 'Ben Salah'], ['Sarra', 'Trabelsi'], ['Youssef', 'Gharbi'], ['Ines', 'Jaziri'],
  ['Mehdi', 'Bouazizi'], ['Rania', 'Hammami'], ['Karim', 'Mansouri'], ['Nour', 'Chaabane'],
  ['Omar', 'Ayari'], ['Leila', 'Ferchichi']];
let users = await list('/users');
for (const [i, [first, last]] of PERSONNES.entries()) {
  const email = `${first}.${last.replace(/ /g, '')}@meteo.tn`.toLowerCase();
  if (users.some((u) => u.email === email)) continue;
  const u = await create(`utilisateur ${email}`, '/users', {
    firstName: first, lastName: last, email, phoneNumber: `2${i}${String(123456 + i * 1111).slice(0, 6)}`,
    role: i === 0 ? 'ADMIN' : 'USER', enabled: i !== 9,
  });
  if (!u) continue;
  const v = ville(VILLES[i][0]);
  try {
    await api('PUT', `/users/${u.id}/preference`,
      { temperatureUnit: i % 4 === 3 ? 'FAHRENHEIT' : 'CELSIUS', language: ['fr', 'ar', 'en'][i % 3], notificationsEnabled: i % 5 !== 4 });
    if (v) await api('POST', `/users/${u.id}/favorites`, { cityId: v.id });
  } catch (e) { ko++; console.log(`  ! preference/favori ${email}: ${e.message}`); }
}
users = await list('/users');
const admin = users.find((u) => u.role === 'ADMIN') ?? users[0];

// ---------------- forecast-service : previsions ----------------
console.log('Previsions...');
const CONDITIONS = ['SUNNY', 'CLOUDY', 'RAINY', 'SUNNY', 'WINDY', 'SUNNY', 'STORMY', 'CLOUDY', 'FOGGY', 'SUNNY'];
const forecasts = await list('/forecasts');
for (const [i, [name]] of VILLES.entries()) {
  const v = ville(name);
  if (!v || forecasts.some((f) => f.cityId === v.id)) continue;
  const min = 8 + i * 1.5;
  await create(`prevision ${name}`, '/forecasts', {
    cityId: v.id, forecastDate: day(1 + (i % 5)), minTemp: min, maxTemp: min + 7 + (i % 4),
    humidity: 40 + i * 5, windSpeed: 8 + i * 3, precipitationProbability: [5, 20, 80, 10, 30, 0, 90, 40, 60, 0][i],
    condition: CONDITIONS[i], source: 'Institut National de la Meteorologie',
  });
}

// ---------------- risque-service : regles (avant les mesures, pour declencher des risques) ----------------
console.log('Regles de risque...');
const REGLES = [
  ['Canicule Sfax', 'HEATWAVE', 'TEMPERATURE', 'GREATER_THAN', 40, 'HIGH'],
  ['Vent fort Sousse', 'HIGH_WIND', 'WIND', 'GREATER_THAN', 60, 'MODERATE'],
  ['Pluie forte Bizerte', 'HEAVY_RAIN', 'RAINFALL', 'GREATER_OR_EQUAL', 50, 'HIGH'],
  ['Vague de froid Ariana', 'COLD_WAVE', 'TEMPERATURE', 'LESS_THAN', 2, 'MODERATE'],
  ['Tempete Nabeul', 'STORM', 'WIND', 'GREATER_THAN', 90, 'CRITICAL'],
  ['Canicule Kairouan', 'HEATWAVE', 'TEMPERATURE', 'GREATER_OR_EQUAL', 42, 'CRITICAL'],
  ['Inondation Gabes', 'FLOOD', 'RAINFALL', 'GREATER_THAN', 80, 'CRITICAL'],
  ['Secheresse Monastir', 'DROUGHT', 'HUMIDITY', 'LESS_THAN', 15, 'LOW'],
  ['Vent de sable Gafsa', 'HIGH_WIND', 'WIND', 'GREATER_THAN', 70, 'HIGH'],
  ['Chaleur extreme Tozeur', 'HEATWAVE', 'TEMPERATURE', 'GREATER_THAN', 45, 'CRITICAL'],
];
let rules = await list('/risque/rules');
for (const [i, [name, riskType, measureType, operator, threshold, level]] of REGLES.entries()) {
  const v = ville(VILLES[i][0]);
  if (!v || rules.some((r) => r.name === name)) continue;
  await create(`regle ${name}`, '/risque/rules',
    { name, riskType, measureType, operator, threshold, level, active: true, cityId: v.id, createdBy: admin.id });
}
rules = await list('/risque/rules');

// ---------------- measurement-service : mesures (certaines depassent les regles) ----------------
console.log('Mesures meteo...');
//              temp  hum  press  vent dir pluie
const MESURES = [[43.5, 25, 1008, 20, 180, 0],   // Sfax     -> canicule
  [24, 60, 1012, 75, 270, 0],                      // Sousse   -> vent fort
  [16, 88, 1001, 35, 300, 62],                     // Bizerte  -> pluie forte
  [1.2, 70, 1022, 10, 0, 0],                       // Ariana   -> froid
  [19, 75, 995, 45, 90, 12],                       // Nabeul   (normal)
  [38, 20, 1010, 15, 200, 0],                      // Kairouan (normal)
  [21, 90, 990, 40, 120, 95],                      // Gabes    -> inondation
  [27, 55, 1015, 12, 45, 0],                       // Monastir (normal)
  [33, 18, 1009, 82, 240, 0],                      // Gafsa    -> vent de sable
  [46.2, 9, 1006, 25, 210, 0]];                    // Tozeur   -> chaleur extreme
const measures = await list('/measurements');
for (const [i, [name]] of VILLES.entries()) {
  const v = ville(name), st = stationDe(name);
  if (!v || !st || measures.some((m) => m.stationId === st.id)) continue;
  const [temperature, humidity, pressure, windSpeed, windDirection, rainfall] = MESURES[i];
  await create(`mesure ${name}`, '/measurements', {
    stationId: st.id, cityId: v.id, timestamp: hoursAgo(i + 1), temperature, humidity, pressure,
    windSpeed, windDirection, rainfall, source: ['SENSOR', 'SENSOR', 'EXTERNAL_API', 'MANUAL'][i % 4],
  });
}

// ---------------- risque-service : risques ----------------
// La plupart sont crees par les evenements (mesure > seuil) ; on complete a la main
// pour chaque regle qui n'a pas encore de risque (historique RESOLVED).
console.log('Risques...');
await new Promise((r) => setTimeout(r, 3000)); // laisse risque-service traiter les evenements
const risks = await list('/risque/risks');
for (const [i, rule] of rules.entries()) {
  if (risks.some((r) => r.ruleId === rule.id)) continue;
  const st = stations.find((s) => s.cityId === rule.cityId);
  if (!st) continue;
  await create(`risque ${rule.name}`, '/risque/risks', {
    riskType: rule.riskType, level: rule.level, status: 'RESOLVED',
    message: `${rule.name} : seuil ${rule.threshold} depasse (episode passe)`,
    measuredValue: rule.operator.startsWith('LESS') ? rule.threshold - 1 : rule.threshold + 3,
    detectedAt: hoursAgo(48 + i * 24).slice(0, 19), cityId: rule.cityId, stationId: st.id, ruleId: rule.id,
  });
}

// ---------------- air-quality-service : polluants et mesures ----------------
console.log('Polluants...');
const POLLUANTS = [['SO2', 'Dioxyde de soufre', 'ug/m3', 125, 'Emis par les industries et le fioul'],
  ['CO', 'Monoxyde de carbone', 'mg/m3', 10, 'Combustion incomplete (trafic, chauffage)'],
  ['NH3', 'Ammoniac', 'ug/m3', 100, 'Origine agricole (engrais)'],
  ['C6H6', 'Benzene', 'ug/m3', 5, 'Carburants, cancerogene'],
  ['PB', 'Plomb', 'ug/m3', 0.5, 'Metal lourd, industries'],
  ['CO2', 'Dioxyde de carbone', 'ppm', 1000, 'Gaz a effet de serre'],
  ['CH4', 'Methane', 'ppm', 5, 'Decharges et agriculture'],
  ['H2S', 'Sulfure d hydrogene', 'ug/m3', 150, 'Industrie chimique (Gabes)'],
  ['NO', 'Monoxyde d azote', 'ug/m3', 400, 'Trafic routier'],
  ['PM1', 'Particules ultrafines', 'ug/m3', 15, 'Particules de diametre < 1 um']];
const pollutants = await list('/api/air-quality/pollutants');
for (const [code, name, unit, alertThreshold, description] of POLLUANTS) {
  if (pollutants.some((p) => p.code === code)) continue;
  await create(`polluant ${code}`, '/api/air-quality/pollutants', { code, name, unit, alertThreshold, description });
}

console.log('Qualite de l air...');
const AQI = [[95, 33, 60, 40, 70], [60, 18, 35, 25, 80], [42, 10, 22, 18, 65], [130, 47, 85, 55, 90],
  [35, 8, 18, 12, 60], [110, 40, 75, 45, 95], [175, 80, 130, 90, 110], [50, 12, 26, 20, 75],
  [155, 65, 140, 70, 100], [70, 22, 55, 15, 120]];
const aq = await list('/api/air-quality/measurements');
for (const [i, [name]] of VILLES.entries()) {
  if (aq.some((m) => m.city === name)) continue;
  const [aqi, pm25, pm10, no2, o3] = AQI[i];
  await create(`qualite air ${name}`, '/api/air-quality/measurements', { city: name, aqi, pm25, pm10, no2, o3 });
}

// ---------------- resume ----------------
console.log(`\nCrees : ${ok}   Erreurs : ${ko}\n`);
await new Promise((r) => setTimeout(r, 3000)); // laisse RabbitMQ livrer les evenements
for (const [label, path] of [['Villes', '/stations/cities'], ['Stations', '/stations'], ['Capteurs', '/stations/sensors'],
  ['Utilisateurs', '/users'], ['Previsions', '/forecasts'], ['Mesures', '/measurements'],
  ['Qualite air', '/api/air-quality/measurements'], ['Polluants', '/api/air-quality/pollutants'],
  ['Regles', '/risque/rules'], ['Risques', '/risque/risks'], ['Notifications', '/notifications']]) {
  try { console.log(`${label.padEnd(14)} ${(await list(path)).length}`); } catch (e) { console.log(`${label.padEnd(14)} ? (${e.message})`); }
}
