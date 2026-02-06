<!--
  BaseModal Component
  
  A modal/dialog component with overlay.
  
  Props:
  - modelValue: boolean (v-model for open/close)
  - title: string
  - size: 'sm' | 'md' | 'lg' | 'xl'
  - closable: boolean
  
  Emits:
  - update:modelValue: v-model binding
  - close: When modal is closed
-->

<script setup lang="ts">
import { computed, watch, onMounted, onUnmounted } from 'vue'

interface Props {
  modelValue: boolean
  title?: string
  size?: 'sm' | 'md' | 'lg' | 'xl'
  closable?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  size: 'md',
  closable: true
})

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  close: []
}>()

// ============================================
// Computed
// ============================================

const modalSizeClasses = computed(() => {
  const sizes = {
    sm: 'max-w-sm',
    md: 'max-w-md',
    lg: 'max-w-lg',
    xl: 'max-w-xl'
  }
  return sizes[props.size]
})

// ============================================
// Methods
// ============================================

function closeModal(): void {
  if (props.closable) {
    emit('update:modelValue', false)
    emit('close')
  }
}

function handleEscape(event: KeyboardEvent): void {
  if (event.key === 'Escape' && props.modelValue) {
    closeModal()
  }
}

function handleBackdropClick(event: MouseEvent): void {
  if (event.target === event.currentTarget) {
    closeModal()
  }
}

// ============================================
// Lifecycle
// ============================================

watch(() => props.modelValue, (isOpen) => {
  if (isOpen) {
    document.body.style.overflow = 'hidden'
  } else {
    document.body.style.overflow = ''
  }
})

onMounted(() => {
  document.addEventListener('keydown', handleEscape)
})

onUnmounted(() => {
  document.removeEventListener('keydown', handleEscape)
  document.body.style.overflow = ''
})
</script>

<template>
  <Teleport to="body">
    <Transition
      enter-active-class="duration-200 ease-out"
      enter-from-class="opacity-0"
      enter-to-class="opacity-100"
      leave-active-class="duration-150 ease-in"
      leave-from-class="opacity-100"
      leave-to-class="opacity-0"
    >
      <div
        v-if="modelValue"
        class="fixed inset-0 z-50 flex items-center justify-center p-4"
        @click="handleBackdropClick"
      >
        <!-- Backdrop -->
        <div class="absolute inset-0 bg-surface-900/50 backdrop-blur-sm" />

        <!-- Modal Content -->
        <Transition
          enter-active-class="duration-200 ease-out"
          enter-from-class="opacity-0 scale-95"
          enter-to-class="opacity-100 scale-100"
          leave-active-class="duration-150 ease-in"
          leave-from-class="opacity-100 scale-100"
          leave-to-class="opacity-0 scale-95"
        >
          <div
            v-if="modelValue"
            :class="[
              'relative w-full bg-white rounded-2xl shadow-xl',
              modalSizeClasses
            ]"
          >
            <!-- Header -->
            <div v-if="title || closable" class="flex items-center justify-between p-6 border-b border-surface-100">
              <h3 v-if="title" class="text-lg font-semibold text-surface-900">
                {{ title }}
              </h3>
              <button
                v-if="closable"
                type="button"
                class="p-2 -m-2 text-surface-400 hover:text-surface-600 transition-colors"
                @click="closeModal"
              >
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                </svg>
              </button>
            </div>

            <!-- Body -->
            <div class="p-6">
              <slot />
            </div>

            <!-- Footer -->
            <div v-if="$slots.footer" class="px-6 py-4 bg-surface-50 rounded-b-2xl border-t border-surface-100">
              <slot name="footer" />
            </div>
          </div>
        </Transition>
      </div>
    </Transition>
  </Teleport>
</template>
