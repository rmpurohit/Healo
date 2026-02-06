<!--
  DoctorDetailPage
  
  Doctor profile and booking page.
-->

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, RouterLink } from 'vue-router'
import { getDoctorById } from '@/services/doctorApi'
import { useAuthStore } from '@/stores/authStore'
import type { Doctor } from '@/types'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseCard from '@/components/ui/BaseCard.vue'
import BaseBadge from '@/components/ui/BaseBadge.vue'
import LoadingSpinner from '@/components/ui/LoadingSpinner.vue'

const route = useRoute()
const authStore = useAuthStore()

const doctor = ref<Doctor | null>(null)
const isLoading = ref(true)
const error = ref<string | null>(null)

const doctorId = route.params.id as string

function getInitials(name: string): string {
  return name
    .split(' ')
    .map(n => n[0])
    .join('')
    .toUpperCase()
    .slice(0, 2)
}

onMounted(async () => {
  try {
    doctor.value = await getDoctorById(doctorId)
  } catch (err) {
    error.value = 'Failed to load doctor profile'
    console.error(err)
  } finally {
    isLoading.value = false
  }
})
</script>

<template>
  <div class="page-container">
    <!-- Loading -->
    <div v-if="isLoading" class="flex justify-center py-20">
      <LoadingSpinner size="lg" />
    </div>

    <!-- Error -->
    <div v-else-if="error" class="text-center py-20">
      <p class="text-red-600">{{ error }}</p>
      <RouterLink :to="{ name: 'doctors' }" class="mt-4 inline-block">
        <BaseButton variant="secondary">Back to doctors</BaseButton>
      </RouterLink>
    </div>

    <!-- Content -->
    <div v-else-if="doctor" class="max-w-4xl mx-auto">
      <!-- Back link -->
      <RouterLink
        :to="{ name: 'doctors' }"
        class="inline-flex items-center gap-1 text-sm text-surface-500 hover:text-surface-700 mb-6"
      >
        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
        </svg>
        Back to doctors
      </RouterLink>

      <!-- Profile Card -->
      <BaseCard padding="lg">
        <div class="flex flex-col md:flex-row gap-6">
          <!-- Avatar -->
          <div class="flex-shrink-0">
            <div v-if="doctor.profileImageUrl" class="w-32 h-32 rounded-2xl overflow-hidden">
              <img
                :src="doctor.profileImageUrl"
                :alt="doctor.fullName"
                class="w-full h-full object-cover"
              />
            </div>
            <div v-else class="w-32 h-32 bg-primary-100 rounded-2xl flex items-center justify-center">
              <span class="text-4xl font-semibold text-primary-700">
                {{ getInitials(doctor.fullName) }}
              </span>
            </div>
          </div>

          <!-- Info -->
          <div class="flex-1">
            <div class="flex flex-col sm:flex-row sm:items-start sm:justify-between gap-4">
              <div>
                <h1 class="text-2xl font-display font-bold text-surface-900">
                  Dr. {{ doctor.fullName }}
                </h1>
                <p class="text-lg text-primary-600 font-medium">
                  {{ doctor.specialtyDisplayName }}
                </p>
                <div class="mt-2">
                  <BaseBadge 
                    :variant="doctor.acceptingPatients ? 'success' : 'neutral'"
                  >
                    {{ doctor.acceptingPatients ? 'Accepting new patients' : 'Not accepting new patients' }}
                  </BaseBadge>
                </div>
              </div>

              <!-- Book Button -->
              <div v-if="doctor.acceptingPatients">
                <RouterLink
                  v-if="authStore.isPatient"
                  :to="{ name: 'book-appointment', params: { doctorId: doctor.id } }"
                >
                  <BaseButton variant="primary" size="lg">
                    Book Appointment
                  </BaseButton>
                </RouterLink>
                <RouterLink
                  v-else-if="!authStore.isAuthenticated"
                  :to="{ name: 'login', query: { redirect: `/patient/book/${doctor.id}` } }"
                >
                  <BaseButton variant="primary" size="lg">
                    Sign in to Book
                  </BaseButton>
                </RouterLink>
              </div>
            </div>

            <!-- Contact Info -->
            <div class="mt-6 flex flex-wrap gap-4 text-sm text-surface-600">
              <div v-if="doctor.phone" class="flex items-center gap-2">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 5a2 2 0 012-2h3.28a1 1 0 01.948.684l1.498 4.493a1 1 0 01-.502 1.21l-2.257 1.13a11.042 11.042 0 005.516 5.516l1.13-2.257a1 1 0 011.21-.502l4.493 1.498a1 1 0 01.684.949V19a2 2 0 01-2 2h-1C9.716 21 3 14.284 3 6V5z" />
                </svg>
                {{ doctor.phone }}
              </div>
            </div>
          </div>
        </div>

        <!-- Bio -->
        <div v-if="doctor.bio" class="mt-8 pt-8 border-t border-surface-100">
          <h2 class="text-lg font-semibold text-surface-900 mb-3">About</h2>
          <p class="text-surface-600 leading-relaxed">
            {{ doctor.bio }}
          </p>
        </div>
      </BaseCard>
    </div>
  </div>
</template>
