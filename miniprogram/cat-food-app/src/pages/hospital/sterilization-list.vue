<template>
  <view class="sterilization-page">
    <view class="record-card" v-for="r in records" :key="r.id" @click="goEdit(r)">
      <view class="record-header"><text class="cat-name">🐱 {{ r.catName }}</text><text class="record-status" :class="r.status">{{ r.statusText }}</text></view>
      <text class="record-info">{{ r.color }} · {{ r.gender }} · {{ r.age }}</text>
      <text class="record-info">手术日期：{{ r.operationDate }}</text>
      <text class="record-info">操作医生：{{ r.operator }} · {{ r.hospital }}</text>
      <text class="record-info">资金来源：{{ r.fundSource }} · ¥{{ r.fundAmount }}</text>
    </view>
    <button class="add-btn" @click="goEdit({})">+ 新增绝育记录</button>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getSterilizationRecords } from '@/api/index.js'
const records = ref([])
onMounted(async () => { records.value = await getSterilizationRecords() })
const goEdit = (r) => uni.navigateTo({ url: '/pages/hospital/sterilization-edit?id=' + (r.id || 0) })
</script>

<style scoped>
.sterilization-page { padding: 32rpx; }
.record-card { background: white; border-radius: 20rpx; padding: 24rpx; margin-bottom: 16rpx; box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.06); }
.record-header { display: flex; justify-content: space-between; margin-bottom: 12rpx; }
.cat-name { font-size: 28rpx; font-weight: bold; color: #333; }
.record-status { padding: 4rpx 14rpx; border-radius: 12rpx; font-size: 22rpx; }
.completed { background: #E8F5E9; color: #07C160; } .recovering { background: #FFF8E1; color: #E6A23C; } .pending { background: #E3F2FD; color: #409EFF; }
.record-info { font-size: 24rpx; color: #666; display: block; margin-top: 6rpx; }
.add-btn { height: 88rpx; background: #07C160; color: white; font-size: 30rpx; border-radius: 44rpx; border: none; margin-top: 24rpx; }
</style>
