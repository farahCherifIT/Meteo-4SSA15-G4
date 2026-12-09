<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import ResourcePage from '../components/ResourcePage.vue'
import * as resources from '../resources/index.js'

const route = useRoute()
const resource = computed(() => resources[route.meta.resource])
</script>

<template>
  <ResourcePage :key="route.meta.resource" :resource="resource" />
</template>
