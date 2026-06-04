export interface PurchaseOrder {
  id: number
  orderNo: string
  user: User
  productId: string
  productName: string
  productType: string
  quantity: number
  unitPrice: number
  totalAmount: number
  discountAmount: number
  finalAmount: number
  status: 'PENDING' | 'PAID' | 'COMPLETED' | 'CANCELLED' | 'REFUNDED'
  paymentMethod?: 'WECHAT' | 'ALIPAY' | 'CREDIT_CARD'
  paymentNo?: string
  paidAt?: string
  stationId: string
  stationName: string
  stationAddress: string
  qrCode: string
  createdAt: string
  updatedAt: string
}

export interface CreateOrderRequest {
  userId: number
  productId: string
  productName: string
  productType: string
  quantity: number
  unitPrice: number
  stationId: string
  stationName: string
  stationAddress: string
  qrCode: string
  couponCode?: string
}

export interface PayOrderRequest {
  orderNo: string
  paymentMethod: string
  paymentNo: string
}

export interface OrderStats {
  total: number
  pending: number
  paid: number
  completed: number
  cancelled: number
}

export interface User {
  id: number
  username: string
  email: string
  phone?: string
  realName?: string
  avatar?: string
}