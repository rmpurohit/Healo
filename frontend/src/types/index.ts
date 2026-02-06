/**
 * Healo Type Definitions
 * 
 * Naming Conventions:
 * - Interfaces: PascalCase with 'I' prefix for contracts, no prefix for models
 * - Types: PascalCase
 * - Enums: PascalCase with singular name
 */

// ============================================
// Enums
// ============================================

export enum UserRole {
  DOCTOR = 'DOCTOR',
  PATIENT = 'PATIENT',
  LABORATORY = 'LABORATORY'
}

export enum AppointmentStatus {
  PENDING = 'PENDING',
  CONFIRMED = 'CONFIRMED',
  CANCELLED = 'CANCELLED',
  COMPLETED = 'COMPLETED',
  NO_SHOW = 'NO_SHOW',
  AUTO_CANCELLED = 'AUTO_CANCELLED'
}

export enum NotificationType {
  APPOINTMENT_REQUEST = 'APPOINTMENT_REQUEST',
  APPOINTMENT_CONFIRMED = 'APPOINTMENT_CONFIRMED',
  APPOINTMENT_CANCELLED = 'APPOINTMENT_CANCELLED',
  APPOINTMENT_AUTO_CANCELLED = 'APPOINTMENT_AUTO_CANCELLED',
  APPOINTMENT_REMINDER = 'APPOINTMENT_REMINDER',
  NEW_LAB_REPORT = 'NEW_LAB_REPORT',
  REPORT_ACCESS_GRANTED = 'REPORT_ACCESS_GRANTED',
  SYSTEM = 'SYSTEM'
}

// ============================================
// Base Types
// ============================================

export interface ApiResponse<T> {
  success: boolean
  message: string
  data: T
  timestamp: string
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  last: boolean
  first: boolean
}

export interface PaginationParams {
  page?: number
  size?: number
  sort?: string
  [key: string]: unknown
}

// ============================================
// Auth Types
// ============================================

export interface UserInfo {
  id: string
  email: string
  role: UserRole
  firstName: string
  lastName: string | null
  verified: boolean
}

export interface AuthResponse {
  accessToken: string
  refreshToken: string
  tokenType: string
  expiresIn: number
  user: UserInfo
}

export interface LoginRequest {
  email: string
  password: string
}

export interface RegisterDoctorRequest {
  email: string
  password: string
  firstName: string
  lastName: string
  specialty: string
  licenseNumber: string
  phone?: string
}

export interface RegisterPatientRequest {
  email: string
  password: string
  firstName: string
  lastName: string
  dateOfBirth?: string
  phone?: string
  address?: string
}

export interface RegisterLaboratoryRequest {
  email: string
  password: string
  name: string
  licenseNumber: string
  phone?: string
  address?: string
}

// ============================================
// Doctor Types
// ============================================

export interface Doctor {
  id: string
  firstName: string
  lastName: string
  fullName: string
  specialty: MedicalSpecialty
  specialtyDisplayName: string
  phone: string | null
  bio: string | null
  profileImageUrl: string | null
  acceptingPatients: boolean
}

export interface DoctorProfile extends Doctor {
  email: string
  licenseNumber: string
}

export interface UpdateDoctorProfileRequest {
  firstName?: string
  lastName?: string
  phone?: string
  bio?: string
  acceptingPatients?: boolean
}

export interface MedicalSpecialty {
  code: string
  displayName: string
  germanName: string
}

// ============================================
// Patient Types
// ============================================

export interface Patient {
  id: string
  firstName: string
  lastName: string
  fullName: string
  dateOfBirth: string | null
  phone: string | null
}

export interface PatientProfile extends Patient {
  email: string
  address: string | null
  insuranceProvider: string | null
  insuranceNumber: string | null
  emergencyContactName: string | null
  emergencyContactPhone: string | null
}

export interface UpdatePatientProfileRequest {
  firstName?: string
  lastName?: string
  dateOfBirth?: string
  phone?: string
  address?: string
  insuranceProvider?: string
  insuranceNumber?: string
  emergencyContactName?: string
  emergencyContactPhone?: string
}

// ============================================
// Laboratory Types
// ============================================

export interface Laboratory {
  id: string
  name: string
  phone: string | null
  address: string | null
  description: string | null
}

export interface LaboratoryProfile extends Laboratory {
  email: string
  licenseNumber: string
  active: boolean
}

