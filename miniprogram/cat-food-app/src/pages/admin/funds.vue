<template>
  <view class="funds-page">
    <view class="overview"><text class="overview-title">💰 资金透明</text><text class="overview-desc">募捐全流程可追溯，资金流向公开透明</text></view>
    <view class="stat-row"><view class="stat-card income"><text class="stat-num">¥{{ data.totalRaised }}</text><text class="stat-label">已募集</text></view><view class="stat-card expense"><text class="stat-num">¥{{ data.totalSpent }}</text><text class="stat-label">已使用</text></view><view class="stat-card balance"><text class="stat-num">¥{{ data.balance }}</text><text class="stat-label">余额</text></view></view>
    <view class="section-title">募捐项目</view>
    <view class="project-card" v-for="p in data.projects" :key="p.id"><text class="project-title">{{ p.title }}</text><text class="project-info">{{ p.catName }} · {{ p.hospital }}</text><view class="progress-bar"><view class="progress-fill" :style="{ width: (p.raised / p.target * 100) + '%' }"></view></view><text class="project-progress">¥{{ p.raised }} / ¥{{ p.target }}</text></view>
    <view class="section-title">资金流向明细</view>
    <view class="flow-item" v-for="f in data.flowRecords" :key="f.id"><text class="flow-type" :class="f.type">{{ f.type === 'income' ? '收入' : '支出' }}</text><text class="flow-amount">¥{{ f.amount }}</text><text class="flow-desc">{{ f.desc }}</text><text class="flow-date">{{ f.date }}</text></view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getDonations } from '@/api/index.js'
const data = ref({ totalRaised: 0, totalSpent: 0, balance: 0, projects: [], flowRecords: [] })
onMounted(async () => { data.value = await getDonations() })
</script>

<style scoped>
.funds-page { padding: 32rpx; }
.overview { margin-bottom: 24rpx; }
.overview-title { font-size: 34rpx; font-weight: bold; color: #333; display: block; margin-bottom: 8rpx; }
.overview-desc { font-size: 24rpx; color: #999; display: block; }
.stat-row { display: flex; gap: 16rpx; margin-bottom: 24rpx; }
.stat-card { flex: 1; background: white; border-radius: 16rpx; padding: 20rpx; text-align: center; }
.stat-num { font-size: 28rpx; font-weight: bold; display: block; }
.income .stat-num { color: #07C160; } .expense .stat-num { color: #FF4D4F; } .balance .stat-num { color: #409EFF; }
.stat-label { font-size: 22rpx; color: #999; }
.section-title { font-size: 30rpx; font-weight: bold; color: #333; margin-bottom: 16rpx; }
.project-card { background: white; border-radius: 16rpx; padding: 20rpx; margin-bottom: 12rpx; }
.project-title { font-size: 28rpx; font-weight: bold; color: #333; display: block; }
.project-info { font-size: 24rpx; color: #666; display: block; margin: 4rpx 0 8rpx; }
.progress-bar { height: 10rpx; background: #F0F0F0; border-radius: 5rpx; overflow: hidden; margin-bottom: 4rpx; }
.progress-fill { height: 100%; background: linear-gradient(90deg, #07C160, #00B894); border-radius: 5rpx; }
.project-progress { font-size: 22rpx; color: #666; }
.flow-item { display: flex; align-items: center; gap: 16rpx; background: white; border-radius: 12rpx; padding: 16rpx; margin-bottom: 8rpx; }
.flow-type { padding: 4rpx 12rpx; border-radius: 8rpx; font-size: 22rpx; }
.income { background: #E8F5E9; color: #07C160; } .expense { background: #FFF0F0; color: #FF4D4F; }
.flow-amount { font-size: 26rpx; font-weight: bold; color: #333; min-width: 100rpx; }
.flow-desc { flex: 1; font-size: 24rpx; color: #666; }
.flow-date { font-size: 22rpx; color: #999; }
</style>
