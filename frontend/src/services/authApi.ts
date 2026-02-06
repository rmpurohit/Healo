/**
 * Auth API Service
 * 
 * Handles all authentication-related API calls.
 * 
 * Naming Convention:
 * - Functions: verb + noun (e.g., loginUser, registerDoctor)
 * - No redundant 'Service' suffix in function names
 */

import apiClient, { extractData } from './apiClient'
import type {
  ApiResponse,
  AuthResponse,
  LoginRequest,
  RegisterDoctorRequest,
  RegisterPatientRequest,
  RegisterLaboratoryRequest
} from '@/types'

const AUTH_BASE = '/auth'

/**
 * Login with email and password
 */
export async function login(request: LoginRequest): Promise<AuthResponse> {
  const response = await apiClient.post<ApiResponse<AuthResponse>>(
    `${AUTH_BASE}/login`,
    request
  )
  return extractData(response)
}

/**
 * Register a new doctor account
 */
export async function registerDoctor(request: RegisterDoctorRequest): Promise<AuthResponse> {
  const response = await apiClient.post<ApiResponse<AuthResponse>>(
    `${AUTH_BASE}/register/doctor`,
    request
  )
  return extractData(response)
}

/**
 * Register a new patient account
 */
export async function registerPatient(request: RegisterPatientRequest): Promise<AuthResponse> {
  const response = await apiClient.post<ApiResponse<AuthResponse>>(
    `${AUTH_BASE}/register/patient`,
    request
  )
  return extractData(response)
}

/**
 * Register a new laboratory account
 */
export async function registerLaboratory(request: RegisterLaboratoryRequest): Promise<AuthResponse> {
  const response = await apiClient.post<ApiResponse<AuthResponse>>(
    `${AUTH_BASE}/register/laboratory`,
    request
  )
  return extractData(response)
}

/**
 * Refresh access token using refresh token
 */
export async function refreshToken(refreshToken: string): Promise<AuthResponse> {
  const response = await apiClient.post<ApiResponse<AuthResponse>>(
    `${AUTH_BASE}/refresh`,
    { refreshToken }
  )
  return extractData(response)
}

/**
 * Logout and revoke refresh token
 */
export async function logout(refreshToken: string): Promise<void> {
  await apiClient.post(`${AUTH_BASE}/logout`, { refreshToken })
}

/**
 * Request password reset email
 */
export async function requestPasswordReset(email: string): Promise<void> {
  await apiClient.post(`${AUTH_BASE}/password-reset/request`, { email })
}

/**
 * Confirm password reset with token
 */
export async function confirmPasswordReset(token: string, newPassword: string): Promise<void> {
  await apiClient.post(`${AUTH_BASE}/password-reset/confirm`, { token, newPassword })
}
