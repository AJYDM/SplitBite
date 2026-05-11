import http from './axios'
import type { OrderDetail } from './orderApi'

export interface AdminDashboard {
  userCount: number
  enabledUserCount: number
  orderCount: number
  ocrSuccessCount: number
  ocrFailedCount: number
  billCount: number
  actualPayTotal: number
}

export interface AdminUser {
  id: number
  username: string
  nickname: string
  role: 'USER' | 'ADMIN'
  enabled: boolean
  createdAt: string
}

export interface AdminOrder {
  id: number
  userId: number
  username: string
  nickname: string
  storeName: string
  totalFoodAmount: number
  discountAmount: number
  deliveryFee: number
  packageFee: number
  actualPayAmount: number
  status: string
  createdAt: string
}

export interface AdminOcrTask {
  id: number
  orderId: number
  storeName: string
  taskStatus: string
  errorMessage: string
  createdAt: string
  updatedAt: string
}

export function getAdminDashboard() {
  return http.get<unknown, AdminDashboard>('/api/admin/dashboard')
}

export function listAdminUsers(params: { keyword?: string; role?: string; enabled?: boolean | '' }) {
  return http.get<unknown, AdminUser[]>('/api/admin/users', { params })
}

export function updateAdminUserRole(id: number, role: string) {
  return http.put<unknown, AdminUser>(`/api/admin/users/${id}/role`, { role })
}

export function updateAdminUserEnabled(id: number, enabled: boolean) {
  return http.put<unknown, AdminUser>(`/api/admin/users/${id}/enabled`, { enabled })
}

export function listAdminOrders(params: { keyword?: string; status?: string; userId?: number | '' }) {
  return http.get<unknown, AdminOrder[]>('/api/admin/orders', { params })
}

export function getAdminOrder(id: number) {
  return http.get<unknown, OrderDetail>(`/api/admin/orders/${id}`)
}

export function listAdminOcrTasks(params: { status?: string; orderId?: number | '' }) {
  return http.get<unknown, AdminOcrTask[]>('/api/admin/ocr-tasks', { params })
}
