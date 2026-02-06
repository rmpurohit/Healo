<!--
  Doctor Schedule Management View

  Allows doctors to set their weekly schedule with:
  - Start time and shift length (8h or 10h) per day
  - Visual timeline showing work periods and auto-calculated breaks
  - Day off selector
  - Changes take effect from tomorrow
-->

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useAuthStore } from '@/stores/authStore'
import { useToastStore } from '@/stores/toastStore'
import { getSimplifiedSchedule, setSimplifiedSchedule } from '@/services/availabilityApi'
import { getDoctorProfile, updateDoctorProfile } from '@/services/doctorApi'
import type { SimplifiedScheduleResponse, SetSimplifiedScheduleRequest, WeekdayOfWeek, DayOfWeek } from '@/types'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseSelect from '@/components/ui/BaseSelect.vue'
import BaseCard from '@/components/ui/BaseCard.vue'

const authStore = useAuthStore()
const toast = useToastStore()

const isLoading = ref(true)
const isSaving = ref(false)
const currentSchedule = ref<SimplifiedScheduleResponse | null>(null)
const selectedDayOff = ref<DayOfWeek | ''>('')

// Schedule form state for each weekday
interface DaySchedule {
  dayOfWeek: WeekdayOfWeek
  enabled: boolean
  startTime: string
  shiftLengthHours: 8 | 10
}

const WEEKDAYS: WeekdayOfWeek[] = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY']

const scheduleForm = ref<DaySchedule[]>(
  WEEKDAYS.map(day => ({
    dayOfWeek: day,
    enabled: false,
    startTime: '08:00',
    shiftLengthHours: 8
  }))
)

const dayOffOptions = [
  { value: '', label: 'No day off' },
  { value: 'MONDAY', label: 'Monday' },
  { value: 'TUESDAY', label: 'Tuesday' },
  { value: 'WEDNESDAY', label: 'Wednesday' },
  { value: 'THURSDAY', label: 'Thursday' },
  { value: 'FRIDAY', label: 'Friday' }
]

const startTimeOptions = computed(() => {
  const times = []
  for (let hour = 6; hour <= 14; hour++) {
    times.push({
      value: `${String(hour).padStart(2, '0')}:00`,
      label: `${String(hour).padStart(2, '0')}:00`
    })
    times.push({
      value: `${String(hour).padStart(2, '0')}:30`,
      label: `${String(hour).padStart(2, '0')}:30`
    })
  }
  return times
})

const shiftLengthOptions = [
  { value: '8', label: '8 hours' },
  { value: '10', label: '10 hours' }
]

// Calculate end time and break times for display
function getCalculatedTimes(startTime: string, shiftLength: 8 | 10) {
  const [hours, minutes] = startTime.split(':').map(Number)
  const startMinutes = hours * 60 + minutes

  const endMinutes = startMinutes + shiftLength * 60
  const breakStartMinutes = startMinutes + (shiftLength === 8 ? 4 : 5) * 60
  const breakDuration = shiftLength === 8 ? 30 : 60

  const formatTime = (mins: number) => {
    const h = Math.floor(mins / 60) % 24
    const m = mins % 60
    return `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}`
  }

  return {
    endTime: formatTime(endMinutes),
    breakStartTime: formatTime(breakStartMinutes),
    breakEndTime: formatTime(breakStartMinutes + breakDuration),
    breakDuration
  }
}

// Timeline visualization
function getTimelineSegments(day: DaySchedule) {
  if (!day.enabled) return []

  const { breakStartTime, breakEndTime, endTime } = getCalculatedTimes(day.startTime, day.shiftLengthHours)

  return [
    { type: 'work', start: day.startTime, end: breakStartTime },
    { type: 'break', start: breakStartTime, end: breakEndTime },
    { type: 'work', start: breakEndTime, end: endTime }
  ]
}

function getTimelineWidth(start: string, end: string, shiftLength: number): string {
  const [startH, startM] = start.split(':').map(Number)
  const [endH, endM] = end.split(':').map(Number)
  const startMins = startH * 60 + startM
  const endMins = endH * 60 + endM
  const duration = endMins - startMins
  const totalMinutes = shiftLength * 60
  return `${(duration / totalMinutes) * 100}%`
}

