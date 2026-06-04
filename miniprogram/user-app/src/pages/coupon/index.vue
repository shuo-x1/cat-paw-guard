<template>
  <view class="coupon-page">
    <!-- 优惠券标签 -->
    <view class="tabs">
      <view 
        class="tab-item" 
        v-for="tab in tabs" 
        :key="tab.value"
        :class="{ active: currentTab === tab.value }"
        @tap="switchTab(tab.value)"
      >
        <text>{{ tab.label }}</text>
      </view>
    </view>

    <!-- 可领取优惠券 -->
    <view class="section" v-if="currentTab === 'available'">
      <text class="section-title">领券中心</text>
      <view class="coupon-card available" v-for="coupon in availableCoupons" :key="coupon._id">
        <view class="coupon-left">
          <text class="coupon-symbol">¥</text>
          <text class="coupon-amount">{{ coupon.amount }}</text>
        </view>
        <view class="coupon-center">
          <text class="coupon-title">{{ coupon.title }}</text>
          <text class="coupon-desc">{{ coupon.description }}</text>
          <text class="coupon-condition">满{{ coupon.minAmount }}可用</text>
        </view>
        <view class="coupon-right">
          <text class="claim-btn" @tap="claimCoupon(coupon)">领取</text>
        </view>
      </view>
      <view class="empty" v-if="availableCoupons.length === 0">
        <text class="empty-emoji">🎫</text>
        <text>暂无可领取的优惠券</text>
      </view>
    </view>

    <!-- 我的优惠券 -->
    <view class="section" v-else>
      <view class="coupon-card" v-for="coupon in myCoupons" :key="coupon._id" :class="{ 'used': coupon.status === 'USED', 'expired': coupon.status === 'EXPIRED' }">
        <view class="coupon-left">
          <text class="coupon-symbol">¥</text>
          <text class="coupon-amount">{{ coupon.amount || coupon.discount }}</text>
        </view>
        <view class="coupon-center">
          <text class="coupon-title">{{ coupon.title }}</text>
          <text class="coupon-desc">{{ coupon.description }}</text>
          <text class="coupon-time">有效期: {{ formatDate(coupon.endTime) }}</text>
        </view>
        <view class="coupon-right">
          <text class="coupon-status" v-if="coupon.status === 'USED'">已使用</text>
          <text class="coupon-status" v-else-if="coupon.status === 'EXPIRED'">已过期</text>
          <text class="use-btn" v-else @tap="goUse">去使用</text>
        </view>
      </view>
      <view class="empty" v-if="myCoupons.length === 0">
        <text class="empty-emoji">🎫</text>
        <text>暂无优惠券</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { couponApi } from '../../api/index.js'

const tabs = ref([
  { label: '可领取', value: 'available' },
  { label: '未使用', value: 'ACTIVE' },
  { label: '已使用', value: 'USED' },
  { label: '已过期', value: 'EXPIRED' }
])

const currentTab = ref('available')
const availableCoupons = ref([])
const myCoupons = ref([])

async function loadData() {
  if (currentTab.value === 'available') {
    try {
      const res = await couponApi.getAvailableCoupons()
      if (res.code === 0) {
        availableCoupons.value = res.data
      }
    } catch (e) {
      console.log('加载可领券失败')
    }
  } else {
    try {
      const res = await couponApi.getUserCoupons(currentTab.value)
      if (res.code === 0) {
        myCoupons.value = res.data
      }
    } catch (e) {
      console.log('加载我的券失败')
    }
  }
}

function switchTab(value) {
  currentTab.value = value
  loadData()
}

async function claimCoupon(coupon) {
  try {
    const res = await couponApi.claimCoupon(coupon._id)
    if (res.code === 0) {
      uni.showToast({ title: '领取成功', icon: 'success' })
      loadData()
    } else {
      uni.showToast({ title: res.message || '领取失败', icon: 'none' })
    }
  } catch (e) {
    uni.showToast({ title: '领取失败', icon: 'none' })
  }
}

function goUse() {
  uni.switchTab({ url: '/pages/scan/index' })
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

onMounted(() => {
  loadData()
})

onPullDownRefresh(() => {
  loadData().finally(() => uni.stopPullDownRefresh())
})
</script>

<style lang="scss" scoped>
.coupon-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.tabs {
  display: flex;
  background: #fff;
  padding: 0 12rpx;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 24rpx 0;
  font-size: 28rpx;
  color: #666;
  position: relative;
}

.tab-item.active {
  color: #333;
  font-weight: 600;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 48rpx;
  height: 4rpx;
  background: #FFD100;
  border-radius: 2rpx;
}

.section {
  padding: 24rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #333;
  display: block;
  margin-bottom: 20rpx;
}

.coupon-card {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 16rpx;
  overflow: hidden;
  margin-bottom: 16rpx;
}

.coupon-card.used, .coupon-card.expired {
  opacity: 0.6;
}

.coupon-left {
  width: 180rpx;
  display: flex;
  align-items: baseline;
  justify-content: center;
  padding: 28rpx 0;
  background: #FFF3CC;
}

.available .coupon-left {
  background: linear-gradient(135deg, #FFD100, #FF9500);
}

.coupon-symbol {
  font-size: 28rpx;
  color: #FF6B35;
  font-weight: 600;
}

.available .coupon-symbol {
  color: #333;
}

.coupon-amount {
  font-size: 56rpx;
  font-weight: 700;
  color: #FF6B35;
}

.available .coupon-amount {
  color: #333;
}

.coupon-center {
  flex: 1;
  padding: 20rpx;
}

.coupon-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  display: block;
}

.coupon-desc {
  font-size: 24rpx;
  color: #999;
  display: block;
  margin-top: 4rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.coupon-condition, .coupon-time {
  font-size: 22rpx;
  color: #999;
  display: block;
  margin-top: 8rpx;
}

.coupon-right {
  padding: 20rpx 24rpx;
  flex-shrink: 0;
}

.claim-btn {
  background: #FFD100;
  color: #333;
  font-weight: 600;
  font-size: 26rpx;
  padding: 12rpx 28rpx;
  border-radius: 28rpx;
}

.use-btn {
  background: #07c160;
  color: #fff;
  font-weight: 600;
  font-size: 26rpx;
  padding: 12rpx 28rpx;
  border-radius: 28rpx;
}

.coupon-status {
  font-size: 26rpx;
  color: #999;
}

.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 160rpx;
  color: #999;
  font-size: 28rpx;
}

.empty-emoji {
  font-size: 80rpx;
  margin-bottom: 16rpx;
}
</style>
