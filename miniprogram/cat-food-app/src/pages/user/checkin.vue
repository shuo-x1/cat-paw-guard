<template>
  <view class="checkin-page">
    <view class="checkin-header">
      <text class="checkin-title">✅ 高校公益打卡</text>
      <text class="checkin-desc">参与投喂打卡、反馈猫咪状态可积累公益积分，积分兑换美团优惠券</text>
    </view>
    <view class="my-points">
      <text class="points-label">当前公益积分</text>
      <text class="points-num">{{ userStore.charityPoints }}</text>
    </view>
    <view class="checkin-actions">
      <view class="action-card" @click="doCheckin('feed')">
        <text class="action-icon">🐱</text><text class="action-name">投喂打卡</text><text class="action-points">+5积分</text>
      </view>
      <view class="action-card" @click="doCheckin('report')">
        <text class="action-icon">📝</text><text class="action-name">状态反馈</text><text class="action-points">+3积分</text>
      </view>
      <view class="action-card" @click="doCheckin('photo')">
        <text class="action-icon">📷</text><text class="action-name">拍照记录</text><text class="action-points">+2积分</text>
      </view>
    </view>
    <view class="section-title">打卡记录</view>
    <view class="record-item" v-for="r in records" :key="r.id">
      <view class="record-left"><text class="record-date">{{ r.date }}</text><text class="record-type">{{ r.type }}</text></view>
      <view class="record-right"><text class="record-points">+{{ r.points }}</text><text class="record-cat">{{ r.catInfo }}</text></view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCheckinRecords } from '@/api/index.js'
import { useUserStore } from '@/stores/user.js'
const userStore = useUserStore()
const records = ref([])
onMounted(async () => { records.value = await getCheckinRecords() })
const doCheckin = (type) => {
  const pts = type === 'feed' ? 5 : type === 'report' ? 3 : 2
  userStore.addCharityPoints(pts)
  uni.showToast({ title: `打卡成功！+${pts}积分`, icon: 'success' })
}
</script>

<style scoped>
.checkin-page { padding: 32rpx; }
.checkin-header { margin-bottom: 24rpx; }
.checkin-title { font-size: 34rpx; font-weight: bold; color: #333; display: block; margin-bottom: 8rpx; }
.checkin-desc { font-size: 24rpx; color: #999; display: block; }
.my-points { background: linear-gradient(135deg, #FF6B00, #FFA500); border-radius: 20rpx; padding: 32rpx; text-align: center; margin-bottom: 24rpx; }
.points-label { font-size: 24rpx; color: rgba(255,255,255,0.8); display: block; }
.points-num { font-size: 64rpx; font-weight: bold; color: white; }
.checkin-actions { display: flex; gap: 16rpx; margin-bottom: 32rpx; }
.action-card { flex: 1; background: white; border-radius: 16rpx; padding: 24rpx; text-align: center; box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.06); }
.action-icon { font-size: 40rpx; display: block; }
.action-name { font-size: 24rpx; color: #333; display: block; margin-top: 8rpx; }
.action-points { font-size: 22rpx; color: #FF6B00; display: block; margin-top: 4rpx; }
.section-title { font-size: 30rpx; font-weight: bold; color: #333; margin-bottom: 16rpx; }
.record-item { display: flex; justify-content: space-between; align-items: center; background: white; border-radius: 12rpx; padding: 20rpx; margin-bottom: 8rpx; }
.record-left { display: flex; flex-direction: column; }
.record-date { font-size: 26rpx; color: #333; }
.record-type { font-size: 22rpx; color: #999; }
.record-right { text-align: right; }
.record-points { font-size: 26rpx; font-weight: bold; color: #FF6B00; display: block; }
.record-cat { font-size: 22rpx; color: #999; }
</style>
