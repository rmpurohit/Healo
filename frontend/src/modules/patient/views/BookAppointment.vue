<!--
  Book Appointment View

  Allows patients to:
  - Select a doctor (or use pre-selected doctor from profile)
  - Pick a date from calendar (weekends grayed out)
  - Choose an available time slot
  - Enter reason for visit
  - Book the appointment
-->

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter, RouterLink } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'
import { useToastStore } from '@/stores/toastStore'
import { getDoctorCalendar } from '@/services/availabilityApi'
import { getDoctorById, getDoctors } from '@/services/doctorApi'
import { createAppointment } from '@/services/appointmentApi'
import type { Doctor, CalendarResponse, TimeSlot, DayAvailability } from '@/types'
import WeeklyCalendar from '@/components/calendar/WeeklyCalendar.vue'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseCard from '@/components/ui/BaseCard.vue'
import BaseSelect from '@/components/ui/BaseSelect.vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const toast = useToastStore()

// State
const isLoading = ref(true)
const isLoadingSlots = ref(false)
const isBooking = ref(false)

const doctors = ref<Doctor[]>([])
const selectedDoctor = ref<Doctor | null>(null)
const selectedDoctorId = ref<string>('')

// Track if doctor was pre-selected from profile page
const isDoctorPreselected = ref(false)

const calendar = ref<CalendarResponse | null>(null)
const selectedDate = ref<string | null>(null)
const selectedSlot = ref<TimeSlot | null>(null)
const reason = ref('')

// Get available dates from calendar
const availableDates = computed(() => {
  if (!calendar.value) return new Set<string>()

  const dates = new Set<string>()
  for (const day of calendar.value.days) {
    const hasAvailable = day.slots.some(slot => slot.available)
    if (hasAvailable) {
      dates.add(day.date)
    }
  }
  return dates
})

// Get time slots for selected date
const selectedDaySlots = computed((): DayAvailability | null => {
  if (!calendar.value || !selectedDate.value) return null
  return calendar.value.days.find(d => d.date === selectedDate.value) || null
})

// Group slots into rows of 4
const groupedSlots = computed(() => {
  if (!selectedDaySlots.value) return []
  const slots = selectedDaySlots.value.slots
  const groups: TimeSlot[][] = []
  for (let i = 0; i < slots.length; i += 4) {
    groups.push(slots.slice(i, i + 4))
  }
  return groups
})

// Doctor options for dropdown
const doctorOptions = computed(() => {
  return doctors.value.map(d => ({
    value: d.id,
    label: `Dr. ${d.fullName} - ${d.specialtyDisplayName}`
  }))
})

// Format time for display
function formatTime(time: string): string {
  const [hours, minutes] = time.split(':')
  const h = parseInt(hours)
  const ampm = h >= 12 ? 'PM' : 'AM'
  const hour12 = h % 12 || 12
  return `${hour12}:${minutes} ${ampm}`
}

