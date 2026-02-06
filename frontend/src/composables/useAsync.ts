/**
 * useAsync Composable
 * 
 * Handles async operations with loading, error, and data states.
 * 
 * Design Pattern:
 * - State machine for async operation states
 * - Automatic error handling
 */

import { ref, type Ref } from 'vue'

// ============================================
// Types
// ============================================

interface UseAsyncState<T> {
  data: Ref<T | null>
  isLoading: Ref<boolean>
  error: Ref<string | null>
  isSuccess: Ref<boolean>
}

interface UseAsyncReturn<T, Args extends unknown[]> extends UseAsyncState<T> {
  execute: (...args: Args) => Promise<T | null>
  reset: () => void
}

// ============================================
// Composable
// ============================================

export function useAsync<T, Args extends unknown[] = []>(
  asyncFn: (...args: Args) => Promise<T>,
  options: {
    immediate?: boolean
    initialArgs?: Args
    onSuccess?: (data: T) => void
    onError?: (error: unknown) => void
  } = {}
): UseAsyncReturn<T, Args> {
  const { immediate = false, initialArgs, onSuccess, onError } = options

  // State
  const data = ref<T | null>(null) as Ref<T | null>
  const isLoading = ref(false)
  const error = ref<string | null>(null)
  const isSuccess = ref(false)

  // Execute function
  async function execute(...args: Args): Promise<T | null> {
    isLoading.value = true
    error.value = null
    isSuccess.value = false

    try {
      const result = await asyncFn(...args)
      data.value = result
      isSuccess.value = true
      onSuccess?.(result)
      return result
    } catch (err: unknown) {
      const errorMessage = (err as { message?: string }).message || 'An error occurred'
      error.value = errorMessage
      onError?.(err)
      return null
    } finally {
      isLoading.value = false
    }
  }

  // Reset state
  function reset(): void {
    data.value = null
    isLoading.value = false
    error.value = null
    isSuccess.value = false
  }

  // Execute immediately if specified
  if (immediate && initialArgs) {
    execute(...initialArgs)
  }

  return {
    data,
    isLoading,
    error,
    isSuccess,
    execute,
    reset
  }
}

// ============================================
// Variants
// ============================================

/**
 * useAsyncList - For paginated data
 */
export function useAsyncList<T>(
  fetchFn: (page: number, size: number) => Promise<{ content: T[]; totalPages: number; totalElements: number }>
) {
  const items = ref<T[]>([]) as Ref<T[]>
  const isLoading = ref(false)
  const error = ref<string | null>(null)
  const currentPage = ref(0)
  const totalPages = ref(0)
  const totalElements = ref(0)
  const hasMore = ref(true)

  async function loadPage(page: number, size: number = 10): Promise<void> {
    isLoading.value = true
    error.value = null

    try {
      const result = await fetchFn(page, size)
      items.value = result.content
      currentPage.value = page
      totalPages.value = result.totalPages
      totalElements.value = result.totalElements
      hasMore.value = page < result.totalPages - 1
    } catch (err: unknown) {
      error.value = (err as { message?: string }).message || 'Failed to load data'
    } finally {
      isLoading.value = false
    }
  }

  async function loadMore(size: number = 10): Promise<void> {
    if (!hasMore.value || isLoading.value) return

    isLoading.value = true
    error.value = null

    try {
      const nextPage = currentPage.value + 1
      const result = await fetchFn(nextPage, size)
      items.value = [...items.value, ...result.content]
      currentPage.value = nextPage
      totalPages.value = result.totalPages
      totalElements.value = result.totalElements
      hasMore.value = nextPage < result.totalPages - 1
    } catch (err: unknown) {
      error.value = (err as { message?: string }).message || 'Failed to load more data'
    } finally {
      isLoading.value = false
    }
  }

  function reset(): void {
    items.value = []
    currentPage.value = 0
    totalPages.value = 0
    totalElements.value = 0
    hasMore.value = true
    error.value = null
  }

  return {
    items,
    isLoading,
    error,
    currentPage,
    totalPages,
    totalElements,
    hasMore,
    loadPage,
    loadMore,
    reset
  }
}
