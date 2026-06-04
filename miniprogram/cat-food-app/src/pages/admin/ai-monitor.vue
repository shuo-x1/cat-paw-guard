<template>
  <view class="ai-page">
    <text class="page-title">🤖 AI 健康识别监控</text>
    <text class="page-desc">通过摄像头基础AI识别猫咪外伤、消瘦等明显异常，推送救助提醒</text>
    <view class="alert-card" v-for="a in alerts" :key="a.id">
      <view class="alert-header"><text class="alert-cat">🐱 {{ a.catName }}</text><text class="alert-type">{{ a.alertType }}</text><text class="alert-status" :class="a.status">{{ a.statusText }}</text></view>
      <text class="alert-desc">{{ a.description }}</text>
      <view class="alert-footer"><text class="alert-confidence">置信度：{{ (a.confidence * 100).toFixed(0) }}%</text><text class="alert-time">{{ a.createTime }}</text></view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAiAlerts } from '@/api/index.js'
const alerts = ref([])
onMounted(async () => { alerts.value = await getAiAlerts() })
</script>

<style scoped>
.ai-page { padding: 32rpx; }
.page-title { font-size: 34rpx; font-weight: bold; color: #333; display: block; margin-bottom: 8rpx; }
.page-desc { font-size: 24rpx; color: #999; display: block; margin-bottom: 24rpx; }
.alert-card { background: white; border-radius: 20rpx; padding: 24rpx; margin-bottom: 16rpx; border-left: 6rpx solid #FF6B00; }
.alert-header { display: flex; align-items: center; gap: 12rpx; margin-bottom: 8rpx; }
.alert-cat { font-size: 28rpx; font-weight: bold; color: #333; }
.alert-type { padding: 4rpx 14rpx; border-radius: 12rpx; font-size: 22rpx; background: #FFF3E0; color: #FF6B00; }
.alert-status { padding: 4rpx 14rpx; border-radius: 12rpx; font-size: 22rpx; }
.pending { background: #FFF8E1; color: #E6A23C; } .processing { background: #E3F2FD; color: #409EFF; } .resolved { background: #E8F5E9; color: #07C160; }
.alert-desc { font-size: 26rpx; color: #666; display: block; margin-bottom: 8rpx; }
.alert-footer { display: flex; justify-content: space-between; }
.alert-confidence { font-size: 22rpx; color: #FF6B00; }
.alert-time { font-size: 22rpx; color: #999; }
</style>
