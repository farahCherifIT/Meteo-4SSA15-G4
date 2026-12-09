import { createRouter, createWebHistory } from 'vue-router'
import Dashboard from './views/Dashboard.vue'
import ResourceView from './views/ResourceView.vue'
import UserDetail from './views/UserDetail.vue'

const page = (path, resource) => ({ path, component: ResourceView, meta: { resource } })

export const routes = [
  { path: '/', component: Dashboard },
  page('/cities', 'cities'),
  page('/stations', 'stations'),
  page('/sensors', 'sensors'),
  page('/measurements', 'measurements'),
  page('/forecasts', 'forecasts'),
  page('/rules', 'rules'),
  page('/risks', 'risks'),
  page('/users', 'users'),
  { path: '/users/:id', component: UserDetail },
  page('/notifications', 'notifications'),
  page('/air-quality', 'airReadings'),
  page('/pollutants', 'pollutants'),
]

export default createRouter({ history: createWebHistory(), routes })
