/**
 * Notification API Service
 * 
 * Handles all notification-related API calls.
 */

import apiClient, { extractData, buildQueryParams } from './apiClient'
import type { ApiResponse, PageResponse, PaginationParams, Notification } from '@/types'

const NOTIFICATIONS_BASE = '/notifications'

/**
 * Get user's notifications
 */
export async function getNotifications(
  userId: string,
  params?: PaginationParams
): Promise<PageResponse<Notification>> {
  const queryString = params ? `?${buildQueryParams(params)}` : ''
  const response = await apiClient.get<ApiResponse<PageResponse<Notification>>>(
    `${NOTIFICATIONS_BASE}/${userId}${queryString}`
  )
  return extractData(response)
}

/**
 * Get user's unread notifications
 */
export async function getUnreadNotifications(
  userId: string,
  params?: PaginationParams
): Promise<PageResponse<Notification>> {
  const queryString = params ? `?${buildQueryParams(params)}` : ''
  const response = await apiClient.get<ApiResponse<PageResponse<Notification>>>(
    `${NOTIFICATIONS_BASE}/${userId}/unread${queryString}`
  )
  return extractData(response)
}

/**
 * Get unread notification count
 */
export async function getUnreadCount(userId: string): Promise<number> {
  const response = await apiClient.get<ApiResponse<{ unreadCount: number }>>(
    `${NOTIFICATIONS_BASE}/${userId}/unread-count`
  )
  return extractData(response).unreadCount
}

/**
 * Mark notification as read
 */
export async function markAsRead(notificationId: string): Promise<void> {
  await apiClient.patch(`${NOTIFICATIONS_BASE}/${notificationId}/read`)
}

/**
 * Mark all notifications as read
 */
export async function markAllAsRead(userId: string): Promise<void> {
  await apiClient.patch(`${NOTIFICATIONS_BASE}/${userId}/read-all`)
}
