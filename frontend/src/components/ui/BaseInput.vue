<!--
  BaseInput Component
  
  A form input component with label, validation, and error states.
  
  Props:
  - modelValue: string | number
  - label: string
  - type: 'text' | 'email' | 'password' | 'number' | 'tel'
  - placeholder: string
  - error: string
  - hint: string
  - disabled: boolean
  - required: boolean
  
  Emits:
  - update:modelValue: v-model binding
  - blur: When input loses focus
-->

<script setup lang="ts">
import { computed, useAttrs } from 'vue'

// ============================================
// Props & Emits
// ============================================

interface Props {
  modelValue?: string | number
  label?: string
  type?: 'text' | 'email' | 'password' | 'number' | 'tel'
  placeholder?: string
  error?: string
  hint?: string
  disabled?: boolean
  required?: boolean
  id?: string
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: '',
  type: 'text',
  placeholder: '',
  disabled: false,
  required: false
})

const emit = defineEmits<{
  'update:modelValue': [value: string | number]
  blur: [event: FocusEvent]
}>()

const attrs = useAttrs()

// ============================================
// Computed
// ============================================

const inputId = computed(() => props.id || `input-${Math.random().toString(36).substr(2, 9)}`)

const inputClasses = computed(() => {
  return props.error ? 'input-error' : 'input'
})

// ============================================
// Methods
// ============================================

function handleInput(event: Event): void {
  const target = event.target as HTMLInputElement
  const value = props.type === 'number' ? Number(target.value) : target.value
  emit('update:modelValue', value)
}

function handleBlur(event: FocusEvent): void {
  emit('blur', event)
}
</script>

<template>
  <div class="space-y-1">
    <!-- Label -->
    <label 
      v-if="label" 
      :for="inputId" 
      class="label"
    >
      {{ label }}
      <span v-if="required" class="text-red-500 ml-0.5">*</span>
    </label>

    <!-- Input -->
    <input
      :id="inputId"
      :type="type"
      :value="modelValue"
      :placeholder="placeholder"
      :disabled="disabled"
      :required="required"
      :class="inputClasses"
      v-bind="attrs"
      @input="handleInput"
      @blur="handleBlur"
    />

    <!-- Hint -->
    <p v-if="hint && !error" class="input-hint">
      {{ hint }}
    </p>

    <!-- Error Message -->
    <p v-if="error" class="input-error-message">
      {{ error }}
    </p>
  </div>
</template>
