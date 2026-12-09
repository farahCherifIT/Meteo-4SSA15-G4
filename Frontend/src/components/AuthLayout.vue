<script setup>
defineProps({ title: String, subtitle: String })
</script>

<template>
  <div class="auth-sky">
    <div class="sun"></div>
    <div class="cloud c1"></div>
    <div class="cloud c2"></div>
    <div class="cloud c3"></div>
    <div class="auth-card">
      <div class="auth-brand"><span class="brand-icon">⛅</span> Gestion Meteo</div>
      <h1>{{ title }}</h1>
      <p v-if="subtitle" class="muted">{{ subtitle }}</p>
      <slot />
    </div>
  </div>
</template>
