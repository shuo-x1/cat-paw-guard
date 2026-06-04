<template>
  <view class="stats-page">
    <text class="page-title">📊 数据统计</text>
    <view class="stat-grid">
      <view class="stat-card"><text class="stat-num">{{ stats.totalUsers }}</text><text class="stat-label">用户总数</text></view>
      <view class="stat-card"><text class="stat-num">{{ stats.totalOrders }}</text><text class="stat-label">订单总数</text></view>
      <view class="stat-card"><text class="stat-num">¥{{ stats.totalRevenue }}</text><text class="stat-label">总收入</text></view>
      <view class="stat-card"><text class="stat-num">{{ stats.totalCats }}</text><text class="stat-label">猫咪总数</text></view>
      <view class="stat-card"><text class="stat-num">{{ stats.sterilizedCats }}</text><text class="stat-label">已绝育</text></view>
      <view class="stat-card"><text class="stat-num">{{ stats.totalStations }}</text><text class="stat-label">站点数</text></view>
      <view class="stat-card"><text class="stat-num">{{ stats.totalRiders }}</text><text class="stat-label">骑手数</text></view>
      <view class="stat-card"><text class="stat-num">¥{{ stats.totalDonation }}</text><text class="stat-label">募捐总额</text></view>
    </view>
    <view class="section-title">月度趋势</view>
    <view class="monthly-list">
      <view class="monthly-item" v-for="m in stats.monthlyData" :key="m.month">
        <text class="month">{{ m.month }}</text>
        <text class="month-orders">订单：{{ m.orders }}</text>
        <text class="month-revenue">收入：¥{{ m.revenue }}</text>
        <text class="month-donations">募捐：¥{{ m.donations }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getStatistics } from '@/api/index.js'
const stats = ref({ totalUsers: 0, totalOrders: 0, totalRevenue: 0, totalCats: 0, sterilizedCats: 0, totalStations: 0, totalRiders: 0, totalDonation: 0, monthlyData: [] })
onMounted(async () => { stats.value = await getStatistics() })
</script>

<style scoped>
.stats-page { padding: 32rpx; }
.page-title { font-size: 34rpx; font-weight: bold; color: #333; display: block; margin-bottom: 24rpx; }
.stat-grid { display: flex; flex-wrap: wrap; gap: 16rpx; margin-bottom: 32rpx; }
.stat-card { width: calc(50% - 8rpx); background: white; border-radius: 20rpx; padding: 24rpx; text-align: center; box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.06); }
.stat-num { font-size: 32rpx; font-weight: bold; color: #409EFF; display: block; }
.stat-label { font-size: 22rpx; color: #999; }
.section-title { font-size: 30rpx; font-weight: bold; color: #333; margin-bottom: 16rpx; }
.monthly-item { display: flex; justify-content: space-between; background: white; border-radius: 12rpx; padding: 20rpx; margin-bottom: 8rpx; }
.month { font-size: 28rpx; font-weight: bold; color: #333; min-width: 80rpx; }
.month-orders, .month-revenue, .month-donations { font-size: 24rpx; color: #666; }
</style>
