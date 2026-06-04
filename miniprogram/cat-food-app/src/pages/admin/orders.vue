<template>
  <view class="orders-page">
    <text class="page-title">📋 订单管理</text>
    <view class="order-card" v-for="o in orders" :key="o.id">
      <view class="order-header"><text class="order-id">{{ o.id }}</text><text class="order-status" :class="o.status">{{ o.statusText }}</text></view>
      <text class="order-info">{{ o.productName }} x{{ o.quantity }} · ¥{{ o.totalPrice }}</text>
      <text class="order-info">站点：{{ o.stationName }}</text>
      <text class="order-time">{{ o.createTime }}</text>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getOrders } from '@/api/index.js'
const orders = ref([])
onMounted(async () => { orders.value = await getOrders() })
</script>

<style scoped>
.orders-page { padding: 32rpx; }
.page-title { font-size: 34rpx; font-weight: bold; color: #333; display: block; margin-bottom: 24rpx; }
.order-card { background: white; border-radius: 20rpx; padding: 24rpx; margin-bottom: 16rpx; }
.order-header { display: flex; justify-content: space-between; margin-bottom: 8rpx; }
.order-id { font-size: 26rpx; color: #999; }
.order-status { padding: 4rpx 14rpx; border-radius: 12rpx; font-size: 22rpx; }
.completed { background: #E8F5E9; color: #07C160; } .delivering { background: #FFF3E0; color: #FF6B00; } .paid { background: #E3F2FD; color: #409EFF; } .pending { background: #FFF8E1; color: #E6A23C; }
.order-info { font-size: 26rpx; color: #333; display: block; margin-top: 4rpx; }
.order-time { font-size: 22rpx; color: #999; display: block; margin-top: 8rpx; }
</style>
