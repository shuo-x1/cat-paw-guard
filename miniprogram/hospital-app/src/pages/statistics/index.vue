<template>
  <view class="stats-page">
    <view class="period-tabs">
      <text class="period-tab" :class="{ active: period === 'week' }" @tap="switchPeriod('week')">本周</text>
      <text class="period-tab" :class="{ active: period === 'month' }" @tap="switchPeriod('month')">本月</text>
      <text class="period-tab" :class="{ active: period === 'year' }" @tap="switchPeriod('year')">全年</text>
    </view>

    <!-- 核心指标 -->
    <view class="metrics-card card">
      <text class="card-title">核心指标</text>
      <view class="metrics-grid">
        <view class="metric-item">
          <text class="metric-num">{{ metrics.totalOrders }}</text>
          <text class="metric-label">订单总数</text>
        </view>
        <view class="metric-item">
          <text class="metric-num">¥{{ metrics.totalRevenue }}</text>
          <text class="metric-label">总收入</text>
        </view>
        <view class="metric-item">
          <text class="metric-num">{{ metrics.totalProducts }}</text>
          <text class="metric-label">商品种类</text>
        </view>
        <view class="metric-item">
          <text class="metric-num">{{ metrics.totalSterilization }}</text>
          <text class="metric-label">绝育记录</text>
        </view>
      </view>
    </view>

    <!-- 猫粮销量排行 -->
    <view class="rank-card card">
      <text class="card-title">猫粮销量排行</text>
      <view class="rank-item" v-for="(item, idx) in salesRank" :key="idx">
        <text class="rank-num" :class="{ 'top3': idx < 3 }">{{ idx + 1 }}</text>
        <text class="rank-name">{{ item.name }}</text>
        <text class="rank-sales">销量 {{ item.sales }}</text>
      </view>
    </view>

    <!-- 绝育统计 -->
    <view class="ster-card card">
      <text class="card-title">绝育统计</text>
      <view class="ster-grid">
        <view class="ster-item">
          <text class="ster-num">{{ sterStats.male }}</text>
          <text class="ster-label">公猫绝育</text>
        </view>
        <view class="ster-item">
          <text class="ster-num">{{ sterStats.female }}</text>
          <text class="ster-label">母猫绝育</text>
        </view>
        <view class="ster-item">
          <text class="ster-num">{{ sterStats.recovering }}</text>
          <text class="ster-label">恢复中</text>
        </view>
        <view class="ster-item">
          <text class="ster-num">{{ sterStats.recovered }}</text>
          <text class="ster-label">已恢复</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const period = ref('month')
const metrics = ref({ totalOrders: 0, totalRevenue: '0', totalProducts: 0, totalSterilization: 0 })
const salesRank = ref([])
const sterStats = ref({ male: 0, female: 0, recovering: 0, recovered: 0 })

async function loadData() {
  try {
    const res = await wx.cloud.callFunction({
      name: 'hospital',
      data: { action: 'getStatistics', period: period.value }
    })
    if (res.result && res.result.code === 0) {
      metrics.value = res.result.data.metrics
      salesRank.value = res.result.data.salesRank || []
      sterStats.value = res.result.data.sterStats || { male: 0, female: 0, recovering: 0, recovered: 0 }
    }
  } catch (e) {
    console.log('加载统计失败')
  }
}

function switchPeriod(p) { period.value = p; loadData() }
onMounted(() => { loadData() })
</script>

<style lang="scss" scoped>
.stats-page { min-height: 100vh; background: #f5f5f5; }

.period-tabs {
  display: flex; background: #fff; padding: 16rpx 24rpx; gap: 16rpx;
}

.period-tab {
  font-size: 28rpx; color: #666; padding: 12rpx 32rpx;
  border-radius: 28rpx; background: #f5f5f5;
}

.period-tab.active { background: #07c160; color: #fff; font-weight: 600; }

.card { background: #fff; border-radius: 16rpx; padding: 24rpx; margin: 16rpx 24rpx; }
.card-title { font-size: 30rpx; font-weight: 600; color: #333; display: block; margin-bottom: 20rpx; }

.metrics-grid { display: flex; justify-content: space-around; }
.metric-item { text-align: center; }
.metric-num { font-size: 36rpx; font-weight: 700; color: #07c160; display: block; }
.metric-label { font-size: 24rpx; color: #999; display: block; margin-top: 4rpx; }

.rank-item { display: flex; align-items: center; padding: 16rpx 0; border-bottom: 1rpx solid #f5f5f5; }
.rank-item:last-child { border-bottom: none; }
.rank-num { width: 48rpx; height: 48rpx; border-radius: 50%; background: #f5f5f5; display: flex; align-items: center; justify-content: center; font-size: 24rpx; color: #999; margin-right: 16rpx; }
.rank-num.top3 { background: #07c160; color: #fff; }
.rank-name { flex: 1; font-size: 28rpx; color: #333; }
.rank-sales { font-size: 26rpx; color: #999; }

.ster-grid { display: flex; justify-content: space-around; }
.ster-item { text-align: center; }
.ster-num { font-size: 36rpx; font-weight: 700; color: #FF9500; display: block; }
.ster-label { font-size: 24rpx; color: #999; display: block; margin-top: 4rpx; }
</style>
