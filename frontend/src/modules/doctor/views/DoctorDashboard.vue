<script setup lang="ts">
import { useAuthStore } from '@/stores/authStore'
const authStore = useAuthStore()
</script>
<template>
  <div class="page-container">
    <h1 class="page-title">Welcome, Dr. {{ authStore.user?.firstName }}</h1>
    <p class="text-surface-500">Doctor dashboard coming soon...</p>
  </div>
</template>
