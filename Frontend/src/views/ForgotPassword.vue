<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import AuthLayout from '../components/AuthLayout.vue'
import { authApi } from '../api/services.js'

const router = useRouter()
const step = ref(1)
const form = reactive({ email: '', code: '', newPassword: '', confirm: '' })
const info = ref('')
const demoCode = ref('')
const error = ref('')
const loading = ref(false)

async function sendCode() {
  error.value = ''
  loading.value = true
  try {
    const res = await authApi.forgotPassword(form.email)
    info.value = res.message
    demoCode.value = res.demoCode ?? ''
    step.value = 2
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

async function reset() {
  error.value = ''
  if (form.newPassword !== form.confirm) {
    error.value = 'The two passwords are different'
    return
  }
  loading.value = true
  try {
    await authApi.resetPassword({ email: form.email, code: form.code, newPassword: form.newPassword })
    router.push({ path: '/login', query: { reset: 1 } })
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <AuthLayout title="Forgot password" :subtitle="step === 1 ? 'Enter your email to receive a reset code' : 'Enter the code and your new password'">
    <form v-if="step === 1" class="auth-form" @submit.prevent="sendCode">
      <label class="field"><span>Email</span><input v-model="form.email" type="email" required /></label>
      <p v-if="error" class="banner error">{{ error }}</p>
      <button class="btn primary wide" :disabled="loading">{{ loading ? 'Sending...' : 'Send the code' }}</button>
    </form>

    <form v-else class="auth-form" @submit.prevent="reset">
      <p class="banner info">{{ info }}</p>
      <p v-if="demoCode" class="demo-code">
        Demo mode (no mail server): your code is <b>{{ demoCode }}</b>
      </p>
      <label class="field"><span>Reset code</span>
        <input v-model="form.code" inputmode="numeric" maxlength="6" required placeholder="6 digits" />
      </label>
      <div class="two">
        <label class="field"><span>New password (6+)</span>
          <input v-model="form.newPassword" type="password" minlength="6" required autocomplete="new-password" />
        </label>
        <label class="field"><span>Confirm</span>
          <input v-model="form.confirm" type="password" minlength="6" required autocomplete="new-password" />
        </label>
      </div>
      <p v-if="error" class="banner error">{{ error }}</p>
      <button class="btn primary wide" :disabled="loading">{{ loading ? 'Saving...' : 'Change password' }}</button>
      <button type="button" class="btn wide" @click="step = 1">Use another email</button>
    </form>
    <p class="auth-foot"><RouterLink to="/login">Back to sign in</RouterLink></p>
  </AuthLayout>
</template>
