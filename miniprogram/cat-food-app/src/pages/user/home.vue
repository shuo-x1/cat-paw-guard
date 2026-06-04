<template>
  <view class="home-page">
    <!-- ==================== 未登录: 角色选择界面 ==================== -->
    <view v-if="!userStore.isLoggedIn" class="role-page">
      <view class="role-header">
        <view class="logo-circle"><text class="logo-icon">🐾</text></view>
        <text class="role-title">猫爪守护</text>
        <text class="role-subtitle">低成本流浪猫便利救助站平台</text>
        <text class="role-event">美团首届 AI Hackathon 参赛项目</text>
      </view>

      <view class="role-section-title">
        <text class="section-text">选择您的身份</text>
      </view>

      <view class="role-list">
        <view class="role-card user" @click="selectRole('user')">
          <view class="role-icon-wrap user-bg"><text class="role-icon">😺</text></view>
          <view class="role-info">
            <text class="role-name">普通用户</text>
            <text class="role-desc">扫码购粮 · 公益打卡 · 领取优惠券</text>
            <text class="role-tag">无需审核，即可使用</text>
          </view>
          <text class="arrow">›</text>
        </view>

        <view class="role-card rider" @click="selectRole('rider')">
          <view class="role-icon-wrap rider-bg"><text class="role-icon">🏍️</text></view>
          <view class="role-info">
            <text class="role-name">美团骑手</text>
            <text class="role-desc">补货配送 · 站点巡检 · 智能派单</text>
            <text class="role-tag verify-tag">需绑定骑手身份</text>
          </view>
          <text class="arrow">›</text>
        </view>

        <view class="role-card hospital" @click="selectRole('hospital')">
          <view class="role-icon-wrap hospital-bg"><text class="role-icon">👨‍⚕️</text></view>
          <view class="role-info">
            <text class="role-name">医护人员</text>
            <text class="role-desc">猫箱管理 · 绝育记录 · AI健康识别</text>
            <text class="role-tag verify-tag">需宠物医院认证</text>
          </view>
          <text class="arrow">›</text>
        </view>

        <view class="role-card admin" @click="selectRole('admin')">
          <view class="role-icon-wrap admin-bg"><text class="role-icon">⚙️</text></view>
          <view class="role-info">
            <text class="role-name">管理员</text>
            <text class="role-desc">权限分配 · 资金透明 · 站点运维</text>
            <text class="role-tag verify-tag">需系统授权</text>
          </view>
          <text class="arrow">›</text>
        </view>
      </view>

      <view class="role-tip">
        <text class="tip-text">选择身份后将进行登录验证，不同身份拥有不同权限</text>
      </view>
    </view>

    <!-- ==================== 已登录用户: 正常首页 ==================== -->
    <template v-else-if="userStore.isUser">
      <view class="search-bar">
        <view class="search-input" @click="goSearch">
          <text class="search-icon">🔍</text>
          <text class="search-placeholder">搜索站点、猫粮品牌...</text>
        </view>
      </view>

      <view class="banner-section">
        <swiper class="banner-swiper" indicator-dots autoplay circular>
          <swiper-item><view class="banner-item banner-1"><text class="banner-title">🐾 猫爪守护</text><text class="banner-desc">低成本流浪猫便利救助站</text></view></swiper-item>
          <swiper-item><view class="banner-item banner-2"><text class="banner-title">📍 信箱式救助站</text><text class="banner-desc">体积小·易部署·低成本</text></view></swiper-item>
          <swiper-item><view class="banner-item banner-3"><text class="banner-title">🎯 公益打卡</text><text class="banner-desc">投喂打卡赢积分兑好券</text></view></swiper-item>
          <swiper-item><view class="banner-item banner-4"><text class="banner-title">💰 资金透明</text><text class="banner-desc">募捐全流程可追溯</text></view></swiper-item>
        </swiper>
      </view>

      <view class="func-grid">
        <view class="func-item" @click="goScan"><view class="func-icon scan-bg"><text>📷</text></view><text class="func-text">扫码购粮</text></view>
        <view class="func-item" @click="goStation"><view class="func-icon station-bg"><text>📍</text></view><text class="func-text">附近站点</text></view>
        <view class="func-item" @click="goCheckin"><view class="func-icon checkin-bg"><text>✅</text></view><text class="func-text">公益打卡</text></view>
        <view class="func-item" @click="goDonate"><view class="func-icon donate-bg"><text>💝</text></view><text class="func-text">公益募捐</text></view>
      </view>

      <view class="func-grid">
        <view class="func-item" @click="goCatRegister"><view class="func-icon cat-bg"><text>🐱</text></view><text class="func-text">猫咪登记</text></view>
        <view class="func-item" @click="goCoupon"><view class="func-icon coupon-bg"><text>🎫</text></view><text class="func-text">优惠券</text></view>
        <view class="func-item" @click="goOrder"><view class="func-icon order-bg"><text>📋</text></view><text class="func-text">我的订单</text></view>
        <view class="func-item" @click="goCamera"><view class="func-icon camera-bg"><text>📹</text></view><text class="func-text">看猫咪</text></view>
      </view>

      <!-- 公益积分卡片 -->
      <view class="points-card" @click="goCheckin">
        <view class="points-left"><text class="points-icon">🏆</text><text class="points-text">公益积分</text></view>
        <view class="points-right"><text class="points-num">{{ userStore.charityPoints }}</text><text class="points-unit">分</text></view>
      </view>

      <!-- 热门猫粮 -->
      <view class="section">
        <view class="section-header">
          <text class="section-title">🔥 热门猫粮</text>
          <text class="section-more" @click="goScan">查看更多 ›</text>
        </view>
        <view class="product-list">
          <view class="product-card" v-for="item in products" :key="item.id" @click="goPay(item)">
            <view class="product-img">{{ item.brand[0] }}</view>
            <view class="product-info">
              <text class="product-name">{{ item.name }}</text>
              <text class="product-type">{{ item.type }} · {{ item.weight }}</text>
              <view class="product-bottom">
                <text class="product-price">¥{{ item.price }}</text>
                <text class="product-stock">库存 {{ item.stock }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>
    </template>
  </view>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { onShow, onReady } from '@dcloudio/uni-app'
import { getProducts } from '@/api/index.js'
import { useUserStore } from '@/stores/user.js'

const userStore = useUserStore()
const products = ref([])
let isFirstShow = true

// onMounted: 加载数据
onMounted(() => {
  if (userStore.isLoggedIn && userStore.isUser) {
    loadProducts()
  }
})

// onReady: 页面渲染完成后才操作 tabBar，避免 timeout
onReady(() => {
  nextTick(() => {
    syncTabBar()
  })
})

// onShow: 非首次显示时同步 tabBar 状态
onShow(() => {
  if (isFirstShow) {
    isFirstShow = false
    return // 首次由 onReady 处理
  }
  syncTabBar()
})

const syncTabBar = () => {
  try {
    if (!userStore.isLoggedIn) {
      uni.hideTabBar({ animation: false })
    } else if (userStore.isUser) {
      uni.showTabBar({ animation: false })
      if (!products.value.length) {
        loadProducts()
      }
    } else {
      redirectToRoleHome()
    }
  } catch (e) {
    console.log('tabBar操作异常:', e)
  }
}

const loadProducts = async () => {
  try { products.value = await getProducts() } catch(e) { console.error('获取产品失败:', e) }
}

const redirectToRoleHome = () => {
  const role = userStore.userRole
  const roleHomeMap = {
    rider: '/pages/rider/home',
    hospital: '/pages/hospital/home',
    admin: '/pages/admin/home'
  }
  const targetUrl = roleHomeMap[role]
  if (targetUrl) {
    uni.reLaunch({ url: targetUrl })
  }
}

const selectRole = (role) => {
  uni.navigateTo({ url: '/pages/login/index?role=' + role })
}

const goSearch = () => uni.showToast({ title: '搜索功能开发中', icon: 'none' })
const goScan = () => uni.switchTab({ url: '/pages/user/scan' })
const goStation = () => uni.navigateTo({ url: '/pages/user/station' })
const goCheckin = () => uni.navigateTo({ url: '/pages/user/checkin' })
const goDonate = () => uni.navigateTo({ url: '/pages/user/donate' })
const goCatRegister = () => uni.navigateTo({ url: '/pages/user/cat-register' })
const goCoupon = () => uni.switchTab({ url: '/pages/user/coupon' })
const goOrder = () => uni.switchTab({ url: '/pages/user/order' })
const goCamera = () => uni.navigateTo({ url: '/pages/user/camera' })
const goPay = (item) => uni.navigateTo({ url: '/pages/user/pay?id=' + item.id })
</script>

<style scoped>
/* ===== 角色选择样式（未登录） ===== */
.role-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #FFD100 0%, #FFA500 40%, #F5F5F5 100%);
  padding: 0 40rpx 60rpx;
}
.role-header { text-align: center; padding-top: 100rpx; margin-bottom: 40rpx; }
.logo-circle {
  width: 140rpx; height: 140rpx; background: white; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto 24rpx; box-shadow: 0 8rpx 32rpx rgba(0,0,0,0.15);
}
.logo-icon { font-size: 72rpx; }
.role-title { font-size: 48rpx; font-weight: bold; color: #333; display: block; margin-bottom: 8rpx; }
.role-subtitle { font-size: 28rpx; color: #666; display: block; }
.role-event { font-size: 22rpx; color: #FF6B00; margin-top: 8rpx; padding: 4rpx 16rpx; background: rgba(255,107,0,0.1); border-radius: 20rpx; }
.role-section-title { margin-bottom: 24rpx; }
.section-text { font-size: 32rpx; font-weight: bold; color: #333; }
.role-list { display: flex; flex-direction: column; gap: 20rpx; }
.role-card {
  background: white; border-radius: 24rpx; padding: 32rpx;
  display: flex; align-items: center; gap: 24rpx;
  box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.08);
}
.role-card:active { transform: scale(0.98); }
.role-card.user { border-left: 8rpx solid #FFD100; }
.role-card.rider { border-left: 8rpx solid #FF6B00; }
.role-card.hospital { border-left: 8rpx solid #07C160; }
.role-card.admin { border-left: 8rpx solid #409EFF; }
.role-icon-wrap {
  width: 88rpx; height: 88rpx; border-radius: 50%;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.user-bg { background: #FFF8E1; }
.rider-bg { background: #FFF3E0; }
.hospital-bg { background: #E8F5E9; }
.admin-bg { background: #E3F2FD; }
.role-icon { font-size: 44rpx; }
.role-info { flex: 1; }
.role-name { font-size: 32rpx; font-weight: bold; color: #333; display: block; margin-bottom: 6rpx; }
.role-desc { font-size: 24rpx; color: #666; display: block; margin-bottom: 6rpx; }
.role-tag { font-size: 22rpx; color: #07C160; padding: 2rpx 12rpx; background: #E8F5E9; border-radius: 8rpx; }
.verify-tag { color: #E6A23C; background: #FDF6EC; }
.arrow { font-size: 40rpx; color: #CCC; flex-shrink: 0; }
.role-tip { margin-top: 40rpx; text-align: center; }
.tip-text { font-size: 24rpx; color: #999; }

/* ===== 首页样式（已登录） ===== */
.search-bar { padding: 20rpx 32rpx; }
.search-input { height: 72rpx; background: #F5F5F5; border-radius: 36rpx; display: flex; align-items: center; padding: 0 24rpx; gap: 12rpx; }
.search-icon { font-size: 28rpx; }
.search-placeholder { font-size: 28rpx; color: #999; }
.banner-section { padding: 0 32rpx; }
.banner-swiper { height: 260rpx; border-radius: 20rpx; overflow: hidden; }
.banner-item { height: 100%; display: flex; flex-direction: column; align-items: center; justify-content: center; border-radius: 20rpx; }
.banner-1 { background: linear-gradient(135deg, #FFD100, #FFA500); }
.banner-2 { background: linear-gradient(135deg, #07C160, #00B894); }
.banner-3 { background: linear-gradient(135deg, #FF6B00, #FF8F00); }
.banner-4 { background: linear-gradient(135deg, #409EFF, #66B1FF); }
.banner-title { font-size: 36rpx; font-weight: bold; color: white; }
.banner-desc { font-size: 24rpx; color: rgba(255,255,255,0.9); margin-top: 8rpx; }
.func-grid { display: flex; justify-content: space-around; padding: 24rpx 32rpx 0; }
.func-item { display: flex; flex-direction: column; align-items: center; gap: 10rpx; }
.func-icon { width: 88rpx; height: 88rpx; border-radius: 24rpx; display: flex; align-items: center; justify-content: center; font-size: 36rpx; }
.scan-bg { background: #FFF8E1; } .station-bg { background: #E3F2FD; } .checkin-bg { background: #FFF3E0; } .donate-bg { background: #FCE4EC; }
.cat-bg { background: #E8F5E9; } .coupon-bg { background: #F3E5F5; } .order-bg { background: #E0F7FA; } .camera-bg { background: #E8EAF6; }
.func-text { font-size: 22rpx; color: #666; }
.points-card { margin: 24rpx 32rpx; background: linear-gradient(135deg, #FF6B00, #FFA500); border-radius: 20rpx; padding: 28rpx 36rpx; display: flex; justify-content: space-between; align-items: center; }
.points-left { display: flex; align-items: center; gap: 12rpx; }
.points-icon { font-size: 40rpx; }
.points-text { font-size: 28rpx; color: white; }
.points-right { display: flex; align-items: baseline; gap: 4rpx; }
.points-num { font-size: 48rpx; font-weight: bold; color: white; }
.points-unit { font-size: 24rpx; color: rgba(255,255,255,0.8); }
.section { padding: 20rpx 32rpx; }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24rpx; }
.section-title { font-size: 34rpx; font-weight: bold; color: #333; }
.section-more { font-size: 26rpx; color: #999; }
.product-list { display: flex; flex-direction: column; gap: 20rpx; }
.product-card { display: flex; gap: 24rpx; background: white; border-radius: 20rpx; padding: 24rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.product-img { width: 140rpx; height: 140rpx; background: #FFF8E1; border-radius: 16rpx; display: flex; align-items: center; justify-content: center; font-size: 44rpx; font-weight: bold; color: #FFA500; flex-shrink: 0; }
.product-info { flex: 1; display: flex; flex-direction: column; justify-content: space-between; }
.product-name { font-size: 28rpx; font-weight: bold; color: #333; }
.product-type { font-size: 24rpx; color: #999; }
.product-bottom { display: flex; justify-content: space-between; align-items: center; }
.product-price { font-size: 32rpx; font-weight: bold; color: #FF6B00; }
.product-stock { font-size: 22rpx; color: #999; }
</style>
