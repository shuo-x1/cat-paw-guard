<template>
  <view class="order-page">
    <!-- 订单状态筛选 -->
    <view class="tabs">
      <view 
        class="tab-item" 
        v-for="tab in tabs" 
        :key="tab.value"
        :class="{ active: currentTab === tab.value }"
        @tap="switchTab(tab.value)"
      >
        <text class="tab-text">{{ tab.label }}</text>
        <view class="tab-badge" v-if="tab.count > 0">
          <text class="badge-text">{{ tab.count }}</text>
        </view>
      </view>
    </view>

    <!-- 订单列表 -->
    <scroll-view 
      scroll-y 
      class="order-list" 
      @scrolltolower="loadMore"
      refresher-enabled
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
    >
      <view class="empty-state" v-if="orders.length === 0 && !loading">
        <text class="empty-emoji">📋</text>
        <text class="empty-text">暂无订单</text>
        <text class="empty-hint" @tap="goScan">去扫码购粮</text>
      </view>

      <view class="order-card" v-for="order in orders" :key="order._id" @tap="goDetail(order._id)">
        <view class="order-header">
          <text class="order-no">订单号: {{ order.orderNo }}</text>
          <text class="order-status" :class="'status-' + order.status">{{ order.statusText }}</text>
        </view>
        <view class="order-station">
          <text class="station-icon">🏠</text>
          <text class="station-name">{{ order.stationName }}</text>
        </view>
        <view class="order-products">
          <view class="order-product" v-for="(prod, idx) in order.products" :key="idx">
            <text class="prod-name">{{ prod.productName }}</text>
            <text class="prod-qty">x{{ prod.quantity }}</text>
            <text class="prod-price">¥{{ (prod.unitPrice * prod.quantity).toFixed(2) }}</text>
          </view>
        </view>
        <view class="order-footer">
          <text class="order-time">{{ order.createdAt }}</text>
          <view class="order-amount-row">
            <text class="order-discount" v-if="order.discountAmount > 0">优惠 ¥{{ order.discountAmount }}</text>
            <text class="order-amount">实付 ¥{{ order.finalAmount }}</text>
          </view>
        </view>
        <view class="order-actions" v-if="order.status === 'PENDING'">
          <text class="action-btn cancel" @tap.stop="cancelOrder(order._id)">取消</text>
          <text class="action-btn pay" @tap.stop="payOrder(order)">去支付</text>
        </view>
      </view>

      <view class="loading-more" v-if="loading">
        <text>加载中...</text>
      </view>
      <view class="no-more" v-if="noMore && orders.length > 0">
        <text>没有更多了</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { orderApi } from '../../api/index.js'

const tabs = ref([
  { label: '全部', value: 'all', count: 0 },
  { label: '待付款', value: 'PENDING', count: 0 },
  { label: '已付款', value: 'PAID', count: 0 },
  { label: '已完成', value: 'COMPLETED', count: 0 }
])

const currentTab = ref('all')
const orders = ref([])
const loading = ref(false)
const refreshing = ref(false)
const noMore = ref(false)
const page = ref(1)