// Format date for display
function formatDate(dateStr: string): string {
  const date = new Date(dateStr)
  return date.toLocaleDateString('en-US', {
    weekday: 'long',
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}

// Get doctor initials for avatar
function getInitials(doctor: Doctor): string {
  const first = doctor.firstName?.[0] || ''
  const last = doctor.lastName?.[0] || ''
  return (first + last).toUpperCase()
}

// Load doctors list
async function loadDoctors() {
  try {
    const response = await getDoctors({ size: 100 })
    doctors.value = response.content.filter(d => d.acceptingPatients)
  } catch (error) {
    toast.error('Failed to load doctors')
    console.error('Failed to load doctors:', error)
  }
}

// Load a specific doctor by ID
async function loadDoctorById(doctorId: string) {
  try {
    const doctor = await getDoctorById(doctorId)
    if (doctor.acceptingPatients) {
      selectedDoctor.value = doctor
      selectedDoctorId.value = doctor.id
      isDoctorPreselected.value = true
      await loadCalendar()
    } else {
      toast.error('This doctor is not accepting new patients')
      isDoctorPreselected.value = false
      await loadDoctors()
    }
  } catch (error) {
    toast.error('Failed to load doctor information')
    console.error('Failed to load doctor:', error)
    isDoctorPreselected.value = false
    await loadDoctors()
  }
}

// Load calendar for selected doctor
async function loadCalendar() {
  if (!selectedDoctor.value) return

  isLoadingSlots.value = true
  selectedDate.value = null
  selectedSlot.value = null

  try {
    const startDate = new Date()
    const endDate = new Date()
    endDate.setDate(endDate.getDate() + 30)

    calendar.value = await getDoctorCalendar(
      selectedDoctor.value.id,
      formatDateISO(startDate),
      formatDateISO(endDate)
    )
  } catch (error) {
    toast.error('Failed to load availability')
    console.error('Failed to load calendar:', error)
  } finally {
    isLoadingSlots.value = false
  }
}

function formatDateISO(date: Date): string {
  return date.toISOString().split('T')[0]
}

// Handle doctor selection from dropdown
watch(selectedDoctorId, async (doctorId) => {
  // Only react to dropdown changes when not pre-selected
  if (!isDoctorPreselected.value) {
    if (doctorId) {
      selectedDoctor.value = doctors.value.find(d => d.id === doctorId) || null
      await loadCalendar()
    } else {
      selectedDoctor.value = null
      calendar.value = null
    }
  }
})

// Handle date selection
function handleDateSelect(date: string) {
  selectedDate.value = date
  selectedSlot.value = null
}

// Handle slot selection
function handleSlotSelect(slot: TimeSlot) {
  if (slot.available) {
    selectedSlot.value = slot
  }
}

// Allow changing doctor (navigate to doctors list)
function changeDoctor() {
  router.push({ name: 'doctors' })
}

// Get slot classes
function getSlotClasses(slot: TimeSlot): string {
  const base = 'px-4 py-3 rounded-lg text-sm font-medium transition-all border'

  if (!slot.available) {
    return `${base} bg-surface-50 text-surface-400 border-surface-200 cursor-not-allowed`
  }

  if (selectedSlot.value?.startTime === slot.startTime) {
    return `${base} bg-accent-500 text-white border-accent-500 ring-2 ring-accent-300 ring-offset-2`
  }

  return `${base} bg-primary-50 text-primary-700 border-primary-200 cursor-pointer hover:bg-primary-100 hover:border-primary-300`
}

// Book appointment
async function bookAppointment() {
  if (!authStore.userId || !selectedDoctor.value || !selectedDate.value || !selectedSlot.value) {
    return
  }

  isBooking.value = true
  try {
    const startTime = `${selectedDate.value}T${selectedSlot.value.startTime}:00`

    await createAppointment(authStore.userId, {
      doctorId: selectedDoctor.value.id,
      startTime,
      reason: reason.value || undefined
    })

    toast.success('Appointment requested! Waiting for doctor confirmation.')
    router.push('/patient/appointments')
  } catch (error: unknown) {
    const message = (error as { response?: { data?: { message?: string } } })?.response?.data?.message || 'Failed to book appointment'
    toast.error(message)
    console.error('Failed to book appointment:', error)
  } finally {
    isBooking.value = false
  }
}

// Initialize
onMounted(async () => {
  // Check if doctorId was passed in route params (from doctor profile page)
  const doctorIdParam = route.params.doctorId as string

  if (doctorIdParam) {
    // Doctor pre-selected from profile page - skip doctor selection step
    await loadDoctorById(doctorIdParam)
  } else {
    // No doctor pre-selected - show doctor selection dropdown
    await loadDoctors()
  }

  isLoading.value = false
})
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">Book Appointment</h1>
      <p class="page-subtitle">
        <template v-if="isDoctorPreselected && selectedDoctor">
          Schedule your appointment with Dr. {{ selectedDoctor.fullName }}
        </template>
        <template v-else>
          Select a doctor, date, and time for your appointment
        </template>
      </p>
    </div>

    <!-- Loading State -->
    <div v-if="isLoading" class="flex items-center justify-center py-12">
      <span class="spinner spinner-lg"></span>
    </div>

    <template v-else>
      <!-- Pre-selected Doctor Header (when coming from doctor profile) -->
      <BaseCard v-if="isDoctorPreselected && selectedDoctor" class="mb-6">
        <div class="flex items-center justify-between">
          <div class="flex items-center gap-4">
            <!-- Doctor Avatar -->
            <div v-if="selectedDoctor.profileImageUrl" class="w-14 h-14 rounded-full overflow-hidden">
              <img
                :src="selectedDoctor.profileImageUrl"
                :alt="selectedDoctor.fullName"
                class="w-full h-full object-cover"
              />
            </div>
            <div v-else class="w-14 h-14 rounded-full bg-primary-100 flex items-center justify-center text-primary-700 font-bold text-lg">
              {{ getInitials(selectedDoctor) }}
            </div>

            <!-- Doctor Info -->
            <div>
              <h2 class="text-lg font-semibold text-surface-900">Dr. {{ selectedDoctor.fullName }}</h2>
              <p class="text-sm text-surface-500">{{ selectedDoctor.specialtyDisplayName }}</p>
            </div>
          </div>

          <!-- Change Doctor Link -->
          <button
            type="button"
            class="text-sm text-primary-600 hover:text-primary-700 font-medium"
            @click="changeDoctor"
          >
            Change Doctor
          </button>
        </div>
      </BaseCard>

      <!-- Doctor Selection Dropdown (when NOT coming from doctor profile) -->
      <BaseCard v-if="!isDoctorPreselected" class="mb-6">
        <h2 class="text-lg font-semibold text-surface-900 mb-4">Select Doctor</h2>
        <BaseSelect
          v-model="selectedDoctorId"
          :options="doctorOptions"
          placeholder="Choose a doctor..."
          class="max-w-md"
        />
        <p v-if="doctors.length === 0" class="mt-2 text-sm text-surface-500">
          No doctors available.
          <RouterLink :to="{ name: 'doctors' }" class="text-primary-600 hover:underline">
            Browse all doctors
          </RouterLink>
        </p>
      </BaseCard>

      <!-- Calendar and Slots -->
      <div v-if="selectedDoctor" class="grid lg:grid-cols-2 gap-6">
        <!-- Calendar Panel -->
        <BaseCard>
          <h2 class="text-lg font-semibold text-surface-900 mb-4">Select Date</h2>

          <div v-if="isLoadingSlots" class="flex items-center justify-center py-8">
            <span class="spinner spinner-md"></span>
          </div>

          <WeeklyCalendar
            v-else
            :selected-date="selectedDate"
            :available-dates="availableDates"
            @select="handleDateSelect"
          />
        </BaseCard>

        <!-- Time Slots Panel -->
        <BaseCard>
          <h2 class="text-lg font-semibold text-surface-900 mb-4">
            <template v-if="selectedDate">
              Available Times - {{ formatDate(selectedDate) }}
            </template>
            <template v-else>
              Select a Date First
            </template>
          </h2>

          <!-- No date selected -->
          <div v-if="!selectedDate" class="text-center py-8">
            <svg class="w-12 h-12 mx-auto text-surface-300 mb-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
            </svg>
            <p class="text-surface-500">Please select a date from the calendar</p>
          </div>

          <!-- Time slots grid -->
          <template v-else-if="selectedDaySlots">
            <div v-if="selectedDaySlots.slots.length === 0" class="text-center py-8">
              <svg class="w-12 h-12 mx-auto text-surface-300 mb-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
              <p class="text-surface-500">No availability on this date</p>
            </div>

            <div v-else class="space-y-3">
              <div v-for="(row, rowIndex) in groupedSlots" :key="rowIndex" class="grid grid-cols-4 gap-2">
                <button
                  v-for="slot in row"
                  :key="slot.startTime"
                  type="button"
                  :class="getSlotClasses(slot)"
                  :disabled="!slot.available"
                  @click="handleSlotSelect(slot)"
                >
                  {{ formatTime(slot.startTime) }}
                </button>
              </div>
            </div>

            <!-- Legend -->
            <div class="mt-4 pt-4 border-t border-surface-100 flex items-center gap-4 text-xs text-surface-500">
              <div class="flex items-center gap-1.5">
                <div class="w-3 h-3 rounded bg-primary-50 border border-primary-200"></div>
                <span>Available</span>
              </div>
              <div class="flex items-center gap-1.5">
                <div class="w-3 h-3 rounded bg-surface-50 border border-surface-200"></div>
                <span>Unavailable</span>
              </div>
              <div class="flex items-center gap-1.5">
                <div class="w-3 h-3 rounded bg-accent-500"></div>
                <span>Selected</span>
              </div>
            </div>
          </template>
        </BaseCard>
      </div>

      <!-- Booking Confirmation -->
      <div v-if="selectedSlot && selectedDate && selectedDoctor" class="mt-6">
        <BaseCard>
          <h2 class="text-lg font-semibold text-surface-900 mb-4">Confirm Booking</h2>

          <div class="flex items-start gap-4 mb-6">
            <!-- Doctor Avatar -->
            <div v-if="selectedDoctor.profileImageUrl" class="w-16 h-16 rounded-full overflow-hidden">
              <img
                :src="selectedDoctor.profileImageUrl"
                :alt="selectedDoctor.fullName"
                class="w-full h-full object-cover"
              />
            </div>
            <div v-else class="w-16 h-16 rounded-full bg-primary-100 flex items-center justify-center text-primary-700 font-bold text-xl">
              {{ getInitials(selectedDoctor) }}
            </div>

            <!-- Appointment Details -->
            <div class="flex-1">
              <h3 class="font-semibold text-surface-900">Dr. {{ selectedDoctor.fullName }}</h3>
              <p class="text-sm text-surface-500">{{ selectedDoctor.specialtyDisplayName }}</p>

              <div class="mt-2 flex items-center gap-4 text-sm">
                <div class="flex items-center gap-1.5 text-surface-600">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                  </svg>
                  {{ formatDate(selectedDate) }}
                </div>
                <div class="flex items-center gap-1.5 text-surface-600">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                  </svg>
                  {{ formatTime(selectedSlot.startTime) }} - {{ formatTime(selectedSlot.endTime) }}
                </div>
              </div>
            </div>
          </div>

          <!-- Reason for visit -->
          <div class="mb-6">
            <label class="label">Reason for visit (optional)</label>
            <textarea
              v-model="reason"
              rows="3"
              class="input resize-none"
              placeholder="Describe your symptoms or reason for the appointment..."
            ></textarea>
          </div>

          <!-- Book Button -->
          <div class="flex justify-end gap-3">
            <BaseButton
              variant="secondary"
              @click="selectedSlot = null"
            >
              Cancel
            </BaseButton>
            <BaseButton
              variant="accent"
              :loading="isBooking"
              @click="bookAppointment"
            >
              Book Appointment
            </BaseButton>
          </div>
        </BaseCard>
      </div>
    </template>
  </div>
</template>
