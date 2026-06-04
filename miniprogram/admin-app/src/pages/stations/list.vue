<template>
  <view class="stations-page">
    <scroll-view scroll-y class="station-list" refresher-enabled :refresher-triggered="refreshing" @refresherrefresh="onRefresh">
      <view class="station-card" v-for="station in stations" :key="station._id">
        <view class="station-header">
          <text class="station-icon">🏠</text>
          <view class="station-info">
            <text class="station-name">{{ station.name }}</text>
            <text class="station-addr">{{ station.address }}</text>
          </view>
          <text class="station-status" :class="{ active: station.status === 'ACTIVE' }">{{ station.status === 'ACTIVE' ? '运营中' : '停用' }}</text>
        </view>
        <view class="station-stats">
          <text class="stat">商品: {{ station.productCount || 0 }}</text>
          <text class="stat">今日订单: {{ station.todayOrders || 0 }}</text>
        </view>
      </view>
      <view class="empty" v-if="stations.length === 0"><text class="empty-emoji">🏠</text><text>暂无站点</text></view>
    </scroll-view>
    <view class="fab" @tap="goAdd"><text class="fab-icon">+</text></view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
const stations = ref([])
const refreshing = ref(false)

async function loadStations() {
  try {
    const res = await wx.cloud.callFunction({ name: 'admin', data: { action: 'getStations' } })
    if (res.result && res.result.code === 0) stations.value = res.result.data
  } catch (e) {} finally { refreshing.value = false }
}

function onRefresh() { refreshing.value = true; loadStations() }
function goAdd() { uni.showToast({ title: '请在管理后台添加站点', icon: 'none' }) }
onMounted(() => { loadStations() })
onPullDownRefresh(() => { loadStations().finally(() => uni.stopPullDownRefresh()) })
</script>

<style lang="scss" scoped>
.stations-page { min-height: 100vh; background: #f5f5f5; }
.station-list { height: 100vh; padding: 16rpx 24rpx; }
.station-card { background: #fff; border-radius: 12rpx; padding: 20rpx; margin-bottom: 12rpx; }
.station-header { display: flex; align-items: center; }
.station-icon { font-size: 40rpx; margin-right: 16rpx; }
.station-info { flex: 1; }
.station-name { font-size: 28rpx; font-weight: 600; color: #333; display: block; }
.station-addr { font-size: 24rpx; color: #999; display: block; margin-top: 4rpx; }
.station-status { font-size: 22rpx; padding: 4rpx 12rpx; border-radius: 8rpx; background: #f5f5f5; color: #999; }
.station-status.active { background: #E8F5E9; color: #07c160; }
.station-stats { display: flex; gap: 24rpx; margin-top: 12rpx; padding-top: 12rpx; border-top: 1rpx solid #f5f5f5; }
.stat { font-size: 24rpx; color: #666; }
.fab { position: fixed; right: 40rpx; bottom: 120rpx; width: 96rpx; height: 96rpx; border-radius: 50%; background: #409EFF; display: flex; align-items: center; justify-content: center; box-shadow: 0 4rpx 16rpx rgba(64,158,255,0.4); z-index: 100; }
.fab-icon { font-size: 48rpx; color: #fff; }
.empty { display: flex; flex-direction: column; align-items: center; padding-top: 160rpx; color: #999; }
.empty-emoji { font-size: 80rpx; margin-bottom: 16rpx; }
</style>
