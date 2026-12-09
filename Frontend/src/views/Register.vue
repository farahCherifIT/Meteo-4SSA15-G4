<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import AuthLayout from '../components/AuthLayout.vue'
import { authApi } from '../api/services.js'

const router = useRouter()
const form = reactive({ firstName: '', lastName: '', email: '', phoneNumber: '', password: '', confirm: '' })
const error = ref('')
const loading = ref(false)

async function submit() {
  error.value = ''
  if (form.password !== form.confirm) {
    error.value = 'The two passwords are different'
    return
  }
  loading.value = true
  try {
    const { confirm, ...body } = form
    await authApi.register({ ...body, phoneNumber: body.phoneNumber || null })
    router.push({ path: '/login', query: { registered: 1 } })
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <AuthLayout title="Create your account" subtitle="Get alerts for your favorite cities">
    <form class="auth-form" @submit.prevent="submit">
      <div class="two">
        <label class="field"><span>First name</span><input v-model="form.firstName" required /></label>
        <label class="field"><span>Last name</span><input v-model="form.lastName" required /></label>
      </div>
      <label class="field"><span>Email</span><input v-model="form.email" type="email" required /></label>
      <label class="field"><span>Phone (optional)</span><input v-model="form.phoneNumber" /></label>
      <div class="two">
        <label class="field"><span>Password (6+)</span>
          <input v-model="form.password" type="password" minlength="6" required autocomplete="new-password" />
        </label>
        <label class="field"><span>Confirm</span>
          <input v-model="form.confirm" type="password" minlength="6" required autocomplete="new-password" />
        </label>
      </div>
      <p v-if="error" class="banner error">{{ error }}</p>
      <button class="btn primary wide" :disabled="loading">{{ loading ? 'Creating...' : 'Create account' }}</button>
    </form>
    <p class="auth-foot">Already registered? <RouterLink to="/login">Sign in</RouterLink></p>
  </AuthLayout>
</template>
