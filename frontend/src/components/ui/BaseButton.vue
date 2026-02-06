<!--
  BaseButton Component
  
  A versatile button component with multiple variants.
  
  Props:
  - variant: 'primary' | 'secondary' | 'accent' | 'ghost' | 'danger'
  - size: 'sm' | 'md' | 'lg'
  - loading: boolean
  - disabled: boolean
  - type: 'button' | 'submit' | 'reset'
  
  Emits:
  - click: When button is clicked (not when disabled/loading)
-->

<script setup lang="ts">
import { computed } from 'vue'

// ============================================
// Props & Emits
// ============================================

interface Props {
  variant?: 'primary' | 'secondary' | 'accent' | 'ghost' | 'danger'
  size?: 'sm' | 'md' | 'lg'
  loading?: boolean
  disabled?: boolean
  type?: 'button' | 'submit' | 'reset'
  fullWidth?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  variant: 'primary',
  size: 'md',
  loading: false,
  disabled: false,
  type: 'button',
  fullWidth: false
})

const emit = defineEmits<{
  click: [event: MouseEvent]
}>()

// ============================================
// Computed
// ============================================

const buttonClasses = computed(() => {
  const base = 'btn'
  const variantClass = `btn-${props.variant}`
  const sizeClass = props.size === 'sm' ? 'btn-sm' : props.size === 'lg' ? 'btn-lg' : ''
  const widthClass = props.fullWidth ? 'w-full' : ''
  
  return [base, variantClass, sizeClass, widthClass].filter(Boolean).join(' ')
})

const isDisabled = computed(() => props.disabled || props.loading)

// ============================================
// Methods
// ============================================

function handleClick(event: MouseEvent): void {
  if (!isDisabled.value) {
    emit('click', event)
  }
}
</script>

<template>
  <button
    :type="type"
    :class="buttonClasses"
    :disabled="isDisabled"
    @click="handleClick"
  >
    <!-- Loading Spinner -->
    <span v-if="loading" class="spinner spinner-sm" />
    
    <!-- Button Content -->
    <slot />
  </button>
</template>