function formatDayName(day: WeekdayOfWeek): string {
  return day.charAt(0) + day.slice(1).toLowerCase()
}

async function loadSchedule() {
  if (!authStore.userId) return

  isLoading.value = true
  try {
    // Load current schedule
    const profile = await getDoctorProfile(authStore.userId)
    currentSchedule.value = await getSimplifiedSchedule(profile.id)

    // Set day off from profile
    if (currentSchedule.value.dayOff) {
      selectedDayOff.value = currentSchedule.value.dayOff
    }

    // Populate form from current schedule
    if (currentSchedule.value.schedules.length > 0) {
      for (const entry of currentSchedule.value.schedules) {
        const dayForm = scheduleForm.value.find(d => d.dayOfWeek === entry.dayOfWeek)
        if (dayForm) {
          dayForm.enabled = true
          dayForm.startTime = entry.startTime
          dayForm.shiftLengthHours = entry.shiftLengthHours as 8 | 10
        }
      }
    }
  } catch (error) {
    toast.error('Failed to load schedule')
    console.error('Failed to load schedule:', error)
  } finally {
    isLoading.value = false
  }
}

async function saveSchedule() {
  if (!authStore.userId) return

  isSaving.value = true
  try {
    // Build schedule request
    const schedules: SetSimplifiedScheduleRequest[] = scheduleForm.value
      .filter(day => day.enabled && day.dayOfWeek !== selectedDayOff.value)
      .map(day => ({
        dayOfWeek: day.dayOfWeek,
        startTime: day.startTime,
        shiftLengthHours: day.shiftLengthHours
      }))

    // Update day off if changed
    if (selectedDayOff.value !== (currentSchedule.value?.dayOff || '')) {
      await updateDoctorProfile(authStore.userId, {
        // Day off is managed separately in doctor profile
      })
    }

    // Save schedule
    currentSchedule.value = await setSimplifiedSchedule(authStore.userId, { schedules })

    toast.success('Schedule updated! Changes will take effect from tomorrow.')
  } catch (error) {
    toast.error('Failed to save schedule')
    console.error('Failed to save schedule:', error)
  } finally {
    isSaving.value = false
  }
}

// Disable day when it's selected as day off
watch(selectedDayOff, (newDayOff) => {
  const day = scheduleForm.value.find(d => d.dayOfWeek === newDayOff)
  if (day) {
    day.enabled = false
  }
})

onMounted(loadSchedule)
</script>

