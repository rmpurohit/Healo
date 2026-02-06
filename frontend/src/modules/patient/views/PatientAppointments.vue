<!--
  Patient Appointments View

  Displays patient's appointments with:
  - Upcoming vs Past toggle
  - Appointment cards with doctor info, date/time, status
  - Cancel action for pending/confirmed appointments
  - Empty state
-->

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'
import { useToastStore } from '@/stores/toastStore'
import {
  getPatientAppointments,
  getPatientUpcomingAppointments,
  cancelAppointment
} from '@/services/appointmentApi'
import type { Appointment, AppointmentStatus } from '@/types'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseCard from '@/components/ui/BaseCard.vue'
import BaseBadge from '@/components/ui/BaseBadge.vue'
import BaseModal from '@/components/ui/BaseModal.vue'

const router = useRouter()
const authStore = useAuthStore()
const toast = useToastStore()

// State
const isLoading = ref(true)
const appointments = ref<Appointment[]>([])
const totalPages = ref(0)
const currentPage = ref(0)

// View toggle
type ViewMode = 'upcoming' | 'past'
const viewMode = ref<ViewMode>('upcoming')

// Cancel modal
const showCancelModal = ref(false)
const cancellingAppointment = ref<Appointment | null>(null)
const cancellationReason = ref('')
const isProcessing = ref(false)

// Status badge variant mapping
function getStatusVariant(status: AppointmentStatus): 'warning' | 'success' | 'primary' | 'danger' | 'neutral' {
  const variants: Record<string, 'warning' | 'success' | 'primary' | 'danger' | 'neutral'> = {
    PENDING: 'warning',
    CONFIRMED: 'success',
    COMPLETED: 'primary',
    CANCELLED: 'danger',
    AUTO_CANCELLED: 'danger'
  }
  return variants[status] || 'neutral'
}

// Format date for display
function formatDate(dateStr: string): string {
  const date = new Date(dateStr)
  return date.toLocaleDateString('en-US', {
    weekday: 'short',
    year: 'numeric',
    month: 'short',
    day: 'numeric'
  })
}

// Format time for display
function formatTime(dateStr: string): string {
  const date = new Date(dateStr)
  return date.toLocaleTimeString('en-US', {
    hour: 'numeric',
    minute: '2-digit',
    hour12: true
  })
}

// Get day of month for display
function getDayOfMonth(dateStr: string): number {
  return new Date(dateStr).getDate()
}

// Get short month name
function getShortMonth(dateStr: string): string {
  return new Date(dateStr).toLocaleDateString('en-US', { month: 'short' }).toUpperCase()
}

// Check if appointment can be cancelled
function canCancel(appointment: Appointment): boolean {
  return appointment.status === 'PENDING' || appointment.status === 'CONFIRMED'
}

// Load appointments
async function loadAppointments() {
  if (!authStore.userId) return

  isLoading.value = true
  try {
    if (viewMode.value === 'upcoming') {
      const response = await getPatientUpcomingAppointments(
        authStore.userId,
        { page: currentPage.value, size: 10 }
      )
      appointments.value = response.content
      totalPages.value = response.totalPages
    } else {
      // Past appointments - get all and filter on client for simplicity
      // In a real app, you'd want a dedicated endpoint
      const response = await getPatientAppointments(
        authStore.userId,
        undefined,
        { page: currentPage.value, size: 10, sort: 'startTime,desc' }
      )
      // Filter to past appointments
      const now = new Date()
      appointments.value = response.content.filter(a =>
        new Date(a.startTime) < now ||
        a.status === 'COMPLETED' ||
        a.status === 'CANCELLED' ||
        a.status === 'AUTO_CANCELLED'
      )
      totalPages.value = response.totalPages
    }
  } catch (error) {
    toast.error('Failed to load appointments')
    console.error('Failed to load appointments:', error)
  } finally {
    isLoading.value = false
  }
}

// Open cancel modal
function openCancelModal(appointment: Appointment) {
  cancellingAppointment.value = appointment
  cancellationReason.value = ''
  showCancelModal.value = true
}

