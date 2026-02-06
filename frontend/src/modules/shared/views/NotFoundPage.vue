<!--
  NotFoundPage
  
  404 error page.
-->

<script setup lang="ts">
import { RouterLink } from 'vue-router'
import BaseButton from '@/components/ui/BaseButton.vue'
</script>

<template>
  <div class="min-h-[calc(100vh-12rem)] flex items-center justify-center px-4">
    <div class="text-center">
      <p class="text-8xl font-display font-bold text-primary-200">404</p>
      <h1 class="mt-4 text-3xl font-display font-bold text-surface-900">
        Page not found
      </h1>
      <p class="mt-2 text-surface-500 max-w-md mx-auto">
        Sorry, we couldn't find the page you're looking for. It might have been moved or deleted.
      </p>
      <div class="mt-8">
        <RouterLink :to="{ name: 'home' }">
          <BaseButton variant="primary">
            Go back home
          </BaseButton>
        </RouterLink>
      </div>
    </div>
  </div>
</template>
