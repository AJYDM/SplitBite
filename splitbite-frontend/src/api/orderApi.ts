import http from './axios'

export interface OrderItem {
  id?: number
  itemName: string
  unitPrice: number
  quantity: number
  itemAmount: number
}

export interface Participant {
  id: number
  name: string
}

export interface Assignment {
  id?: number
  itemId: number
  participantId: number
  assignedQuantity: number
  assignedAmount: number
}

export interface OrderDetail {
  id: number
  storeName: string
  rawImageUrl: string
  ocrText: string
  totalFoodAmount: number
  discountAmount: number
  deliveryFee: number
  packageFee: number
  actualPayAmount: number
  status: string
  createdAt: string
  items: OrderItem[]
  participants: Participant[]
  assignments: Assignment[]
}

export interface BillResult {
  id: number
  participantId: number
  participantName: string
  foodAmount: number
  discountShare: number
  deliveryShare: number
  packageShare: number
  payableAmount: number
  copyText: string
}

export interface AuthResult {
  userId: number
  username: string
  nickname: string
  role: string
  token: string
}

export function login(data: { username: string; password: string }) {
  return http.post<unknown, AuthResult>('/api/auth/login', data)
}

export function register(data: { username: string; password: string; nickname: string }) {
  return http.post<unknown, AuthResult>('/api/auth/register', data)
}

export function listOrders() {
  return http.get<unknown, OrderDetail[]>('/api/orders')
}

export function uploadOrder(file: File) {
  const form = new FormData()
  form.append('file', file)
  return http.post<unknown, OrderDetail>('/api/orders/upload', form)
}

export function getOrder(id: string | number) {
  return http.get<unknown, OrderDetail>(`/api/orders/${id}`)
}

export function updateOrder(id: string | number, data: Partial<OrderDetail>) {
  return http.put<unknown, OrderDetail>(`/api/orders/${id}`, data)
}

export function addParticipant(id: string | number, name: string) {
  return http.post<unknown, Participant>(`/api/orders/${id}/participants`, { name })
}

export function deleteParticipant(id: string | number, participantId: number) {
  return http.delete<unknown, void>(`/api/orders/${id}/participants/${participantId}`)
}

export function saveAssignments(id: string | number, assignments: Assignment[]) {
  return http.post<unknown, Assignment[]>(`/api/orders/${id}/assignments`, { assignments })
}

export function calculateBills(id: string | number) {
  return http.post<unknown, BillResult[]>(`/api/orders/${id}/calculate`)
}

export function getBills(id: string | number) {
  return http.get<unknown, BillResult[]>(`/api/orders/${id}/bills`)
}
