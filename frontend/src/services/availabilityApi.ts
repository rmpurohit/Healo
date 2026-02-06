/**
 * Availability API Service
 * 
 * Handles doctor availability and calendar-related API calls.
 */

import apiClient, { extractData } from './apiClient'
import type {
  ApiResponse,
  DoctorSchedule,
  CalendarResponse,
  AvailabilitySlot,
  BreakSlot,
  SetScheduleRequest,
  CreateAvailabilityRequest,
  SimplifiedScheduleResponse,
  SetWeeklyScheduleRequest
} from '@/types'

const AVAILABILITY_BASE = '/availability'

/**
 * Get doctor's weekly schedule
 */
export async function getDoctorSchedule(doctorId: string): Promise<DoctorSchedule> {
  const response = await apiClient.get<ApiResponse<DoctorSchedule>>(
    `${AVAILABILITY_BASE}/doctor/${doctorId}`
  )
  return extractData(response)
}

/**
 * Get doctor's calendar with available slots
 */
export async function getDoctorCalendar(
  doctorId: string,
  startDate: string,
  endDate: string
): Promise<CalendarResponse> {
  const response = await apiClient.get<ApiResponse<CalendarResponse>>(
    `${AVAILABILITY_BASE}/doctor/${doctorId}/calendar?startDate=${startDate}&endDate=${endDate}`
  )
  return extractData(response)
}

/**
 * Set complete weekly schedule (replaces existing)
 */
export async function setSchedule(
  userId: string,
  request: SetScheduleRequest
): Promise<DoctorSchedule> {
  const response = await apiClient.put<ApiResponse<DoctorSchedule>>(
    `${AVAILABILITY_BASE}/schedule/${userId}`,
    request
  )
  return extractData(response)
}

/**
 * Add a single availability slot
 */
export async function addAvailabilitySlot(
  userId: string,
  request: CreateAvailabilityRequest
): Promise<AvailabilitySlot> {
  const response = await apiClient.post<ApiResponse<AvailabilitySlot>>(
    `${AVAILABILITY_BASE}/slots/${userId}`,
    request
  )
  return extractData(response)
}

/**
 * Add a break slot
 */
export async function addBreakSlot(
  userId: string,
  request: CreateAvailabilityRequest
): Promise<BreakSlot> {
  const response = await apiClient.post<ApiResponse<BreakSlot>>(
    `${AVAILABILITY_BASE}/breaks/${userId}`,
    request
  )
  return extractData(response)
}

/**
 * Delete an availability slot
 */
export async function deleteAvailabilitySlot(userId: string, slotId: string): Promise<void> {
  await apiClient.delete(`${AVAILABILITY_BASE}/slots/${userId}/${slotId}`)
}

/**
 * Delete a break slot
 */
export async function deleteBreakSlot(userId: string, slotId: string): Promise<void> {
  await apiClient.delete(`${AVAILABILITY_BASE}/breaks/${userId}/${slotId}`)
}

// ==================== Simplified Schedule ====================

/**
 * Get doctor's simplified schedule
 */
export async function getSimplifiedSchedule(doctorId: string): Promise<SimplifiedScheduleResponse> {
  const response = await apiClient.get<ApiResponse<SimplifiedScheduleResponse>>(
    `${AVAILABILITY_BASE}/schedule/simplified/${doctorId}`
  )
  return extractData(response)
}

/**
 * Set simplified weekly schedule (changes effective from tomorrow)
 */
export async function setSimplifiedSchedule(
  userId: string,
  request: SetWeeklyScheduleRequest
): Promise<SimplifiedScheduleResponse> {
  const response = await apiClient.put<ApiResponse<SimplifiedScheduleResponse>>(
    `${AVAILABILITY_BASE}/schedule/simplified/${userId}`,
    request
  )
  return extractData(response)
}
