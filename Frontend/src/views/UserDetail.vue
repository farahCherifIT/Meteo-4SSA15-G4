<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ensureLookup, lookupLabel, lookupOptions } from '../api/lookups.js'
import { usersApi } from '../api/services.js'
import { TemperatureUnit } from '../resources/enums.js'

const route = useRoute()
const userId = computed(() => route.params.id)

const user = ref(null)
const pref = reactive({ temperatureUnit: 'CELSIUS', language: 'fr', notificationsEnabled: true })
const favorites = ref([])
const newCity = ref('')
const error = ref('')
const notice = ref('')

async function load() {
  error.value = ''
  try {
    user.value = await usersApi.get(userId.value)
    Object.assign(pref, await usersApi.getPreference(userId.value))
    favorites.value = await usersApi.getFavorites(userId.value)
  } catch (e) {
    error.value = e.message
  }
}

async function savePreference() {
  error.value = ''
  try {
    await usersApi.savePreference(userId.value, {
      temperatureUnit: pref.temperatureUnit,
      language: pref.language,
      notificationsEnabled: !!pref.notificationsEnabled,
    })
    notice.value = 'Preferences saved'
  } catch (e) {
    error.value = e.message
  }
}

async function addFavorite() {
  if (!newCity.value) return
  error.value = ''
  try {
    await usersApi.addFavorite(userId.value, Number(newCity.value))
    newCity.value = ''
    favorites.value = await usersApi.getFavorites(userId.value)
    notice.value = 'Favorite added'
  } catch (e) {
    error.value = e.message
  }
}

async function removeFavorite(fav) {
  error.value = ''
  try {
    await usersApi.removeFavorite(userId.value, fav.id)
    favorites.value = await usersApi.getFavorites(userId.value)
  } catch (e) {
    error.value = e.message
  }
}

onMounted(async () => {
  await ensureLookup('cities', true)
  await load()
})
</script>

<template>
  <section>
    <header class="page-head">
      <h1>User #{{ userId }}<span v-if="user"> - {{ user.firstName }} {{ user.lastName }}</span></h1>
      <div class="head-actions"><RouterLink class="btn" to="/users">Back to users</RouterLink></div>
    </header>
    <p v-if="error" class="banner error">{{ error }}</p>
    <p v-if="notice" class="banner ok" @click="notice = ''">{{ notice }}</p>

    <div class="grid-2">
      <form class="card" @submit.prevent="savePreference">
        <h2>Preferences</h2>
        <label class="field"><span>Temperature unit</span>
          <select v-model="pref.temperatureUnit">
            <option v-for="o in TemperatureUnit" :key="o.value" :value="o.value">{{ o.label }}</option>
          </select>
        </label>
        <label class="field"><span>Language</span><input v-model="pref.language" required /></label>
        <label class="field check"><span>Notifications enabled</span>
          <input v-model="pref.notificationsEnabled" type="checkbox" />
        </label>
        <button class="btn primary" type="submit">Save</button>
      </form>

      <div class="card">
        <h2>Favorite cities</h2>
        <ul class="list">
          <li v-for="f in favorites" :key="f.id">
            <span>{{ lookupLabel('cities', f.cityId) }}</span>
            <button class="btn small danger" @click="removeFavorite(f)">Remove</button>
          </li>
          <li v-if="!favorites.length" class="muted">No favorite city</li>
        </ul>
        <div class="inline">
          <select v-model="newCity">
            <option value="">Choose a city</option>
            <option v-for="o in lookupOptions('cities')" :key="o.value" :value="o.value">{{ o.label }}</option>
          </select>
          <button class="btn primary" :disabled="!newCity" @click="addFavorite">Add</button>
        </div>
      </div>
    </div>
  </section>
</template>
