import { computed, ref } from 'vue'

// Logged-in user, kept in localStorage so a page refresh keeps the session.
const KEY = 'meteo.user'

function read() {
  try {
    return JSON.parse(localStorage.getItem(KEY))
  } catch {
    return null
  }
}

export const currentUser = ref(read())
export const isLoggedIn = computed(() => !!currentUser.value)
export const isAdmin = computed(() => currentUser.value?.role === 'ADMIN')

export function setSession(user) {
  currentUser.value = user
  localStorage.setItem(KEY, JSON.stringify(user))
}

export function logout() {
  currentUser.value = null
  localStorage.removeItem(KEY)
}
