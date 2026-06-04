<template>
  <view class="stations-page">
    <text class="page-title">📍 站点运维管理</text>
    <text class="page-desc">信箱式小型便利救助站，结构简单易部署维护</text>
    <view class="station-card" v-for="s in stations" :key="s.id">
      <view class="station-header"><text class="station-name">{{ s.name }}</text><text class="station-status" :class="s.status">{{ s.statusText }}</text></view>
      <text class="station-addr">{{ s.address }}</text>
      <view class="station-stats"><text>猫咪：{{ s.cats }}只</text><text>库存：{{ s.stock }}%</text><text>摄像头：{{ s.hasCamera ? '✅' : '❌' }}</text></view>
      <view class="station-actions"><button class="action-btn" @click="editStation(s)">编辑</button><button class="action-btn" @click="assignRider(s)">派单补货</button></view>
    </view>
    <button class="add-btn" @click="addStation">+ 新增站点</button>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getStations } from '@/api/index.js'
const stations = ref([])
onMounted(async () => { stations.value = await getStations() })
const editStation = (s) => uni.showToast({ title: '编辑站点', icon: 'none' })
const assignRider = (s) => uni.showToast({ title: '已派单补货', icon: 'success' })
const addStation = () => uni.showToast({ title: '新增站点', icon: 'none' })
</script>

<style scoped>
.stations-page { padding: 32rpx; }
.page-title { font-size: 34rpx; font-weight: bold; color: #333; display: block; margin-bottom: 8rpx; }
.page-desc { font-size: 24rpx; color: #999; display: block; margin-bottom: 24rpx; }
.station-card { background: white; border-radius: 20rpx; padding: 24rpx; margin-bottom: 16rpx; }
.station-header { display: flex; justify-content: space-between; margin-bottom: 8rpx; }
.station-name { font-size: 28rpx; font-weight: bold; color: #333; }
.station-status { padding: 4rpx 14rpx; border-radius: 12rpx; font-size: 22rpx; }
.open { background: #E8F5E9; color: #07C160; } .low_stock { background: #FFF8E1; color: #E6A23C; } .closed { background: #F5F5F5; color: #999; }
.station-addr { font-size: 24rpx; color: #666; display: block; margin-bottom: 8rpx; }
.station-stats { display: flex; gap: 24rpx; font-size: 24rpx; color: #999; margin-bottom: 12rpx; }
.station-actions { display: flex; gap: 12rpx; }
.action-btn { flex: 1; height: 60rpx; background: #409EFF; color: white; font-size: 24rpx; border-radius: 30rpx; border: none; }
.add-btn { height: 88rpx; background: #409EFF; color: white; font-size: 30rpx; border-radius: 44rpx; border: none; margin-top: 24rpx; }
</style>
