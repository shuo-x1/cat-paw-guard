<template>
  <view class="hospital-home">
    <view class="header-card">
      <view class="header-info"><text class="header-name">医护工作台</text><text class="header-desc">{{ userStore.userInfo?.nickName || '医护人员' }}，您好</text></view>
      <view class="header-icon">👨‍⚕️</view>
    </view>
    <view class="quick-stats">
      <view class="stat-item"><text class="stat-num">12</text><text class="stat-label">今日取粮</text></view>
      <view class="stat-item"><text class="stat-num">5</text><text class="stat-label">绝育记录</text></view>
      <view class="stat-item"><text class="stat-num">3</text><text class="stat-label">待审核</text></view>
      <view class="stat-item"><text class="stat-num">2</text><text class="stat-label">AI提醒</text></view>
    </view>
    <view class="func-grid">
      <view class="func-item" @click="goPage('/pages/hospital/cat-box')"><view class="func-icon" style="background:#FFF8E1">📦</view><text class="func-text">猫箱管理</text></view>
      <view class="func-item" @click="goPage('/pages/hospital/sterilization-list')"><view class="func-icon" style="background:#E8F5E9">✂️</view><text class="func-text">绝育记录</text></view>
      <view class="func-item" @click="goPage('/pages/hospital/hospital-consult')"><view class="func-icon" style="background:#E3F2FD">🏥</view><text class="func-text">在线咨询</text></view>
      <view class="func-item" @click="goPage('/pages/hospital/cat-info')"><view class="func-icon" style="background:#FCE4EC">🐱</view><text class="func-text">猫咪信息</text></view>
      <view class="func-item" @click="goPage('/pages/hospital/ai-alert')"><view class="func-icon" style="background:#FFF3E0">🤖</view><text class="func-text">AI识别</text></view>
    </view>
    <button class="logout-btn" @click="handleLogout">切换身份</button>
  </view>
</template>

<script setup>
import { useUserStore } from '@/stores/user.js'
const userStore = useUserStore()
const goPage = (url) => uni.navigateTo({ url })
const handleLogout = () => { uni.showModal({ title: '提示', content: '确定退出医护端？', success: (res) => { if (res.confirm) { userStore.logout(); uni.reLaunch({ url: '/pages/role-select/index' }) } } }) }
</script>

<style scoped>
.hospital-home { padding: 32rpx; }
.header-card { display: flex; justify-content: space-between; align-items: center; background: linear-gradient(135deg, #07C160, #00B894); border-radius: 24rpx; padding: 40rpx; margin-bottom: 24rpx; }
.header-name { font-size: 38rpx; font-weight: bold; color: white; display: block; }
.header-desc { font-size: 26rpx; color: rgba(255,255,255,0.8); margin-top: 8rpx; display: block; }
.header-icon { font-size: 80rpx; }
.quick-stats { display: flex; gap: 16rpx; margin-bottom: 24rpx; }
.stat-item { flex: 1; background: white; border-radius: 20rpx; padding: 24rpx; text-align: center; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.stat-num { font-size: 36rpx; font-weight: bold; color: #07C160; display: block; }
.stat-label { font-size: 22rpx; color: #999; }
.func-grid { display: flex; flex-wrap: wrap; gap: 16rpx; margin-bottom: 40rpx; }
.func-item { width: calc(33.3% - 12rpx); background: white; border-radius: 20rpx; padding: 28rpx 0; display: flex; flex-direction: column; align-items: center; gap: 12rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.func-icon { width: 72rpx; height: 72rpx; border-radius: 16rpx; display: flex; align-items: center; justify-content: center; font-size: 36rpx; }
.func-text { font-size: 24rpx; color: #333; }
.logout-btn { width: 100%; height: 88rpx; background: white; color: #FF4D4F; font-size: 30rpx; border-radius: 20rpx; border: 2rpx solid #FF4D4F; }
</style>
