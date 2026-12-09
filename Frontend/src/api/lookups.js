import { reactive } from 'vue'
import { citiesApi, rulesApi, stationsApi, usersApi } from './services.js'

// Reference lists used to turn ids (cityId, stationId, ...) into readable choices.
const defs = {
  cities: { load: () => citiesApi.list(), label: (c) => `${c.id} - ${c.name}` },
  stations: { load: () => stationsApi.list(), label: (s) => `${s.id} - ${s.code} (${s.name})` },
  users: { load: () => usersApi.list(), label: (u) => `${u.id} - ${u.firstName} ${u.lastName}` },
  rules: { load: () => rulesApi.list(), label: (r) => `${r.id} - ${r.name}` },
}

const cache = reactive({})

export async function ensureLookup(name, force = false) {
  if (!force && cache[name]) return
  try {
    cache[name] = await defs[name].load()
  } catch {
    cache[name] = []
  }
}

export function lookupOptions(name) {
  return (cache[name] ?? []).map((item) => ({ value: item.id, label: defs[name].label(item) }))
}

export function lookupLabel(name, id) {
  const item = (cache[name] ?? []).find((i) => i.id === id)
  return item ? defs[name].label(item) : id
}
