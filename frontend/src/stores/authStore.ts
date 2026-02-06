/**
 * Auth Store
 * 
 * Manages authentication state and user session.
 * 
 * Design Pattern: 
 * - State Management via Pinia Composition API
 * - Single Source of Truth for auth state
 * 
 * Naming:
 * - State: nouns (user, accessToken)
 * - Getters: is/has prefixed booleans or computed nouns
 * - Actions: verbs (login, logout, refreshAccessToken)
 */

import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { UserInfo, AuthResponse, LoginRequest, RegisterDoctorRequest, RegisterPatientRequest } from '@/types'
import { UserRole } from '@/types'
import * as authApi from '@/services/authApi'

// ============================================
// Storage Keys
// ============================================

const STORAGE_KEYS = {
  ACCESS_TOKEN: 'healo_access_token',
  REFRESH_TOKEN: 'healo_refresh_token',
  USER: 'healo_user'
} as const

// ============================================
// Store Definition
// ============================================

export const useAuthStore = defineStore('auth', () => {
  // ==================== State ====================
  
  const user = ref<UserInfo | null>(loadUserFromStorage())
  const accessToken = ref<string | null>(localStorage.getItem(STORAGE_KEYS.ACCESS_TOKEN))
  const refreshToken = ref<string | null>(localStorage.getItem(STORAGE_KEYS.REFRESH_TOKEN))
  const isLoading = ref(false)
  const error = ref<string | null>(null)

  // ==================== Getters ====================
  
  const isAuthenticated = computed(() => !!accessToken.value && !!user.value)
  const isDoctor = computed(() => user.value?.role === UserRole.DOCTOR)
  const isPatient = computed(() => user.value?.role === UserRole.PATIENT)
  const isLaboratory = computed(() => user.value?.role === UserRole.LABORATORY)
  const userId = computed(() => user.value?.id ?? null)
  const userFullName = computed(() => {
    if (!user.value) return ''
    return user.value.lastName 
      ? `${user.value.firstName} ${user.value.lastName}`
      : user.value.firstName
  })

  // ==================== Actions ====================

  /**
   * Login with email and password
   */
  async function login(request: LoginRequest): Promise<void> {
    isLoading.value = true
    error.value = null

    try {
      const response = await authApi.login(request)
      setAuthData(response)
    } catch (err: unknown) {
      error.value = (err as { message?: string }).message || 'Login failed'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  /**
   * Register a new doctor
   */
  async function registerDoctor(request: RegisterDoctorRequest): Promise<void> {
    isLoading.value = true
    error.value = null

    try {
      const response = await authApi.registerDoctor(request)
      setAuthData(response)
    } catch (err: unknown) {
      error.value = (err as { message?: string }).message || 'Registration failed'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  /**
   * Register a new patient
   */
  async function registerPatient(request: RegisterPatientRequest): Promise<void> {
    isLoading.value = true
    error.value = null

    try {
      const response = await authApi.registerPatient(request)
      setAuthData(response)
    } catch (err: unknown) {
      error.value = (err as { message?: string }).message || 'Registration failed'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  /**
   * Refresh the access token
   */
  async function refreshAccessToken(): Promise<string> {
    if (!refreshToken.value) {
      throw new Error('No refresh token available')
    }

    try {
      const response = await authApi.refreshToken(refreshToken.value)
      setAuthData(response)
      return response.accessToken
    } catch (err) {
      logout()
      throw err
    }
  }

  /**
   * Logout and clear session
   */
  async function logout(): Promise<void> {
    if (refreshToken.value) {
      try {
        await authApi.logout(refreshToken.value)
      } catch {
        // Ignore logout API errors
      }
    }

    clearAuthData()
  }

  /**
   * Initialize auth state from storage
   */
  function initializeAuth(): void {
    const storedToken = localStorage.getItem(STORAGE_KEYS.ACCESS_TOKEN)
    const storedRefresh = localStorage.getItem(STORAGE_KEYS.REFRESH_TOKEN)
    const storedUser = loadUserFromStorage()

    if (storedToken && storedRefresh && storedUser) {
      accessToken.value = storedToken
      refreshToken.value = storedRefresh
      user.value = storedUser
    } else {
      clearAuthData()
    }
  }

  // ==================== Private Helpers ====================

  function setAuthData(response: AuthResponse): void {
    accessToken.value = response.accessToken
    refreshToken.value = response.refreshToken
    user.value = response.user

    localStorage.setItem(STORAGE_KEYS.ACCESS_TOKEN, response.accessToken)
    localStorage.setItem(STORAGE_KEYS.REFRESH_TOKEN, response.refreshToken)
    localStorage.setItem(STORAGE_KEYS.USER, JSON.stringify(response.user))
  }

  function clearAuthData(): void {
    accessToken.value = null
    refreshToken.value = null
    user.value = null

    localStorage.removeItem(STORAGE_KEYS.ACCESS_TOKEN)
    localStorage.removeItem(STORAGE_KEYS.REFRESH_TOKEN)
    localStorage.removeItem(STORAGE_KEYS.USER)
  }

  function loadUserFromStorage(): UserInfo | null {
    const storedUser = localStorage.getItem(STORAGE_KEYS.USER)
    if (storedUser) {
      try {
        return JSON.parse(storedUser) as UserInfo
      } catch {
        return null
      }
    }
    return null
  }

  // ==================== Return ====================

  return {
    // State
    user,
    accessToken,
    refreshToken,
    isLoading,
    error,
    
    // Getters
    isAuthenticated,
    isDoctor,
    isPatient,
    isLaboratory,
    userId,
    userFullName,
    
    // Actions
    login,
    registerDoctor,
    registerPatient,
    refreshAccessToken,
    logout,
    initializeAuth
  }
})
