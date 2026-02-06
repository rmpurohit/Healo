/**
 * API Services Barrel Export
 * 
 * Centralizes all API service exports for cleaner imports.
 * 
 * Usage:
 *   import { login, getDoctors, createAppointment } from '@/services'
 */

export * from './authApi'
export * from './doctorApi'
export * from './appointmentApi'
export * from './availabilityApi'
export * from './notificationApi'

export { default as apiClient } from './apiClient'
