/**
 * Toast Store
 * 
 * Manages toast notifications for user feedback.
 * 
 * Design Pattern: 
 * - Queue-based notification management
 * - Auto-dismiss with configurable duration
 */

import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Toast, ToastType } from '@/types'

// ============================================
// Configuration
// ============================================

const DEFAULT_DURATION = 5000 // 5 seconds

// ============================================
// Store Definition
// ============================================

export const useToastStore = defineStore('toast', () => {
  // ==================== State ====================
  
  const toasts = ref<Toast[]>([])

  // ==================== Actions ====================

  /**
   * Show a toast notification
   */
  function showToast(
    type: ToastType,
    title: string,
    message?: string,
    duration: number = DEFAULT_DURATION
  ): string {
    const id = generateId()
    
    const toast: Toast = {
      id,
      type,
      title,
      message,
      duration
    }

    toasts.value.push(toast)

    // Auto-remove after duration
    if (duration > 0) {
      setTimeout(() => {
        removeToast(id)
      }, duration)
    }

    return id
  }

  /**
   * Show success toast
   */
  function success(title: string, message?: string): string {
    return showToast('success', title, message)
  }

  /**
   * Show error toast
   */
  function error(title: string, message?: string): string {
    return showToast('error', title, message, 7000) // Longer duration for errors
  }

  /**
   * Show warning toast
   */
  function warning(title: string, message?: string): string {
    return showToast('warning', title, message)
  }

  /**
   * Show info toast
   */
  function info(title: string, message?: string): string {
    return showToast('info', title, message)
  }

  /**
   * Remove a toast by ID
   */
  function removeToast(id: string): void {
    const index = toasts.value.findIndex(t => t.id === id)
    if (index !== -1) {
      toasts.value.splice(index, 1)
    }
  }

  /**
   * Clear all toasts
   */
  function clearAll(): void {
    toasts.value = []
  }

  // ==================== Helpers ====================

  function generateId(): string {
    return `toast-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`
  }

  // ==================== Return ====================

  return {
    toasts,
    showToast,
    success,
    error,
    warning,
    info,
    removeToast,
    clearAll
  }
})
