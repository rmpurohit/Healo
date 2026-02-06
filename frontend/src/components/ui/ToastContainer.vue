<!--
  ToastContainer Component
  
  Renders toast notifications from the toast store.
-->

<script setup lang="ts">
import { useToastStore } from '@/stores/toastStore'
import type { ToastType } from '@/types'

const toastStore = useToastStore()

function getIconPath(type: ToastType): string {
  switch (type) {
    case 'success':
      return 'M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z'
    case 'error':
      return 'M10 14l2-2m0 0l2-2m-2 2l-2-2m2 2l2 2m7-2a9 9 0 11-18 0 9 9 0 0118 0z'
    case 'warning':
      return 'M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z'
    case 'info':
      return 'M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z'
  }
}

function getToastClasses(type: ToastType): string {
  const base = 'flex items-start gap-3 p-4 rounded-xl shadow-lg border'
  switch (type) {
    case 'success':
      return `${base} bg-green-50 border-green-200 text-green-800`
    case 'error':
      return `${base} bg-red-50 border-red-200 text-red-800`
    case 'warning':
      return `${base} bg-amber-50 border-amber-200 text-amber-800`
    case 'info':
      return `${base} bg-blue-50 border-blue-200 text-blue-800`
  }
}

function getIconClasses(type: ToastType): string {
  switch (type) {
    case 'success': return 'text-green-500'
    case 'error': return 'text-red-500'
    case 'warning': return 'text-amber-500'
    case 'info': return 'text-blue-500'
  }
}
</script>

<template>
  <Teleport to="body">
    <div class="fixed top-4 right-4 z-50 space-y-3 max-w-sm w-full">
      <TransitionGroup
        enter-active-class="duration-300 ease-out"
        enter-from-class="opacity-0 translate-x-4"
        enter-to-class="opacity-100 translate-x-0"
        leave-active-class="duration-200 ease-in"
        leave-from-class="opacity-100 translate-x-0"
        leave-to-class="opacity-0 translate-x-4"
      >
        <div
          v-for="toast in toastStore.toasts"
          :key="toast.id"
          :class="getToastClasses(toast.type)"
        >
          <!-- Icon -->
          <svg 
            :class="['w-5 h-5 flex-shrink-0 mt-0.5', getIconClasses(toast.type)]" 
            fill="none" 
            stroke="currentColor" 
            viewBox="0 0 24 24"
          >
            <path 
              stroke-linecap="round" 
              stroke-linejoin="round" 
              stroke-width="2" 
              :d="getIconPath(toast.type)" 
            />
          </svg>

          <!-- Content -->
          <div class="flex-1 min-w-0">
            <p class="font-medium">{{ toast.title }}</p>
            <p v-if="toast.message" class="text-sm opacity-80 mt-0.5">
              {{ toast.message }}
            </p>
          </div>

          <!-- Close Button -->
          <button
            type="button"
            class="flex-shrink-0 p-1 -m-1 opacity-60 hover:opacity-100 transition-opacity"
            @click="toastStore.removeToast(toast.id)"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>
      </TransitionGroup>
    </div>
  </Teleport>
</template>
