<script setup>
import { API_URL } from './api/http.js'

const groups = [
  { title: 'Overview', links: [{ to: '/', label: 'Dashboard' }] },
  {
    title: 'Stations',
    links: [
      { to: '/cities', label: 'Cities' },
      { to: '/stations', label: 'Stations' },
      { to: '/sensors', label: 'Sensors' },
    ],
  },
  {
    title: 'Weather',
    links: [
      { to: '/measurements', label: 'Measurements' },
      { to: '/forecasts', label: 'Forecasts' },
      { to: '/air-quality', label: 'Air quality' },
      { to: '/pollutants', label: 'Pollutants' },
    ],
  },
  {
    title: 'Risks',
    links: [
      { to: '/rules', label: 'Risk rules' },
      { to: '/risks', label: 'Risks' },
    ],
  },
  {
    title: 'People',
    links: [
      { to: '/users', label: 'Users' },
      { to: '/notifications', label: 'Notifications' },
    ],
  },
]
</script>

<template>
  <div class="layout">
    <aside class="sidebar">
      <div class="brand">Gestion Meteo</div>
      <nav>
        <div v-for="g in groups" :key="g.title" class="nav-group">
          <div class="nav-title">{{ g.title }}</div>
          <RouterLink v-for="l in g.links" :key="l.to" :to="l.to" class="nav-link">{{ l.label }}</RouterLink>
        </div>
      </nav>
      <div class="gateway">Gateway<br />{{ API_URL }}</div>
    </aside>
    <main class="content"><RouterView /></main>
  </div>
</template>
