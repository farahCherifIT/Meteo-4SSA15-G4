<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { airByCity, authApi, citiesApi, forecastsApi, notificationsApi, usersApi } from '../api/services.js'
import { currentUser, setSession } from '../auth.js'
import { TemperatureUnit } from '../resources/enums.js'

const ICONS = { SUNNY: '☀️', CLOUDY: '☁️', RAINY: '🌧️', STORMY: '⛈️', SNOWY: '❄️', FOGGY: '🌫️', WINDY: '💨' }
const AQI_CLASS = {
  BON: 'b-bon', MOYEN: 'b-moyen', MAUVAIS_SENSIBLES: 'b-mauvais_sensibles',
  MAUVAIS: 'b-mauvais', TRES_MAUVAIS: 'b-tres_mauvais', DANGEREUX: 'b-dangereux',
}

const me = computed(() => currentUser.value)
const cities = ref([])
const favorites = ref([]) // [{ fav, city, forecast, air }]
const notifications = ref([])
const newCity = ref('')
const pref = reactive({ temperatureUnit: 'CELSIUS', language: 'fr', notificationsEnabled: true })
const profile = reactive({ firstName: '', lastName: '', email: '', phoneNumber: '' })
const pwd = reactive({ currentPassword: '', newPassword: '', confirm: '' })
const msg = reactive({ fav: '', pref: '', profile: '', pwd: '', notif: '' })
const err = reactive({ fav: '', pref: '', profile: '', pwd: '', notif: '' })
const loading = ref(true)

const today = new Date()
const todayIso = today.toISOString().slice(0, 10)
const dateLabel = today.toLocaleDateString('en-GB', { weekday: 'long', day: 'numeric', month: 'long' })
const greeting = computed(() => {
  const h = today.getHours()
  return h < 12 ? 'Good morning' : h < 18 ? 'Good afternoon' : 'Good evening'
})
const unread = computed(() => notifications.value.filter((n) => !n.read).length)
const hero = computed(() => favorites.value.find((f) => f.forecast) ?? null)
const availableCities = computed(() => {
  const taken = new Set(favorites.value.map((f) => f.fav.cityId))
  return cities.value.filter((c) => !taken.has(c.id))
})

function temp(c) {
  if (c === null || c === undefined) return '-'
  const v = pref.temperatureUnit === 'FAHRENHEIT' ? c * 9 / 5 + 32 : c
  return `${Math.round(v)}°${pref.temperatureUnit === 'FAHRENHEIT' ? 'F' : 'C'}`
}

function pickForecast(list) {
  if (!list?.length) return null
  const sorted = [...list].sort((a, b) => a.forecastDate.localeCompare(b.forecastDate))
  return sorted.find((f) => f.forecastDate >= todayIso) ?? sorted[sorted.length - 1]
}

async function loadFavorites() {
  const favs = await usersApi.getFavorites(me.value.id)
  favorites.value = await Promise.all(favs.map(async (fav) => {
    const city = cities.value.find((c) => c.id === fav.cityId) ?? { id: fav.cityId, name: `City #${fav.cityId}` }
    const [fc, air] = await Promise.allSettled([forecastsApi.list({ cityId: fav.cityId }), airByCity(city.name)])
    const airList = air.status === 'fulfilled' ? air.value : []
    return {
      fav,
      city,
      forecast: fc.status === 'fulfilled' ? pickForecast(fc.value) : null,
      air: [...airList].sort((a, b) => String(b.measuredAt).localeCompare(String(a.measuredAt)))[0] ?? null,
    }
  }))
}

async function loadNotifications() {
  try {
    notifications.value = (await notificationsApi.list({ userId: me.value.id }))
      .sort((a, b) => String(b.sentAt ?? '').localeCompare(String(a.sentAt ?? '')))
  } catch (e) {
    err.notif = e.message
  }
}

onMounted(async () => {
  Object.assign(profile, {
    firstName: me.value.firstName, lastName: me.value.lastName,
    email: me.value.email, phoneNumber: me.value.phoneNumber ?? '',
  })
  try {
    cities.value = await citiesApi.list()
  } catch (e) {
    err.fav = e.message
  }
  await Promise.allSettled([
    usersApi.getPreference(me.value.id).then((p) => Object.assign(pref, p)),
    loadFavorites().catch((e) => { err.fav = e.message }),
    loadNotifications(),
  ])
  loading.value = false
})

