<template>
  <view class="delivery-page">
    <text class="page-title">📦 补货任务</text>
    <text class="page-desc">根据猫粮重量智能派发，骑手负责补给配送</text>
    <view class="task-card" v-for="t in tasks" :key="t.id" @click="goDetail(t)">
      <view class="task-header"><text class="task-type">{{ t.type }}</text><text class="task-status" :class="t.status">{{ t.statusText }}</text></view>
      <text class="task-station">{{ t.stationName }}</text>
      <text class="task-product" v-if="t.type === '补货'">{{ t.productName }} x{{ t.quantity }} · {{ t.weight }}</text>
      <view class="task-footer"><text class="task-deadline">截止：{{ t.deadline }}</text><text class="task-reward">¥{{ t.reward }}</text></view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getRiderTasks } from '@/api/index.js'
const tasks = ref([])
onMounted(async () => { tasks.value = await getRiderTasks() })
const goDetail = (t) => uni.navigateTo({ url: '/pages/rider/delivery-detail?id=' + t.id })
</script>

<style scoped>
.delivery-page { padding: 32rpx; }
.page-title { font-size: 34rpx; font-weight: bold; color: #333; display: block; margin-bottom: 8rpx; }
.page-desc { font-size: 24rpx; color: #999; display: block; margin-bottom: 24rpx; }
.task-card { background: white; border-radius: 20rpx; padding: 24rpx; margin-bottom: 16rpx; box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.06); }
.task-header { display: flex; justify-content: space-between; margin-bottom: 12rpx; }
.task-type { font-size: 28rpx; font-weight: bold; color: #333; }
.task-status { padding: 4rpx 14rpx; border-radius: 12rpx; font-size: 22rpx; }
.pending { background: #FFF8E1; color: #E6A23C; } .delivering { background: #E3F2FD; color: #409EFF; } .completed { background: #E8F5E9; color: #07C160; }
.task-station { font-size: 26rpx; color: #666; display: block; margin-bottom: 4rpx; }
.task-product { font-size: 24rpx; color: #999; display: block; }
.task-footer { display: flex; justify-content: space-between; margin-top: 12rpx; padding-top: 12rpx; border-top: 1rpx solid #F5F5F5; }
.task-deadline { font-size: 22rpx; color: #999; }
.task-reward { font-size: 26rpx; font-weight: bold; color: #FF6B00; }
</style>
