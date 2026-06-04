<template>
  <view class="scan-page">
    <view class="scan-area">
      <view class="scan-frame">
        <view class="scan-corner top-left"></view>
        <view class="scan-corner top-right"></view>
        <view class="scan-corner bottom-left"></view>
        <view class="scan-corner bottom-right"></view>
        <text class="scan-icon">📷</text>
        <text class="scan-text">对准站点二维码扫码购粮</text>
      </view>
    </view>
    <view class="scan-actions">
      <button class="scan-btn" @click="handleScan">扫码购粮</button>
      <text class="scan-tip">扫码后可选择猫粮，骑手将智能配送补货</text>
    </view>
    <view class="nearby-section">
      <text class="section-title">📍 附近站点</text>
      <view class="station-item" v-for="s in stations" :key="s.id" @click="goCamera(s)">
        <view class="station-info"><text class="station-name">{{ s.name }}</text><text class="station-addr">{{ s.address }} · {{ s.distance }}</text></view>
        <view class="station-status" :class="s.status === 'open' ? 'open' : 'warn'"><text>{{ s.statusText }}</text></view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getStations } from '@/api/index.js'
import { useUserStore } from '@/stores/user.js'
const userStore = useUserStore()
const stations = ref([])

onShow(() => {
  if (!userStore.isLoggedIn) {
    uni.switchTab({ url: '/pages/user/home' })
    return
  }
})

onMounted(async () => {
  if (userStore.isLoggedIn) { stations.value = await getStations() }
})
const handleScan = () => {
  if (!userStore.isLoggedIn) { uni.switchTab({ url: '/pages/user/home' }); return }
  uni.scanCode({ success: () => uni.navigateTo({ url: '/pages/user/pay?id=1' }) })
}
const goCamera = (s) => {
  if (!userStore.isLoggedIn) { uni.switchTab({ url: '/pages/user/home' }); return }
  uni.navigateTo({ url: '/pages/user/camera?stationId=' + s.id + '&name=' + s.name })
}
</script>

<style scoped>
.scan-page { padding: 32rpx; }
.scan-area { display: flex; justify-content: center; margin-bottom: 40rpx; }
.scan-frame { width: 400rpx; height: 400rpx; border: 4rpx dashed #FFD100; border-radius: 24rpx; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 16rpx; position: relative; }
.scan-icon { font-size: 80rpx; }
.scan-text { font-size: 26rpx; color: #999; }
.scan-actions { text-align: center; margin-bottom: 40rpx; }
.scan-btn { height: 96rpx; background: linear-gradient(135deg, #FFD100, #FFA500); color: #333; font-size: 32rpx; font-weight: bold; border-radius: 48rpx; border: none; }
.scan-tip { font-size: 24rpx; color: #999; margin-top: 16rpx; display: block; }
.nearby-section { background: white; border-radius: 20rpx; padding: 28rpx; }
.section-title { font-size: 30rpx; font-weight: bold; color: #333; margin-bottom: 20rpx; display: block; }
.station-item { display: flex; justify-content: space-between; align-items: center; padding: 20rpx 0; border-bottom: 1rpx solid #F5F5F5; }
.station-name { font-size: 28rpx; font-weight: bold; color: #333; display: block; }
.station-addr { font-size: 24rpx; color: #999; }
.station-status { padding: 6rpx 16rpx; border-radius: 12rpx; font-size: 22rpx; }
.open { background: #E8F5E9; color: #07C160; }
.warn { background: #FFF8E1; color: #E6A23C; }
</style>
