<template>
  <view class="consult-page">
    <text class="page-title">🏥 在线咨询</text>
    <text class="page-desc">合作宠物医院提供线上咨询、救助对接、治疗反馈</text>
    <view class="consult-card" v-for="c in consultations" :key="c.id">
      <view class="consult-header"><text class="consult-user">{{ c.userName }}</text><text class="consult-status" :class="c.status">{{ c.statusText }}</text></view>
      <text class="consult-info">🐱 {{ c.catName }} · {{ c.type }}</text>
      <text class="consult-info">🏥 {{ c.hospitalName }}</text>
      <text class="consult-time">{{ c.createTime }}</text>
      <button class="reply-btn" v-if="c.status === 'pending'" @click="reply(c)">回复咨询</button>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getConsultations } from '@/api/index.js'
const consultations = ref([])
onMounted(async () => { consultations.value = await getConsultations() })
const reply = (c) => uni.showToast({ title: '回复功能开发中', icon: 'none' })
</script>

<style scoped>
.consult-page { padding: 32rpx; }
.page-title { font-size: 34rpx; font-weight: bold; color: #333; display: block; margin-bottom: 8rpx; }
.page-desc { font-size: 24rpx; color: #999; display: block; margin-bottom: 24rpx; }
.consult-card { background: white; border-radius: 20rpx; padding: 24rpx; margin-bottom: 16rpx; }
.consult-header { display: flex; justify-content: space-between; margin-bottom: 12rpx; }
.consult-user { font-size: 28rpx; font-weight: bold; color: #333; }
.consult-status { padding: 4rpx 14rpx; border-radius: 12rpx; font-size: 22rpx; }
.replied { background: #E8F5E9; color: #07C160; } .pending { background: #FFF8E1; color: #E6A23C; }
.consult-info { font-size: 24rpx; color: #666; display: block; margin-top: 4rpx; }
.consult-time { font-size: 22rpx; color: #999; display: block; margin-top: 8rpx; }
.reply-btn { height: 64rpx; background: #07C160; color: white; font-size: 26rpx; border-radius: 32rpx; border: none; margin-top: 12rpx; }
</style>
