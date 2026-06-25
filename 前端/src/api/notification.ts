import request from '@/utils/request'
import type { Result } from '@/types'

export interface Notification {
  id: number
  userId: number
  title: string
  content: string
  bizType: string
  bizId: number
  readFlag: number
  createdAt: string
  readAt: string
}

// 获取通知列表
export function getNotifications(params: { page: number; size: number; readFlag?: number }) {
  return request.get<Result<{ records: Notification[]; total: number }>>('/notifications', { params })
}

// 获取未读数量
export function getUnreadCount() {
  return request.get<Result<number>>('/notifications/unread-count')
}

// 标记单条已读
export function markAsRead(id: number) {
  return request.post<Result<void>>(`/notifications/${id}/read`)
}

// 全部标记已读
export function markAllAsRead() {
  return request.post<Result<void>>('/notifications/read-all')
}
