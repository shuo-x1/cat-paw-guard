<template>
  <view class="order-detail-page">
    <view class="status-bar" :class="'bg-' + order.status">
      <text class="status-emoji">{{ statusEmoji }}</text>
      <text class="status-text">{{ order.statusText }}</text>
    </view>

    <view class="station-card card">
      <text class="station-icon">🏠</text>
      <view class="station-info">
        <text class="station-name">{{ order.stationName }}</text>
        <text class="station-addr">{{ order.stationAddress }}</text>
      </view>
    </view>

    <view class="products-card card">
      <text class="card-title">商品信息</text>
      <view class="product-item" v-for="(prod, idx) in order.products" :key="idx">
        <text class="prod-name">{{ prod.productName }}</text>
        <text class="prod-qty">x{{ prod.quantity }}</text>
        <text class="prod-price">¥{{ prod.unitPrice }}</text>
      </view>
    </view>

    <view class="price-card card">
      <view class="price-row">
        <text class="price-label">商品总额</text>
        <text class="price-value">¥{{ order.totalAmount }}</text>
      </view>
      <view class="price-row" v-if="order.discountAmount > 0">
        <text class="price-label">优惠</text>
        <text class="price-value discount">-¥{{ order.discountAmount }}</text>
      </view>
      <view class="price-row total">
        <text class="price-label">实付金额</text>
        <text class="price-value final">¥{{ order.finalAmount }}</text>
      </view>
    </view>

    <view class="info-card card">
      <text class="card-title">订单信息</text>
      <view class="info-row">
        <text class="info-label">订单号</text>
        <text class="info-value">{{ order.orderNo }}</text>
      </view>
      <view class="info-row">
        <text class="info-label">下单时间</text>
        <text class="info-value">{{ order.createdAt }}</text>
      </view>
      <view class="info-row" v-if="order.paidAt">
        <text class="info-label">支付时间</text>
        <text class="info-value">{{ order.paidAt }}</text>
      </view>
      <view class="info-row" v-if="order.paymentMethod">
        <text class="info-label">支付方式</text>
        <text class="info-value">{{ order.paymentMethod }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { orderApi } from '../../api/index.js'

const order = ref({
  status: 'PENDING',
  statusText: '待付款',
  stationName: '',
  stationAddress: '',
  products: [],
  totalAmount: '0.00',
  discountAmount: '0.00',
  finalAmount: '0.00',
  orderNo: '',
  createdAt: '',
  paidAt: '',
  paymentMethod: ''
})

const statusEmoji = computed(() => {
  const map = { 'PENDING': '⏳', 'PAID': '💳', 'COMPLETED': '✅', 'CANCELLED': '❌', 'REFUNDED': '🔄' }
  return map[order.value.status] || '📋'
})

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const id = currentPage.options?.id || ''
  if (id) loadOrder(id)
})

async function loadOrder(id) {
  try {
    const res = await orderApi.getOrderDetail(id)
    if (res.code === 0) {
      const data = res.data
      const statusMap = { 'PENDING': '待付款', 'PAID': '已付款', 'COMPLETED': '已完成', 'CANCELLED': '已取消', 'REFUNDED': '已退款' }
      order.value = { ...data, statusText: statusMap[data.status] || data.status }
    }
  } catch (e) {
    console.error('加载订单详情失败')
  }
}
</script>

<style lang="scss" scoped>
.order-detail-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.status-bar {
  display: flex;
  align-items: center;
  padding: 40rpx 24rpx;
  color: #fff;
}

.bg-PENDING { background: linear-gradient(135deg, #FF9500, #FF6B35); }
.bg-PAID { background: linear-gradient(135deg, #07c160, #0a9d3e); }
.bg-COMPLETED { background: linear-gradient(135deg, #409EFF, #36A3FF); }
.bg-CANCELLED { background: linear-gradient(135deg, #999, #666); }
.bg-REFUNDED { background: linear-gradient(135deg, #FF6B35, #FF3B30); }

.status-emoji {
  font-size: 48rpx;
  margin-right: 16rpx;
}

.status-text {
  font-size: 34rpx;
  font-weight: 700;
}

.card {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin: 16rpx 24rpx;
}

.station-card {
  display: flex;
  align-items: center;
}

.station-icon {
  font-size: 40rpx;
  margin-right: 16rpx;
}

.station-info {
  flex: 1;
}

.station-name {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  display: block;
}

.station-addr {
  font-size: 26rpx;
  color: #999;
  display: block;
  margin-top: 4rpx;
}

.card-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  display: block;
  margin-bottom: 16rpx;
}

.product-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}

.product-item:last-child {
  border-bottom: none;
}

.prod-name {
  flex: 1;
  font-size: 28rpx;
  color: #333;
}

.prod-qty {
  font-size: 26rpx;
  color: #999;
  margin: 0 16rpx;
}

.prod-price {
  font-size: 28rpx;
  color: #333;
}

.price-row {
  display: flex;
  justify-content: space-between;
  padding: 12rpx 0;
}

.price-row.total {
  border-top: 1rpx solid #f5f5f5;
  margin-top: 8rpx;
  padding-top: 16rpx;
}

.price-label {
  font-size: 28rpx;
  color: #666;
}

.price-value {
  font-size: 28rpx;
  color: #333;
}

.price-value.discount {
  color: #07c160;
}

.price-value.final {
  font-size: 34rpx;
  font-weight: 700;
  color: #FF6B35;
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 8rpx 0;
}

.info-label {
  font-size: 26rpx;
  color: #999;
}

.info-value {
  font-size: 26rpx;
  color: #333;
}
</style>
