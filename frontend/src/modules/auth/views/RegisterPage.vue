<!--
  RegisterPage
  
  Multi-step registration for patients and doctors.
-->

<script setup lang="ts">
import { ref, computed } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'
import { useToastStore } from '@/stores/toastStore'
import { useForm, validators } from '@/composables/useForm'
import { getDashboardRoute } from '@/router'
import { UserRole } from '@/types'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseInput from '@/components/ui/BaseInput.vue'
import BaseSelect from '@/components/ui/BaseSelect.vue'
import BaseCard from '@/components/ui/BaseCard.vue'

const router = useRouter()
const authStore = useAuthStore()
const toastStore = useToastStore()

// Role selection
const selectedRole = ref<'patient' | 'doctor' | null>(null)
const showPassword = ref(false)

// Specialty options
const specialtyOptions = [
  { value: 'GENERAL_PRACTICE', label: 'General Practice' },
  { value: 'CARDIOLOGY', label: 'Cardiology' },
  { value: 'DERMATOLOGY', label: 'Dermatology' },
  { value: 'ORTHOPEDICS', label: 'Orthopedics' },
  { value: 'PEDIATRICS', label: 'Pediatrics' },
  { value: 'NEUROLOGY', label: 'Neurology' },
  { value: 'PSYCHIATRY', label: 'Psychiatry' },
  { value: 'GYNECOLOGY', label: 'Gynecology' },
  { value: 'OPHTHALMOLOGY', label: 'Ophthalmology' },
  { value: 'ENT', label: 'ENT (Ear, Nose, Throat)' }
]

// Patient form
const patientForm = useForm({
  initialValues: {
    email: '',
    password: '',
    firstName: '',
    lastName: '',
    phone: ''
  },
  validationRules: {
    email: [validators.required('Email is required'), validators.email()],
    password: [validators.required('Password is required'), validators.minLength(8, 'Password must be at least 8 characters')],
    firstName: [validators.required('First name is required')],
    lastName: [validators.required('Last name is required')]
  },
  onSubmit: async (formValues) => {
    try {
      await authStore.registerPatient(formValues)
      toastStore.success('Account created!', 'Welcome to Healo.')
      router.push(getDashboardRoute(UserRole.PATIENT))
    } catch (error) {
      toastStore.error('Registration failed', (error as { message?: string }).message || 'Please try again.')
    }
  }
})

// Doctor form
const doctorForm = useForm({
  initialValues: {
    email: '',
    password: '',
    firstName: '',
    lastName: '',
    specialty: '',
    licenseNumber: '',
    phone: ''
  },
  validationRules: {
    email: [validators.required('Email is required'), validators.email()],
    password: [validators.required('Password is required'), validators.minLength(8, 'Password must be at least 8 characters')],
    firstName: [validators.required('First name is required')],
    lastName: [validators.required('Last name is required')],
    specialty: [validators.required('Specialty is required')],
    licenseNumber: [validators.required('License number is required')]
  },
  onSubmit: async (formValues) => {
    try {
      await authStore.registerDoctor(formValues)
      toastStore.success('Account created!', 'Welcome to Healo.')
      router.push(getDashboardRoute(UserRole.DOCTOR))
    } catch (error) {
      toastStore.error('Registration failed', (error as { message?: string }).message || 'Please try again.')
    }
  }
})

function selectRole(role: 'patient' | 'doctor'): void {
  selectedRole.value = role
}

function goBack(): void {
  selectedRole.value = null
}

// Computed errors for patient form
const patientEmailError = computed(() => patientForm.touched.email ? patientForm.errors.email : undefined)
const patientPasswordError = computed(() => patientForm.touched.password ? patientForm.errors.password : undefined)
const patientFirstNameError = computed(() => patientForm.touched.firstName ? patientForm.errors.firstName : undefined)
const patientLastNameError = computed(() => patientForm.touched.lastName ? patientForm.errors.lastName : undefined)

