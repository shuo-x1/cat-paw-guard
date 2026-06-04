<template>
  <view class="cat-box-page">
    <text class="page-title">📦 猫箱管理</text>
    <text class="page-desc">站点内置1-2个简易救助猫箱，仅医护端可解锁；普通用户扫码仅能联系合作宠物医院</text>
    <view class="box-card" v-for="box in boxes" :key="box.id">
      <view class="box-header"><text class="box-no">{{ box.stationName }} - {{ box.boxNo }}</text><text class="box-status" :class="box.status">{{ box.statusText }}</text></view>
      <view class="box-info" v-if="box.status === 'occupied'"><text class="box-cat">🐱 {{ box.catName }}</text><text class="box-lock">锁定人：{{ box.lockedBy }}</text><text class="box-time">锁定时间：{{ box.unlockTime }}</text></view>
      <button class="unlock-btn" v-if="box.status === 'occupied'" @click="unlockBox(box)">解锁猫箱</button>
      <button class="lock-btn" v-else @click="lockBox(box)">锁定使用</button>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCatBoxes } from '@/api/index.js'
const boxes = ref([])
onMounted(async () => { boxes.value = await getCatBoxes() })
const unlockBox = (box) => uni.showModal({ title: '确认解锁', content: `确定解锁 ${box.boxNo} 号猫箱？`, success: (r) => { if (r.confirm) { box.status = 'available'; box.statusText = '空闲'; uni.showToast({ title: '已解锁', icon: 'success' }) } } })
const lockBox = (box) => uni.showModal({ title: '确认锁定', content: `确定锁定 ${box.boxNo} 号猫箱？`, success: (r) => { if (r.confirm) { box.status = 'occupied'; box.statusText = '使用中'; uni.showToast({ title: '已锁定', icon: 'success' }) } } })
</script>

<style scoped>
.cat-box-page { padding: 32rpx; }
.page-title { font-size: 34rpx; font-weight: bold; color: #333; display: block; margin-bottom: 8rpx; }
.page-desc { font-size: 24rpx; color: #999; display: block; margin-bottom: 24rpx; }
.box-card { background: white; border-radius: 20rpx; padding: 24rpx; margin-bottom: 16rpx; box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.06); }
.box-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16rpx; }
.box-no { font-size: 28rpx; font-weight: bold; color: #333; }
.box-status { padding: 4rpx 14rpx; border-radius: 12rpx; font-size: 22rpx; }
.occupied { background: #FFF8E1; color: #E6A23C; } .available { background: #E8F5E9; color: #07C160; }
.box-info { margin-bottom: 16rpx; }
.box-cat, .box-lock, .box-time { font-size: 24rpx; color: #666; display: block; margin-top: 4rpx; }
.unlock-btn { height: 64rpx; background: #FF6B00; color: white; font-size: 26rpx; border-radius: 32rpx; border: none; }
.lock-btn { height: 64rpx; background: #07C160; color: white; font-size: 26rpx; border-radius: 32rpx; border: none; }
</style>
