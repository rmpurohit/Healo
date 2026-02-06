<!--
  Doctor Appointments View

  Displays doctor's appointments with:
  - Tab filters (All, Pending, Confirmed, Completed)
  - Appointment cards with patient info, date/time, status
  - Action buttons (Confirm, Cancel, Complete)
  - Empty state
-->

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useAuthStore } from '@/stores/authStore'
import { useToastStore } from '@/stores/toastStore'
import {
  getDoctorAppointments,
  confirmAppointment,
  cancelAppointment,
  completeAppointment
} from '@/services/appointmentApi'
import type { Appointment, AppointmentStatus } from '@/types'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseCard from '@/components/ui/BaseCard.vue'
import BaseBadge from '@/components/ui/BaseBadge.vue'
import BaseModal from '@/components/ui/BaseModal.vue'

const authStore = useAuthStore()
const toast = useToastStore()

// State
const isLoading = ref(true)
const appointments = ref<Appointment[]>([])
const totalPages = ref(0)
const currentPage = ref(0)

// Active tab filter
type TabFilter = 'all' | 'PENDING' | 'CONFIRMED' | 'COMPLETED'
const activeTab = ref<TabFilter>('all')

// Action modals
const showCancelModal = ref(false)
const cancellingAppointment = ref<Appointment | null>(null)
const cancellationReason = ref('')
const isProcessing = ref(false)

const tabs: { key: TabFilter; label: string }[] = [
  { key: 'all', label: 'All' },
  { key: 'PENDING', label: 'Pending' },
  { key: 'CONFIRMED', label: 'Confirmed' },
  { key: 'COMPLETED', label: 'Completed' }
]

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

// Load appointments
async function loadAppointments() {
  if (!authStore.userId) return

  isLoading.value = true
  try {
    const status = activeTab.value === 'all' ? undefined : activeTab.value as AppointmentStatus
    const response = await getDoctorAppointments(
      authStore.userId,
      status,
      { page: currentPage.value, size: 10, sort: 'startTime,desc' }
    )
    appointments.value = response.content
    totalPages.value = response.totalPages
  } catch (error) {
    toast.error('Failed to load appointments')
    console.error('Failed to load appointments:', error)
  } finally {
    isLoading.value = false
  }
}

// Confirm appointment
async function handleConfirm(appointment: Appointment) {
  if (!authStore.userId) return

  isProcessing.value = true
  try {
    await confirmAppointment(appointment.id, authStore.userId)
    toast.success('Appointment confirmed')
    await loadAppointments()
  } catch (error) {
    toast.error('Failed to confirm appointment')
    console.error('Failed to confirm appointment:', error)
  } finally {
    isProcessing.value = false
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

// Complete appointment
async function handleComplete(appointment: Appointment) {
  if (!authStore.userId) return

  isProcessing.value = true
  try {
    await completeAppointment(appointment.id, authStore.userId)
    toast.success('Appointment marked as completed')
    await loadAppointments()
  } catch (error) {
    toast.error('Failed to complete appointment')
    console.error('Failed to complete appointment:', error)
  } finally {
    isProcessing.value = false
  }
}

// Watch tab changes
watch(activeTab, () => {
  currentPage.value = 0
  loadAppointments()
})

onMounted(loadAppointments)
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">Appointments</h1>
      <p class="page-subtitle">Manage your patient appointments</p>
    </div>

    <!-- Tab Filters -->
    <div class="mb-6 border-b border-surface-200">
      <nav class="flex gap-1">
        <button
          v-for="tab in tabs"
          :key="tab.key"
          type="button"
          :class="[
            'px-4 py-3 text-sm font-medium border-b-2 transition-colors',
            activeTab === tab.key
              ? 'border-primary-500 text-primary-600'
              : 'border-transparent text-surface-500 hover:text-surface-700 hover:border-surface-300'
          ]"
          @click="activeTab = tab.key"
        >
          {{ tab.label }}
        </button>
      </nav>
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
      <h3 class="empty-state-title">No appointments</h3>
      <p class="empty-state-description">
        {{ activeTab === 'all'
          ? "You don't have any appointments yet."
          : `No ${activeTab.toLowerCase()} appointments.`
        }}
      </p>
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
                  {{ appointment.patientName }}
                </h3>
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

            <!-- Actions -->
            <div class="mt-4 flex items-center gap-2">
              <!-- Pending: Confirm & Cancel -->
              <template v-if="appointment.status === 'PENDING'">
                <BaseButton
                  variant="primary"
                  size="sm"
                  :disabled="isProcessing"
                  @click="handleConfirm(appointment)"
                >
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
                  </svg>
                  Confirm
                </BaseButton>
                <BaseButton
                  variant="ghost"
                  size="sm"
                  :disabled="isProcessing"
                  @click="openCancelModal(appointment)"
                >
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                  </svg>
                  Decline
                </BaseButton>
              </template>

              <!-- Confirmed: Complete & Cancel -->
              <template v-else-if="appointment.status === 'CONFIRMED'">
                <BaseButton
                  variant="primary"
                  size="sm"
                  :disabled="isProcessing"
                  @click="handleComplete(appointment)"
                >
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
                  </svg>
                  Complete
                </BaseButton>
                <BaseButton
                  variant="ghost"
                  size="sm"
                  :disabled="isProcessing"
                  @click="openCancelModal(appointment)"
                >
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                  </svg>
                  Cancel
                </BaseButton>
              </template>

              <!-- Completed: View notes -->
              <template v-else-if="appointment.status === 'COMPLETED'">
                <span v-if="appointment.notes" class="text-sm text-surface-500">
                  Notes: {{ appointment.notes }}
                </span>
                <span v-else class="text-sm text-surface-400">
                  No notes added
                </span>
              </template>

              <!-- Cancelled -->
              <template v-else-if="appointment.status === 'CANCELLED' || appointment.status === 'AUTO_CANCELLED'">
                <span class="text-sm text-surface-500">
                  {{ appointment.status === 'AUTO_CANCELLED' ? 'Auto-cancelled' : 'Cancelled' }}
                </span>
              </template>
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
          Are you sure you want to cancel the appointment with
          <strong>{{ cancellingAppointment?.patientName }}</strong>?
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