// Computed errors for doctor form
const doctorEmailError = computed(() => doctorForm.touched.email ? doctorForm.errors.email : undefined)
const doctorPasswordError = computed(() => doctorForm.touched.password ? doctorForm.errors.password : undefined)
const doctorFirstNameError = computed(() => doctorForm.touched.firstName ? doctorForm.errors.firstName : undefined)
const doctorLastNameError = computed(() => doctorForm.touched.lastName ? doctorForm.errors.lastName : undefined)
const doctorSpecialtyError = computed(() => doctorForm.touched.specialty ? doctorForm.errors.specialty : undefined)
const doctorLicenseError = computed(() => doctorForm.touched.licenseNumber ? doctorForm.errors.licenseNumber : undefined)
</script>

<template>
  <div class="min-h-[calc(100vh-4rem)] flex items-center justify-center py-12 px-4">
    <div class="w-full max-w-md">
      <!-- Header -->
      <div class="text-center mb-8">
        <h1 class="text-3xl font-display font-bold text-surface-900">
          Create your account
        </h1>
        <p class="mt-2 text-surface-500">
          {{ selectedRole ? 'Fill in your details to get started' : 'Choose how you want to use Healo' }}
        </p>
      </div>

      <!-- Role Selection -->
      <div v-if="!selectedRole" class="space-y-4">
        <button
          type="button"
          class="w-full"
          @click="selectRole('patient')"
        >
          <BaseCard hover padding="lg" class="text-left">
            <div class="flex items-center gap-4">
              <div class="w-14 h-14 bg-primary-100 rounded-xl flex items-center justify-center">
                <svg class="w-7 h-7 text-primary-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
                </svg>
              </div>
              <div class="flex-1">
                <h3 class="font-semibold text-surface-900">I'm a Patient</h3>
                <p class="text-sm text-surface-500">Find doctors and book appointments</p>
              </div>
              <svg class="w-5 h-5 text-surface-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
              </svg>
            </div>
          </BaseCard>
        </button>

        <button
          type="button"
          class="w-full"
          @click="selectRole('doctor')"
        >
          <BaseCard hover padding="lg" class="text-left">
            <div class="flex items-center gap-4">
              <div class="w-14 h-14 bg-accent-100 rounded-xl flex items-center justify-center">
                <svg class="w-7 h-7 text-accent-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5.121 17.804A13.937 13.937 0 0112 16c2.5 0 4.847.655 6.879 1.804M15 10a3 3 0 11-6 0 3 3 0 016 0zm6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
              </div>
              <div class="flex-1">
                <h3 class="font-semibold text-surface-900">I'm a Doctor</h3>
                <p class="text-sm text-surface-500">Manage appointments and patients</p>
              </div>
              <svg class="w-5 h-5 text-surface-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
              </svg>
            </div>
          </BaseCard>
        </button>

        <p class="text-center text-sm text-surface-500 mt-6">
          Already have an account?
          <RouterLink
            :to="{ name: 'login' }"
            class="font-medium text-primary-600 hover:text-primary-700"
          >
            Sign in
          </RouterLink>
        </p>
      </div>

      <!-- Patient Registration Form -->
      <BaseCard v-else-if="selectedRole === 'patient'" padding="lg">
        <button
          type="button"
          class="flex items-center gap-1 text-sm text-surface-500 hover:text-surface-700 mb-4"
          @click="goBack"
        >
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
          </svg>
          Back
        </button>

        <form @submit.prevent="patientForm.handleSubmit" class="space-y-4">
          <div class="grid grid-cols-2 gap-4">
            <BaseInput
              v-model="patientForm.values.firstName"
              label="First name"
              placeholder="John"
              :error="patientFirstNameError"
              required
              @blur="patientForm.handleBlur('firstName')"
            />
            <BaseInput
              v-model="patientForm.values.lastName"
              label="Last name"
              placeholder="Doe"
              :error="patientLastNameError"
              required
              @blur="patientForm.handleBlur('lastName')"
            />
          </div>

          <BaseInput
            v-model="patientForm.values.email"
            type="email"
            label="Email address"
            placeholder="you@example.com"
            :error="patientEmailError"
            required
            @blur="patientForm.handleBlur('email')"
          />

          <BaseInput
            v-model="patientForm.values.password"
            :type="showPassword ? 'text' : 'password'"
            label="Password"
            placeholder="At least 8 characters"
            :error="patientPasswordError"
            required
            @blur="patientForm.handleBlur('password')"
          />

          <BaseInput
            v-model="patientForm.values.phone"
            type="tel"
            label="Phone (optional)"
            placeholder="+49 123 456789"
          />

          <label class="flex items-center gap-2 cursor-pointer">
            <input
              v-model="showPassword"
              type="checkbox"
              class="w-4 h-4 rounded border-surface-300 text-primary-600 focus:ring-primary-500"
            />
            <span class="text-sm text-surface-500">Show password</span>
          </label>

          <BaseButton
            type="submit"
            variant="primary"
            :loading="patientForm.isSubmitting.value"
            full-width
          >
            Create account
          </BaseButton>
        </form>
      </BaseCard>

      <!-- Doctor Registration Form -->
      <BaseCard v-else-if="selectedRole === 'doctor'" padding="lg">
        <button
          type="button"
          class="flex items-center gap-1 text-sm text-surface-500 hover:text-surface-700 mb-4"
          @click="goBack"
        >
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
          </svg>
          Back
        </button>

        <form @submit.prevent="doctorForm.handleSubmit" class="space-y-4">
          <div class="grid grid-cols-2 gap-4">
            <BaseInput
              v-model="doctorForm.values.firstName"
              label="First name"
              placeholder="Dr. Jane"
              :error="doctorFirstNameError"
              required
              @blur="doctorForm.handleBlur('firstName')"
            />
            <BaseInput
              v-model="doctorForm.values.lastName"
              label="Last name"
              placeholder="Smith"
              :error="doctorLastNameError"
              required
              @blur="doctorForm.handleBlur('lastName')"
            />
          </div>

          <BaseInput
            v-model="doctorForm.values.email"
            type="email"
            label="Email address"
            placeholder="you@example.com"
            :error="doctorEmailError"
            required
            @blur="doctorForm.handleBlur('email')"
          />

          <BaseInput
            v-model="doctorForm.values.password"
            :type="showPassword ? 'text' : 'password'"
            label="Password"
            placeholder="At least 8 characters"
            :error="doctorPasswordError"
            required
            @blur="doctorForm.handleBlur('password')"
          />

          <BaseSelect
            v-model="doctorForm.values.specialty"
            label="Specialty"
            :options="specialtyOptions"
            placeholder="Select your specialty"
            :error="doctorSpecialtyError"
            required
            @blur="doctorForm.handleBlur('specialty')"
          />

          <BaseInput
            v-model="doctorForm.values.licenseNumber"
            label="Medical License Number"
            placeholder="e.g., DE-12345678"
            :error="doctorLicenseError"
            required
            @blur="doctorForm.handleBlur('licenseNumber')"
          />

          <BaseInput
            v-model="doctorForm.values.phone"
            type="tel"
            label="Phone (optional)"
            placeholder="+49 123 456789"
          />

          <label class="flex items-center gap-2 cursor-pointer">
            <input
              v-model="showPassword"
              type="checkbox"
              class="w-4 h-4 rounded border-surface-300 text-primary-600 focus:ring-primary-500"
            />
            <span class="text-sm text-surface-500">Show password</span>
          </label>

          <BaseButton
            type="submit"
            variant="primary"
            :loading="doctorForm.isSubmitting.value"
            full-width
          >
            Create doctor account
          </BaseButton>
        </form>
      </BaseCard>
    </div>
  </div>
</template>
