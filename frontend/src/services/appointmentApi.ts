/**
 * Appointment API Service
 * 
 * Handles all appointment-related API calls.
 */

import apiClient, { extractData, buildQueryParams } from './apiClient'
import type {
  ApiResponse,
  PageResponse,
  PaginationParams,
  Appointment,
  AppointmentStatus,
  CreateAppointmentRequest,
  CancelAppointmentRequest
} from '@/types'

const APPOINTMENTS_BASE = '/appointments'

/**
 * Create a new appointment request
 */
export async function createAppointment(
  patientUserId: string,
  request: CreateAppointmentRequest
): Promise<Appointment> {
  const response = await apiClient.post<ApiResponse<Appointment>>(
    `${APPOINTMENTS_BASE}/${patientUserId}`,
    request
  )
  return extractData(response)
}

/**
 * Get appointment by ID
 */
export async function getAppointmentById(appointmentId: string): Promise<Appointment> {
  const response = await apiClient.get<ApiResponse<Appointment>>(
    `${APPOINTMENTS_BASE}/${appointmentId}`
  )
  return extractData(response)
}

/**
 * Confirm appointment (doctor only)
 */
export async function confirmAppointment(
  appointmentId: string,
  doctorUserId: string
): Promise<Appointment> {
  const response = await apiClient.patch<ApiResponse<Appointment>>(
    `${APPOINTMENTS_BASE}/${appointmentId}/confirm/${doctorUserId}`
  )
  return extractData(response)
}

/**
 * Cancel appointment
 */
export async function cancelAppointment(
  appointmentId: string,
  userId: string,
  request?: CancelAppointmentRequest
): Promise<Appointment> {
  const response = await apiClient.patch<ApiResponse<Appointment>>(
    `${APPOINTMENTS_BASE}/${appointmentId}/cancel/${userId}`,
    request || {}
  )
  return extractData(response)
}

/**
 * Complete appointment (doctor only)
 */
export async function completeAppointment(
  appointmentId: string,
  doctorUserId: string,
  notes?: string
): Promise<Appointment> {
  const response = await apiClient.patch<ApiResponse<Appointment>>(
    `${APPOINTMENTS_BASE}/${appointmentId}/complete/${doctorUserId}`,
    notes ? { notes } : {}
  )
  return extractData(response)
}

/**
 * Get doctor's appointments
 */
export async function getDoctorAppointments(
  doctorUserId: string,
  status?: AppointmentStatus,
  params?: PaginationParams
): Promise<PageResponse<Appointment>> {
  const queryString = buildQueryParams({ status, ...params })
  const response = await apiClient.get<ApiResponse<PageResponse<Appointment>>>(
    `${APPOINTMENTS_BASE}/doctor/${doctorUserId}?${queryString}`
  )
  return extractData(response)
}

/**
 * Get doctor's upcoming appointments
 */
export async function getDoctorUpcomingAppointments(
  doctorUserId: string,
  params?: PaginationParams
): Promise<PageResponse<Appointment>> {
  const queryString = params ? `?${buildQueryParams(params)}` : ''
  const response = await apiClient.get<ApiResponse<PageResponse<Appointment>>>(
    `${APPOINTMENTS_BASE}/doctor/${doctorUserId}/upcoming${queryString}`
  )
  return extractData(response)
}

/**
 * Get patient's appointments
 */
export async function getPatientAppointments(
  patientUserId: string,
  status?: AppointmentStatus,
  params?: PaginationParams
): Promise<PageResponse<Appointment>> {
  const queryString = buildQueryParams({ status, ...params })
  const response = await apiClient.get<ApiResponse<PageResponse<Appointment>>>(
    `${APPOINTMENTS_BASE}/patient/${patientUserId}?${queryString}`
  )
  return extractData(response)
}

/**
 * Get patient's upcoming appointments
 */
export async function getPatientUpcomingAppointments(
  patientUserId: string,
  params?: PaginationParams
): Promise<PageResponse<Appointment>> {
  const queryString = params ? `?${buildQueryParams(params)}` : ''
  const response = await apiClient.get<ApiResponse<PageResponse<Appointment>>>(
    `${APPOINTMENTS_BASE}/patient/${patientUserId}/upcoming${queryString}`
  )
  return extractData(response)
}