async function loadOrders(reset = false) {
  if (loading.value) return
  if (reset) {
    page.value = 1
    noMore.value = false
  }
  loading.value = true
  try {
    const status = currentTab.value === 'all' ? '' : currentTab.value
    const res = await orderApi.getOrderList(status, page.value)
    if (res.code === 0) {
      const newOrders = res.data.list.map(order => ({
        ...order,
        statusText: getStatusText(order.status)
      }))
      if (reset) {
        orders.value = newOrders
      } else {
        orders.value = [...orders.value, ...newOrders]
      }
      noMore.value = newOrders.length < 10
    }
  } catch (e) {
    console.error('加载订单失败:', e)
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

function getStatusText(status) {
  const map = {
    'PENDING': '待付款',
    'PAID': '已付款',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消',
    'REFUNDED': '已退款'
  }
  return map[status] || status
}

function switchTab(value) {
  currentTab.value = value
  loadOrders(true)
}

function loadMore() {
  if (!noMore.value && !loading.value) {
    page.value++
    loadOrders()
  }
}

function onRefresh() {
  refreshing.value = true
  loadOrders(true)
}

function goDetail(id) {
  uni.navigateTo({ url: `/pages/order/detail?id=${id}` })
}

function goScan() {
  uni.switchTab({ url: '/pages/scan/index' })
}

async function cancelOrder(orderId) {
  const res = await uni.showModal({
    title: '确认取消',
    content: '确定要取消这个订单吗？'
  })
  if (res.confirm) {
    const result = await orderApi.cancelOrder(orderId)
    if (result.code === 0) {
      uni.showToast({ title: '已取消', icon: 'success' })
      loadOrders(true)
    }
  }
}

function payOrder(order) {
  uni.navigateTo({ url: `/pages/pay/index?orderId=${order._id}` })
}

onMounted(() => {
  loadOrders(true)
})

// 下拉刷新
onPullDownRefresh(() => {
  loadOrders(true).finally(() => {
    uni.stopPullDownRefresh()
  })
})
</script>

<style lang="scss" scoped>
.order-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.tabs {
  display: flex;
  background: #fff;
  padding: 0 12rpx;
  border-bottom: 1rpx solid #eee;
}

.tab-item {
  position: relative;
  padding: 24rpx 20rpx;
  font-size: 28rpx;
  color: #666;
}

.tab-item.active {
  color: #333;
  font-weight: 600;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 48rpx;
  height: 4rpx;
  background: #FFD100;
  border-radius: 2rpx;
}

.tab-badge {
  position: absolute;
  top: 12rpx;
  right: 0;
  min-width: 32rpx;
  height: 32rpx;
  background: #ee0a24;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.badge-text {
  font-size: 20rpx;
  color: #fff;
  padding: 0 8rpx;
}

.order-list {
  height: calc(100vh - 88rpx);
  padding: 16rpx 24rpx;
}

.order-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}

.order-no {
  font-size: 24rpx;
  color: #999;
}

.order-status {
  font-size: 26rpx;
  font-weight: 600;
}

.status-PENDING { color: #FF9500; }
.status-PAID { color: #07c160; }
.status-COMPLETED { color: #999; }
.status-CANCELLED { color: #999; }
.status-REFUNDED { color: #FF6B35; }

.order-station {
  display: flex;
  align-items: center;
  gap: 8rpx;
  margin-bottom: 16rpx;
}

.station-icon {
  font-size: 28rpx;
}

.station-name {
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
}

.order-products {
  border-top: 1rpx solid #f5f5f5;
  padding-top: 16rpx;
}

.order-product {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8rpx 0;
}

.prod-name {
  font-size: 28rpx;
  color: #333;
  flex: 1;
}

.prod-qty {
  font-size: 26rpx;
  color: #999;
  margin: 0 16rpx;
}

.prod-price {
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid #f5f5f5;
}

.order-time {
  font-size: 24rpx;
  color: #999;
}

.order-amount-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.order-discount {
  font-size: 24rpx;
  color: #07c160;
}

.order-amount {
  font-size: 32rpx;
  font-weight: 700;
  color: #FF6B35;
}

.order-actions {
  display: flex;
  justify-content: flex-end;
  gap: 16rpx;
  margin-top: 16rpx;
}

.action-btn {
  font-size: 26rpx;
  padding: 12rpx 28rpx;
  border-radius: 28rpx;
}

.action-btn.cancel {
  color: #999;
  border: 1rpx solid #ddd;
}

.action-btn.pay {
  background: #FFD100;
  color: #333;
  font-weight: 600;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 200rpx;
}

.empty-emoji {
  font-size: 80rpx;
  margin-bottom: 24rpx;
}

.empty-text {
  font-size: 30rpx;
  color: #999;
  margin-bottom: 24rpx;
}

.empty-hint {
  font-size: 28rpx;
  color: #FFD100;
  font-weight: 600;
}

.loading-more, .no-more {
  text-align: center;
  padding: 24rpx;
  font-size: 24rpx;
  color: #999;
}
</style>
