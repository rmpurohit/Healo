<!--
  WeeklyCalendar Component

  A reusable calendar component for displaying monthly view with date selection.
  Supports slot availability display and weekend highlighting.

  Props:
  - selectedDate: Currently selected date
  - availableDates: Set of dates that have available slots
  - disabledDates: Set of dates that should be disabled

  Emits:
  - select: When a date is selected
-->

<script setup lang="ts">
import { computed, ref, watch } from 'vue'

interface Props {
  selectedDate?: string | null
  availableDates?: Set<string>
  disabledDates?: Set<string>
}

const props = withDefaults(defineProps<Props>(), {
  selectedDate: null,
  availableDates: () => new Set(),
  disabledDates: () => new Set()
})

const emit = defineEmits<{
  select: [date: string]
}>()

// Current view month/year
const viewDate = ref(props.selectedDate ? new Date(props.selectedDate) : new Date())

// Watch for external selectedDate changes
watch(() => props.selectedDate, (newDate) => {
  if (newDate) {
    viewDate.value = new Date(newDate)
  }
})

const WEEKDAYS = ['Mo', 'Tu', 'We', 'Th', 'Fr', 'Sa', 'Su']
const MONTHS = [
  'January', 'February', 'March', 'April', 'May', 'June',
  'July', 'August', 'September', 'October', 'November', 'December'
]

const currentMonth = computed(() => MONTHS[viewDate.value.getMonth()])
const currentYear = computed(() => viewDate.value.getFullYear())

// Generate calendar days
const calendarDays = computed(() => {
  const year = viewDate.value.getFullYear()
  const month = viewDate.value.getMonth()

  // First day of month (0 = Sunday, 1 = Monday, etc.)
  const firstDay = new Date(year, month, 1)
  // Convert to Monday-based week (0 = Monday, 6 = Sunday)
  let startOffset = firstDay.getDay() - 1
  if (startOffset < 0) startOffset = 6

  // Last day of month
  const lastDay = new Date(year, month + 1, 0)
  const daysInMonth = lastDay.getDate()

  const days: Array<{
    date: string | null
    day: number | null
    isCurrentMonth: boolean
    isToday: boolean
    isSelected: boolean
    isWeekend: boolean
    isAvailable: boolean
    isDisabled: boolean
    isPast: boolean
  }> = []

  // Add empty slots for days before first of month
  for (let i = 0; i < startOffset; i++) {
    days.push({
      date: null,
      day: null,
      isCurrentMonth: false,
      isToday: false,
      isSelected: false,
      isWeekend: false,
      isAvailable: false,
      isDisabled: true,
      isPast: false
    })
  }

  const today = new Date()
  today.setHours(0, 0, 0, 0)

  // Add days of current month
  for (let day = 1; day <= daysInMonth; day++) {
    const date = new Date(year, month, day)
    const dateStr = formatDate(date)
    const dayOfWeek = date.getDay()
    const isWeekend = dayOfWeek === 0 || dayOfWeek === 6
    const isPast = date < today

    days.push({
      date: dateStr,
      day,
      isCurrentMonth: true,
      isToday: date.getTime() === today.getTime(),
      isSelected: props.selectedDate === dateStr,
      isWeekend,
      isAvailable: props.availableDates.has(dateStr),
      isDisabled: props.disabledDates.has(dateStr) || isWeekend || isPast,
      isPast
    })
  }

  return days
})

function formatDate(date: Date): string {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

function previousMonth(): void {
  const newDate = new Date(viewDate.value)
  newDate.setMonth(newDate.getMonth() - 1)
  viewDate.value = newDate
}

function nextMonth(): void {
  const newDate = new Date(viewDate.value)
  newDate.setMonth(newDate.getMonth() + 1)
  viewDate.value = newDate
}

function selectDate(date: string | null): void {
  if (date) {
    emit('select', date)
  }
}

function getDayClasses(day: typeof calendarDays.value[0]): string {
  if (!day.isCurrentMonth) {
    return 'text-transparent cursor-default'
  }

  const base = 'w-10 h-10 rounded-lg flex items-center justify-center text-sm transition-all'

  if (day.isSelected) {
    return `${base} bg-primary-500 text-white font-semibold shadow-md`
  }

  if (day.isDisabled) {
    return `${base} ${day.isWeekend ? 'text-surface-300 bg-surface-50' : 'text-surface-300'} cursor-not-allowed`
  }

  if (day.isToday) {
    return `${base} border-2 border-primary-500 text-primary-600 font-semibold cursor-pointer hover:bg-primary-50`
  }

  if (day.isAvailable) {
    return `${base} bg-primary-50 text-primary-700 cursor-pointer hover:bg-primary-100`
  }

  return `${base} text-surface-600 cursor-pointer hover:bg-surface-100`
}
</script>

<template>
  <div class="bg-white rounded-xl border border-surface-200 p-4">
    <!-- Header with month/year navigation -->
    <div class="flex items-center justify-between mb-4">
      <button
        type="button"
        class="p-2 hover:bg-surface-100 rounded-lg transition-colors"
        @click="previousMonth"
      >
        <svg class="w-5 h-5 text-surface-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
        </svg>
      </button>

      <h3 class="text-lg font-semibold text-surface-900">
        {{ currentMonth }} {{ currentYear }}
      </h3>

      <button
        type="button"
        class="p-2 hover:bg-surface-100 rounded-lg transition-colors"
        @click="nextMonth"
      >
        <svg class="w-5 h-5 text-surface-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
        </svg>
      </button>
    </div>

    <!-- Weekday headers -->
    <div class="grid grid-cols-7 gap-1 mb-2">
      <div
        v-for="day in WEEKDAYS"
        :key="day"
        class="text-center text-xs font-medium text-surface-500 py-2"
        :class="{ 'text-surface-300': day === 'Sa' || day === 'Su' }"
      >
        {{ day }}
      </div>
    </div>

    <!-- Calendar grid -->
    <div class="grid grid-cols-7 gap-1">
      <button
        v-for="(day, index) in calendarDays"
        :key="index"
        type="button"
        :class="getDayClasses(day)"
        :disabled="!day.isCurrentMonth || day.isDisabled"
        @click="selectDate(day.date)"
      >
        {{ day.day }}
      </button>
    </div>

    <!-- Legend -->
    <div class="mt-4 flex items-center gap-4 text-xs text-surface-500">
      <div class="flex items-center gap-1.5">
        <div class="w-3 h-3 rounded bg-primary-50 border border-primary-200"></div>
        <span>Available</span>
      </div>
      <div class="flex items-center gap-1.5">
        <div class="w-3 h-3 rounded bg-surface-50 border border-surface-200"></div>
        <span>Weekend</span>
      </div>
    </div>
  </div>
</template>
