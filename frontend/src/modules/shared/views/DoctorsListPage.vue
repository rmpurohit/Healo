<!--
  DoctorsListPage
  
  Browse and search doctors by specialty.
-->

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import { getDoctors, getDoctorsBySpecialty, getSpecialties } from '@/services/doctorApi'
import type { Doctor, MedicalSpecialty } from '@/types'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseInput from '@/components/ui/BaseInput.vue'
import BaseSelect from '@/components/ui/BaseSelect.vue'
import BaseCard from '@/components/ui/BaseCard.vue'
import BaseBadge from '@/components/ui/BaseBadge.vue'
import LoadingSpinner from '@/components/ui/LoadingSpinner.vue'

const route = useRoute()
const router = useRouter()

// State
const doctors = ref<Doctor[]>([])
const specialties = ref<MedicalSpecialty[]>([])
const isLoading = ref(true)
const searchQuery = ref('')
const selectedSpecialty = ref('')
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)

// Computed
const specialtyOptions = computed(() => [
  { value: '', label: 'All Specialties' },
  ...specialties.value.map(s => ({
    value: s.code,
    label: s.displayName
  }))
])

const filteredDoctors = computed(() => {
  if (!searchQuery.value) return doctors.value
  
  const query = searchQuery.value.toLowerCase()
  return doctors.value.filter(doctor =>
    doctor.fullName.toLowerCase().includes(query) ||
    doctor.specialtyDisplayName.toLowerCase().includes(query)
  )
})

// Methods
async function loadSpecialties(): Promise<void> {
  try {
    specialties.value = await getSpecialties()
  } catch (error) {
    console.error('Failed to load specialties:', error)
  }
}

async function loadDoctors(): Promise<void> {
  isLoading.value = true
  
  try {
    const params = { page: currentPage.value, size: 12 }
    const result = selectedSpecialty.value
      ? await getDoctorsBySpecialty(selectedSpecialty.value, params)
      : await getDoctors(params)
    
    doctors.value = result.content
    totalPages.value = result.totalPages
    totalElements.value = result.totalElements
  } catch (error) {
    console.error('Failed to load doctors:', error)
  } finally {
    isLoading.value = false
  }
}

function handleSpecialtyChange(value: string | number): void {
  selectedSpecialty.value = value as string
  currentPage.value = 0
  
  // Update URL
  router.push({
    query: value ? { specialty: value } : {}
  })
}

function goToPage(page: number): void {
  currentPage.value = page
  loadDoctors()
}

function getInitials(name: string): string {
  return name
    .split(' ')
    .map(n => n[0])
    .join('')
    .toUpperCase()
    .slice(0, 2)
}

// Lifecycle
onMounted(async () => {
  // Load specialties
  await loadSpecialties()
  
  // Check for specialty in URL
  if (route.query.specialty) {
    selectedSpecialty.value = route.query.specialty as string
  }
  
  await loadDoctors()
})

// Watch for specialty changes
watch(selectedSpecialty, () => {
  loadDoctors()
})
</script>

<template>
  <div class="page-container">
    <!-- Header -->
    <div class="page-header">
      <h1 class="page-title">Find a Doctor</h1>
      <p class="page-subtitle">
        Browse our network of {{ totalElements }} verified healthcare professionals
      </p>
    </div>

    <!-- Filters -->
    <div class="flex flex-col sm:flex-row gap-4 mb-8">
      <div class="flex-1">
        <BaseInput
          v-model="searchQuery"
          type="text"
          placeholder="Search by name..."
        >
          <template #prefix>
            <svg class="w-5 h-5 text-surface-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
            </svg>
          </template>
        </BaseInput>
      </div>
      <div class="w-full sm:w-64">
        <BaseSelect
          :model-value="selectedSpecialty"
          :options="specialtyOptions"
          placeholder="Filter by specialty"
          @update:model-value="handleSpecialtyChange"
        />
      </div>
    </div>

    <!-- Loading State -->
    <div v-if="isLoading" class="flex justify-center py-12">
      <LoadingSpinner size="lg" />
    </div>

    <!-- Empty State -->
    <div v-else-if="filteredDoctors.length === 0" class="empty-state">
      <svg class="empty-state-icon" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" />
      </svg>
      <h3 class="empty-state-title">No doctors found</h3>
      <p class="empty-state-description">
        Try adjusting your search or filter criteria
      </p>
    </div>

    <!-- Doctors Grid -->
    <div v-else class="grid md:grid-cols-2 lg:grid-cols-3 gap-6">
      <RouterLink
        v-for="doctor in filteredDoctors"
        :key="doctor.id"
        :to="{ name: 'doctor-detail', params: { id: doctor.id } }"
      >
        <BaseCard hover padding="none" class="overflow-hidden h-full">
          <div class="p-6">
            <div class="flex items-start gap-4">
              <!-- Avatar -->
              <div class="flex-shrink-0">
                <div v-if="doctor.profileImageUrl" class="w-16 h-16 rounded-xl overflow-hidden">
                  <img
                    :src="doctor.profileImageUrl"
                    :alt="doctor.fullName"
                    class="w-full h-full object-cover"
                  />
                </div>
                <div v-else class="w-16 h-16 bg-primary-100 rounded-xl flex items-center justify-center">
                  <span class="text-xl font-semibold text-primary-700">
                    {{ getInitials(doctor.fullName) }}
                  </span>
                </div>
              </div>

              <!-- Info -->
              <div class="flex-1 min-w-0">
                <h3 class="font-semibold text-surface-900 truncate">
                  Dr. {{ doctor.fullName }}
                </h3>
                <p class="text-sm text-primary-600 font-medium">
                  {{ doctor.specialtyDisplayName }}
                </p>
                <div class="mt-2">
                  <BaseBadge 
                    :variant="doctor.acceptingPatients ? 'success' : 'neutral'"
                    size="sm"
                  >
                    {{ doctor.acceptingPatients ? 'Accepting patients' : 'Not accepting' }}
                  </BaseBadge>
                </div>
              </div>
            </div>

            <!-- Bio preview -->
            <p v-if="doctor.bio" class="mt-4 text-sm text-surface-500 line-clamp-2">
              {{ doctor.bio }}
            </p>
          </div>

          <!-- Footer -->
          <div class="px-6 py-4 bg-surface-50 border-t border-surface-100">
            <span class="text-sm text-primary-600 font-medium">
              View profile →
            </span>
          </div>
        </BaseCard>
      </RouterLink>
    </div>

    <!-- Pagination -->
    <div v-if="totalPages > 1" class="flex justify-center gap-2 mt-8">
      <BaseButton
        variant="ghost"
        size="sm"
        :disabled="currentPage === 0"
        @click="goToPage(currentPage - 1)"
      >
        Previous
      </BaseButton>
      
      <div class="flex items-center gap-1">
        <button
          v-for="page in totalPages"
          :key="page"
          type="button"
          :class="[
            'w-10 h-10 rounded-lg text-sm font-medium transition-colors',
            currentPage === page - 1
              ? 'bg-primary-600 text-white'
              : 'text-surface-600 hover:bg-surface-100'
          ]"
          @click="goToPage(page - 1)"
        >
          {{ page }}
        </button>
      </div>

      <BaseButton
        variant="ghost"
        size="sm"
        :disabled="currentPage >= totalPages - 1"
        @click="goToPage(currentPage + 1)"
      >
        Next
      </BaseButton>
    </div>
  </div>
</template>
