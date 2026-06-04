<template>
  <view class="detail-page">
    <view class="status-bar" :class="task.status"><text class="status-icon">{{ statusIcon }}</text><text class="status-text">{{ task.statusText }}</text></view>
    <view class="info-card"><view class="info-row"><text class="info-label">任务类型</text><text class="info-value">{{ task.type }}</text></view><view class="info-row"><text class="info-label">站点</text><text class="info-value">{{ task.stationName }}</text></view><view class="info-row" v-if="task.productName"><text class="info-label">商品</text><text class="info-value">{{ task.productName }}</text></view><view class="info-row" v-if="task.quantity"><text class="info-label">数量/重量</text><text class="info-value">{{ task.quantity }}件 · {{ task.weight }}</text></view><view class="info-row"><text class="info-label">截止时间</text><text class="info-value">{{ task.deadline }}</text></view><view class="info-row"><text class="info-label">配送费</text><text class="info-value price">¥{{ task.reward }}</text></view></view>
    <button class="action-btn" v-if="task.status === 'pending'" @click="startDelivery">开始配送</button>
    <button class="action-btn complete" v-if="task.status === 'delivering'" @click="completeDelivery">确认送达</button>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getRiderTasks } from '@/api/index.js'
const task = ref({ status: 'pending', statusText: '待取货', type: '补货', stationName: '', productName: '', quantity: 0, weight: '-', deadline: '', reward: 0 })
const statusIcon = computed(() => ({ pending: '⏳', delivering: '🏍️', completed: '✅' }[task.value.status] || '📦'))
onLoad(async (options) => {
  if (options?.id) { const tasks = await getRiderTasks(); const found = tasks.find(t => t.id === Number(options.id)); if (found) task.value = found }
})
const startDelivery = () => { task.value.status = 'delivering'; task.value.statusText = '配送中'; uni.showToast({ title: '已开始配送', icon: 'success' }) }
const completeDelivery = () => { task.value.status = 'completed'; task.value.statusText = '已完成'; uni.showToast({ title: '配送完成！', icon: 'success' }) }
</script>

<style scoped>
.detail-page { padding: 32rpx; }
.status-bar { padding: 40rpx; border-radius: 20rpx; display: flex; align-items: center; gap: 16rpx; margin-bottom: 24rpx; }
.pending { background: linear-gradient(135deg, #E6A23C, #FFB74D); } .delivering { background: linear-gradient(135deg, #FF6B00, #FFA500); } .completed { background: linear-gradient(135deg, #07C160, #00B894); }
.status-icon { font-size: 48rpx; } .status-text { font-size: 36rpx; font-weight: bold; color: white; }
.info-card { background: white; border-radius: 20rpx; padding: 28rpx; margin-bottom: 24rpx; }
.info-row { display: flex; justify-content: space-between; padding: 16rpx 0; border-bottom: 1rpx solid #F5F5F5; }
.info-row:last-child { border-bottom: none; }
.info-label { font-size: 28rpx; color: #999; } .info-value { font-size: 28rpx; color: #333; } .price { color: #FF6B00; font-weight: bold; }
.action-btn { height: 88rpx; background: #FF6B00; color: white; font-size: 30rpx; font-weight: bold; border-radius: 44rpx; border: none; }
.complete { background: #07C160; }
</style>
