<template>
  <view class="admin-page">
    <!-- 数据概览 -->
    <view class="overview-card">
      <text class="overview-title">数据概览</text>
      <view class="overview-grid">
        <view class="overview-item">
          <text class="overview-num">{{ overview.totalUsers }}</text>
          <text class="overview-label">注册用户</text>
        </view>
        <view class="overview-item">
          <text class="overview-num">{{ overview.totalOrders }}</text>
          <text class="overview-label">总订单</text>
        </view>
        <view class="overview-item">
          <text class="overview-num">¥{{ overview.totalRevenue }}</text>
          <text class="overview-label">总收入</text>
        </view>
        <view class="overview-item">
          <text class="overview-num">{{ overview.totalStations }}</text>
          <text class="overview-label">站点数</text>
        </view>
      </view>
    </view>

    <!-- 今日数据 -->
    <view class="today-card card">
      <text class="card-title">今日数据</text>
      <view class="today-grid">
        <view class="today-item">
          <text class="today-num">{{ today.newUsers }}</text>
          <text class="today-label">新增用户</text>
        </view>
        <view class="today-item">
          <text class="today-num">{{ today.newOrders }}</text>
          <text class="today-label">新增订单</text>
        </view>
        <view class="today-item">
          <text class="today-num">¥{{ today.revenue }}</text>
          <text class="today-label">今日收入</text>
        </view>
      </view>
    </view>

    <!-- 管理菜单 -->
    <view class="menu-card card">
      <text class="card-title">功能管理</text>
      <view class="menu-grid">
        <view class="menu-item" @tap="goUsers">
          <text class="menu-icon">👥</text>
          <text class="menu-label">用户管理</text>
        </view>
        <view class="menu-item" @tap="goOrders">
          <text class="menu-icon">📋</text>
          <text class="menu-label">订单管理</text>
        </view>
        <view class="menu-item" @tap="goStations">
          <text class="menu-icon">🏠</text>
          <text class="menu-label">站点管理</text>
        </view>
        <view class="menu-item" @tap="goCoupons">
          <text class="menu-icon">🎫</text>
          <text class="menu-label">优惠券</text>
        </view>
        <view class="menu-item" @tap="goStatistics">
          <text class="menu-icon">📊</text>
          <text class="menu-label">数据统计</text>
        </view>
        <view class="menu-item" @tap="goSettings">
          <text class="menu-icon">⚙️</text>
          <text class="menu-label">系统设置</text>
        </view>
      </view>
    </view>

    <!-- 最近订单 -->
    <view class="recent-card card">
      <view class="card-header">
        <text class="card-title">最近订单</text>
        <text class="card-more" @tap="goOrders">查看全部 ></text>
      </view>
      <view class="order-item" v-for="order in recentOrders" :key="order._id">
        <view class="order-left">
          <text class="order-no">{{ order.orderNo }}</text>
          <text class="order-user">{{ order.userName || '用户' }}</text>
        </view>
        <view class="order-right">
          <text class="order-amount">¥{{ order.finalAmount }}</text>
          <text class="order-status" :class="'s-' + order.status">{{ getStatusText(order.status) }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const overview = ref({ totalUsers: 0, totalOrders: 0, totalRevenue: '0', totalStations: 0 })
const today = ref({ newUsers: 0, newOrders: 0, revenue: '0' })
const recentOrders = ref([])

async function loadData() {
  try {
    const res = await wx.cloud.callFunction({ name: 'admin', data: { action: 'getDashboard' } })
    if (res.result && res.result.code === 0) {
      overview.value = res.result.data.overview
      today.value = res.result.data.today
      recentOrders.value = res.result.data.recentOrders || []
    }
  } catch (e) { console.log('加载失败') }
}

function getStatusText(s) {
  const map = { 'PENDING': '待付', 'PAID': '已付', 'COMPLETED': '完成', 'CANCELLED': '取消' }
  return map[s] || s
}

function goUsers() { uni.navigateTo({ url: '/pages/users/list' }) }
function goOrders() { uni.navigateTo({ url: '/pages/orders/list' }) }
function goStations() { uni.navigateTo({ url: '/pages/stations/list' }) }
function goCoupons() { uni.navigateTo({ url: '/pages/coupons/list' }) }
function goStatistics() { uni.switchTab({ url: '/pages/statistics/index' }) }
function goSettings() { uni.switchTab({ url: '/pages/mine/index' }) }

onMounted(() => { loadData() })
onPullDownRefresh(() => { loadData().finally(() => uni.stopPullDownRefresh()) })
</script>

<style lang="scss" scoped>
.admin-page { min-height: 100vh; background: #f5f5f5; }

.overview-card {
  background: linear-gradient(135deg, #409EFF, #36A3FF);
  padding: 32rpx 24rpx;
  color: #fff;
}
.overview-title { font-size: 32rpx; font-weight: 700; display: block; margin-bottom: 24rpx; }
.overview-grid { display: flex; justify-content: space-around; }
.overview-item { text-align: center; }
.overview-num { font-size: 40rpx; font-weight: 700; display: block; }
.overview-label { font-size: 24rpx; opacity: 0.8; display: block; margin-top: 4rpx; }

.card { background: #fff; border-radius: 16rpx; padding: 24rpx; margin: 16rpx 24rpx; }
.card-title { font-size: 30rpx; font-weight: 600; color: #333; display: block; margin-bottom: 16rpx; }
.card-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16rpx; }
.card-more { font-size: 24rpx; color: #409EFF; }

.today-grid { display: flex; justify-content: space-around; }
.today-item { text-align: center; }
.today-num { font-size: 36rpx; font-weight: 700; color: #409EFF; display: block; }
.today-label { font-size: 24rpx; color: #999; display: block; margin-top: 4rpx; }

.menu-grid { display: flex; flex-wrap: wrap; }
.menu-item { width: 33.33%; display: flex; flex-direction: column; align-items: center; padding: 20rpx 0; }
.menu-icon { font-size: 48rpx; margin-bottom: 8rpx; }
.menu-label { font-size: 24rpx; color: #666; }

.order-item { display: flex; justify-content: space-between; align-items: center; padding: 16rpx 0; border-bottom: 1rpx solid #f5f5f5; }
.order-item:last-child { border-bottom: none; }
.order-left { flex: 1; }
.order-no { font-size: 26rpx; color: #333; display: block; }
.order-user { font-size: 22rpx; color: #999; display: block; margin-top: 4rpx; }
.order-right { text-align: right; }
.order-amount { font-size: 28rpx; font-weight: 600; color: #FF6B35; display: block; }
.order-status { font-size: 22rpx; display: block; margin-top: 4rpx; }
.s-PENDING { color: #FF9500; }
.s-PAID { color: #07c160; }
.s-COMPLETED { color: #999; }
.s-CANCELLED { color: #999; }
</style>
