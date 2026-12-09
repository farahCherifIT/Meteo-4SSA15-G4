<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { API_URL } from './api/http.js'
import { currentUser, isAdmin, logout } from './auth.js'

const route = useRoute()
const router = useRouter()
const menuOpen = ref(false)
watch(() => route.fullPath, () => { menuOpen.value = false })

const adminGroups = [
  { title: 'Overview', links: [{ to: '/', label: 'Dashboard', icon: '📊' }] },
  {
    title: 'Stations',
    links: [
      { to: '/cities', label: 'Cities', icon: '🏙️' },
      { to: '/stations', label: 'Stations', icon: '📡' },
      { to: '/sensors', label: 'Sensors', icon: '🌡️' },
    ],
  },
  {
    title: 'Weather',
    links: [
      { to: '/measurements', label: 'Measurements', icon: '📈' },
      { to: '/forecasts', label: 'Forecasts', icon: '🌤️' },
      { to: '/air-quality', label: 'Air quality', icon: '🍃' },
      { to: '/pollutants', label: 'Pollutants', icon: '🏭' },
    ],
  },
  {
    title: 'Risks',
    links: [
      { to: '/rules', label: 'Risk rules', icon: '📏' },
      { to: '/risks', label: 'Risks', icon: '⚠️' },
    ],
  },
  {
    title: 'People',
    links: [
      { to: '/users', label: 'Users', icon: '👥' },
      { to: '/notifications', label: 'Notifications', icon: '🔔' },
    ],
  },
]

const groups = computed(() => [
  { title: 'Me', links: [{ to: '/me', label: 'My space', icon: '🏠' }] },
  ...(isAdmin.value ? adminGroups : []),
])

const initials = computed(() => {
  const u = currentUser.value
  return u ? `${u.firstName?.[0] ?? ''}${u.lastName?.[0] ?? ''}`.toUpperCase() : ''
})

function signOut() {
  logout()
  router.push('/login')
}
</script>

<template>
  <RouterView v-if="route.meta.public" />
  <div v-else class="layout">
    <aside class="sidebar" :class="{ open: menuOpen }">
      <div class="brand">
        <span class="brand-icon">⛅</span> Gestion Meteo
        <button class="burger" :title="menuOpen ? 'Close menu' : 'Open menu'" @click="menuOpen = !menuOpen">
          {{ menuOpen ? '✕' : '☰' }}
        </button>
      </div>
      <nav>
        <div v-for="g in groups" :key="g.title" class="nav-group">
          <div class="nav-title">{{ g.title }}</div>
          <RouterLink v-for="l in g.links" :key="l.to" :to="l.to" class="nav-link">
            <span class="nav-icon">{{ l.icon }}</span>{{ l.label }}
          </RouterLink>
        </div>
      </nav>
      <div v-if="currentUser" class="who">
        <span class="avatar">{{ initials }}</span>
        <div class="who-text">
          <b>{{ currentUser.firstName }} {{ currentUser.lastName }}</b>
          <small>{{ currentUser.role }}</small>
        </div>
        <button class="btn small ghost" title="Sign out" @click="signOut">Sign out</button>
      </div>
      <div class="gateway">Gateway<br />{{ API_URL }}</div>
    </aside>
    <main class="content"><RouterView /></main>
  </div>
</template>
