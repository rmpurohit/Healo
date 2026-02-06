/**
 * Doctor API Service
 * 
 * Handles all doctor-related API calls.
 */

import apiClient, { extractData, buildQueryParams } from './apiClient'
import type {
  ApiResponse,
  PageResponse,
  PaginationParams,
  Doctor,
  DoctorProfile,
  UpdateDoctorProfileRequest,
  MedicalSpecialty
} from '@/types'

const DOCTORS_BASE = '/doctors'

/**
 * Get all doctors (paginated)
 */
export async function getDoctors(params?: PaginationParams): Promise<PageResponse<Doctor>> {
  const queryString = params ? `?${buildQueryParams(params)}` : ''
  const response = await apiClient.get<ApiResponse<PageResponse<Doctor>>>(
    `${DOCTORS_BASE}${queryString}`
  )
  return extractData(response)
}

/**
 * Get doctors by specialty (paginated)
 */
export async function getDoctorsBySpecialty(
  specialty: string,
  params?: PaginationParams
): Promise<PageResponse<Doctor>> {
  const queryString = params ? `?${buildQueryParams(params)}` : ''
  const response = await apiClient.get<ApiResponse<PageResponse<Doctor>>>(
    `${DOCTORS_BASE}/specialty/${specialty}${queryString}`
  )
  return extractData(response)
}

/**
 * Search doctors by name and/or specialty
 */
export async function searchDoctors(
  filters: { specialty?: string; search?: string },
  params?: PaginationParams
): Promise<PageResponse<Doctor>> {
  const queryString = buildQueryParams({ ...filters, ...params })
  const response = await apiClient.get<ApiResponse<PageResponse<Doctor>>>(
    `${DOCTORS_BASE}/search?${queryString}`
  )
  return extractData(response)
}

/**
 * Get doctor by ID
 */
export async function getDoctorById(id: string): Promise<Doctor> {
  const response = await apiClient.get<ApiResponse<Doctor>>(`${DOCTORS_BASE}/${id}`)
  return extractData(response)
}

/**
 * Get doctor profile by user ID
 */
export async function getDoctorProfile(userId: string): Promise<DoctorProfile> {
  const response = await apiClient.get<ApiResponse<DoctorProfile>>(
    `${DOCTORS_BASE}/profile/${userId}`
  )
  return extractData(response)
}

/**
 * Update doctor profile
 */
export async function updateDoctorProfile(
  userId: string,
  request: UpdateDoctorProfileRequest
): Promise<DoctorProfile> {
  const response = await apiClient.put<ApiResponse<DoctorProfile>>(
    `${DOCTORS_BASE}/profile/${userId}`,
    request
  )
  return extractData(response)
}

/**
 * Get all medical specialties
 */
export async function getSpecialties(): Promise<MedicalSpecialty[]> {
  const response = await apiClient.get<ApiResponse<MedicalSpecialty[]>>(
    `${DOCTORS_BASE}/specialties`
  )
  return extractData(response)
}
