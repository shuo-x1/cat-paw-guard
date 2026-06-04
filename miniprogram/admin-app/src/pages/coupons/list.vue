<template>
  <view class="coupons-page">
    <scroll-view scroll-y class="coupon-list" refresher-enabled :refresher-triggered="refreshing" @refresherrefresh="onRefresh">
      <view class="coupon-card" v-for="coupon in coupons" :key="coupon._id">
        <view class="coupon-left">
          <text class="coupon-amount">¥{{ coupon.amount }}</text>
          <text class="coupon-condition">满{{ coupon.minAmount }}可用</text>
        </view>
        <view class="coupon-right">
          <text class="coupon-title">{{ coupon.title }}</text>
          <text class="coupon-count">已领 {{ coupon.claimedCount || 0 }} / 剩余 {{ coupon.remainCount || 0 }}</text>
          <text class="coupon-status" :class="{ active: coupon.status === 'ACTIVE' }">{{ coupon.status === 'ACTIVE' ? '进行中' : '已停用' }}</text>
        </view>
      </view>
      <view class="empty" v-if="coupons.length === 0"><text class="empty-emoji">🎫</text><text>暂无优惠券</text></view>
    </scroll-view>
    <view class="fab" @tap="goAdd"><text class="fab-icon">+</text></view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
const coupons = ref([])
const refreshing = ref(false)

async function loadCoupons() {
  try {
    const res = await wx.cloud.callFunction({ name: 'admin', data: { action: 'getCoupons' } })
    if (res.result && res.result.code === 0) coupons.value = res.result.data
  } catch (e) {} finally { refreshing.value = false }
}

function onRefresh() { refreshing.value = true; loadCoupons() }
function goAdd() { uni.navigateTo({ url: '/pages/coupons/edit' }) }
onMounted(() => { loadCoupons() })
onPullDownRefresh(() => { loadCoupons().finally(() => uni.stopPullDownRefresh()) })
</script>

<style lang="scss" scoped>
.coupons-page { min-height: 100vh; background: #f5f5f5; }
.coupon-list { height: 100vh; padding: 16rpx 24rpx; }
.coupon-card { display: flex; background: #fff; border-radius: 12rpx; overflow: hidden; margin-bottom: 12rpx; }
.coupon-left { width: 160rpx; background: #E3F2FD; display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 16rpx; }
.coupon-amount { font-size: 40rpx; font-weight: 700; color: #409EFF; }
.coupon-condition { font-size: 20rpx; color: #999; }
.coupon-right { flex: 1; padding: 16rpx 20rpx; }
.coupon-title { font-size: 28rpx; font-weight: 600; color: #333; display: block; }
.coupon-count { font-size: 24rpx; color: #666; display: block; margin-top: 4rpx; }
.coupon-status { font-size: 22rpx; display: inline-block; margin-top: 4rpx; padding: 2rpx 12rpx; border-radius: 8rpx; background: #f5f5f5; color: #999; }
.coupon-status.active { background: #E8F5E9; color: #07c160; }
.fab { position: fixed; right: 40rpx; bottom: 120rpx; width: 96rpx; height: 96rpx; border-radius: 50%; background: #409EFF; display: flex; align-items: center; justify-content: center; box-shadow: 0 4rpx 16rpx rgba(64,158,255,0.4); z-index: 100; }
.fab-icon { font-size: 48rpx; color: #fff; }
.empty { display: flex; flex-direction: column; align-items: center; padding-top: 160rpx; color: #999; }
.empty-emoji { font-size: 80rpx; margin-bottom: 16rpx; }
</style>
