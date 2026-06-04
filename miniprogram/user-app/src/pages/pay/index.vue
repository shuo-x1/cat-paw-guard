<template>
  <view class="pay-page">
    <!-- 订单信息 -->
    <view class="order-info card">
      <view class="info-row">
        <text class="label">站点</text>
        <text class="value">{{ orderData.stationName }}</text>
      </view>
      <view class="info-row" v-for="(prod, idx) in orderData.products" :key="idx">
        <text class="label">{{ prod.productName }}</text>
        <text class="value">x{{ prod.quantity }} ¥{{ (prod.unitPrice * prod.quantity).toFixed(2) }}</text>
      </view>
      <view class="info-row" v-if="orderData.discountAmount > 0">
        <text class="label">优惠</text>
        <text class="value discount">-¥{{ orderData.discountAmount }}</text>
      </view>
    </view>

    <!-- 支付金额 -->
    <view class="amount-card card">
      <text class="amount-label">支付金额</text>
      <text class="amount-value">¥{{ orderData.totalAmount }}</text>
    </view>

    <!-- 支付方式 -->
    <view class="pay-methods card">
      <text class="method-title">支付方式</text>
      <view class="method-item selected">
        <text class="method-icon">💳</text>
        <text class="method-name">微信支付</text>
        <text class="method-check">✓</text>
      </view>
    </view>

    <!-- 确认支付按钮 -->
    <view class="pay-bottom">
      <view class="pay-summary">
        <text class="pay-total-label">合计：</text>
        <text class="pay-total-amount">¥{{ orderData.totalAmount }}</text>
      </view>
      <button class="pay-confirm-btn" @tap="confirmPay" :disabled="paying">
        {{ paying ? '支付中...' : '确认支付' }}
      </button>
    </view>

    <!-- 支付成功弹窗 -->
    <view class="pay-success" v-if="paySuccess">
      <view class="success-content">
        <text class="success-icon">✅</text>
        <text class="success-text">支付成功</text>
        <text class="success-hint">请到站点取粮</text>
        <view class="success-actions">
          <text class="action-link" @tap="goOrders">查看订单</text>
          <text class="action-link primary" @tap="goHome">返回首页</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { orderApi } from '../../api/index.js'

const orderData = ref({
  stationId: '',
  stationName: '',
  products: [],
  couponId: null,
  totalAmount: '0.00',
  discountAmount: 0
})

const paying = ref(false)
const paySuccess = ref(false)
const orderId = ref('')

onMounted(() => {
  // 从页面参数获取订单数据
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const options = currentPage.options || currentPage.$page?.options || {}
  
  if (options.orderId) {
    // 已有订单，直接支付
    orderId.value = options.orderId
    loadOrderDetail(options.orderId)
  } else if (options.data) {
    // 新建订单
    orderData.value = JSON.parse(decodeURIComponent(options.data))
  }
})

async function loadOrderDetail(id) {
  try {
    const res = await orderApi.getOrderDetail(id)
    if (res.code === 0) {
      orderData.value = {
        stationId: res.data.stationId,
        stationName: res.data.stationName,
        products: res.data.products || [],
        totalAmount: res.data.finalAmount,
        discountAmount: res.data.discountAmount || 0
      }
    }
  } catch (e) {
    console.error('加载订单失败')
  }
}

async function confirmPay() {
  if (paying.value) return
  paying.value = true

  try {
    let res
    if (orderId.value) {
      // 支付已有订单
      res = await orderApi.payOrder(orderId.value)
    } else {
      // 创建新订单并支付
      res = await orderApi.createOrder(orderData.value)
    }

    if (res.code === 0) {
      // 微信支付
      if (res.data && res.data.payment) {
        await wx.requestPayment({
          timeStamp: res.data.payment.timeStamp,
          nonceStr: res.data.payment.nonceStr,
          package: res.data.payment.package,
          signType: 'MD5',
          paySign: res.data.payment.paySign
        })
      }
      paySuccess.value = true
    } else {
      uni.showToast({ title: res.message || '支付失败', icon: 'none' })
    }
  } catch (e) {
    if (e.errMsg && e.errMsg.includes('cancel')) {
      uni.showToast({ title: '支付已取消', icon: 'none' })
    } else {
      uni.showToast({ title: '支付失败，请重试', icon: 'none' })
    }
  } finally {
    paying.value = false
  }
}

function goOrders() {
  uni.switchTab({ url: '/pages/order/index' })
}

function goHome() {
  uni.switchTab({ url: '/pages/index/index' })
}
</script>

<style lang="scss" scoped>
.pay-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 24rpx;
  padding-bottom: 180rpx;
}

.card {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 24rpx;
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 12rpx 0;
}

.label {
  font-size: 28rpx;
  color: #666;
}

.value {
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
}

.discount {
  color: #07c160;
}

.amount-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.amount-label {
  font-size: 30rpx;
  color: #333;
  font-weight: 600;
}

.amount-value {
  font-size: 48rpx;
  font-weight: 700;
  color: #FF6B35;
}

.method-title {
  font-size: 30rpx;
  color: #333;
  font-weight: 600;
  display: block;
  margin-bottom: 20rpx;
}

.method-item {
  display: flex;
  align-items: center;
  padding: 20rpx 0;
}

.method-item.selected {
  color: #333;
}

.method-icon {
  font-size: 40rpx;
  margin-right: 16rpx;
}

.method-name {
  flex: 1;
  font-size: 30rpx;
}

.method-check {
  color: #07c160;
  font-size: 32rpx;
  font-weight: 700;
}

.pay-bottom {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  padding: 24rpx;
  padding-bottom: calc(24rpx + env(safe-area-inset-bottom));
  box-shadow: 0 -2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.pay-summary {
  display: flex;
  align-items: baseline;
}

.pay-total-label {
  font-size: 28rpx;
  color: #333;
}

.pay-total-amount {
  font-size: 40rpx;
  font-weight: 700;
  color: #FF6B35;
}

.pay-confirm-btn {
  background: #FFD100;
  color: #333;
  font-weight: 700;
  font-size: 32rpx;
  border-radius: 44rpx;
  padding: 20rpx 56rpx;
  border: none;
}

.pay-confirm-btn::after {
  border: none;
}

.pay-confirm-btn[disabled] {
  background: #ddd;
  color: #999;
}

.pay-success {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}

.success-content {
  background: #fff;
  border-radius: 24rpx;
  padding: 60rpx 48rpx;
  text-align: center;
  width: 560rpx;
}

.success-icon {
  font-size: 80rpx;
  display: block;
  margin-bottom: 24rpx;
}

.success-text {
  font-size: 36rpx;
  font-weight: 700;
  color: #333;
  display: block;
}

.success-hint {
  font-size: 28rpx;
  color: #999;
  display: block;
  margin-top: 12rpx;
}

.success-actions {
  display: flex;
  gap: 24rpx;
  margin-top: 40rpx;
}

.action-link {
  flex: 1;
  text-align: center;
  padding: 20rpx 0;
  border-radius: 44rpx;
  font-size: 28rpx;
  color: #666;
  border: 1rpx solid #ddd;
}

.action-link.primary {
  background: #FFD100;
  color: #333;
  font-weight: 600;
  border: none;
}
</style>
