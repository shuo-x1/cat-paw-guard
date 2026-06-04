<template>
  <view class="patrol-page">
    <text class="page-title">🔍 站点巡检记录</text>
    <text class="page-desc">骑手负责简单站点巡检，检查设备、库存、卫生情况</text>
    <view class="record-card" v-for="r in records" :key="r.id">
      <view class="record-header"><text class="record-station">{{ r.stationName }}</text><text class="record-result" :class="resultClass(r.result)">{{ r.result }}</text></view>
      <text class="record-info">巡检人：{{ r.riderName }}</text>
      <text class="record-info">巡检时间：{{ r.patrolTime }}</text>
      <text class="record-info">备注：{{ r.notes }}</text>
    </view>
    <button class="add-btn" @click="startPatrol">+ 新建巡检</button>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getPatrolRecords } from '@/api/index.js'
const records = ref([])
onMounted(async () => { records.value = await getPatrolRecords() })
const startPatrol = () => uni.showToast({ title: '巡检功能开发中', icon: 'none' })
const resultClass = (result) => {
  if (result === '正常') return 'normal'
  if (result === '异常') return 'abnormal'
  return ''
}
</script>

<style scoped>
.patrol-page { padding: 32rpx; }
.page-title { font-size: 34rpx; font-weight: bold; color: #333; display: block; margin-bottom: 8rpx; }
.page-desc { font-size: 24rpx; color: #999; display: block; margin-bottom: 24rpx; }
.record-card { background: white; border-radius: 20rpx; padding: 24rpx; margin-bottom: 16rpx; box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.06); }
.record-header { display: flex; justify-content: space-between; margin-bottom: 12rpx; }
.record-station { font-size: 28rpx; font-weight: bold; color: #333; }
.record-result { padding: 4rpx 14rpx; border-radius: 12rpx; font-size: 22rpx; }
.normal { background: #E8F5E9; color: #07C160; }
.abnormal { background: #FFF8E1; color: #E6A23C; }
.record-info { font-size: 24rpx; color: #666; display: block; margin-top: 4rpx; }
.add-btn { height: 88rpx; background: #FF6B00; color: white; font-size: 30rpx; border-radius: 44rpx; border: none; margin-top: 24rpx; }
</style>
