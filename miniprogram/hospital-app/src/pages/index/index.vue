<template>
  <view class="workbench">
    <!-- 今日概览 -->
    <view class="overview-card">
      <text class="overview-title">今日概览</text>
      <view class="overview-grid">
        <view class="overview-item">
          <text class="overview-num">{{ stats.todayOrders }}</text>
          <text class="overview-label">今日订单</text>
        </view>
        <view class="overview-item">
          <text class="overview-num">{{ stats.lowStock }}</text>
          <text class="overview-label">库存预警</text>
        </view>
        <view class="overview-item">
          <text class="overview-num">{{ stats.todaySterilization }}</text>
          <text class="overview-label">今日绝育</text>
        </view>
        <view class="overview-item">
          <text class="overview-num">{{ stats.revenue }}</text>
          <text class="overview-label">今日收入(¥)</text>
        </view>
      </view>
    </view>

    <!-- 快捷操作 -->
    <view class="quick-actions card">
      <text class="card-title">快捷操作</text>
      <view class="actions-grid">
        <view class="action-btn" @tap="goAddProduct">
          <text class="action-icon">📦</text>
          <text class="action-label">添加猫粮</text>
        </view>
        <view class="action-btn" @tap="goAddRecord">
          <text class="action-icon">🐱</text>
          <text class="action-label">绝育登记</text>
        </view>
        <view class="action-btn" @tap="goStockCheck">
          <text class="action-icon">📊</text>
          <text class="action-label">库存盘点</text>
        </view>
        <view class="action-btn" @tap="goStatistics">
          <text class="action-icon">📈</text>
          <text class="action-label">数据统计</text>
        </view>
      </view>
    </view>

    <!-- 库存预警 -->
    <view class="alert-card card" v-if="lowStockProducts.length > 0">
      <text class="card-title">⚠️ 库存预警</text>
      <view class="alert-item" v-for="prod in lowStockProducts" :key="prod._id">
        <text class="alert-name">{{ prod.name }}</text>
        <text class="alert-stock">剩余 {{ prod.stockQuantity }}</text>
      </view>
    </view>

    <!-- 今日绝育安排 -->
    <view class="schedule-card card">
      <text class="card-title">今日绝育安排</text>
      <view class="schedule-item" v-for="record in todayRecords" :key="record._id">
        <view class="schedule-left">
          <text class="cat-name">{{ record.catName || '未命名' }}</text>
          <text class="cat-type">{{ record.sterilizationType === 'SPAY' ? '绝育(母)' : '绝育(公)' }}</text>
        </view>
        <text class="schedule-time">{{ formatTime(record.surgeryDate) }}</text>
      </view>
      <view class="empty" v-if="todayRecords.length === 0">
        <text>今日无绝育安排</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const stats = ref({
  todayOrders: 0,
  lowStock: 0,
  todaySterilization: 0,
  revenue: '0.00'
})

const lowStockProducts = ref([])
const todayRecords = ref([])

async function loadData() {
  try {
    const res = await wx.cloud.callFunction({
      name: 'hospital',
      data: { action: 'getDashboard' }
    })
    if (res.result && res.result.code === 0) {
      stats.value = res.result.data.stats
      lowStockProducts.value = res.result.data.lowStockProducts || []
      todayRecords.value = res.result.data.todayRecords || []
    }
  } catch (e) {
    console.log('使用默认数据')
  }
}

function formatTime(date) {
  if (!date) return ''
  const d = new Date(date)
  return `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

function goAddProduct() {
  uni.navigateTo({ url: '/pages/product/edit' })
}

function goAddRecord() {
  uni.navigateTo({ url: '/pages/sterilization/edit' })
}

function goStockCheck() {
  uni.switchTab({ url: '/pages/product/list' })
}

function goStatistics() {
  uni.navigateTo({ url: '/pages/statistics/index' })
}

onMounted(() => { loadData() })
onPullDownRefresh(() => { loadData().finally(() => uni.stopPullDownRefresh()) })
</script>

<style lang="scss" scoped>
.workbench { min-height: 100vh; background: #f5f5f5; }

.overview-card {
  background: linear-gradient(135deg, #07c160, #0a9d3e);
  padding: 32rpx 24rpx;
  color: #fff;
}

.overview-title {
  font-size: 32rpx;
  font-weight: 700;
  display: block;
  margin-bottom: 24rpx;
}

.overview-grid {
  display: flex;
  justify-content: space-around;
}

.overview-item {
  text-align: center;
}

.overview-num {
  font-size: 44rpx;
  font-weight: 700;
  display: block;
}

.overview-label {
  font-size: 24rpx;
  opacity: 0.8;
  display: block;
  margin-top: 4rpx;
}

.card {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin: 24rpx;
}

.card-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  display: block;
  margin-bottom: 20rpx;
}

.actions-grid {
  display: flex;
  justify-content: space-around;
}

.action-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16rpx;
}

.action-icon {
  font-size: 48rpx;
  margin-bottom: 8rpx;
}

.action-label {
  font-size: 24rpx;
  color: #666;
}

.alert-item {
  display: flex;
  justify-content: space-between;
  padding: 12rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}

.alert-name {
  font-size: 28rpx;
  color: #333;
}

.alert-stock {
  font-size: 26rpx;
  color: #ee0a24;
  font-weight: 600;
}

.schedule-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}

.schedule-left {
  display: flex;
  flex-direction: column;
}

.cat-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
}

.cat-type {
  font-size: 24rpx;
  color: #999;
}

.schedule-time {
  font-size: 28rpx;
  color: #07c160;
  font-weight: 500;
}

.empty {
  text-align: center;
  padding: 24rpx;
  color: #999;
  font-size: 26rpx;
}
</style>
