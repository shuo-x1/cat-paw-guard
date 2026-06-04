<template>
  <view class="record-list-page">
    <view class="filter-bar">
      <view class="filter-row">
        <text class="filter-tag" :class="{ active: statusFilter === '' }" @tap="filterByStatus('')">全部</text>
        <text class="filter-tag" :class="{ active: statusFilter === 'PRE_SURGERY' }" @tap="filterByStatus('PRE_SURGERY')">术前</text>
        <text class="filter-tag" :class="{ active: statusFilter === 'IN_SURGERY' }" @tap="filterByStatus('IN_SURGERY')">术中</text>
        <text class="filter-tag" :class="{ active: statusFilter === 'RECOVERING' }" @tap="filterByStatus('RECOVERING')">恢复中</text>
        <text class="filter-tag" :class="{ active: statusFilter === 'RECOVERED' }" @tap="filterByStatus('RECOVERED')">已恢复</text>
      </view>
    </view>

    <scroll-view scroll-y class="record-list" refresher-enabled :refresher-triggered="refreshing" @refresherrefresh="onRefresh">
      <view class="record-card" v-for="record in records" :key="record._id" @tap="goEdit(record._id)">
        <view class="record-header">
          <text class="cat-name">{{ record.catName || '未命名' }}</text>
          <text class="record-status" :class="'status-' + record.recoveryStatus">{{ getStatusText(record.recoveryStatus) }}</text>
        </view>
        <view class="record-info">
          <text class="info-item">性别: {{ record.gender === 'MALE' ? '公' : '母' }}</text>
          <text class="info-item">品种: {{ record.breed || '未知' }}</text>
          <text class="info-item">手术: {{ record.sterilizationType === 'SPAY' ? '绝育(母)' : '绝育(公)' }}</text>
        </view>
        <text class="record-date">手术日期: {{ formatDate(record.surgeryDate) }}</text>
      </view>
      <view class="empty" v-if="records.length === 0">
        <text class="empty-emoji">🐱</text>
        <text>暂无绝育记录</text>
      </view>
    </scroll-view>

    <view class="fab" @tap="goAdd">
      <text class="fab-icon">+</text>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const records = ref([])
const statusFilter = ref('')
const refreshing = ref(false)

async function loadRecords() {
  try {
    const res = await wx.cloud.callFunction({
      name: 'hospital',
      data: { action: 'getSterilizationRecords', status: statusFilter.value }
    })
    if (res.result && res.result.code === 0) {
      records.value = res.result.data
    }
  } catch (e) {
    console.log('加载记录失败')
  } finally {
    refreshing.value = false
  }
}

function filterByStatus(status) { statusFilter.value = status; loadRecords() }
function onRefresh() { refreshing.value = true; loadRecords() }
function goEdit(id) { uni.navigateTo({ url: `/pages/sterilization/edit?id=${id}` }) }
function goAdd() { uni.navigateTo({ url: '/pages/sterilization/edit' }) }

function getStatusText(s) {
  const map = { 'PRE_SURGERY': '术前', 'IN_SURGERY': '术中', 'POST_SURGERY': '术后', 'RECOVERING': '恢复中', 'RECOVERED': '已恢复' }
  return map[s] || s
}

function formatDate(d) {
  if (!d) return '待定'
  const date = new Date(d)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

onMounted(() => { loadRecords() })
onPullDownRefresh(() => { loadRecords().finally(() => uni.stopPullDownRefresh()) })
</script>

<style lang="scss" scoped>
.record-list-page { min-height: 100vh; background: #f5f5f5; }

.filter-bar { background: #fff; padding: 12rpx 24rpx; }

.filter-row { display: flex; gap: 12rpx; }

.filter-tag {
  font-size: 24rpx; color: #666; padding: 8rpx 20rpx;
  border-radius: 20rpx; background: #f5f5f5;
}
.filter-tag.active { background: #07c160; color: #fff; }

.record-list { height: calc(100vh - 100rpx); padding: 16rpx 24rpx; }

.record-card {
  background: #fff; border-radius: 12rpx; padding: 20rpx; margin-bottom: 12rpx;
}

.record-header { display: flex; justify-content: space-between; align-items: center; }

.cat-name { font-size: 30rpx; font-weight: 600; color: #333; }

.record-status {
  font-size: 24rpx; padding: 4rpx 16rpx; border-radius: 12rpx;
  font-weight: 500;
}

.status-PRE_SURGERY { background: #FFF3E0; color: #FF9500; }
.status-IN_SURGERY { background: #E3F2FD; color: #409EFF; }
.status-POST_SURGERY { background: #E8F5E9; color: #07c160; }
.status-RECOVERING { background: #E8F5E9; color: #07c160; }
.status-RECOVERED { background: #F5F5F5; color: #999; }

.record-info {
  display: flex; gap: 24rpx; margin-top: 12rpx;
}

.info-item { font-size: 24rpx; color: #666; }

.record-date { font-size: 24rpx; color: #999; display: block; margin-top: 8rpx; }

.fab {
  position: fixed; right: 40rpx; bottom: 120rpx;
  width: 96rpx; height: 96rpx; border-radius: 50%;
  background: #07c160; display: flex; align-items: center; justify-content: center;
  box-shadow: 0 4rpx 16rpx rgba(7, 193, 96, 0.4); z-index: 100;
}
.fab-icon { font-size: 48rpx; color: #fff; font-weight: 300; }

.empty { display: flex; flex-direction: column; align-items: center; padding-top: 160rpx; color: #999; }
.empty-emoji { font-size: 80rpx; margin-bottom: 16rpx; }
</style>
