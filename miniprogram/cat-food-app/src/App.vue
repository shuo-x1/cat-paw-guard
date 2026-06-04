<template>
  <view class="app-container"><slot /></view>
</template>

<script setup>
import { onLaunch } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/user.js'

onLaunch(() => {
  console.log('猫爪守护 App Launch')

  // 从本地存储恢复登录状态
  const userStore = useUserStore()
  userStore.loadFromStorage()

  // 云开发初始化延迟到实际需要时再调用，避免游客模式报错
})
</script>

<style>
page {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  background-color: #F5F5F5;
}
.app-container { min-height: 100vh; }
</style>
