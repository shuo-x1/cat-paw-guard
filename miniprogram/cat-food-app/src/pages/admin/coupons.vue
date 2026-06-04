<template>
  <view class="coupons-page">
    <text class="page-title">🎫 优惠券管理</text>
    <text class="page-desc">购买猫粮后自动发放美团外卖优惠券作为公益激励</text>
    <view class="coupon-card" v-for="c in coupons" :key="c.id">
      <view class="coupon-header"><text class="coupon-title">{{ c.title }}</text><text class="coupon-status" :class="c.status">{{ c.statusText }}</text></view>
      <text class="coupon-info">金额：¥{{ c.amount }} · 门槛：¥{{ c.minSpend }}</text>
      <text class="coupon-info">来源：{{ c.source }}</text>
      <text class="coupon-info">有效期至：{{ c.expireDate }}</text>
    </view>
    <button class="add-btn" @click="addCoupon">+ 新增优惠券</button>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCoupons } from '@/api/index.js'
const coupons = ref([])
onMounted(async () => { coupons.value = await getCoupons() })
const addCoupon = () => uni.showToast({ title: '新增优惠券', icon: 'none' })
</script>

<style scoped>
.coupons-page { padding: 32rpx; }
.page-title { font-size: 34rpx; font-weight: bold; color: #333; display: block; margin-bottom: 8rpx; }
.page-desc { font-size: 24rpx; color: #999; display: block; margin-bottom: 24rpx; }
.coupon-card { background: white; border-radius: 20rpx; padding: 24rpx; margin-bottom: 16rpx; }
.coupon-header { display: flex; justify-content: space-between; margin-bottom: 8rpx; }
.coupon-title { font-size: 28rpx; font-weight: bold; color: #333; }
.coupon-status { padding: 4rpx 14rpx; border-radius: 12rpx; font-size: 22rpx; }
.available { background: #E8F5E9; color: #07C160; } .used { background: #F5F5F5; color: #999; } .expired { background: #FFF8E1; color: #E6A23C; }
.coupon-info { font-size: 24rpx; color: #666; display: block; margin-top: 4rpx; }
.add-btn { height: 88rpx; background: #409EFF; color: white; font-size: 30rpx; border-radius: 44rpx; border: none; margin-top: 24rpx; }
</style>
