<template>
  <view class="home-page">
    <!-- 顶部搜索栏 -->
    <view class="header">
      <view class="search-bar" @tap="goSearch">
        <text class="search-icon">🔍</text>
        <text class="search-placeholder">搜索猫粮品牌、类型...</text>
      </view>
    </view>

    <!-- Banner 轮播 -->
    <swiper class="banner" indicator-dots indicator-color="rgba(255,255,255,0.5)" indicator-active-color="#FFD100" autoplay circular :interval="4000">
      <swiper-item v-for="(banner, index) in banners" :key="index">
        <view class="banner-item" :style="{ background: banner.bgColor }">
          <view class="banner-text">
            <text class="banner-title">{{ banner.title }}</text>
            <text class="banner-desc">{{ banner.desc }}</text>
          </view>
          <text class="banner-emoji">{{ banner.emoji }}</text>
        </view>
      </swiper-item>
    </swiper>

    <!-- 快捷功能入口 -->
    <view class="quick-actions">
      <view class="action-item" @tap="goScan">
        <view class="action-icon scan-icon">
          <text>📷</text>
        </view>
        <text class="action-label">扫码购粮</text>
      </view>
      <view class="action-item" @tap="goCoupons">
        <view class="action-icon coupon-icon">
          <text>🎫</text>
        </view>
        <text class="action-label">领券中心</text>
      </view>
      <view class="action-item" @tap="goOrders">
        <view class="action-icon order-icon">
          <text>📋</text>
        </view>
        <text class="action-label">我的订单</text>
      </view>
      <view class="action-item" @tap="goNearby">
        <view class="action-icon nearby-icon">
          <text>📍</text>
        </view>
        <text class="action-label">附近站点</text>
      </view>
    </view>

    <!-- 附近站点 -->
    <view class="section">
      <view class="section-header">
        <text class="section-title">附近站点</text>
        <text class="section-more" @tap="goNearby">查看全部 ></text>
      </view>
      <scroll-view scroll-x class="station-scroll">
        <view class="station-card" v-for="station in nearbyStations" :key="station._id" @tap="goStationDetail(station._id)">
          <view class="station-img">
            <text class="station-emoji">🏠</text>
          </view>
          <view class="station-info">
            <text class="station-name">{{ station.name }}</text>
            <text class="station-addr">{{ station.address }}</text>
            <view class="station-tags">
              <text class="tag" v-for="tag in station.tags" :key="tag">{{ tag }}</text>
            </view>
          </view>
          <view class="station-distance">
            <text>{{ station.distance }}</text>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 热门猫粮推荐 -->
    <view class="section">
      <view class="section-header">
        <text class="section-title">热门猫粮</text>
        <text class="section-more" @tap="goProductList">更多推荐 ></text>
      </view>
      <view class="product-grid">
        <view class="product-card" v-for="product in hotProducts" :key="product._id" @tap="goProductDetail(product._id)">
          <view class="product-img">
            <text class="product-emoji">{{ product.emoji || '🐱' }}</text>
          </view>
          <view class="product-info">
            <text class="product-name">{{ product.name }}</text>
            <text class="product-type">{{ product.typeName }}</text>
            <view class="product-price-row">
              <text class="product-price">¥{{ product.price }}</text>
              <text class="product-original" v-if="product.originalPrice">¥{{ product.originalPrice }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 新人专享 -->
    <view class="section" v-if="showNewUser">
      <view class="new-user-card" @tap="goCoupons">
        <view class="new-user-left">
          <text class="new-user-title">新人专享福利</text>
          <text class="new-user-desc">首次购粮立减5元，更多优惠券等你领</text>
        </view>
        <view class="new-user-right">
          <text class="new-user-btn">立即领取</text>
        </view>
      </view>
    </view>

    <!-- 底部安全区域 -->
    <view class="safe-bottom"></view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { productApi, stationApi } from '../../api/index.js'
import { useUserStore } from '../../stores/user.js'

const userStore = useUserStore()

const banners = ref([
  { title: '关爱流浪猫', desc: '扫码购粮，温暖每一个小生命', bgColor: 'linear-gradient(135deg, #FFD100, #FF9500)', emoji: '🐱' },
  { title: '新品上线', desc: '皇家幼猫粮 首单立减10元', bgColor: 'linear-gradient(135deg, #07c160, #0a9d3e)', emoji: '🆕' },
  { title: '绝育公益', desc: 'TNR计划 为流浪猫绝育助力', bgColor: 'linear-gradient(135deg, #FF6B35, #FF3B30)', emoji: '❤️' }
])

const nearbyStations = ref([
  { _id: '1', name: '望京猫粮站', address: '望京SOHO T1', distance: '350m', tags: ['24H', '干粮'] },
  { _id: '2', name: '朝阳公园站', address: '朝阳公园南门', distance: '800m', tags: ['湿粮', '零食'] },
  { _id: '3', name: '三里屯站', address: '三里屯太古里', distance: '1.2km', tags: ['全品类'] }
])

const hotProducts = ref([
  { _id: '1', name: '皇家幼猫粮 K36', typeName: '干粮 · 幼猫', price: '12.9', originalPrice: '18.0', emoji: '🐱' },
  { _id: '2', name: '伟嘉成猫湿粮包', typeName: '湿粮 · 成猫', price: '5.9', originalPrice: '8.0', emoji: '🐟' },
  { _id: '3', name: '冻干鸡肉粒', typeName: '零食 · 全年龄', price: '9.9', originalPrice: '15.0', emoji: '🍗' },
  { _id: '4', name: '营养化毛膏', typeName: '保健品 · 成猫', price: '8.5', originalPrice: '12.0', emoji: '💊' }
])

const showNewUser = ref(true)

// 加载首页数据
async function loadHomeData() {
  try {
    // 获取推荐商品
    const productRes = await productApi.getRecommendProducts()
    if (productRes.code === 0) {
      hotProducts.value = productRes.data
    }
  } catch (e) {
    console.log('使用本地默认数据')
  }

  try {
    // 获取位置后查询附近站点
    const locRes = await getLocation()
    if (locRes) {
      const stationRes = await stationApi.getNearbyStations(locRes.latitude, locRes.longitude)
      if (stationRes.code === 0) {
        nearbyStations.value = stationRes.data
      }
    }
  } catch (e) {
    console.log('位置获取失败，使用默认站点')
  }
}

function getLocation() {
  return new Promise((resolve) => {
    wx.getLocation({
      type: 'gcj02',
      success: (res) => resolve(res),
      fail: () => resolve(null)
    })
  })
}

// 导航方法
function goScan() {
  uni.navigateTo({ url: '/pages/scan/index' })
}

function goCoupons() {
  uni.switchTab({ url: '/pages/coupon/index' })
}

function goOrders() {
  uni.switchTab({ url: '/pages/order/index' })
}

function goNearby() {
  uni.navigateTo({ url: '/pages/station/list' })
}

function goSearch() {
  uni.navigateTo({ url: '/pages/search/index' })
}

function goStationDetail(id) {
  uni.navigateTo({ url: `/pages/station/detail?id=${id}` })
}

function goProductDetail(id) {
  uni.navigateTo({ url: `/pages/product/detail?id=${id}` })
}

function goProductList() {
  uni.navigateTo({ url: '/pages/product/list' })
}

// 下拉刷新
onPullDownRefresh(() => {
  loadHomeData().finally(() => {
    uni.stopPullDownRefresh()
  })
})

onMounted(() => {
  loadHomeData()
  showNewUser.value = !userStore.isLoggedIn
})
</script>

<style lang="scss" scoped>
.home-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.header {
  padding: 24rpx 24rpx 16rpx;
  background: #FFD100;
}

.search-bar {
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 36rpx;
  padding: 16rpx 24rpx;
  
  .search-icon {
    font-size: 28rpx;
    margin-right: 12rpx;
  }
  
  .search-placeholder {
    color: #999;
    font-size: 28rpx;
  }
}

.banner {
  height: 280rpx;
  margin: 16rpx 24rpx;
  border-radius: 16rpx;
  overflow: hidden;
}

.banner-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 40rpx;
  height: 100%;
  border-radius: 16rpx;
}

