<!--
  LoginPage
  
  User login form with validation.
-->

<script setup lang="ts">
import { ref, computed } from 'vue'
import { RouterLink, useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'
import { useToastStore } from '@/stores/toastStore'
import { useForm, validators } from '@/composables/useForm'
import { getDashboardRoute } from '@/router'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseInput from '@/components/ui/BaseInput.vue'
import BaseCard from '@/components/ui/BaseCard.vue'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const toastStore = useToastStore()

const showPassword = ref(false)

// Form setup
const { values, errors, touched, isSubmitting, handleSubmit, handleBlur, setFieldValue } = useForm({
  initialValues: {
    email: '',
    password: ''
  },
  validationRules: {
    email: [validators.required('Email is required'), validators.email()],
    password: [validators.required('Password is required')]
  },
  onSubmit: async (formValues) => {
    try {
      await authStore.login(formValues)
      
      toastStore.success('Welcome back!', 'You have been logged in successfully.')
      
      // Redirect to intended page or dashboard
      const redirect = route.query.redirect as string
      if (redirect) {
        router.push(redirect)
      } else {
        router.push(getDashboardRoute(authStore.user?.role))
      }
    } catch (error) {
      toastStore.error('Login failed', (error as { message?: string }).message || 'Please check your credentials.')
    }
  }
})

const emailError = computed(() => touched.email ? errors.email : undefined)
const passwordError = computed(() => touched.password ? errors.password : undefined)
</script>

<template>
  <div class="min-h-[calc(100vh-4rem)] flex items-center justify-center py-12 px-4">
    <div class="w-full max-w-md">
      <!-- Header -->
      <div class="text-center mb-8">
        <h1 class="text-3xl font-display font-bold text-surface-900">
          Welcome back
        </h1>
        <p class="mt-2 text-surface-500">
          Sign in to your Healo account
        </p>
      </div>

      <!-- Login Form -->
      <BaseCard padding="lg">
        <form @submit.prevent="handleSubmit" class="space-y-5">
          <!-- Email -->
          <BaseInput
            v-model="values.email"
            type="email"
            label="Email address"
            placeholder="you@example.com"
            :error="emailError"
            required
            autocomplete="email"
            @blur="handleBlur('email')"
            @update:model-value="(val) => setFieldValue('email', val as string)"
          />

          <!-- Password -->
          <div>
            <BaseInput
              v-model="values.password"
              :type="showPassword ? 'text' : 'password'"
              label="Password"
              placeholder="Enter your password"
              :error="passwordError"
              required
              autocomplete="current-password"
              @blur="handleBlur('password')"
              @update:model-value="(val) => setFieldValue('password', val as string)"
            />
            <div class="flex items-center justify-between mt-2">
              <label class="flex items-center gap-2 cursor-pointer">
                <input
                  v-model="showPassword"
                  type="checkbox"
                  class="w-4 h-4 rounded border-surface-300 text-primary-600 focus:ring-primary-500"
                />
                <span class="text-sm text-surface-500">Show password</span>
              </label>
              <RouterLink
                :to="{ name: 'forgot-password' }"
                class="text-sm text-primary-600 hover:text-primary-700"
              >
                Forgot password?
              </RouterLink>
            </div>
          </div>

          <!-- Submit -->
          <BaseButton
            type="submit"
            variant="primary"
            :loading="isSubmitting"
            full-width
            class="mt-6"
          >
            Sign in
          </BaseButton>
        </form>

        <!-- Divider -->
        <div class="relative my-6">
          <div class="absolute inset-0 flex items-center">
            <div class="w-full border-t border-surface-200" />
          </div>
          <div class="relative flex justify-center text-sm">
            <span class="px-4 bg-white text-surface-400">or</span>
          </div>
        </div>

        <!-- Register Link -->
        <p class="text-center text-sm text-surface-500">
          Don't have an account?
          <RouterLink
            :to="{ name: 'register' }"
            class="font-medium text-primary-600 hover:text-primary-700"
          >
            Sign up for free
          </RouterLink>
        </p>
      </BaseCard>
    </div>
  </div>
</template>
