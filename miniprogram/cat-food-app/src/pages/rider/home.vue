<template>
  <view class="rider-home">
    <view class="header-card">
      <view class="header-info"><text class="header-name">骑手工作台</text><text class="header-desc">{{ userStore.userInfo?.nickName || '骑手' }}，您好</text></view>
      <view class="header-icon">🏍️</view>
    </view>
    <view class="quick-stats">
      <view class="stat-item"><text class="stat-num">{{ pendingCount }}</text><text class="stat-label">待取货</text></view>
      <view class="stat-item"><text class="stat-num">{{ deliveringCount }}</text><text class="stat-label">配送中</text></view>
      <view class="stat-item"><text class="stat-num">{{ completedCount }}</text><text class="stat-label">已完成</text></view>
      <view class="stat-item"><text class="stat-num">¥{{ totalReward }}</text><text class="stat-label">今日收入</text></view>
    </view>
    <view class="func-grid">
      <view class="func-item" @click="goPage('/pages/rider/delivery-list')"><view class="func-icon" style="background:#FFF3E0">📦</view><text class="func-text">补货任务</text></view>
      <view class="func-item" @click="goPage('/pages/rider/patrol')"><view class="func-icon" style="background:#E8F5E9">🔍</view><text class="func-text">巡检记录</text></view>
    </view>
    <view class="tip-card"><text class="tip-icon">💡</text><text class="tip-text">骑手协同：根据猫粮重量智能派发补货任务，负责补给+简单站点巡检</text></view>
    <button class="logout-btn" @click="handleLogout">切换身份</button>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user.js'
import { getRiderTasks } from '@/api/index.js'
const userStore = useUserStore()
const pendingCount = ref(0)
const deliveringCount = ref(0)
const completedCount = ref(0)
const totalReward = ref(0)
onMounted(async () => {
  const tasks = await getRiderTasks()
  pendingCount.value = tasks.filter(t => t.status === 'pending').length
  deliveringCount.value = tasks.filter(t => t.status === 'delivering').length
  completedCount.value = tasks.filter(t => t.status === 'completed').length
  totalReward.value = tasks.filter(t => t.status === 'completed').reduce((s, t) => s + t.reward, 0)
})
const goPage = (url) => uni.navigateTo({ url })
const handleLogout = () => { uni.showModal({ title: '提示', content: '确定退出骑手端？', success: (res) => { if (res.confirm) { userStore.logout(); uni.reLaunch({ url: '/pages/role-select/index' }) } } }) }
</script>

<style scoped>
.rider-home { padding: 32rpx; }
.header-card { display: flex; justify-content: space-between; align-items: center; background: linear-gradient(135deg, #FF6B00, #FFA500); border-radius: 24rpx; padding: 40rpx; margin-bottom: 24rpx; }
.header-name { font-size: 38rpx; font-weight: bold; color: white; display: block; }
.header-desc { font-size: 26rpx; color: rgba(255,255,255,0.8); margin-top: 8rpx; display: block; }
.header-icon { font-size: 80rpx; }
.quick-stats { display: flex; gap: 16rpx; margin-bottom: 24rpx; }
.stat-item { flex: 1; background: white; border-radius: 20rpx; padding: 24rpx; text-align: center; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.stat-num { font-size: 32rpx; font-weight: bold; color: #FF6B00; display: block; }
.stat-label { font-size: 22rpx; color: #999; }
.func-grid { display: flex; gap: 16rpx; margin-bottom: 24rpx; }
.func-item { flex: 1; background: white; border-radius: 20rpx; padding: 32rpx; display: flex; flex-direction: column; align-items: center; gap: 12rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.func-icon { width: 72rpx; height: 72rpx; border-radius: 16rpx; display: flex; align-items: center; justify-content: center; font-size: 36rpx; }
.func-text { font-size: 26rpx; color: #333; }
.tip-card { display: flex; align-items: flex-start; gap: 12rpx; padding: 20rpx; background: #FFF3E0; border-radius: 12rpx; margin-bottom: 32rpx; }
.tip-icon { font-size: 28rpx; flex-shrink: 0; }
.tip-text { font-size: 24rpx; color: #8D6E63; line-height: 1.5; }
.logout-btn { width: 100%; height: 88rpx; background: white; color: #FF4D4F; font-size: 30rpx; border-radius: 20rpx; border: 2rpx solid #FF4D4F; }
</style>
