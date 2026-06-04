<template>
  <view class="station-page">
    <text class="page-desc">信箱式小型流浪猫便利救助站，体积小、易部署、低成本</text>
    <view class="station-card" v-for="s in stations" :key="s.id" @click="goCamera(s)">
      <view class="station-header"><text class="station-name">{{ s.name }}</text><view class="station-status" :class="s.status"><text>{{ s.statusText }}</text></view></view>
      <text class="station-addr">{{ s.address }} · {{ s.distance }}</text>
      <view class="station-stats">
        <view class="stat"><text class="stat-num">{{ s.cats }}</text><text class="stat-label">猫咪</text></view>
        <view class="stat"><text class="stat-num">{{ s.stock }}%</text><text class="stat-label">库存</text></view>
        <view class="stat" v-if="s.hasCamera"><text class="stat-icon">📹</text><text class="stat-label">摄像头</text></view>
      </view>
      <button class="view-btn" v-if="s.hasCamera">实时查看</button>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getStations } from '@/api/index.js'
const stations = ref([])
onMounted(async () => { stations.value = await getStations() })
const goCamera = (s) => { if (s.hasCamera) uni.navigateTo({ url: '/pages/user/camera?stationId=' + s.id + '&name=' + s.name }) }
</script>

<style scoped>
.station-page { padding: 32rpx; }
.page-desc { font-size: 26rpx; color: #666; margin-bottom: 24rpx; display: block; }
.station-card { background: white; border-radius: 20rpx; padding: 28rpx; margin-bottom: 20rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.station-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12rpx; }
.station-name { font-size: 30rpx; font-weight: bold; color: #333; }
.station-status { padding: 4rpx 14rpx; border-radius: 12rpx; font-size: 22rpx; }
.open { background: #E8F5E9; color: #07C160; } .low_stock { background: #FFF8E1; color: #E6A23C; } .closed { background: #F5F5F5; color: #999; }
.station-addr { font-size: 24rpx; color: #999; display: block; margin-bottom: 16rpx; }
.station-stats { display: flex; gap: 32rpx; margin-bottom: 16rpx; }
.stat { display: flex; flex-direction: column; align-items: center; }
.stat-num { font-size: 28rpx; font-weight: bold; color: #FF6B00; }
.stat-label { font-size: 22rpx; color: #999; }
.stat-icon { font-size: 28rpx; }
.view-btn { height: 64rpx; background: #07C160; color: white; font-size: 26rpx; border-radius: 32rpx; border: none; }
</style>
