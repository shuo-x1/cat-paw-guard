export interface User {
  id: number
  username: string
  email: string
  phone?: string
  realName?: string
  avatar?: string
  status: 'ACTIVE' | 'INACTIVE' | 'SUSPENDED'
  points: number
  couponCount: number
  totalPurchases: number
  totalAmount: number
  createdAt: string
  updatedAt: string
}

export interface RegisterForm {
  username: string
  email: string
  password: string
  confirmPassword: string
  phone?: string
}

export interface LoginForm {
  identifier: string
  password: string
}

export interface UpdateUserForm {
  realName?: string
  phone?: string
  avatar?: string
}

export interface ApiResponse<T = any> {
  success: boolean
  message: string
  data: T
}