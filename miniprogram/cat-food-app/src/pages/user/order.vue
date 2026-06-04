<template>
  <view class="order-page">
    <view class="order-list">
      <view class="order-card" v-for="item in orders" :key="item.id" @click="goDetail(item)">
        <view class="order-top"><text class="order-id">{{ item.id }}</text><text class="order-status" :class="item.status">{{ item.statusText }}</text></view>
        <view class="order-mid"><text class="order-product">{{ item.productName }}</text><text class="order-qty">x{{ item.quantity }}</text></view>
        <view class="order-bottom"><text class="order-station">{{ item.stationName }}</text><text class="order-price">¥{{ item.totalPrice }}</text></view>
        <view class="order-points" v-if="item.charityPoints"><text class="points-icon">🏆</text>公益积分 +{{ item.charityPoints }}</view>
      </view>
    </view>
    <view class="empty" v-if="!orders.length"><text class="empty-icon">📋</text><text class="empty-text">暂无订单</text></view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getOrders } from '@/api/index.js'
import { useUserStore } from '@/stores/user.js'
const userStore = useUserStore()
const orders = ref([])

onShow(() => {
  if (!userStore.isLoggedIn) {
    uni.switchTab({ url: '/pages/user/home' })
    return
  }
})

onMounted(async () => {
  if (userStore.isLoggedIn) { orders.value = await getOrders() }
})
const goDetail = (item) => uni.navigateTo({ url: '/pages/user/order-detail?id=' + item.id })
</script>

<style scoped>
.order-page { padding: 32rpx; }
.order-card { background: white; border-radius: 20rpx; padding: 28rpx; margin-bottom: 20rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.order-top { display: flex; justify-content: space-between; margin-bottom: 16rpx; }
.order-id { font-size: 26rpx; color: #999; }
.order-status { font-size: 26rpx; font-weight: bold; }
.completed { color: #07C160; } .delivering { color: #FF6B00; } .paid { color: #409EFF; } .pending { color: #E6A23C; }
.order-mid { display: flex; justify-content: space-between; margin-bottom: 12rpx; }
.order-product { font-size: 30rpx; font-weight: bold; color: #333; }
.order-qty { font-size: 28rpx; color: #666; }
.order-bottom { display: flex; justify-content: space-between; }
.order-station { font-size: 24rpx; color: #999; }
.order-price { font-size: 32rpx; font-weight: bold; color: #FF6B00; }
.order-points { margin-top: 12rpx; padding-top: 12rpx; border-top: 1rpx solid #F5F5F5; font-size: 24rpx; color: #FF6B00; }
.points-icon { margin-right: 6rpx; }
.empty { text-align: center; padding-top: 200rpx; }
.empty-icon { font-size: 80rpx; display: block; }
.empty-text { font-size: 28rpx; color: #999; margin-top: 16rpx; display: block; }
</style>
