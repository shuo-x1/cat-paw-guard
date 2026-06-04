<template>
  <view class="mine-page">
    <view class="user-header">
      <text class="user-emoji">👨‍⚕️</text>
      <text class="user-name">{{ staffInfo.name || '医护端' }}</text>
      <text class="user-role">{{ getRoleText(staffInfo.role) }}</text>
    </view>
    <view class="menu-card card">
      <view class="menu-item" @tap="goProductList"><text class="menu-icon">📦</text><text class="menu-label">猫粮管理</text><text class="menu-arrow">></text></view>
      <view class="menu-item" @tap="goSterList"><text class="menu-icon">🐱</text><text class="menu-label">绝育管理</text><text class="menu-arrow">></text></view>
      <view class="menu-item" @tap="goStats"><text class="menu-icon">📈</text><text class="menu-label">数据统计</text><text class="menu-arrow">></text></view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const staffInfo = ref({ name: '', role: 'DOCTOR' })

onMounted(async () => {
  try {
    const res = await wx.cloud.callFunction({ name: 'hospital', data: { action: 'getStaffInfo' } })
    if (res.result && res.result.code === 0) staffInfo.value = res.result.data
  } catch (e) {}
})

function getRoleText(role) {
  const map = { 'ADMIN': '管理员', 'DOCTOR': '医生', 'NURSE': '护士', 'KEEPER': '饲养员' }
  return map[role] || role
}

function goProductList() { uni.switchTab({ url: '/pages/product/list' }) }
function goSterList() { uni.switchTab({ url: '/pages/sterilization/list' }) }
function goStats() { uni.navigateTo({ url: '/pages/statistics/index' }) }
</script>

<style lang="scss" scoped>
.mine-page { min-height: 100vh; background: #f5f5f5; }
.user-header { background: linear-gradient(135deg, #07c160, #0a9d3e); padding: 60rpx 32rpx 40rpx; display: flex; flex-direction: column; align-items: center; }
.user-emoji { font-size: 80rpx; }
.user-name { font-size: 36rpx; font-weight: 700; color: #fff; margin-top: 12rpx; }
.user-role { font-size: 26rpx; color: rgba(255,255,255,0.8); margin-top: 4rpx; }
.card { background: #fff; border-radius: 16rpx; padding: 0; margin: 24rpx; overflow: hidden; }
.menu-item { display: flex; align-items: center; padding: 28rpx 24rpx; border-bottom: 1rpx solid #f5f5f5; }
.menu-item:last-child { border-bottom: none; }
.menu-icon { font-size: 36rpx; margin-right: 20rpx; }
.menu-label { flex: 1; font-size: 30rpx; color: #333; }
.menu-arrow { font-size: 28rpx; color: #ccc; }
</style>
