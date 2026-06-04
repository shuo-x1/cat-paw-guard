<template>
  <view class="orders-page">
    <view class="tabs">
      <text class="tab" :class="{ active: currentTab === 'all' }" @tap="switchTab('all')">全部</text>
      <text class="tab" :class="{ active: currentTab === 'PENDING' }" @tap="switchTab('PENDING')">待付</text>
      <text class="tab" :class="{ active: currentTab === 'PAID' }" @tap="switchTab('PAID')">已付</text>
      <text class="tab" :class="{ active: currentTab === 'COMPLETED' }" @tap="switchTab('COMPLETED')">完成</text>
    </view>
    <scroll-view scroll-y class="order-list" refresher-enabled :refresher-triggered="refreshing" @refresherrefresh="onRefresh">
      <view class="order-card" v-for="order in orders" :key="order._id">
        <view class="order-header">
          <text class="order-no">{{ order.orderNo }}</text>
          <text class="order-status" :class="'s-' + order.status">{{ getStatusText(order.status) }}</text>
        </view>
        <text class="order-station">🏠 {{ order.stationName }}</text>
        <view class="order-products">
          <text class="prod" v-for="(p, i) in order.products" :key="i">{{ p.productName }} x{{ p.quantity }}</text>
        </view>
        <view class="order-footer">
          <text class="order-time">{{ formatDate(order.createdAt) }}</text>
          <text class="order-amount">¥{{ order.finalAmount }}</text>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
const orders = ref([])
const currentTab = ref('all')
const refreshing = ref(false)

async function loadOrders() {
  try {
    const res = await wx.cloud.callFunction({ name: 'admin', data: { action: 'getOrders', status: currentTab.value === 'all' ? '' : currentTab.value } })
    if (res.result && res.result.code === 0) orders.value = res.result.data
  } catch (e) {} finally { refreshing.value = false }
}

function switchTab(tab) { currentTab.value = tab; loadOrders() }
function onRefresh() { refreshing.value = true; loadOrders() }
function getStatusText(s) { const map = { 'PENDING': '待付', 'PAID': '已付', 'COMPLETED': '完成', 'CANCELLED': '取消' }; return map[s] || s }
function formatDate(d) { if (!d) return ''; const date = new Date(d); return `${date.getMonth() + 1}/${date.getDate()} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}` }

onMounted(() => { loadOrders() })
onPullDownRefresh(() => { loadOrders().finally(() => uni.stopPullDownRefresh()) })
</script>

<style lang="scss" scoped>
.orders-page { min-height: 100vh; background: #f5f5f5; }
.tabs { display: flex; background: #fff; padding: 0 12rpx; }
.tab { flex: 1; text-align: center; padding: 24rpx 0; font-size: 28rpx; color: #666; position: relative; }
.tab.active { color: #409EFF; font-weight: 600; }
.tab.active::after { content: ''; position: absolute; bottom: 0; left: 50%; transform: translateX(-50%); width: 48rpx; height: 4rpx; background: #409EFF; border-radius: 2rpx; }
.order-list { height: calc(100vh - 88rpx); padding: 16rpx 24rpx; }
.order-card { background: #fff; border-radius: 12rpx; padding: 20rpx; margin-bottom: 12rpx; }
.order-header { display: flex; justify-content: space-between; margin-bottom: 8rpx; }
.order-no { font-size: 24rpx; color: #999; }
.order-status { font-size: 24rpx; font-weight: 500; }
.s-PENDING { color: #FF9500; } .s-PAID { color: #07c160; } .s-COMPLETED { color: #999; } .s-CANCELLED { color: #999; }
.order-station { font-size: 28rpx; color: #333; display: block; margin-bottom: 8rpx; }
.order-products { display: flex; flex-wrap: wrap; gap: 8rpx; margin-bottom: 8rpx; }
.prod { font-size: 24rpx; color: #666; background: #f5f5f5; padding: 4rpx 12rpx; border-radius: 8rpx; }
.order-footer { display: flex; justify-content: space-between; border-top: 1rpx solid #f5f5f5; padding-top: 12rpx; }
.order-time { font-size: 22rpx; color: #999; }
.order-amount { font-size: 30rpx; font-weight: 700; color: #FF6B35; }
</style>