// Cancel appointment
async function handleCancel() {
  if (!authStore.userId || !cancellingAppointment.value) return

  isProcessing.value = true
  try {
    await cancelAppointment(
      cancellingAppointment.value.id,
      authStore.userId,
      { cancellationReason: cancellationReason.value || undefined }
    )
    toast.success('Appointment cancelled')
    showCancelModal.value = false
    await loadAppointments()
  } catch (error) {
    toast.error('Failed to cancel appointment')
    console.error('Failed to cancel appointment:', error)
  } finally {
    isProcessing.value = false
  }
}

// Navigate to book appointment
function goToBookAppointment() {
  router.push('/patient/book')
}

// Watch view mode changes
watch(viewMode, () => {
  currentPage.value = 0
  loadAppointments()
})

onMounted(loadAppointments)
</script>

<template>
  <div class="page-container">
    <div class="page-header flex items-center justify-between">
      <div>
        <h1 class="page-title">My Appointments</h1>
        <p class="page-subtitle">View and manage your appointments</p>
      </div>
      <BaseButton variant="primary" @click="goToBookAppointment">
        <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
        </svg>
        Book Appointment
      </BaseButton>
    </div>

    <!-- View Toggle -->
    <div class="mb-6 flex items-center gap-2 bg-surface-100 rounded-lg p-1 w-fit">
      <button
        type="button"
        :class="[
          'px-4 py-2 text-sm font-medium rounded-md transition-all',
          viewMode === 'upcoming'
            ? 'bg-white shadow text-primary-600'
            : 'text-surface-600 hover:text-surface-800'
        ]"
        @click="viewMode = 'upcoming'"
      >
        Upcoming
      </button>
      <button
        type="button"
        :class="[
          'px-4 py-2 text-sm font-medium rounded-md transition-all',
          viewMode === 'past'
            ? 'bg-white shadow text-primary-600'
            : 'text-surface-600 hover:text-surface-800'
        ]"
        @click="viewMode = 'past'"
      >
        Past
      </button>
    </div>

    <!-- Loading State -->
    <div v-if="isLoading" class="flex items-center justify-center py-12">
      <span class="spinner spinner-lg"></span>
    </div>

    <!-- Empty State -->
    <div v-else-if="appointments.length === 0" class="empty-state">
      <svg class="empty-state-icon" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
      </svg>
      <h3 class="empty-state-title">
        {{ viewMode === 'upcoming' ? 'No upcoming appointments' : 'No past appointments' }}
      </h3>
      <p class="empty-state-description">
        {{ viewMode === 'upcoming'
          ? "You don't have any upcoming appointments scheduled."
          : "You haven't had any appointments yet."
        }}
      </p>
      <BaseButton
        v-if="viewMode === 'upcoming'"
        variant="primary"
        class="mt-4"
        @click="goToBookAppointment"
      >
        Book an Appointment
      </BaseButton>
    </div>

    <!-- Appointments List -->
    <div v-else class="space-y-4">
      <BaseCard
        v-for="appointment in appointments"
        :key="appointment.id"
        class="hover:shadow-md transition-shadow"
      >
        <div class="flex items-start gap-4">
          <!-- Date Badge -->
          <div class="flex-shrink-0 w-14 h-14 rounded-xl bg-primary-50 flex flex-col items-center justify-center">
            <span class="text-xs font-medium text-primary-600">{{ getShortMonth(appointment.startTime) }}</span>
            <span class="text-xl font-bold text-primary-700">{{ getDayOfMonth(appointment.startTime) }}</span>
          </div>

          <!-- Appointment Info -->
          <div class="flex-1 min-w-0">
            <div class="flex items-start justify-between gap-4">
              <div>
                <h3 class="font-semibold text-surface-900 truncate">
                  Dr. {{ appointment.doctorName }}
                </h3>
                <p class="text-sm text-surface-500 mt-0.5">
                  {{ appointment.doctorSpecialty }}
                </p>
                <p class="text-sm text-surface-500 mt-0.5">
                  {{ formatDate(appointment.startTime) }} &bull; {{ formatTime(appointment.startTime) }} - {{ formatTime(appointment.endTime) }}
                </p>
              </div>
              <BaseBadge :variant="getStatusVariant(appointment.status)">
                {{ appointment.status.replace('_', ' ') }}
              </BaseBadge>
            </div>

            <!-- Reason -->
            <p v-if="appointment.reason" class="mt-2 text-sm text-surface-600 line-clamp-2">
              {{ appointment.reason }}
            </p>

            <!-- Status Messages & Actions -->
            <div class="mt-4 flex items-center justify-between">
              <div>
                <template v-if="appointment.status === 'PENDING'">
                  <span class="text-sm text-amber-600 flex items-center gap-1.5">
                    <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 20 20">
                      <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm1-12a1 1 0 10-2 0v4a1 1 0 00.293.707l2.828 2.829a1 1 0 101.415-1.415L11 9.586V6z" clip-rule="evenodd" />
                    </svg>
                    Awaiting confirmation from doctor
                  </span>
                </template>
                <template v-else-if="appointment.status === 'CONFIRMED'">
                  <span class="text-sm text-green-600 flex items-center gap-1.5">
                    <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 20 20">
                      <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clip-rule="evenodd" />
                    </svg>
                    Appointment confirmed
                  </span>
                </template>
                <template v-else-if="appointment.status === 'COMPLETED'">
                  <span class="text-sm text-surface-500">
                    Appointment completed
                  </span>
                </template>
                <template v-else-if="appointment.status === 'CANCELLED' || appointment.status === 'AUTO_CANCELLED'">
                  <span class="text-sm text-red-600">
                    {{ appointment.status === 'AUTO_CANCELLED' ? 'Auto-cancelled' : 'Cancelled' }}
                  </span>
                </template>
              </div>

              <!-- Cancel Button -->
              <BaseButton
                v-if="canCancel(appointment)"
                variant="ghost"
                size="sm"
                @click="openCancelModal(appointment)"
              >
                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                </svg>
                Cancel
              </BaseButton>
            </div>
          </div>
        </div>
      </BaseCard>
    </div>

    <!-- Pagination -->
    <div v-if="totalPages > 1" class="mt-6 flex justify-center gap-2">
      <BaseButton
        variant="secondary"
        size="sm"
        :disabled="currentPage === 0"
        @click="currentPage--; loadAppointments()"
      >
        Previous
      </BaseButton>
      <span class="px-4 py-2 text-sm text-surface-600">
        Page {{ currentPage + 1 }} of {{ totalPages }}
      </span>
      <BaseButton
        variant="secondary"
        size="sm"
        :disabled="currentPage >= totalPages - 1"
        @click="currentPage++; loadAppointments()"
      >
        Next
      </BaseButton>
    </div>

    <!-- Cancel Modal -->
    <BaseModal
      v-model="showCancelModal"
      title="Cancel Appointment"
      @close="showCancelModal = false"
    >
      <div class="space-y-4">
        <p class="text-surface-600">
          Are you sure you want to cancel your appointment with
          <strong>Dr. {{ cancellingAppointment?.doctorName }}</strong>
          on <strong>{{ cancellingAppointment ? formatDate(cancellingAppointment.startTime) : '' }}</strong>?
        </p>

        <div>
          <label class="label">Reason (optional)</label>
          <textarea
            v-model="cancellationReason"
            rows="3"
            class="input resize-none"
            placeholder="Enter a reason for cancellation..."
          ></textarea>
        </div>
      </div>

      <template #footer>
        <div class="flex justify-end gap-3">
          <BaseButton
            variant="secondary"
            @click="showCancelModal = false"
          >
            Keep Appointment
          </BaseButton>
          <BaseButton
            variant="danger"
            :loading="isProcessing"
            @click="handleCancel"
          >
            Cancel Appointment
          </BaseButton>
        </div>
      </template>
    </BaseModal>
  </div>
</template>
