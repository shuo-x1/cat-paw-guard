<template>
  <view class="mine-page">
    <view class="user-header">
      <view class="avatar-circle">{{ userStore.userInfo?.nickName?.[0] || '?' }}</view>
      <view class="user-info"><text class="user-name">{{ userStore.userInfo?.nickName || '未登录' }}</text><text class="user-role">普通用户</text></view>
      <view class="points-badge"><text class="points-num">{{ userStore.charityPoints }}</text><text class="points-label">公益积分</text></view>
    </view>
    <view class="menu-list">
      <view class="menu-item" @click="goOrder"><text class="menu-icon">📋</text><text class="menu-text">我的订单</text><text class="menu-arrow">›</text></view>
      <view class="menu-item" @click="goCoupon"><text class="menu-icon">🎫</text><text class="menu-text">优惠券·公益积分</text><text class="menu-arrow">›</text></view>
      <view class="menu-item" @click="goStation"><text class="menu-icon">📍</text><text class="menu-text">附近站点</text><text class="menu-arrow">›</text></view>
      <view class="menu-item" @click="goCatRegister"><text class="menu-icon">🐱</text><text class="menu-text">猫咪信息登记</text><text class="menu-arrow">›</text></view>
      <view class="menu-item" @click="goDonate"><text class="menu-icon">💝</text><text class="menu-text">公益募捐</text><text class="menu-arrow">›</text></view>
      <view class="menu-item" @click="goAbout"><text class="menu-icon">ℹ️</text><text class="menu-text">关于猫爪守护</text><text class="menu-arrow">›</text></view>
      <view class="menu-item" @click="goPrivacy"><text class="menu-icon">🔒</text><text class="menu-text">隐私政策</text><text class="menu-arrow">›</text></view>
    </view>
    <button class="logout-btn" @click="handleLogout">切换身份 / 退出登录</button>
  </view>
</template>

<script setup>
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/user.js'
const userStore = useUserStore()

onShow(() => {
  if (!userStore.isLoggedIn) {
    uni.switchTab({ url: '/pages/user/home' })
    return
  }
})

const goOrder = () => uni.switchTab({ url: '/pages/user/order' })
const goCoupon = () => uni.switchTab({ url: '/pages/user/coupon' })
const goStation = () => uni.navigateTo({ url: '/pages/user/station' })
const goCatRegister = () => uni.navigateTo({ url: '/pages/user/cat-register' })
const goDonate = () => uni.navigateTo({ url: '/pages/user/donate' })
const goAbout = () => uni.navigateTo({ url: '/pages/about/index' })
const goPrivacy = () => uni.navigateTo({ url: '/pages/privacy/index' })
const handleLogout = () => {
  uni.showModal({ title: '提示', content: '确定要退出登录吗？', success: (res) => { if (res.confirm) { userStore.logout(); uni.reLaunch({ url: '/pages/user/home' }) } } })
}
</script>

<style scoped>
.mine-page { padding: 32rpx; }
.user-header { display: flex; align-items: center; gap: 24rpx; background: white; border-radius: 20rpx; padding: 32rpx; margin-bottom: 24rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.avatar-circle { width: 96rpx; height: 96rpx; border-radius: 50%; background: #FFD100; display: flex; align-items: center; justify-content: center; font-size: 40rpx; font-weight: bold; color: #333; }
.user-info { flex: 1; }
.user-name { font-size: 32rpx; font-weight: bold; color: #333; display: block; }
.user-role { font-size: 24rpx; color: #999; }
.points-badge { text-align: center; }
.points-num { font-size: 36rpx; font-weight: bold; color: #FF6B00; display: block; }
.points-label { font-size: 20rpx; color: #999; }
.menu-list { background: white; border-radius: 20rpx; overflow: hidden; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); margin-bottom: 32rpx; }
.menu-item { display: flex; align-items: center; gap: 20rpx; padding: 28rpx 32rpx; border-bottom: 1rpx solid #F5F5F5; }
.menu-item:last-child { border-bottom: none; }
.menu-icon { font-size: 36rpx; }
.menu-text { flex: 1; font-size: 28rpx; color: #333; }
.menu-arrow { font-size: 32rpx; color: #CCC; }
.logout-btn { width: 100%; height: 88rpx; background: white; color: #FF4D4F; font-size: 30rpx; border-radius: 20rpx; border: 2rpx solid #FF4D4F; }
</style>
