<template>
  <view class="detail-page">
    <view class="status-bar" :class="order.status"><text class="status-icon">{{ statusIcon }}</text><text class="status-text">{{ order.statusText }}</text></view>
    <view class="info-card"><view class="info-row"><text class="info-label">订单编号</text><text class="info-value">{{ order.id }}</text></view><view class="info-row"><text class="info-label">商品名称</text><text class="info-value">{{ order.productName }}</text></view><view class="info-row"><text class="info-label">数量</text><text class="info-value">{{ order.quantity }}</text></view><view class="info-row"><text class="info-label">支付金额</text><text class="info-value price">¥{{ order.totalPrice }}</text></view><view class="info-row"><text class="info-label">站点</text><text class="info-value">{{ order.stationName }}</text></view><view class="info-row"><text class="info-label">下单时间</text><text class="info-value">{{ order.createTime }}</text></view></view>
    <view class="reward-card" v-if="order.charityPoints"><text class="reward-icon">🏆</text><view class="reward-info"><text class="reward-title">公益积分 +{{ order.charityPoints }}</text><text class="reward-desc">购粮投喂获得公益积分</text></view></view>
    <view class="reward-card" v-if="order.couponAwarded"><text class="reward-icon">🎫</text><view class="reward-info"><text class="reward-title">{{ order.couponAwarded }}</text><text class="reward-desc">购粮自动发放美团外卖优惠券</text></view></view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getOrderDetail } from '@/api/index.js'
const order = ref({})
onLoad(async (options) => { order.value = await getOrderDetail(options?.id) })
const statusIcon = computed(() => ({ completed: '✅', delivering: '🏍️', paid: '💳', pending: '⏳' }[order.value.status] || '📋'))
</script>

<style scoped>
.detail-page { padding: 32rpx; }
.status-bar { padding: 40rpx; border-radius: 20rpx; display: flex; align-items: center; gap: 16rpx; margin-bottom: 24rpx; }
.completed { background: linear-gradient(135deg, #07C160, #00B894); } .delivering { background: linear-gradient(135deg, #FF6B00, #FFA500); } .paid { background: linear-gradient(135deg, #409EFF, #66B1FF); } .pending { background: linear-gradient(135deg, #E6A23C, #FFB74D); }
.status-icon { font-size: 48rpx; } .status-text { font-size: 36rpx; font-weight: bold; color: white; }
.info-card { background: white; border-radius: 20rpx; padding: 28rpx; margin-bottom: 20rpx; }
.info-row { display: flex; justify-content: space-between; padding: 16rpx 0; border-bottom: 1rpx solid #F5F5F5; }
.info-row:last-child { border-bottom: none; }
.info-label { font-size: 28rpx; color: #999; } .info-value { font-size: 28rpx; color: #333; } .price { color: #FF6B00; font-weight: bold; }
.reward-card { background: white; border-radius: 20rpx; padding: 24rpx; display: flex; align-items: center; gap: 16rpx; margin-bottom: 16rpx; border: 2rpx solid #FFF3E0; }
.reward-icon { font-size: 40rpx; }
.reward-title { font-size: 28rpx; font-weight: bold; color: #333; display: block; }
.reward-desc { font-size: 24rpx; color: #999; }
</style>
