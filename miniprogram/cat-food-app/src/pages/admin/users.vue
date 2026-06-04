<template>
  <view class="users-page">
    <text class="page-title">👥 用户·角色·权限管理</text>
    <view class="user-card" v-for="u in users" :key="u.id">
      <view class="user-header"><view class="user-avatar">{{ u.nickName[0] }}</view><view class="user-basic"><text class="user-name">{{ u.nickName }}</text><text class="user-phone">{{ u.phone }}</text></view><text class="user-role" :class="u.role">{{ u.roleText }}</text></view>
      <view class="user-detail"><text>注册：{{ u.registerTime }}</text><text>认证：{{ u.isVerified ? '✅已认证' : '❌未认证' }}</text><text>状态：{{ u.isActive ? '🟢正常' : '🔴禁用' }}</text></view>
      <view class="user-actions"><button class="action-btn" @click="verifyUser(u)">{{ u.isVerified ? '取消认证' : '通过认证' }}</button><button class="action-btn warn" @click="toggleActive(u)">{{ u.isActive ? '禁用' : '启用' }}</button></view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getUsers } from '@/api/index.js'
const users = ref([])
onMounted(async () => { users.value = await getUsers() })
const verifyUser = (u) => { u.isVerified = !u.isVerified; uni.showToast({ title: u.isVerified ? '已认证' : '已取消', icon: 'success' }) }
const toggleActive = (u) => { u.isActive = !u.isActive; uni.showToast({ title: u.isActive ? '已启用' : '已禁用', icon: 'success' }) }
</script>

<style scoped>
.users-page { padding: 32rpx; }
.page-title { font-size: 34rpx; font-weight: bold; color: #333; display: block; margin-bottom: 24rpx; }
.user-card { background: white; border-radius: 20rpx; padding: 24rpx; margin-bottom: 16rpx; box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.06); }
.user-header { display: flex; align-items: center; gap: 16rpx; margin-bottom: 12rpx; }
.user-avatar { width: 64rpx; height: 64rpx; border-radius: 50%; background: #E3F2FD; display: flex; align-items: center; justify-content: center; font-size: 28rpx; color: #409EFF; }
.user-basic { flex: 1; }
.user-name { font-size: 28rpx; font-weight: bold; color: #333; display: block; }
.user-phone { font-size: 22rpx; color: #999; }
.user-role { padding: 4rpx 14rpx; border-radius: 12rpx; font-size: 22rpx; }
.user { background: #FFF8E1; color: #E6A23C; } .rider { background: #FFF3E0; color: #FF6B00; } .hospital { background: #E8F5E9; color: #07C160; } .admin { background: #E3F2FD; color: #409EFF; }
.user-detail { display: flex; flex-direction: column; gap: 4rpx; margin-bottom: 12rpx; }
.user-detail text { font-size: 24rpx; color: #666; }
.user-actions { display: flex; gap: 12rpx; }
.action-btn { flex: 1; height: 60rpx; background: #07C160; color: white; font-size: 24rpx; border-radius: 30rpx; border: none; }
.action-btn.warn { background: #FF4D4F; }
</style>
