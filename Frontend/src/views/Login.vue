<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AuthLayout from '../components/AuthLayout.vue'
import { authApi } from '../api/services.js'
import { setSession } from '../auth.js'

const router = useRouter()
const route = useRoute()
const email = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)

async function submit() {
  error.value = ''
  loading.value = true
  try {
    const user = await authApi.login(email.value, password.value)
    setSession(user)
    router.push(route.query.redirect || (user.role === 'ADMIN' ? '/' : '/me'))
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <AuthLayout title="Welcome back" subtitle="Sign in to follow the weather of your cities">
    <p v-if="route.query.reset" class="banner ok">Password changed, you can sign in.</p>
    <p v-if="route.query.registered" class="banner ok">Account created, you can sign in.</p>
    <form class="auth-form" @submit.prevent="submit">
      <label class="field"><span>Email</span>
        <input v-model="email" type="email" required autocomplete="username" placeholder="name@example.com" />
      </label>
      <label class="field"><span>Password</span>
        <input v-model="password" type="password" required autocomplete="current-password" />
      </label>
      <RouterLink to="/forgot-password" class="link-small">Forgot password?</RouterLink>
      <p v-if="error" class="banner error">{{ error }}</p>
      <button class="btn primary wide" :disabled="loading">{{ loading ? 'Signing in...' : 'Sign in' }}</button>
    </form>
    <p class="auth-foot">No account yet? <RouterLink to="/register">Create one</RouterLink></p>
  </AuthLayout>
</template>