function flash(key, text) {
  msg[key] = text
  err[key] = ''
  setTimeout(() => { if (msg[key] === text) msg[key] = '' }, 3000)
}

async function addFavorite() {
  if (!newCity.value) return
  err.fav = ''
  try {
    await usersApi.addFavorite(me.value.id, Number(newCity.value))
    newCity.value = ''
    await loadFavorites()
    flash('fav', 'City added')
  } catch (e) {
    err.fav = e.message
  }
}

async function removeFavorite(f) {
  err.fav = ''
  try {
    await usersApi.removeFavorite(me.value.id, f.fav.id)
    await loadFavorites()
  } catch (e) {
    err.fav = e.message
  }
}

async function markRead(n) {
  try {
    await notificationsApi.markAsRead(n.id)
    n.read = true
  } catch (e) {
    err.notif = e.message
  }
}

async function savePreference() {
  try {
    await usersApi.savePreference(me.value.id, {
      temperatureUnit: pref.temperatureUnit, language: pref.language,
      notificationsEnabled: !!pref.notificationsEnabled,
    })
    flash('pref', 'Preferences saved')
  } catch (e) {
    err.pref = e.message
  }
}

async function saveProfile() {
  try {
    const saved = await usersApi.update(me.value.id, {
      ...profile, phoneNumber: profile.phoneNumber || null, role: me.value.role, enabled: true,
    })
    setSession(saved)
    flash('profile', 'Profile updated')
  } catch (e) {
    err.profile = e.message
  }
}

async function changePassword() {
  if (pwd.newPassword !== pwd.confirm) {
    err.pwd = 'The two passwords are different'
    return
  }
  try {
    await authApi.changePassword(me.value.id, {
      currentPassword: pwd.currentPassword, newPassword: pwd.newPassword,
    })
    Object.assign(pwd, { currentPassword: '', newPassword: '', confirm: '' })
    flash('pwd', 'Password changed')
  } catch (e) {
    err.pwd = e.message
  }
}
</script>

