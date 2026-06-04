<template>
  <view class="mine-page">
    <!-- 用户信息头部 -->
    <view class="user-header">
      <view class="user-info" v-if="userStore.isLoggedIn" @tap="goProfile">
        <image class="user-avatar" :src="userStore.userAvatar" mode="aspectFill" />
        <view class="user-detail">
          <text class="user-name">{{ userStore.userDisplayName }}</text>
          <text class="user-id">ID: {{ userStore.openid ? userStore.openid.substring(0, 8) + '...' : '未获取' }}</text>
        </view>
      </view>
      <view class="user-info" v-else @tap="doLogin">
        <view class="user-avatar default-avatar">
          <text>🐱</text>
        </view>
        <view class="user-detail">
          <text class="login-text">点击登录</text>
          <text class="login-hint">登录后享受更多服务</text>
        </view>
      </view>
    </view>

    <!-- 统计数据 -->
    <view class="stats-card">
      <view class="stat-item" @tap="goOrders">
        <text class="stat-num">{{ userStore.orderCount }}</text>
        <text class="stat-label">我的订单</text>
      </view>
      <view class="stat-divider"></view>
      <view class="stat-item" @tap="goCoupons">
        <text class="stat-num">{{ userStore.couponCount }}</text>
        <text class="stat-label">优惠券</text>
      </view>
      <view class="stat-divider"></view>
      <view class="stat-item">
        <text class="stat-num">0</text>
        <text class="stat-label">积分</text>
      </view>
    </view>

    <!-- 功能菜单 -->
    <view class="menu-card">
      <view class="menu-item" @tap="goOrders">
        <text class="menu-icon">📋</text>
        <text class="menu-label">我的订单</text>
        <text class="menu-arrow">></text>
      </view>
      <view class="menu-item" @tap="goCoupons">
        <text class="menu-icon">🎫</text>
        <text class="menu-label">我的优惠券</text>
        <text class="menu-arrow">></text>
      </view>
      <view class="menu-item" @tap="goAddress">
        <text class="menu-icon">📍</text>
        <text class="menu-label">附近站点</text>
        <text class="menu-arrow">></text>
      </view>
      <view class="menu-item" @tap="goFeedback">
        <text class="menu-icon">💬</text>
        <text class="menu-label">意见反馈</text>
        <text class="menu-arrow">></text>
      </view>
    </view>

    <view class="menu-card">
      <view class="menu-item" @tap="goAbout">
        <text class="menu-icon">ℹ️</text>
        <text class="menu-label">关于我们</text>
        <text class="menu-arrow">></text>
      </view>
      <view class="menu-item" @tap="goPrivacy">
        <text class="menu-icon">🔒</text>
        <text class="menu-label">隐私政策</text>
        <text class="menu-arrow">></text>
      </view>
      <view class="menu-item" @tap="goTerms">
        <text class="menu-icon">📄</text>
        <text class="menu-label">服务条款</text>
        <text class="menu-arrow">></text>
      </view>
    </view>

    <!-- 退出登录 -->
    <view class="logout-section" v-if="userStore.isLoggedIn">
      <button class="logout-btn" @tap="doLogout">退出登录</button>
    </view>

    <!-- 版本信息 -->
    <view class="version-info">
      <text>美团猫粮站点 v1.0.0</text>
    </view>
  </view>
</template>

<script setup>
import { useUserStore } from '../../stores/user.js'

const userStore = useUserStore()

async function doLogin() {
  const success = await userStore.wxLogin()
  if (success) {
    uni.showToast({ title: '登录成功', icon: 'success' })
  }
}

function doLogout() {
  uni.showModal({
    title: '提示',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        userStore.logout()
        uni.showToast({ title: '已退出', icon: 'success' })
      }
    }
  })
}

function goOrders() {
  uni.switchTab({ url: '/pages/order/index' })
}

function goCoupons() {
  uni.switchTab({ url: '/pages/coupon/index' })
}

function goProfile() {
  uni.navigateTo({ url: '/pages/profile/index' })
}

function goAddress() {
  uni.navigateTo({ url: '/pages/station/list' })
}

function goFeedback() {
  uni.navigateTo({ url: '/pages/feedback/index' })
}

function goAbout() {
  uni.navigateTo({ url: '/pages/about/index' })
}

function goPrivacy() {
  uni.navigateTo({ url: '/pages/privacy/index' })
}

function goTerms() {
  uni.navigateTo({ url: '/pages/terms/index' })
}
</script>

<style lang="scss" scoped>
.mine-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.user-header {
  background: linear-gradient(135deg, #FFD100, #FF9500);
  padding: 60rpx 32rpx 40rpx;
}

.user-info {
  display: flex;
  align-items: center;
}

.user-avatar {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  margin-right: 24rpx;
  border: 4rpx solid rgba(255, 255, 255, 0.5);
}

.default-avatar {
  background: rgba(255, 255, 255, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 56rpx;
}

.user-detail {
  flex: 1;
}

.user-name {
  font-size: 36rpx;
  font-weight: 700;
  color: #333;
  display: block;
}

.user-id {
  font-size: 24rpx;
  color: rgba(0, 0, 0, 0.5);
  display: block;
  margin-top: 4rpx;
}

.login-text {
  font-size: 36rpx;
  font-weight: 700;
  color: #333;
  display: block;
}

.login-hint {
  font-size: 26rpx;
  color: rgba(0, 0, 0, 0.5);
  display: block;
  margin-top: 4rpx;
}

.stats-card {
  display: flex;
  align-items: center;
  background: #fff;
  margin: -20rpx 24rpx 0;
  border-radius: 16rpx;
  padding: 32rpx;
  position: relative;
  z-index: 1;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.05);
}

.stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-num {
  font-size: 40rpx;
  font-weight: 700;
  color: #333;
}

.stat-label {
  font-size: 24rpx;
  color: #999;
  margin-top: 4rpx;
}

.stat-divider {
  width: 1rpx;
  height: 60rpx;
  background: #eee;
}

.menu-card {
  background: #fff;
  border-radius: 16rpx;
  margin: 24rpx 24rpx 0;
  overflow: hidden;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 28rpx 24rpx;
  border-bottom: 1rpx solid #f5f5f5;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-icon {
  font-size: 36rpx;
  margin-right: 20rpx;
}

.menu-label {
  flex: 1;
  font-size: 30rpx;
  color: #333;
}

.menu-arrow {
  font-size: 28rpx;
  color: #ccc;
}

.logout-section {
  margin: 48rpx 24rpx 0;
}

.logout-btn {
  background: #fff;
  color: #ee0a24;
  font-size: 30rpx;
  border-radius: 16rpx;
  border: none;
  padding: 24rpx;
}

.logout-btn::after {
  border: none;
}

.version-info {
  text-align: center;
  padding: 48rpx 0;
  font-size: 24rpx;
  color: #ccc;
}
</style>
