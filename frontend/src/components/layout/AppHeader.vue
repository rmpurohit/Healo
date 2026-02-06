<!--
  AppHeader Component

  Main application header with navigation and user menu.
-->

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'
import { getDashboardRoute } from '@/router'
import { useClickOutside } from '@/composables'
import BaseButton from '@/components/ui/BaseButton.vue'

const router = useRouter()
const authStore = useAuthStore()

const isMobileMenuOpen = ref(false)
const isUserMenuOpen = ref(false)
const dropdownRef = ref<HTMLElement | null>(null)

const dashboardRoute = computed(() => {
  return authStore.user ? getDashboardRoute(authStore.user.role) : { name: 'home' }
})

const userInitials = computed(() => {
  if (!authStore.user) return ''
  const first = authStore.user.firstName?.[0] || ''
  const last = authStore.user.lastName?.[0] || ''
  return (first + last).toUpperCase()
})

// Close dropdown on click outside
useClickOutside(dropdownRef, () => {
  isUserMenuOpen.value = false
})

// Close dropdown on Escape key
function handleKeydown(event: KeyboardEvent) {
  if (event.key === 'Escape' && isUserMenuOpen.value) {
    isUserMenuOpen.value = false
  }
}

onMounted(() => document.addEventListener('keydown', handleKeydown))
onUnmounted(() => document.removeEventListener('keydown', handleKeydown))

function closeUserMenu(): void {
  isUserMenuOpen.value = false
}

async function handleLogout(): Promise<void> {
  closeUserMenu()
  await authStore.logout()
  router.push({ name: 'home' })
}

function closeMobileMenu(): void {
  isMobileMenuOpen.value = false
}
</script>