<template>
  <section v-if="me" class="myspace">
    <div class="hero" :class="hero ? 'sky-' + hero.forecast.condition.toLowerCase() : 'sky-default'">
      <div>
        <p class="hero-date">{{ dateLabel }}</p>
        <h1>{{ greeting }}, {{ me.firstName }}</h1>
        <p v-if="hero" class="hero-sub">
          {{ hero.city.name }} · {{ hero.forecast.condition.toLowerCase() }} ·
          {{ temp(hero.forecast.minTemp) }} / {{ temp(hero.forecast.maxTemp) }}
        </p>
        <p v-else class="hero-sub">Add a favorite city to see its weather here.</p>
      </div>
      <div class="hero-right">
        <span class="hero-icon">{{ hero ? ICONS[hero.forecast.condition] ?? '🌤️' : '🌤️' }}</span>
        <span v-if="hero" class="hero-temp">{{ temp(hero.forecast.maxTemp) }}</span>
      </div>
    </div>

    <div class="kpis">
      <div class="kpi"><span>⭐</span><b>{{ favorites.length }}</b><small>Favorite cities</small></div>
      <div class="kpi"><span>🔔</span><b>{{ unread }}</b><small>Unread notifications</small></div>
      <div class="kpi"><span>🌡️</span><b>{{ pref.temperatureUnit === 'FAHRENHEIT' ? '°F' : '°C' }}</b><small>Unit</small></div>
      <div class="kpi"><span>{{ pref.notificationsEnabled ? '✅' : '🔕' }}</span>
        <b>{{ pref.notificationsEnabled ? 'On' : 'Off' }}</b><small>Weather alerts</small></div>
    </div>

    <h2 class="section-title">My cities</h2>
    <p v-if="err.fav" class="banner error">{{ err.fav }}</p>
    <p v-if="msg.fav" class="banner ok">{{ msg.fav }}</p>
    <p v-if="loading" class="muted">Loading the weather...</p>
    <div class="city-grid">
      <article v-for="f in favorites" :key="f.fav.id" class="city-card">
        <header>
          <div><h3>{{ f.city.name }}</h3><small class="muted">{{ f.city.country }}</small></div>
          <button class="btn small danger" title="Remove" @click="removeFavorite(f)">✕</button>
        </header>
        <div v-if="f.forecast" class="city-weather">
          <span class="city-icon">{{ ICONS[f.forecast.condition] ?? '🌤️' }}</span>
          <div>
            <b class="city-temp">{{ temp(f.forecast.maxTemp) }}</b>
            <small class="muted">min {{ temp(f.forecast.minTemp) }} · {{ f.forecast.forecastDate }}</small>
          </div>
        </div>
        <p v-else class="muted">No forecast yet</p>
        <ul v-if="f.forecast" class="city-facts">
          <li>💧 {{ f.forecast.humidity ?? '-' }}%</li>
          <li>💨 {{ f.forecast.windSpeed ?? '-' }} km/h</li>
          <li>☔ {{ f.forecast.precipitationProbability ?? '-' }}%</li>
        </ul>
        <div class="city-air">
          <span>Air quality</span>
          <span v-if="f.air" class="badge" :class="AQI_CLASS[f.air.level]">AQI {{ f.air.aqi }} · {{ f.air.level }}</span>
          <span v-else class="muted">no data</span>
        </div>
      </article>
      <article class="city-card add-card">
        <h3>Add a city</h3>
        <select v-model="newCity">
          <option value="">Choose a city</option>
          <option v-for="c in availableCities" :key="c.id" :value="c.id">{{ c.name }} ({{ c.country }})</option>
        </select>
        <button class="btn primary" :disabled="!newCity" @click="addFavorite">+ Add to my cities</button>
      </article>
    </div>

    <div class="grid-2 space-top">
      <div class="card">
        <h2>🔔 My notifications <span v-if="unread" class="count">{{ unread }}</span></h2>
        <p v-if="err.notif" class="banner error">{{ err.notif }}</p>
        <ul class="list notif-list">
          <li v-for="n in notifications" :key="n.id" :class="{ unread: !n.read }">
            <div>
              <div>{{ n.message }}</div>
              <small class="muted">{{ n.type }} · {{ String(n.sentAt ?? '').replace('T', ' ').slice(0, 16) }}</small>
            </div>
            <button v-if="!n.read" class="btn small" @click="markRead(n)">Mark read</button>
          </li>
          <li v-if="!notifications.length" class="muted">No notification. Alerts for your cities will appear here.</li>
        </ul>
      </div>

      <form class="card" @submit.prevent="savePreference">
        <h2>⚙️ Preferences</h2>
        <label class="field"><span>Temperature unit</span>
          <select v-model="pref.temperatureUnit">
            <option v-for="o in TemperatureUnit" :key="o.value" :value="o.value">{{ o.label }}</option>
          </select>
        </label>
        <label class="field"><span>Language</span>
          <select v-model="pref.language">
            <option value="fr">Français</option><option value="en">English</option><option value="ar">العربية</option>
          </select>
        </label>
        <label class="field check"><input v-model="pref.notificationsEnabled" type="checkbox" />
          <span>Receive weather and air quality alerts</span>
        </label>
        <p v-if="err.pref" class="banner error">{{ err.pref }}</p>
        <p v-if="msg.pref" class="banner ok">{{ msg.pref }}</p>
        <button class="btn primary" type="submit">Save preferences</button>
      </form>

      <form class="card" @submit.prevent="saveProfile">
        <h2>👤 My profile</h2>
        <div class="two">
          <label class="field"><span>First name</span><input v-model="profile.firstName" required /></label>
          <label class="field"><span>Last name</span><input v-model="profile.lastName" required /></label>
        </div>
        <label class="field"><span>Email</span><input v-model="profile.email" type="email" required /></label>
        <label class="field"><span>Phone</span><input v-model="profile.phoneNumber" /></label>
        <p v-if="err.profile" class="banner error">{{ err.profile }}</p>
        <p v-if="msg.profile" class="banner ok">{{ msg.profile }}</p>
        <button class="btn primary" type="submit">Save profile</button>
      </form>

      <form class="card" @submit.prevent="changePassword">
        <h2>🔒 Change password</h2>
        <label class="field"><span>Current password</span>
          <input v-model="pwd.currentPassword" type="password" autocomplete="current-password" />
        </label>
        <div class="two">
          <label class="field"><span>New password (6+)</span>
            <input v-model="pwd.newPassword" type="password" minlength="6" required autocomplete="new-password" />
          </label>
          <label class="field"><span>Confirm</span>
            <input v-model="pwd.confirm" type="password" minlength="6" required autocomplete="new-password" />
          </label>
        </div>
        <p v-if="err.pwd" class="banner error">{{ err.pwd }}</p>
        <p v-if="msg.pwd" class="banner ok">{{ msg.pwd }}</p>
        <button class="btn primary" type="submit">Change password</button>
      </form>
    </div>
  </section>
</template>
