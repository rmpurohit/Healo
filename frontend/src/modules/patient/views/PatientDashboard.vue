<!--
  PatientDashboard
  
  Main dashboard for patients.
-->

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'
import { getPatientUpcomingAppointments } from '@/services/appointmentApi'
import type { Appointment } from '@/types'
import { format } from 'date-fns'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseCard from '@/components/ui/BaseCard.vue'
import BaseBadge from '@/components/ui/BaseBadge.vue'
import LoadingSpinner from '@/components/ui/LoadingSpinner.vue'

const authStore = useAuthStore()

const upcomingAppointments = ref<Appointment[]>([])
const isLoading = ref(true)

function getStatusVariant(status: string): 'primary' | 'success' | 'warning' | 'danger' | 'neutral' {
  switch (status) {
    case 'CONFIRMED': return 'success'
    case 'PENDING': return 'warning'
    case 'CANCELLED': return 'danger'
    case 'COMPLETED': return 'neutral'
    default: return 'neutral'
  }
}

function formatTime(dateString: string): string {
  return format(new Date(dateString), 'h:mm a')
}

onMounted(async () => {
  if (authStore.userId) {
    try {
      const result = await getPatientUpcomingAppointments(authStore.userId, { size: 5 })
      upcomingAppointments.value = result.content
    } catch (error) {
      console.error('Failed to load appointments:', error)
    } finally {
      isLoading.value = false
    }
  }
})
</script>

<template>
  <div class="page-container">
    <!-- Welcome Section -->
    <div class="page-header">
      <h1 class="page-title">
        Welcome back, {{ authStore.user?.firstName }}!
      </h1>
      <p class="page-subtitle">
        Here's an overview of your healthcare activity
      </p>
    </div>

    <!-- Quick Actions -->
    <div class="grid sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
      <RouterLink :to="{ name: 'doctors' }">
        <BaseCard hover padding="md" class="h-full">
          <div class="flex items-center gap-4">
            <div class="w-12 h-12 bg-primary-100 rounded-xl flex items-center justify-center">
              <svg class="w-6 h-6 text-primary-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
              </svg>
            </div>
            <div>
              <h3 class="font-medium text-surface-900">Find Doctor</h3>
              <p class="text-sm text-surface-500">Book an appointment</p>
            </div>
          </div>
        </BaseCard>
      </RouterLink>

      <RouterLink :to="{ name: 'patient-appointments' }">
        <BaseCard hover padding="md" class="h-full">
          <div class="flex items-center gap-4">
            <div class="w-12 h-12 bg-accent-100 rounded-xl flex items-center justify-center">
              <svg class="w-6 h-6 text-accent-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
              </svg>
            </div>
            <div>
              <h3 class="font-medium text-surface-900">Appointments</h3>
              <p class="text-sm text-surface-500">View all appointments</p>
            </div>
          </div>
        </BaseCard>
      </RouterLink>

      <RouterLink :to="{ name: 'patient-reports' }">
        <BaseCard hover padding="md" class="h-full">
          <div class="flex items-center gap-4">
            <div class="w-12 h-12 bg-green-100 rounded-xl flex items-center justify-center">
              <svg class="w-6 h-6 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
              </svg>
            </div>
            <div>
              <h3 class="font-medium text-surface-900">Lab Reports</h3>
              <p class="text-sm text-surface-500">View your reports</p>
            </div>
          </div>
        </BaseCard>
      </RouterLink>

      <RouterLink :to="{ name: 'patient-profile' }">
        <BaseCard hover padding="md" class="h-full">
          <div class="flex items-center gap-4">
            <div class="w-12 h-12 bg-purple-100 rounded-xl flex items-center justify-center">
              <svg class="w-6 h-6 text-purple-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
              </svg>
            </div>
            <div>
              <h3 class="font-medium text-surface-900">Profile</h3>
              <p class="text-sm text-surface-500">Manage your info</p>
            </div>
          </div>
        </BaseCard>
      </RouterLink>
    </div>

    <!-- Upcoming Appointments -->
    <div class="section">
      <div class="flex items-center justify-between mb-4">
        <h2 class="section-title mb-0">Upcoming Appointments</h2>
        <RouterLink :to="{ name: 'patient-appointments' }">
          <BaseButton variant="ghost" size="sm">View all</BaseButton>
        </RouterLink>
      </div>

      <!-- Loading -->
      <div v-if="isLoading" class="flex justify-center py-8">
        <LoadingSpinner />
      </div>

      <!-- Empty State -->
      <BaseCard v-else-if="upcomingAppointments.length === 0" padding="lg">
        <div class="text-center py-6">
          <svg class="w-12 h-12 mx-auto text-surface-300 mb-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
          </svg>
          <p class="text-surface-500 mb-4">No upcoming appointments</p>
          <RouterLink :to="{ name: 'doctors' }">
            <BaseButton variant="primary">Find a Doctor</BaseButton>
          </RouterLink>
        </div>
      </BaseCard>

      <!-- Appointments List -->
      <div v-else class="space-y-3">
        <BaseCard
          v-for="appointment in upcomingAppointments"
          :key="appointment.id"
          padding="md"
          hover
        >
          <div class="flex items-center gap-4">
            <div class="flex-shrink-0 w-14 h-14 bg-primary-50 rounded-xl flex flex-col items-center justify-center">
              <span class="text-xs text-primary-600 font-medium">
                {{ format(new Date(appointment.startTime), 'MMM') }}
              </span>
              <span class="text-lg font-bold text-primary-700">
                {{ format(new Date(appointment.startTime), 'd') }}
              </span>
            </div>
            <div class="flex-1 min-w-0">
              <h4 class="font-medium text-surface-900 truncate">
                Dr. {{ appointment.doctorName }}
              </h4>
              <p class="text-sm text-surface-500">
                {{ appointment.doctorSpecialty }}
              </p>
              <p class="text-sm text-surface-500">
                {{ formatTime(appointment.startTime) }} - {{ formatTime(appointment.endTime) }}
              </p>
            </div>
            <BaseBadge :variant="getStatusVariant(appointment.status)">
              {{ appointment.status }}
            </BaseBadge>
          </div>
        </BaseCard>
      </div>
    </div>
  </div>
</template>