<template>
  <header class="sticky top-0 z-40 glass border-b border-surface-200">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
      <div class="flex items-center justify-between h-16">
        <!-- Logo -->
        <RouterLink
          :to="{ name: 'home' }"
          class="flex items-center gap-2"
        >
          <div class="w-9 h-9 bg-gradient-to-br from-primary-500 to-primary-700 rounded-xl flex items-center justify-center shadow-sm">
            <svg class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z" />
            </svg>
          </div>
          <span class="font-display font-bold text-xl text-surface-900">
            Healo
          </span>
        </RouterLink>

        <!-- Desktop Navigation -->
        <nav class="hidden md:flex items-center gap-1">
          <RouterLink
            :to="{ name: 'doctors' }"
            class="px-4 py-2 text-sm font-medium text-surface-600 hover:text-surface-900 hover:bg-surface-100 rounded-lg transition-colors"
          >
            Find Doctors
          </RouterLink>

          <template v-if="authStore.isAuthenticated">
            <RouterLink
              :to="dashboardRoute"
              class="px-4 py-2 text-sm font-medium text-surface-600 hover:text-surface-900 hover:bg-surface-100 rounded-lg transition-colors"
            >
              Dashboard
            </RouterLink>
          </template>
        </nav>

        <!-- Right Side -->
        <div class="flex items-center gap-3">
          <!-- Auth Buttons (Guest) -->
          <template v-if="!authStore.isAuthenticated">
            <RouterLink :to="{ name: 'login' }" class="hidden sm:block">
              <BaseButton variant="ghost" size="sm">Log in</BaseButton>
            </RouterLink>
            <RouterLink :to="{ name: 'register' }">
              <BaseButton variant="primary" size="sm">Get Started</BaseButton>
            </RouterLink>
          </template>

          <!-- User Menu (Authenticated) -->
          <template v-else>
            <div ref="dropdownRef" class="relative">
              <button
                type="button"
                class="flex items-center gap-2 p-1.5 rounded-xl hover:bg-surface-100 transition-colors"
                :aria-expanded="isUserMenuOpen"
                aria-haspopup="true"
                @click="isUserMenuOpen = !isUserMenuOpen"
              >
                <div class="avatar avatar-sm bg-primary-100 text-primary-700">
                  {{ userInitials }}
                </div>
                <svg
                  class="w-4 h-4 text-surface-400 hidden sm:block transition-transform duration-200"
                  :class="{ 'rotate-180': isUserMenuOpen }"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
                </svg>
              </button>

              <!-- Dropdown Menu -->
              <Transition
                enter-active-class="duration-150 ease-out"
                enter-from-class="opacity-0 scale-95"
                enter-to-class="opacity-100 scale-100"
                leave-active-class="duration-100 ease-in"
                leave-from-class="opacity-100 scale-100"
                leave-to-class="opacity-0 scale-95"
              >
                <div
                  v-if="isUserMenuOpen"
                  class="absolute right-0 mt-2 w-60 bg-white rounded-xl shadow-xl ring-1 ring-black/5 py-2 origin-top-right z-50"
                  role="menu"
                  aria-orientation="vertical"
                >
                  <div class="px-4 py-3 border-b border-surface-100">
                    <p class="text-sm font-medium text-surface-900">
                      {{ authStore.userFullName }}
                    </p>
                    <p class="text-xs text-surface-500 truncate">
                      {{ authStore.user?.email }}
                    </p>
                  </div>

                  <div class="py-1">
                    <RouterLink
                      :to="dashboardRoute"
                      class="flex items-center gap-3 px-4 py-2.5 text-sm text-surface-700 hover:bg-surface-50 hover:text-surface-900 transition-colors"
                      role="menuitem"
                      @click="closeUserMenu"
                    >
                      <svg class="w-4 h-4 text-surface-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6" />
                      </svg>
                      Dashboard
                    </RouterLink>

                    <RouterLink
                      v-if="authStore.isDoctor"
                      :to="{ name: 'doctor-profile' }"
                      class="flex items-center gap-3 px-4 py-2.5 text-sm text-surface-700 hover:bg-surface-50 hover:text-surface-900 transition-colors"
                      role="menuitem"
                      @click="closeUserMenu"
                    >
                      <svg class="w-4 h-4 text-surface-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
                      </svg>
                      Profile
                    </RouterLink>

                    <RouterLink
                      v-if="authStore.isPatient"
                      :to="{ name: 'patient-profile' }"
                      class="flex items-center gap-3 px-4 py-2.5 text-sm text-surface-700 hover:bg-surface-50 hover:text-surface-900 transition-colors"
                      role="menuitem"
                      @click="closeUserMenu"
                    >
                      <svg class="w-4 h-4 text-surface-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
                      </svg>
                      Profile
                    </RouterLink>
                  </div>

                  <div class="border-t border-surface-100 pt-1">
                    <button
                      type="button"
                      class="flex items-center gap-3 w-full px-4 py-2.5 text-sm text-red-600 hover:bg-red-50 transition-colors"
                      role="menuitem"
                      @click="handleLogout"
                    >
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" />
                      </svg>
                      Sign out
                    </button>
                  </div>
                </div>
              </Transition>
            </div>
          </template>

          <!-- Mobile Menu Button -->
          <button
            type="button"
            class="md:hidden p-2 text-surface-500 hover:text-surface-900"
            @click="isMobileMenuOpen = !isMobileMenuOpen"
          >
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path
                v-if="!isMobileMenuOpen"
                stroke-linecap="round"
                stroke-linejoin="round"
                stroke-width="2"
                d="M4 6h16M4 12h16M4 18h16"
              />
              <path
                v-else
                stroke-linecap="round"
                stroke-linejoin="round"
                stroke-width="2"
                d="M6 18L18 6M6 6l12 12"
              />
            </svg>
          </button>
        </div>
      </div>
    </div>

    <!-- Mobile Menu -->
    <Transition
      enter-active-class="duration-200 ease-out"
      enter-from-class="opacity-0 -translate-y-2"
      enter-to-class="opacity-100 translate-y-0"
      leave-active-class="duration-150 ease-in"
      leave-from-class="opacity-100 translate-y-0"
      leave-to-class="opacity-0 -translate-y-2"
    >
      <div
        v-if="isMobileMenuOpen"
        class="md:hidden border-t border-surface-200 bg-white"
      >
        <nav class="px-4 py-3 space-y-1">
          <RouterLink
            :to="{ name: 'doctors' }"
            class="block px-3 py-2 text-base font-medium text-surface-700 hover:bg-surface-100 rounded-lg"
            @click="closeMobileMenu"
          >
            Find Doctors
          </RouterLink>

          <template v-if="authStore.isAuthenticated">
            <RouterLink
              :to="dashboardRoute"
              class="block px-3 py-2 text-base font-medium text-surface-700 hover:bg-surface-100 rounded-lg"
              @click="closeMobileMenu"
            >
              Dashboard
            </RouterLink>
          </template>

          <template v-else>
            <RouterLink
              :to="{ name: 'login' }"
              class="block px-3 py-2 text-base font-medium text-surface-700 hover:bg-surface-100 rounded-lg"
              @click="closeMobileMenu"
            >
              Log in
            </RouterLink>
          </template>
        </nav>
      </div>
    </Transition>
  </header>
</template>
