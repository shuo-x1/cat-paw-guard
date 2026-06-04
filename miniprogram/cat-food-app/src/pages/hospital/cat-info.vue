<template>
  <view class="cat-info-page">
    <text class="page-title">🐱 猫咪信息管理</text>
    <view class="cat-card" v-for="cat in cats" :key="cat.id">
      <view class="cat-avatar">{{ cat.name[0] }}</view>
      <view class="cat-info"><text class="cat-name">{{ cat.name }}</text><text class="cat-detail">{{ cat.color }} · {{ cat.gender }} · {{ cat.age }}</text><text class="cat-station">{{ cat.stationName }}</text><view class="cat-tags"><text class="tag" :class="cat.healthStatus === '健康' ? 'healthy' : 'warn'">{{ cat.healthStatus }}</text><text class="tag" :class="cat.isSterilized ? 'healthy' : 'neutral'">{{ cat.isSterilized ? '已绝育' : '未绝育' }}</text></view></view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCatList } from '@/api/index.js'
const cats = ref([])
onMounted(async () => { cats.value = await getCatList() })
</script>

<style scoped>
.cat-info-page { padding: 32rpx; }
.page-title { font-size: 34rpx; font-weight: bold; color: #333; display: block; margin-bottom: 24rpx; }
.cat-card { display: flex; gap: 20rpx; background: white; border-radius: 20rpx; padding: 24rpx; margin-bottom: 16rpx; }
.cat-avatar { width: 88rpx; height: 88rpx; border-radius: 50%; background: #FFF8E1; display: flex; align-items: center; justify-content: center; font-size: 36rpx; color: #FFA500; flex-shrink: 0; }
.cat-name { font-size: 28rpx; font-weight: bold; color: #333; display: block; }
.cat-detail { font-size: 24rpx; color: #666; display: block; margin-top: 4rpx; }
.cat-station { font-size: 22rpx; color: #999; display: block; margin-top: 4rpx; }
.cat-tags { display: flex; gap: 8rpx; margin-top: 8rpx; }
.tag { padding: 2rpx 12rpx; border-radius: 8rpx; font-size: 22rpx; }
.healthy { background: #E8F5E9; color: #07C160; } .warn { background: #FFF8E1; color: #E6A23C; } .neutral { background: #F5F5F5; color: #999; }
</style>