// ============================================
// Appointment Types
// ============================================

export interface Appointment {
  id: string
  doctorId: string
  doctorName: string
  doctorSpecialty: string
  patientId: string
  patientName: string
  startTime: string
  endTime: string
  status: AppointmentStatus
  reason: string | null
  notes: string | null
  createdAt: string
  confirmedAt: string | null
}

export interface CreateAppointmentRequest {
  doctorId: string
  startTime: string
  reason?: string
}

export interface CancelAppointmentRequest {
  cancellationReason?: string
}

// ============================================
// Availability Types
// ============================================

export type DayOfWeek = 'MONDAY' | 'TUESDAY' | 'WEDNESDAY' | 'THURSDAY' | 'FRIDAY' | 'SATURDAY' | 'SUNDAY'

export interface AvailabilitySlot {
  id: string
  dayOfWeek: DayOfWeek
  dayName: string
  startTime: string
  endTime: string
}

export interface BreakSlot {
  id: string
  dayOfWeek: DayOfWeek
  dayName: string
  startTime: string
  endTime: string
}

export interface DoctorSchedule {
  doctorId: string
  doctorName: string
  availabilitySlots: AvailabilitySlot[]
  breakSlots: BreakSlot[]
}

export interface TimeSlot {
  startTime: string
  endTime: string
  available: boolean
  existingAppointmentId: string | null
}

export interface DayAvailability {
  date: string
  dayOfWeek: DayOfWeek
  dayName: string
  slots: TimeSlot[]
}

export interface CalendarResponse {
  doctorId: string
  doctorName: string
  startDate: string
  endDate: string
  days: DayAvailability[]
}

export interface CreateAvailabilityRequest {
  dayOfWeek: DayOfWeek
  startTime: string
  endTime: string
}

export interface SetScheduleRequest {
  availabilitySlots: CreateAvailabilityRequest[]
  breakSlots: CreateAvailabilityRequest[]
}

// Simplified Schedule Types
export type WeekdayOfWeek = 'MONDAY' | 'TUESDAY' | 'WEDNESDAY' | 'THURSDAY' | 'FRIDAY'

export interface SetSimplifiedScheduleRequest {
  dayOfWeek: WeekdayOfWeek
  startTime: string
  shiftLengthHours: 8 | 10
}

export interface SetWeeklyScheduleRequest {
  schedules: SetSimplifiedScheduleRequest[]
}

export interface ScheduleEntry {
  id: string
  dayOfWeek: WeekdayOfWeek
  dayName: string
  startTime: string
  endTime: string
  shiftLengthHours: number
  breakStartTime: string
  breakEndTime: string
  breakDurationMinutes: number
  effectiveFrom: string
  active: boolean
}

export interface SimplifiedScheduleResponse {
  doctorId: string
  doctorName: string
  dayOff: DayOfWeek | null
  schedules: ScheduleEntry[]
  effectiveFrom: string | null
}

// ============================================
// Report Types
// ============================================

export interface LabReport {
  id: string
  laboratoryId: string
  laboratoryName: string
  patientId: string
  patientName: string
  reportType: string
  title: string
  description: string | null
  fileName: string
  fileContentType: string
  fileSize: number
  uploadedAt: string
}

export interface UploadReportRequest {
  patientId: string
  reportType: string
  title: string
  description?: string
}

export interface ReportPermission {
  id: string
  reportId: string
  reportTitle: string
  doctorId: string
  doctorName: string
  grantedAt: string
}

export interface LabPatientAccess {
  id: string
  laboratoryId: string
  laboratoryName: string
  patientId: string
  patientName: string
  uploadAllowed: boolean
  grantedAt: string
}

// ============================================
// Notification Types
// ============================================

export interface Notification {
  id: string
  type: NotificationType
  title: string
  message: string
  read: boolean
  actionUrl: string | null
  createdAt: string
}

// ============================================
// UI Types
// ============================================

export interface SelectOption {
  value: string
  label: string
  disabled?: boolean
}

export interface BreadcrumbItem {
  label: string
  to?: string
}

export interface MenuItem {
  label: string
  icon?: string
  to?: string
  action?: () => void
  badge?: string | number
}

export type ToastType = 'success' | 'error' | 'warning' | 'info'

export interface Toast {
  id: string
  type: ToastType
  title: string
  message?: string
  duration?: number
}
