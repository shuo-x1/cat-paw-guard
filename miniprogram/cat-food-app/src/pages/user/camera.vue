<template>
  <view class="camera-page">
    <view class="camera-header">
      <text class="station-name">{{ stationName }}</text>
      <text class="camera-desc">站点简易摄像头实时画面</text>
    </view>
    <view class="camera-view">
      <text class="camera-icon">📹</text>
      <text class="camera-text">摄像头实时画面</text>
      <text class="camera-hint">AI 猫咪健康识别已开启</text>
    </view>
    <view class="ai-status">
      <text class="ai-icon">🤖</text>
      <text class="ai-text">AI 识别状态：运行中</text>
      <text class="ai-result">当前检测：2只猫咪，状态正常</text>
    </view>
    <view class="ai-alerts" v-if="alerts.length">
      <text class="alert-title">⚠️ AI 健康提醒</text>
      <view class="alert-item" v-for="a in alerts" :key="a.id">
        <text class="alert-cat">{{ a.catName }}</text>
        <text class="alert-type">{{ a.alertType }}</text>
        <text class="alert-desc">{{ a.description }}</text>
      </view>
    </view>
    <button class="feed-btn" @click="goPay">购买猫粮投喂</button>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getAiAlerts } from '@/api/index.js'
const stationName = ref('救助站')
const alerts = ref([])
onLoad(async (options) => {
  if (options?.name) stationName.value = options.name
  const allAlerts = await getAiAlerts()
  alerts.value = allAlerts.filter(a => a.status !== 'resolved')
})
const goPay = () => uni.navigateTo({ url: '/pages/user/pay?id=1' })
</script>

<style scoped>
.camera-page { padding: 32rpx; }
.camera-header { margin-bottom: 24rpx; }
.station-name { font-size: 34rpx; font-weight: bold; color: #333; display: block; }
.camera-desc { font-size: 24rpx; color: #999; }
.camera-view { height: 400rpx; background: #1a1a2e; border-radius: 20rpx; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 12rpx; margin-bottom: 24rpx; }
.camera-icon { font-size: 80rpx; }
.camera-text { font-size: 28rpx; color: rgba(255,255,255,0.8); }
.camera-hint { font-size: 22rpx; color: #07C160; background: rgba(7,193,96,0.15); padding: 4rpx 16rpx; border-radius: 12rpx; }
.ai-status { background: white; border-radius: 16rpx; padding: 20rpx; display: flex; align-items: center; gap: 12rpx; margin-bottom: 24rpx; flex-wrap: wrap; }
.ai-icon { font-size: 32rpx; }
.ai-text { font-size: 26rpx; color: #333; font-weight: bold; }
.ai-result { font-size: 24rpx; color: #07C160; width: 100%; margin-top: 8rpx; }
.alert-title { font-size: 28rpx; font-weight: bold; color: #FF6B00; display: block; margin-bottom: 12rpx; }
.alert-item { background: #FFF3E0; border-radius: 12rpx; padding: 16rpx; margin-bottom: 8rpx; }
.alert-cat { font-size: 26rpx; font-weight: bold; color: #333; }
.alert-type { font-size: 24rpx; color: #FF6B00; margin-left: 12rpx; }
.alert-desc { font-size: 22rpx; color: #8D6E63; display: block; margin-top: 4rpx; }
.feed-btn { height: 88rpx; background: linear-gradient(135deg, #FFD100, #FFA500); color: #333; font-size: 30rpx; font-weight: bold; border-radius: 44rpx; border: none; margin-top: 24rpx; }
</style>
