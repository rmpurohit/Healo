/**
 * useForm Composable
 *
 * Reusable form handling with validation and submission.
 *
 * Design Pattern:
 * - Composition Pattern for reusable form logic
 * - Generic type support for type-safe forms
 *
 * Naming:
 * - Composables: use{Feature}
 * - Return values: descriptive nouns/verbs
 */

import { ref, reactive, computed, type Ref } from 'vue'

// ============================================
// Types
// ============================================

type ValidationRule<T> = (value: T) => string | true
type ValidationRules<T> = Partial<Record<keyof T, ValidationRule<T[keyof T]>[]>>

interface UseFormOptions<T extends Record<string, unknown>> {
  initialValues: T
  validationRules?: ValidationRules<T>
  onSubmit: (values: T) => Promise<void>
}

interface UseFormReturn<T extends Record<string, unknown>> {
  values: T
  errors: Record<string, string | undefined>
  touched: Record<string, boolean | undefined>
  isSubmitting: Ref<boolean>
  isValid: Ref<boolean>
  isDirty: Ref<boolean>
  handleSubmit: () => Promise<void>
  handleBlur: (field: keyof T) => void
  setFieldValue: <K extends keyof T>(field: K, value: T[K]) => void
  setFieldError: (field: keyof T, error: string) => void
  resetForm: () => void
  validateField: (field: keyof T) => boolean
  validateAll: () => boolean
}

// ============================================
// Composable
// ============================================

export function useForm<T extends Record<string, unknown>>(
  options: UseFormOptions<T>
): UseFormReturn<T> {
  const { initialValues, validationRules = {} as ValidationRules<T>, onSubmit } = options

  // State
  const values = reactive<T>({ ...initialValues }) as T
  const errors = reactive<Record<string, string | undefined>>({})
  const touched = reactive<Record<string, boolean | undefined>>({})
  const isSubmitting = ref(false)

  // Computed
  const isValid = computed(() => {
    return Object.keys(errors).every(key => !errors[key])
  })

  const isDirty = computed(() => {
    return Object.keys(values).some(key => {
      const k = key as keyof T
      return values[k] !== initialValues[k]
    })
  })

  // Methods
  function validateField(field: keyof T): boolean {
    const rules = validationRules[field]
    if (!rules) return true

    for (const rule of rules) {
      const result = rule(values[field])
      if (result !== true) {
        errors[field as string] = result
        return false
      }
    }

    delete errors[field as string]
    return true
  }

  function validateAll(): boolean {
    let valid = true

    for (const field of Object.keys(validationRules) as (keyof T)[]) {
      if (!validateField(field)) {
        valid = false
      }
    }

    return valid
  }

  function handleBlur(field: keyof T): void {
    touched[field as string] = true
    validateField(field)
  }

  function setFieldValue<K extends keyof T>(field: K, value: T[K]): void {
    values[field] = value
    if (touched[field as string]) {
      validateField(field)
    }
  }

  function setFieldError(field: keyof T, error: string): void {
    errors[field as string] = error
  }

  async function handleSubmit(): Promise<void> {
    // Mark all fields as touched
    for (const field of Object.keys(values) as (keyof T)[]) {
      touched[field as string] = true
    }

    // Validate all fields
    if (!validateAll()) {
      return
    }

    isSubmitting.value = true

    try {
      await onSubmit({ ...values })
    } finally {
      isSubmitting.value = false
    }
  }

  function resetForm(): void {
    Object.assign(values, initialValues)
    Object.keys(errors).forEach(key => delete errors[key])
    Object.keys(touched).forEach(key => delete touched[key])
  }

  return {
    values,
    errors,
    touched,
    isSubmitting,
    isValid,
    isDirty,
    handleSubmit,
    handleBlur,
    setFieldValue,
    setFieldError,
    resetForm,
    validateField,
    validateAll
  }
}

// ============================================
// Validation Helpers
// ============================================

export const validators = {
  required: (message = 'This field is required') =>
    (value: unknown): string | true => {
      if (value === null || value === undefined || value === '') {
        return message
      }
      return true
    },

  email: (message = 'Please enter a valid email') =>
    (value: unknown): string | true => {
      if (!value) return true
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
      return emailRegex.test(String(value)) || message
    },

  minLength: (min: number, message?: string) =>
    (value: unknown): string | true => {
      if (!value) return true
      const length = String(value).length
      return length >= min || message || `Must be at least ${min} characters`
    },

  maxLength: (max: number, message?: string) =>
    (value: unknown): string | true => {
      if (!value) return true
      const length = String(value).length
      return length <= max || message || `Must be no more than ${max} characters`
    },

  pattern: (regex: RegExp, message: string) =>
    (value: unknown): string | true => {
      if (!value) return true
      return regex.test(String(value)) || message
    },

  match: (fieldName: string, getValue: () => unknown, message?: string) =>
    (value: unknown): string | true => {
      return value === getValue() || message || `Must match ${fieldName}`
    }
}
