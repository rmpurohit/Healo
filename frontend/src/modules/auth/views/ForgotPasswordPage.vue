<!--
  ForgotPasswordPage
  
  Password reset request form.
-->

<script setup lang="ts">
import { ref } from 'vue'
import { RouterLink } from 'vue-router'
import { useToastStore } from '@/stores/toastStore'
import { requestPasswordReset } from '@/services/authApi'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseInput from '@/components/ui/BaseInput.vue'
import BaseCard from '@/components/ui/BaseCard.vue'

const toastStore = useToastStore()

const email = ref('')
const isLoading = ref(false)
const isSubmitted = ref(false)

async function handleSubmit(): Promise<void> {
  if (!email.value) return

  isLoading.value = true

  try {
    await requestPasswordReset(email.value)
    isSubmitted.value = true
  } catch {
    toastStore.error('Request failed', 'Please try again later.')
  } finally {
    isLoading.value = false
  }
}
</script>

<template>
  <div class="min-h-[calc(100vh-4rem)] flex items-center justify-center py-12 px-4">
    <div class="w-full max-w-md">
      <!-- Header -->
      <div class="text-center mb-8">
        <h1 class="text-3xl font-display font-bold text-surface-900">
          Reset password
        </h1>
        <p class="mt-2 text-surface-500">
          Enter your email and we'll send you a reset link
        </p>
      </div>

      <!-- Success State -->
      <BaseCard v-if="isSubmitted" padding="lg" class="text-center">
        <div class="w-16 h-16 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-4">
          <svg class="w-8 h-8 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
          </svg>
        </div>
        <h2 class="text-lg font-semibold text-surface-900 mb-2">
          Check your email
        </h2>
        <p class="text-surface-500 text-sm mb-6">
          If an account exists for {{ email }}, you'll receive a password reset link shortly.
        </p>
        <RouterLink :to="{ name: 'login' }">
          <BaseButton variant="primary">
            Back to login
          </BaseButton>
        </RouterLink>
      </BaseCard>

      <!-- Form -->
      <BaseCard v-else padding="lg">
        <form @submit.prevent="handleSubmit" class="space-y-5">
          <BaseInput
            v-model="email"
            type="email"
            label="Email address"
            placeholder="you@example.com"
            required
          />

          <BaseButton
            type="submit"
            variant="primary"
            :loading="isLoading"
            full-width
          >
            Send reset link
          </BaseButton>
        </form>

        <p class="text-center text-sm text-surface-500 mt-6">
          Remember your password?
          <RouterLink
            :to="{ name: 'login' }"
            class="font-medium text-primary-600 hover:text-primary-700"
          >
            Sign in
          </RouterLink>
        </p>
      </BaseCard>
    </div>
  </div>
</template>