<template>
  <div class="page-container">
    <div class="page-header flex items-center justify-between">
      <div>
        <h1 class="page-title">My Schedule</h1>
        <p class="page-subtitle">Manage your weekly availability</p>
      </div>

      <BaseSelect
        v-model="selectedDayOff"
        :options="dayOffOptions"
        label="Day Off"
        class="w-48"
      />
    </div>

    <!-- Loading State -->
    <div v-if="isLoading" class="flex items-center justify-center py-12">
      <span class="spinner spinner-lg"></span>
    </div>

    <template v-else>
      <!-- Notice Banner -->
      <div class="mb-6 bg-amber-50 border border-amber-200 rounded-xl p-4 flex items-start gap-3">
        <svg class="w-5 h-5 text-amber-500 flex-shrink-0 mt-0.5" fill="currentColor" viewBox="0 0 20 20">
          <path fill-rule="evenodd" d="M8.257 3.099c.765-1.36 2.722-1.36 3.486 0l5.58 9.92c.75 1.334-.213 2.98-1.742 2.98H4.42c-1.53 0-2.493-1.646-1.743-2.98l5.58-9.92zM11 13a1 1 0 11-2 0 1 1 0 012 0zm-1-8a1 1 0 00-1 1v3a1 1 0 002 0V6a1 1 0 00-1-1z" clip-rule="evenodd" />
        </svg>
        <p class="text-sm text-amber-800">
          Changes to your schedule will take effect from <strong>tomorrow</strong>. Existing appointments are not affected.
        </p>
      </div>

      <!-- Schedule Grid -->
      <div class="space-y-4">
        <BaseCard
          v-for="day in scheduleForm"
          :key="day.dayOfWeek"
          :class="[
            'transition-all',
            selectedDayOff === day.dayOfWeek ? 'opacity-50' : '',
            day.enabled ? 'border-primary-200' : ''
          ]"
        >
          <div class="flex items-start gap-6">
            <!-- Day Toggle & Name -->
            <div class="w-32 flex items-center gap-3">
              <label class="relative inline-flex items-center cursor-pointer">
                <input
                  type="checkbox"
                  v-model="day.enabled"
                  :disabled="selectedDayOff === day.dayOfWeek"
                  class="sr-only peer"
                >
                <div class="w-11 h-6 bg-surface-200 peer-focus:outline-none peer-focus:ring-2 peer-focus:ring-primary-500 rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-surface-300 after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-primary-500"></div>
              </label>
              <span class="font-medium text-surface-700">
                {{ formatDayName(day.dayOfWeek) }}
              </span>
            </div>

            <!-- Day Off Indicator -->
            <div v-if="selectedDayOff === day.dayOfWeek" class="flex-1 flex items-center justify-center">
              <span class="badge badge-neutral text-base px-4 py-2">Day Off</span>
            </div>

            <!-- Schedule Controls -->
            <template v-else-if="day.enabled">
              <div class="flex items-center gap-4 flex-1">
                <!-- Start Time -->
                <BaseSelect
                  v-model="day.startTime"
                  :options="startTimeOptions"
                  class="w-32"
                />

                <!-- Shift Length Toggle -->
                <div class="flex items-center gap-2 bg-surface-100 rounded-lg p-1">
                  <button
                    type="button"
                    :class="[
                      'px-3 py-1.5 text-sm font-medium rounded-md transition-all',
                      day.shiftLengthHours === 8
                        ? 'bg-white shadow text-primary-600'
                        : 'text-surface-600 hover:text-surface-800'
                    ]"
                    @click="day.shiftLengthHours = 8"
                  >
                    8 hours
                  </button>
                  <button
                    type="button"
                    :class="[
                      'px-3 py-1.5 text-sm font-medium rounded-md transition-all',
                      day.shiftLengthHours === 10
                        ? 'bg-white shadow text-primary-600'
                        : 'text-surface-600 hover:text-surface-800'
                    ]"
                    @click="day.shiftLengthHours = 10"
                  >
                    10 hours
                  </button>
                </div>

                <!-- Calculated End Time -->
                <div class="text-sm text-surface-500">
                  ends at <span class="font-medium text-surface-700">{{ getCalculatedTimes(day.startTime, day.shiftLengthHours).endTime }}</span>
                </div>
              </div>
            </template>

            <!-- Not Working Indicator -->
            <div v-else class="flex-1 flex items-center">
              <span class="text-surface-400 text-sm">Not working</span>
            </div>
          </div>

          <!-- Timeline Visualization -->
          <div v-if="day.enabled && selectedDayOff !== day.dayOfWeek" class="mt-4 pt-4 border-t border-surface-100">
            <div class="flex items-center h-8 bg-surface-50 rounded-lg overflow-hidden">
              <div
                v-for="(segment, index) in getTimelineSegments(day)"
                :key="index"
                :class="[
                  'h-full flex items-center justify-center text-xs font-medium',
                  segment.type === 'work' ? 'bg-primary-500 text-white' : 'bg-surface-200 text-surface-600'
                ]"
                :style="{ width: getTimelineWidth(segment.start, segment.end, day.shiftLengthHours) }"
              >
                <span v-if="segment.type === 'break'">Break</span>
              </div>
            </div>
            <div class="flex justify-between mt-2 text-xs text-surface-500">
              <span>{{ day.startTime }}</span>
              <span>
                Break: {{ getCalculatedTimes(day.startTime, day.shiftLengthHours).breakStartTime }} - {{ getCalculatedTimes(day.startTime, day.shiftLengthHours).breakEndTime }}
                ({{ getCalculatedTimes(day.startTime, day.shiftLengthHours).breakDuration }} min)
              </span>
              <span>{{ getCalculatedTimes(day.startTime, day.shiftLengthHours).endTime }}</span>
            </div>
          </div>
        </BaseCard>
      </div>

      <!-- Save Button -->
      <div class="mt-8 flex justify-end">
        <BaseButton
          variant="primary"
          size="lg"
          :loading="isSaving"
          @click="saveSchedule"
        >
          Save Schedule
        </BaseButton>
      </div>
    </template>
  </div>
</template>
