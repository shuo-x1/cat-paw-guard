<template>
  <view class="users-page">
    <view class="search-bar">
      <input class="search-input" v-model="keyword" placeholder="搜索用户名/手机号" confirm-type="search" @confirm="search" />
    </view>
    <scroll-view scroll-y class="user-list" refresher-enabled :refresher-triggered="refreshing" @refresherrefresh="onRefresh">
      <view class="user-item" v-for="user in users" :key="user._id">
        <view class="user-left">
          <text class="user-emoji">{{ user.nickName ? '👤' : '🐱' }}</text>
          <view class="user-info">
            <text class="user-name">{{ user.nickName || '未设置昵称' }}</text>
            <text class="user-phone">{{ user.phone || '未绑定手机' }}</text>
          </view>
        </view>
        <view class="user-right">
          <text class="user-orders">{{ user.totalPurchases || 0 }}笔订单</text>
          <text class="user-status" :class="{ 's-active': user.status === 'ACTIVE' }">{{ user.status === 'ACTIVE' ? '正常' : '停用' }}</text>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
const users = ref([])
const keyword = ref('')
const refreshing = ref(false)

async function loadUsers() {
  try {
    const res = await wx.cloud.callFunction({ name: 'admin', data: { action: 'getUsers', keyword: keyword.value } })
    if (res.result && res.result.code === 0) users.value = res.result.data
  } catch (e) {} finally { refreshing.value = false }
}

function search() { loadUsers() }
function onRefresh() { refreshing.value = true; loadUsers() }
onMounted(() => { loadUsers() })
onPullDownRefresh(() => { loadUsers().finally(() => uni.stopPullDownRefresh()) })
</script>

<style lang="scss" scoped>
.users-page { min-height: 100vh; background: #f5f5f5; }
.search-bar { padding: 16rpx 24rpx; background: #fff; }
.search-input { background: #f5f5f5; border-radius: 36rpx; padding: 16rpx 24rpx; font-size: 28rpx; }
.user-list { height: calc(100vh - 120rpx); padding: 16rpx 24rpx; }
.user-item { display: flex; justify-content: space-between; align-items: center; background: #fff; border-radius: 12rpx; padding: 20rpx; margin-bottom: 12rpx; }
.user-left { display: flex; align-items: center; flex: 1; }
.user-emoji { font-size: 40rpx; margin-right: 16rpx; }
.user-info { flex: 1; }
.user-name { font-size: 28rpx; font-weight: 600; color: #333; display: block; }
.user-phone { font-size: 24rpx; color: #999; display: block; margin-top: 4rpx; }
.user-right { text-align: right; flex-shrink: 0; }
.user-orders { font-size: 24rpx; color: #666; display: block; }
.user-status { font-size: 22rpx; padding: 4rpx 12rpx; border-radius: 8rpx; background: #f5f5f5; color: #999; display: inline-block; margin-top: 4rpx; }
.user-status.s-active { background: #E8F5E9; color: #07c160; }
</style>
