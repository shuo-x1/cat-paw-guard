<template>
  <view class="donate-page">
    <view class="donate-overview">
      <text class="overview-title">💝 公益募捐 · 资金透明</text>
      <text class="overview-desc">猫咪绝育、治疗费用公开募捐，资金流向全程可追溯</text>
      <view class="overview-stats">
        <view class="stat"><text class="stat-num">¥{{ data.totalRaised }}</text><text class="stat-label">已募集</text></view>
        <view class="stat"><text class="stat-num">¥{{ data.totalSpent }}</text><text class="stat-label">已使用</text></view>
        <view class="stat"><text class="stat-num">¥{{ data.balance }}</text><text class="stat-label">余额</text></view>
      </view>
    </view>
    <view class="section-title">募捐项目</view>
    <view class="project-card" v-for="p in data.projects" :key="p.id">
      <view class="project-header"><text class="project-title">{{ p.title }}</text><text class="project-status" :class="p.status">{{ p.statusText }}</text></view>
      <view class="progress-bar"><view class="progress-fill" :style="{ width: (p.raised / p.target * 100) + '%' }"></view></view>
      <view class="project-info"><text>已筹 ¥{{ p.raised }} / 目标 ¥{{ p.target }}</text></view>
      <text class="project-detail">{{ p.catName }} · {{ p.hospital }} · {{ p.date }}</text>
      <button class="donate-btn" v-if="p.status === 'funding'" @click="handleDonate(p)">我要捐款</button>
    </view>
    <view class="section-title">资金流向</view>
    <view class="flow-item" v-for="f in data.flowRecords" :key="f.id">
      <view class="flow-left"><text class="flow-type" :class="f.type">{{ f.type === 'income' ? '+' : '-' }}</text><text class="flow-amount">{{ f.amount }}</text></view>
      <view class="flow-right"><text class="flow-desc">{{ f.desc }}</text><text class="flow-date">{{ f.date }}</text></view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getDonations } from '@/api/index.js'
const data = ref({ totalRaised: 0, totalSpent: 0, balance: 0, projects: [], flowRecords: [] })
onMounted(async () => { data.value = await getDonations() })
const handleDonate = (p) => uni.showToast({ title: '捐款功能开发中', icon: 'none' })
</script>

<style scoped>
.donate-page { padding: 32rpx; }
.donate-overview { background: linear-gradient(135deg, #FF6B00, #FFA500); border-radius: 24rpx; padding: 32rpx; margin-bottom: 24rpx; color: white; }
.overview-title { font-size: 34rpx; font-weight: bold; display: block; margin-bottom: 8rpx; }
.overview-desc { font-size: 24rpx; color: rgba(255,255,255,0.8); display: block; margin-bottom: 24rpx; }
.overview-stats { display: flex; gap: 20rpx; }
.stat { flex: 1; text-align: center; background: rgba(255,255,255,0.15); border-radius: 16rpx; padding: 16rpx; }
.stat-num { font-size: 28rpx; font-weight: bold; display: block; }
.stat-label { font-size: 22rpx; color: rgba(255,255,255,0.7); }
.section-title { font-size: 30rpx; font-weight: bold; color: #333; margin-bottom: 16rpx; margin-top: 16rpx; }
.project-card { background: white; border-radius: 20rpx; padding: 24rpx; margin-bottom: 16rpx; }
.project-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12rpx; }
.project-title { font-size: 28rpx; font-weight: bold; color: #333; }
.project-status { padding: 4rpx 12rpx; border-radius: 12rpx; font-size: 22rpx; }
.funding { background: #FFF8E1; color: #E6A23C; } .completed { background: #E8F5E9; color: #07C160; }
.progress-bar { height: 12rpx; background: #F0F0F0; border-radius: 6rpx; overflow: hidden; margin-bottom: 8rpx; }
.progress-fill { height: 100%; background: linear-gradient(90deg, #FF6B00, #FFD100); border-radius: 6rpx; }
.project-info { font-size: 24rpx; color: #666; margin-bottom: 8rpx; }
.project-detail { font-size: 22rpx; color: #999; display: block; }
.donate-btn { height: 64rpx; background: #FF6B00; color: white; font-size: 26rpx; border-radius: 32rpx; border: none; margin-top: 12rpx; }
.flow-item { display: flex; justify-content: space-between; align-items: center; background: white; border-radius: 12rpx; padding: 20rpx; margin-bottom: 8rpx; }
.flow-left { display: flex; align-items: center; gap: 8rpx; }
.flow-type { font-size: 28rpx; font-weight: bold; } .income { color: #07C160; } .expense { color: #FF4D4F; }
.flow-amount { font-size: 28rpx; font-weight: bold; color: #333; }
.flow-right { text-align: right; }
.flow-desc { font-size: 24rpx; color: #666; display: block; }
.flow-date { font-size: 22rpx; color: #999; }
</style>
