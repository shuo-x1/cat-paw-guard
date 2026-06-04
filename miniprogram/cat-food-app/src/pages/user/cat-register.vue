<template>
  <view class="cat-page">
    <text class="page-title">🐱 流浪猫基础信息登记</text>
    <text class="page-desc">记录猫咪数量、健康状态、救助进度，便于校园流浪猫统一管理</text>
    <view class="cat-list">
      <view class="cat-card" v-for="cat in cats" :key="cat.id">
        <view class="cat-avatar">{{ cat.name[0] }}</view>
        <view class="cat-info">
          <view class="cat-row"><text class="cat-name">{{ cat.name }}</text><text class="cat-gender">{{ cat.gender }}</text></view>
          <text class="cat-detail">{{ cat.color }} · {{ cat.age }}</text>
          <text class="cat-station">{{ cat.stationName }}</text>
          <view class="cat-tags">
            <text class="tag" :class="cat.healthStatus === '健康' ? 'healthy' : 'warn'">{{ cat.healthStatus }}</text>
            <text class="tag" :class="cat.isSterilized ? 'healthy' : 'neutral'">{{ cat.isSterilized ? '已绝育' : '未绝育' }}</text>
          </view>
          <text class="cat-alert" v-if="cat.aiAlert">🤖 {{ cat.aiAlert }}</text>
        </view>
      </view>
    </view>
    <button class="add-btn" @click="showAdd = true">+ 登记新猫咪</button>
    <view class="add-form" v-if="showAdd">
      <view class="form-item"><text class="form-label">猫咪名称</text><input class="form-input" placeholder="如：小白" /></view>
      <view class="form-item"><text class="form-label">毛色</text><input class="form-input" placeholder="如：白色" /></view>
      <view class="form-item"><text class="form-label">性别</text><input class="form-input" placeholder="公/母/未知" /></view>
      <view class="form-item"><text class="form-label">年龄估算</text><input class="form-input" placeholder="如：约1岁" /></view>
      <view class="form-item"><text class="form-label">健康状态</text><input class="form-input" placeholder="健康/偏瘦/外伤/生病" /></view>
      <button class="submit-btn" @click="showAdd = false">提交登记</button>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCatList } from '@/api/index.js'
const cats = ref([])
const showAdd = ref(false)
onMounted(async () => { cats.value = await getCatList() })
</script>

<style scoped>
.cat-page { padding: 32rpx; }
.page-title { font-size: 34rpx; font-weight: bold; color: #333; display: block; margin-bottom: 8rpx; }
.page-desc { font-size: 24rpx; color: #999; display: block; margin-bottom: 24rpx; }
.cat-card { display: flex; gap: 20rpx; background: white; border-radius: 20rpx; padding: 24rpx; margin-bottom: 16rpx; box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.06); }
.cat-avatar { width: 100rpx; height: 100rpx; border-radius: 50%; background: #FFF8E1; display: flex; align-items: center; justify-content: center; font-size: 40rpx; color: #FFA500; flex-shrink: 0; }
.cat-info { flex: 1; }
.cat-row { display: flex; align-items: center; gap: 12rpx; }
.cat-name { font-size: 30rpx; font-weight: bold; color: #333; }
.cat-gender { font-size: 24rpx; color: #666; }
.cat-detail { font-size: 24rpx; color: #999; display: block; margin-top: 4rpx; }
.cat-station { font-size: 22rpx; color: #999; display: block; margin-top: 4rpx; }
.cat-tags { display: flex; gap: 8rpx; margin-top: 8rpx; }
.tag { padding: 2rpx 12rpx; border-radius: 8rpx; font-size: 22rpx; }
.healthy { background: #E8F5E9; color: #07C160; } .warn { background: #FFF8E1; color: #E6A23C; } .neutral { background: #F5F5F5; color: #999; }
.cat-alert { font-size: 22rpx; color: #FF6B00; display: block; margin-top: 8rpx; background: #FFF3E0; padding: 8rpx 12rpx; border-radius: 8rpx; }
.add-btn { height: 88rpx; background: linear-gradient(135deg, #FFD100, #FFA500); color: #333; font-size: 30rpx; font-weight: bold; border-radius: 20rpx; border: none; margin-top: 24rpx; }
.add-form { background: white; border-radius: 20rpx; padding: 28rpx; margin-top: 20rpx; }
.form-item { margin-bottom: 20rpx; }
.form-label { font-size: 26rpx; color: #666; display: block; margin-bottom: 8rpx; }
.form-input { height: 80rpx; background: #F5F5F5; border-radius: 12rpx; padding: 0 20rpx; font-size: 28rpx; }
.submit-btn { height: 80rpx; background: #07C160; color: white; font-size: 28rpx; border-radius: 40rpx; border: none; }
</style>
