import { createRouter, createWebHistory } from 'vue-router'
import Dashboard from './views/Dashboard.vue'
import ResourceView from './views/ResourceView.vue'
import UserDetail from './views/UserDetail.vue'
import Login from './views/Login.vue'
import Register from './views/Register.vue'
import ForgotPassword from './views/ForgotPassword.vue'
import MySpace from './views/MySpace.vue'
import { currentUser } from './auth.js'

// Management pages are for ADMIN accounts; every account has "My space".
const page = (path, resource) => ({ path, component: ResourceView, meta: { resource, admin: true } })

export const routes = [
  { path: '/login', component: Login, meta: { public: true } },
  { path: '/register', component: Register, meta: { public: true } },
  { path: '/forgot-password', component: ForgotPassword, meta: { public: true } },
  { path: '/me', component: MySpace },
  { path: '/', component: Dashboard, meta: { admin: true } },
  page('/cities', 'cities'),
  page('/stations', 'stations'),
  page('/sensors', 'sensors'),
  page('/measurements', 'measurements'),
  page('/forecasts', 'forecasts'),
  page('/rules', 'rules'),
  page('/risks', 'risks'),
  page('/users', 'users'),
  { path: '/users/:id', component: UserDetail, meta: { admin: true } },
  page('/notifications', 'notifications'),
  page('/air-quality', 'airReadings'),
  page('/pollutants', 'pollutants'),
  { path: '/:pathMatch(.*)*', redirect: '/' },
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to) => {
  const user = currentUser.value
  if (to.meta.public) return user ? (user.role === 'ADMIN' ? '/' : '/me') : true
  if (!user) return { path: '/login', query: to.fullPath !== '/' ? { redirect: to.fullPath } : {} }
  if (to.meta.admin && user.role !== 'ADMIN') return '/me'
  return true
})

export default router
