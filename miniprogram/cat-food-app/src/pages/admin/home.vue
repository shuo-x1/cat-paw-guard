<template>
  <view class="admin-home">
    <view class="header-card">
      <view class="header-info"><text class="header-name">猫爪守护·管理后台</text><text class="header-desc">{{ userStore.userInfo?.nickName || '管理员' }}，您好</text></view>
      <view class="header-icon">⚙️</view>
    </view>
    <view class="stat-cards">
      <view class="stat-card"><text class="stat-num">{{ stats.totalUsers }}</text><text class="stat-label">用户总数</text></view>
      <view class="stat-card"><text class="stat-num">{{ stats.totalOrders }}</text><text class="stat-label">订单总数</text></view>
      <view class="stat-card"><text class="stat-num">¥{{ stats.totalDonation }}</text><text class="stat-label">募捐总额</text></view>
      <view class="stat-card"><text class="stat-num">{{ stats.totalStations }}</text><text class="stat-label">站点数</text></view>
    </view>
    <view class="func-grid">
      <view class="func-item" @click="goPage('/pages/admin/users')"><view class="func-icon" style="background:#E3F2FD">👥</view><text class="func-text">用户管理</text></view>
      <view class="func-item" @click="goPage('/pages/admin/orders')"><view class="func-icon" style="background:#FFF8E1">📋</view><text class="func-text">订单管理</text></view>
      <view class="func-item" @click="goPage('/pages/admin/stations')"><view class="func-icon" style="background:#E8F5E9">📍</view><text class="func-text">站点管理</text></view>
      <view class="func-item" @click="goPage('/pages/admin/coupons')"><view class="func-icon" style="background:#FCE4EC">🎫</view><text class="func-text">优惠券管理</text></view>
      <view class="func-item" @click="goPage('/pages/admin/funds')"><view class="func-icon" style="background:#FFF3E0">💰</view><text class="func-text">资金透明</text></view>
      <view class="func-item" @click="goPage('/pages/admin/rider-tasks')"><view class="func-icon" style="background:#F3E5F5">🏍️</view><text class="func-text">骑手任务</text></view>
      <view class="func-item" @click="goPage('/pages/admin/ai-monitor')"><view class="func-icon" style="background:#E0F7FA">🤖</view><text class="func-text">AI监控</text></view>
      <view class="func-item" @click="goPage('/pages/admin/statistics')"><view class="func-icon" style="background:#E8EAF6">📊</view><text class="func-text">数据统计</text></view>
    </view>
    <button class="logout-btn" @click="handleLogout">切换身份</button>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user.js'
import { getStatistics } from '@/api/index.js'
const userStore = useUserStore()
const stats = ref({ totalUsers: 0, totalOrders: 0, totalRevenue: 0, totalDonation: 0, totalStations: 0 })
onMounted(async () => { stats.value = await getStatistics() })
const goPage = (url) => uni.navigateTo({ url })
const handleLogout = () => { uni.showModal({ title: '提示', content: '确定退出管理端？', success: (res) => { if (res.confirm) { userStore.logout(); uni.reLaunch({ url: '/pages/role-select/index' }) } } }) }
</script>

<style scoped>
.admin-home { padding: 32rpx; }
.header-card { display: flex; justify-content: space-between; align-items: center; background: linear-gradient(135deg, #409EFF, #66B1FF); border-radius: 24rpx; padding: 40rpx; margin-bottom: 24rpx; }
.header-name { font-size: 36rpx; font-weight: bold; color: white; display: block; }
.header-desc { font-size: 26rpx; color: rgba(255,255,255,0.8); margin-top: 8rpx; display: block; }
.header-icon { font-size: 80rpx; }
.stat-cards { display: flex; flex-wrap: wrap; gap: 16rpx; margin-bottom: 24rpx; }
.stat-card { width: calc(50% - 8rpx); background: white; border-radius: 20rpx; padding: 24rpx; text-align: center; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.stat-num { font-size: 32rpx; font-weight: bold; color: #409EFF; display: block; }
.stat-label { font-size: 22rpx; color: #999; }
.func-grid { display: flex; flex-wrap: wrap; gap: 16rpx; margin-bottom: 40rpx; }
.func-item { width: calc(25% - 12rpx); background: white; border-radius: 20rpx; padding: 24rpx 0; display: flex; flex-direction: column; align-items: center; gap: 10rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.func-icon { width: 64rpx; height: 64rpx; border-radius: 16rpx; display: flex; align-items: center; justify-content: center; font-size: 32rpx; }
.func-text { font-size: 22rpx; color: #333; }
.logout-btn { width: 100%; height: 88rpx; background: white; color: #FF4D4F; font-size: 30rpx; border-radius: 20rpx; border: 2rpx solid #FF4D4F; }
</style>
