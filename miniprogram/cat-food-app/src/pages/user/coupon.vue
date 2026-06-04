<template>
  <view class="coupon-page">
    <view class="tab-bar">
      <view class="tab" :class="tab === 'coupon' ? 'active' : ''" @click="tab = 'coupon'"><text>优惠券</text></view>
      <view class="tab" :class="tab === 'points' ? 'active' : ''" @click="tab = 'points'"><text>公益积分</text></view>
    </view>
    <view v-if="tab === 'coupon'">
      <view class="coupon-card" v-for="item in coupons" :key="item.id">
        <view class="coupon-left"><text class="coupon-amount">¥{{ item.amount }}</text><text class="coupon-condition">满{{ item.minSpend }}可用</text></view>
        <view class="coupon-right"><text class="coupon-title">{{ item.title }}</text><text class="coupon-source">{{ item.source }}</text><text class="coupon-date">{{ item.expireDate }}</text><view class="coupon-status" :class="item.status"><text>{{ item.statusText }}</text></view></view>
      </view>
    </view>
    <view v-else class="points-section">
      <view class="points-big"><text class="points-num">{{ userStore.charityPoints }}</text><text class="points-unit">公益积分</text></view>
      <text class="points-desc">投喂打卡、反馈猫咪状态可获得积分，积分可兑换美团优惠券</text>
      <view class="exchange-list">
        <view class="exchange-item"><text class="ex-name">满30减5券</text><text class="ex-pts">50积分</text><button class="ex-btn" @click="doExchange(50)">兑换</button></view>
        <view class="exchange-item"><text class="ex-name">满50减10券</text><text class="ex-pts">100积分</text><button class="ex-btn" @click="doExchange(100)">兑换</button></view>
        <view class="exchange-item"><text class="ex-name">满100减20券</text><text class="ex-pts">200积分</text><button class="ex-btn" @click="doExchange(200)">兑换</button></view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getCoupons } from '@/api/index.js'
import { useUserStore } from '@/stores/user.js'
const userStore = useUserStore()
const coupons = ref([])
const tab = ref('coupon')

onShow(() => {
  if (!userStore.isLoggedIn) {
    uni.switchTab({ url: '/pages/user/home' })
    return
  }
})

onMounted(async () => {
  if (userStore.isLoggedIn) { coupons.value = await getCoupons() }
})
const doExchange = (pts) => {
  if (!userStore.isLoggedIn) { uni.switchTab({ url: '/pages/user/home' }); return }
  if (userStore.charityPoints < pts) { uni.showToast({ title: '积分不足', icon: 'none' }); return }
  userStore.addCharityPoints(-pts)
  uni.showToast({ title: '兑换成功！', icon: 'success' })
}
</script>

<style scoped>
.coupon-page { padding: 32rpx; }
.tab-bar { display: flex; gap: 0; margin-bottom: 24rpx; background: white; border-radius: 16rpx; overflow: hidden; }
.tab { flex: 1; text-align: center; padding: 20rpx; font-size: 28rpx; color: #666; }
.tab.active { background: #FFD100; color: #333; font-weight: bold; }
.coupon-card { display: flex; background: white; border-radius: 16rpx; overflow: hidden; margin-bottom: 16rpx; box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.06); }
.coupon-left { width: 180rpx; background: linear-gradient(135deg, #FF6B00, #FFA500); display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 24rpx; }
.coupon-amount { font-size: 40rpx; font-weight: bold; color: white; }
.coupon-condition { font-size: 20rpx; color: rgba(255,255,255,0.8); }
.coupon-right { flex: 1; padding: 20rpx; }
.coupon-title { font-size: 28rpx; font-weight: bold; color: #333; display: block; }
.coupon-source { font-size: 22rpx; color: #999; display: block; margin-top: 4rpx; }
.coupon-date { font-size: 22rpx; color: #CCC; display: block; margin-top: 4rpx; }
.coupon-status { display: inline-block; padding: 2rpx 10rpx; border-radius: 8rpx; font-size: 20rpx; margin-top: 8rpx; }
.available { background: #E8F5E9; color: #07C160; } .used { background: #F5F5F5; color: #999; } .expired { background: #FFF8E1; color: #E6A23C; }
.points-section { text-align: center; }
.points-big { padding: 60rpx 0 40rpx; }
.points-num { font-size: 80rpx; font-weight: bold; color: #FF6B00; }
.points-unit { font-size: 28rpx; color: #666; display: block; }
.points-desc { font-size: 24rpx; color: #999; margin-bottom: 32rpx; display: block; }
.exchange-list { text-align: left; }
.exchange-item { display: flex; align-items: center; justify-content: space-between; padding: 24rpx; background: white; border-radius: 16rpx; margin-bottom: 12rpx; }
.ex-name { font-size: 28rpx; color: #333; }
.ex-pts { font-size: 26rpx; color: #FF6B00; }
.ex-btn { padding: 8rpx 24rpx; background: #FFD100; color: #333; font-size: 24rpx; border-radius: 20rpx; border: none; }
</style>
