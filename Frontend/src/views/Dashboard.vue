<script setup>
import { onMounted, ref } from 'vue'
import {
  citiesApi, forecastsApi, measurementsApi, notificationsApi, risksApi,
  rulesApi, sensorsApi, stationsApi, usersApi,
} from '../api/services.js'

const cards = ref([])
const activeRisks = ref([])
const loading = ref(true)

const sources = [
  { label: 'Cities', to: '/cities', api: citiesApi, icon: '🏙️' },
  { label: 'Stations', to: '/stations', api: stationsApi, icon: '📡' },
  { label: 'Sensors', to: '/sensors', api: sensorsApi, icon: '🌡️' },
  { label: 'Measurements', to: '/measurements', api: measurementsApi, icon: '📈' },
  { label: 'Forecasts', to: '/forecasts', api: forecastsApi, icon: '🌤️' },
  { label: 'Risk rules', to: '/rules', api: rulesApi, icon: '📏' },
  { label: 'Risks', to: '/risks', api: risksApi, icon: '⚠️' },
  { label: 'Users', to: '/users', api: usersApi, icon: '👥' },
  { label: 'Notifications', to: '/notifications', api: notificationsApi, icon: '🔔' },
]

onMounted(async () => {
  const results = await Promise.allSettled(sources.map((s) => s.api.list()))
  cards.value = sources.map((s, i) => ({
    ...s,
    count: results[i].status === 'fulfilled' ? results[i].value.length : null,
    error: results[i].status === 'rejected' ? results[i].reason.message : '',
  }))
  const risks = results[6]
  if (risks.status === 'fulfilled') activeRisks.value = risks.value.filter((r) => r.status === 'ACTIVE')
  loading.value = false
})
</script>

<template>
  <section>
    <header class="page-head"><h1>Dashboard</h1></header>
    <p v-if="loading" class="muted">Loading...</p>
    <div class="cards">
      <RouterLink v-for="c in cards" :key="c.label" :to="c.to" class="stat" :class="{ down: c.count === null }">
        <span class="stat-icon">{{ c.icon }}</span>
        <span class="stat-value">{{ c.count === null ? '!' : c.count }}</span>
        <span class="stat-label">{{ c.label }}</span>
        <span v-if="c.error" class="stat-error">{{ c.error }}</span>
      </RouterLink>
    </div>

    <h2 class="section-title">Active risks</h2>
    <div class="table-wrap">
      <table>
        <thead><tr><th>ID</th><th>Risk</th><th>Level</th><th>Message</th><th>Value</th><th>City</th></tr></thead>
        <tbody>
          <tr v-if="!activeRisks.length"><td colspan="6" class="muted">No active risk</td></tr>
          <tr v-for="r in activeRisks" :key="r.id">
            <td>{{ r.id }}</td>
            <td>{{ r.riskType }}</td>
            <td><span class="badge" :class="'b-' + r.level.toLowerCase()">{{ r.level }}</span></td>
            <td>{{ r.message }}</td>
            <td>{{ r.measuredValue }}</td>
            <td>{{ r.cityId }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>