.banner-text {
  display: flex;
  flex-direction: column;
}

.banner-title {
  font-size: 40rpx;
  font-weight: 700;
  color: #fff;
  margin-bottom: 12rpx;
}

.banner-desc {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.9);
}

.banner-emoji {
  font-size: 80rpx;
}

.quick-actions {
  display: flex;
  justify-content: space-around;
  padding: 32rpx 24rpx;
  background: #fff;
  margin: 0 24rpx;
  border-radius: 16rpx;
  margin-top: -16rpx;
  position: relative;
  z-index: 1;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.action-icon {
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40rpx;
  margin-bottom: 12rpx;
}

.scan-icon { background: rgba(255, 209, 0, 0.15); }
.coupon-icon { background: rgba(255, 107, 53, 0.15); }
.order-icon { background: rgba(7, 193, 96, 0.15); }
.nearby-icon { background: rgba(64, 158, 255, 0.15); }

.action-label {
  font-size: 24rpx;
  color: #333;
}

.section {
  margin-top: 24rpx;
  padding: 0 24rpx;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 34rpx;
  font-weight: 700;
  color: #333;
}

.section-more {
  font-size: 26rpx;
  color: #999;
}

.station-scroll {
  white-space: nowrap;
}

.station-card {
  display: inline-flex;
  align-items: center;
  background: #fff;
  border-radius: 16rpx;
  padding: 20rpx;
  margin-right: 20rpx;
  width: 520rpx;
  white-space: normal;
  vertical-align: top;
}

.station-img {
  width: 80rpx;
  height: 80rpx;
  border-radius: 12rpx;
  background: rgba(255, 209, 0, 0.15);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36rpx;
  margin-right: 20rpx;
  flex-shrink: 0;
}

.station-info {
  flex: 1;
  overflow: hidden;
}

.station-name {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.station-addr {
  font-size: 24rpx;
  color: #999;
  display: block;
  margin-top: 4rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.station-tags {
  display: flex;
  gap: 8rpx;
  margin-top: 8rpx;
  
  .tag {
    font-size: 20rpx;
    color: #FFD100;
    background: rgba(255, 209, 0, 0.1);
    padding: 2rpx 12rpx;
    border-radius: 4rpx;
  }
}

.station-distance {
  font-size: 24rpx;
  color: #07c160;
  margin-left: 16rpx;
  flex-shrink: 0;
}

.product-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.product-card {
  width: calc(50% - 8rpx);
  background: #fff;
  border-radius: 16rpx;
  overflow: hidden;
}

.product-img {
  height: 200rpx;
  background: linear-gradient(135deg, #FFF9E0, #FFF3CC);
  display: flex;
  align-items: center;
  justify-content: center;
}

.product-emoji {
  font-size: 64rpx;
}

.product-info {
  padding: 16rpx;
}

.product-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-type {
  font-size: 22rpx;
  color: #999;
  display: block;
  margin-top: 4rpx;
}

.product-price-row {
  display: flex;
  align-items: baseline;
  gap: 8rpx;
  margin-top: 8rpx;
}

.product-price {
  font-size: 32rpx;
  font-weight: 700;
  color: #FF6B35;
}

.product-original {
  font-size: 22rpx;
  color: #ccc;
  text-decoration: line-through;
}

.new-user-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: linear-gradient(135deg, #FFD100, #FF9500);
  border-radius: 16rpx;
  padding: 32rpx;
}

.new-user-left {
  flex: 1;
}

.new-user-title {
  font-size: 34rpx;
  font-weight: 700;
  color: #333;
  display: block;
}

.new-user-desc {
  font-size: 24rpx;
  color: rgba(0, 0, 0, 0.6);
  display: block;
  margin-top: 8rpx;
}

.new-user-btn {
  background: #333;
  color: #FFD100;
  font-size: 26rpx;
  font-weight: 600;
  padding: 16rpx 32rpx;
  border-radius: 36rpx;
}

.safe-bottom {
  height: 120rpx;
}
</style>
