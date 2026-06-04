<template>
  <view class="stats-page">
    <view class="period-tabs">
      <text class="period-tab" :class="{ active: period === 'week' }" @tap="switchPeriod('week')">本周</text>
      <text class="period-tab" :class="{ active: period === 'month' }" @tap="switchPeriod('month')">本月</text>
      <text class="period-tab" :class="{ active: period === 'year' }" @tap="switchPeriod('year')">全年</text>
    </view>
    <view class="metrics-card card">
      <text class="card-title">经营指标</text>
      <view class="metrics-grid">
        <view class="metric-item"><text class="metric-num">{{ metrics.totalOrders }}</text><text class="metric-label">订单数</text></view>
        <view class="metric-item"><text class="metric-num">¥{{ metrics.totalRevenue }}</text><text class="metric-label">总收入</text></view>
        <view class="metric-item"><text class="metric-num">{{ metrics.avgOrderAmount }}</text><text class="metric-label">客单价</text></view>
        <view class="metric-item"><text class="metric-num">{{ metrics.newUsers }}</text><text class="metric-label">新增用户</text></view>
      </view>
    </view>
    <view class="site-rank card">
      <text class="card-title">站点收入排行</text>
      <view class="rank-item" v-for="(s, idx) in stationRank" :key="idx">
        <text class="rank-num" :class="{ top3: idx < 3 }">{{ idx + 1 }}</text>
        <text class="rank-name">{{ s.name }}</text>
        <text class="rank-revenue">¥{{ s.revenue }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
const period = ref('month')
const metrics = ref({ totalOrders: 0, totalRevenue: '0', avgOrderAmount: '0', newUsers: 0 })
const stationRank = ref([])

async function loadData() {
  try {
    const res = await wx.cloud.callFunction({ name: 'admin', data: { action: 'getStatistics', period: period.value } })
    if (res.result && res.result.code === 0) {
      metrics.value = res.result.data.metrics
      stationRank.value = res.result.data.stationRank || []
    }
  } catch (e) {}
}

function switchPeriod(p) { period.value = p; loadData() }
onMounted(() => { loadData() })
</script>

<style lang="scss" scoped>
.stats-page { min-height: 100vh; background: #f5f5f5; }
.period-tabs { display: flex; background: #fff; padding: 16rpx 24rpx; gap: 16rpx; }
.period-tab { font-size: 28rpx; color: #666; padding: 12rpx 32rpx; border-radius: 28rpx; background: #f5f5f5; }
.period-tab.active { background: #409EFF; color: #fff; font-weight: 600; }
.card { background: #fff; border-radius: 16rpx; padding: 24rpx; margin: 16rpx 24rpx; }
.card-title { font-size: 30rpx; font-weight: 600; color: #333; display: block; margin-bottom: 20rpx; }
.metrics-grid { display: flex; justify-content: space-around; }
.metric-item { text-align: center; }
.metric-num { font-size: 36rpx; font-weight: 700; color: #409EFF; display: block; }
.metric-label { font-size: 24rpx; color: #999; display: block; margin-top: 4rpx; }
.rank-item { display: flex; align-items: center; padding: 16rpx 0; border-bottom: 1rpx solid #f5f5f5; }
.rank-item:last-child { border-bottom: none; }
.rank-num { width: 48rpx; height: 48rpx; border-radius: 50%; background: #f5f5f5; display: flex; align-items: center; justify-content: center; font-size: 24rpx; color: #999; margin-right: 16rpx; text-align: center; line-height: 48rpx; }
.rank-num.top3 { background: #409EFF; color: #fff; }
.rank-name { flex: 1; font-size: 28rpx; color: #333; }
.rank-revenue { font-size: 28rpx; font-weight: 600; color: #FF6B35; }
</style>
