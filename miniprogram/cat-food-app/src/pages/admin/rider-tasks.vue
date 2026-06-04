<template>
  <view class="tasks-page">
    <text class="page-title">🏍️ 骑手补货任务记录</text>
    <view class="task-card" v-for="t in tasks" :key="t.id">
      <view class="task-header"><text class="task-type">{{ t.type }}</text><text class="task-status" :class="t.status">{{ t.statusText }}</text></view>
      <text class="task-station">{{ t.stationName }}</text>
      <text class="task-info" v-if="t.productName">{{ t.productName }} x{{ t.quantity }} · {{ t.weight }}</text>
      <view class="task-footer"><text class="task-time">{{ t.createTime }}</text><text class="task-reward">¥{{ t.reward }}</text></view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getRiderTasks } from '@/api/index.js'
const tasks = ref([])
onMounted(async () => { tasks.value = await getRiderTasks() })
</script>

<style scoped>
.tasks-page { padding: 32rpx; }
.page-title { font-size: 34rpx; font-weight: bold; color: #333; display: block; margin-bottom: 24rpx; }
.task-card { background: white; border-radius: 20rpx; padding: 24rpx; margin-bottom: 16rpx; }
.task-header { display: flex; justify-content: space-between; margin-bottom: 8rpx; }
.task-type { font-size: 28rpx; font-weight: bold; color: #333; }
.task-status { padding: 4rpx 14rpx; border-radius: 12rpx; font-size: 22rpx; }
.pending { background: #FFF8E1; color: #E6A23C; } .delivering { background: #FFF3E0; color: #FF6B00; } .completed { background: #E8F5E9; color: #07C160; }
.task-station { font-size: 26rpx; color: #666; display: block; }
.task-info { font-size: 24rpx; color: #999; display: block; margin-top: 4rpx; }
.task-footer { display: flex; justify-content: space-between; margin-top: 8rpx; }
.task-time { font-size: 22rpx; color: #999; }
.task-reward { font-size: 24rpx; font-weight: bold; color: #FF6B00; }
</style>
