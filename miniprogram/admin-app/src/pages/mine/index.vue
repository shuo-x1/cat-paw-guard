<template>
  <view class="mine-page">
    <view class="user-header">
      <text class="user-emoji">🛡️</text>
      <text class="user-name">{{ adminInfo.name || '管理员' }}</text>
      <text class="user-role">{{ getRoleText(adminInfo.role) }}</text>
    </view>
    <view class="menu-card card">
      <view class="menu-item" @tap="goUsers"><text class="menu-icon">👥</text><text class="menu-label">用户管理</text><text class="menu-arrow">></text></view>
      <view class="menu-item" @tap="goOrders"><text class="menu-icon">📋</text><text class="menu-label">订单管理</text><text class="menu-arrow">></text></view>
      <view class="menu-item" @tap="goStations"><text class="menu-icon">🏠</text><text class="menu-label">站点管理</text><text class="menu-arrow">></text></view>
      <view class="menu-item" @tap="goCoupons"><text class="menu-icon">🎫</text><text class="menu-label">优惠券管理</text><text class="menu-arrow">></text></view>
    </view>
    <view class="menu-card card">
      <view class="menu-item" @tap="goPrivacy"><text class="menu-icon">🔒</text><text class="menu-label">隐私政策</text><text class="menu-arrow">></text></view>
      <view class="menu-item" @tap="goAbout"><text class="menu-icon">ℹ️</text><text class="menu-label">关于系统</text><text class="menu-arrow">></text></view>
    </view>
    <view class="version"><text>v1.0.0</text></view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
const adminInfo = ref({ name: '管理员', role: 'SUPER_ADMIN' })

function getRoleText(r) { const map = { 'SUPER_ADMIN': '超级管理员', 'SYSTEM_ADMIN': '系统管理员', 'DATA_ADMIN': '数据管理员' }; return map[r] || r }
function goUsers() { uni.navigateTo({ url: '/pages/users/list' }) }
function goOrders() { uni.navigateTo({ url: '/pages/orders/list' }) }
function goStations() { uni.navigateTo({ url: '/pages/stations/list' }) }
function goCoupons() { uni.navigateTo({ url: '/pages/coupons/list' }) }
function goPrivacy() { uni.navigateTo({ url: '/pages/privacy/index' }) }
function goAbout() { uni.navigateTo({ url: '/pages/about/index' }) }

onMounted(async () => {
  try {
    const res = await wx.cloud.callFunction({ name: 'admin', data: { action: 'getAdminInfo' } })
    if (res.result && res.result.code === 0) adminInfo.value = res.result.data
  } catch (e) {}
})
</script>

<style lang="scss" scoped>
.mine-page { min-height: 100vh; background: #f5f5f5; }
.user-header { background: linear-gradient(135deg, #409EFF, #36A3FF); padding: 60rpx 32rpx 40rpx; display: flex; flex-direction: column; align-items: center; }
.user-emoji { font-size: 80rpx; }
.user-name { font-size: 36rpx; font-weight: 700; color: #fff; margin-top: 12rpx; }
.user-role { font-size: 26rpx; color: rgba(255,255,255,0.8); margin-top: 4rpx; }
.card { background: #fff; border-radius: 16rpx; padding: 0; margin: 24rpx; overflow: hidden; }
.menu-item { display: flex; align-items: center; padding: 28rpx 24rpx; border-bottom: 1rpx solid #f5f5f5; }
.menu-item:last-child { border-bottom: none; }
.menu-icon { font-size: 36rpx; margin-right: 20rpx; }
.menu-label { flex: 1; font-size: 30rpx; color: #333; }
.menu-arrow { font-size: 28rpx; color: #ccc; }
.version { text-align: center; padding: 48rpx 0; font-size: 24rpx; color: #ccc; }
</style>
