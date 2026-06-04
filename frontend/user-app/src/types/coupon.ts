export interface Coupon {
  id: number
  couponCode: string
  title: string
  description?: string
  type: 'AMOUNT' | 'PERCENT' | 'FREE_SHIP'
  amount?: number
  discount?: number
  minAmount?: number
  status: 'ACTIVE' | 'USED' | 'EXPIRED' | 'DISABLED'
  startTime?: string
  endTime?: string
  user: User
  usedAt?: string
  usedFor?: string
  createdAt: string
  updatedAt: string
}

export interface UseCouponRequest {
  couponCode: string
  usedFor: string
}

export interface CouponStats {
  total: number
  available: number
  used: number
  expired: number
}

export interface User {
  id: number
  username: string
  email: string
}