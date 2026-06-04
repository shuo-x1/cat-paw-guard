<template>
  <view class="scan-page">
    <!-- 扫码区域 -->
    <view class="scan-container" v-if="!scanned">
      <camera
        class="scan-camera"
        mode="scanCode"
        device-position="back"
        flash="auto"
        @scanCode="onScanCode"
        @error="onCameraError"
      ></camera>
      <view class="scan-overlay">
        <view class="scan-frame">
          <view class="scan-line"></view>
        </view>
        <text class="scan-tip">将二维码放入框内，即可自动扫描</text>
      </view>
    </view>

    <!-- 扫码失败手动输入 -->
    <view class="manual-input" v-if="!scanned">
      <text class="manual-label">无法扫码？手动输入站点编码：</text>
      <view class="input-row">
        <input class="station-input" v-model="stationCode" placeholder="请输入站点编码" />
        <button class="confirm-btn" @tap="confirmStation">确认</button>
      </view>
    </view>

    <!-- 扫码结果 -->
    <view class="scan-result" v-if="scanned">
      <!-- 站点信息 -->
      <view class="result-header">
        <text class="result-emoji">🏠</text>
        <view class="result-info">
          <text class="result-station">{{ stationInfo.name }}</text>
          <text class="result-addr">{{ stationInfo.address }}</text>
        </view>
      </view>

      <!-- 商品列表 -->
      <view class="product-list">
        <view class="product-item" v-for="product in products" :key="product._id" @tap="selectProduct(product)">
          <view class="product-left">
            <text class="product-emoji">{{ product.emoji || '🐱' }}</text>
            <view class="product-detail">
              <text class="product-name">{{ product.name }}</text>
              <text class="product-type">{{ product.typeName }}</text>
              <view class="price-row">
                <text class="product-price">¥{{ product.price }}</text>
                <text class="product-stock" :class="{ 'low-stock': product.stock < 5 }">
                  库存: {{ product.stock }}
                </text>
              </view>
            </view>
          </view>
          <view class="product-action">
            <view class="quantity-control" v-if="product.selected">
              <text class="btn-minus" @tap.stop="changeQuantity(product, -1)">-</text>
              <text class="quantity-num">{{ product.quantity }}</text>
              <text class="btn-plus" @tap.stop="changeQuantity(product, 1)">+</text>
            </view>
            <text class="add-btn" v-else @tap.stop="addProduct(product)">选购</text>
          </view>
        </view>
      </view>

      <!-- 可用优惠券 -->
      <view class="coupon-section" v-if="availableCoupons.length > 0">
        <text class="section-title">可用优惠券</text>
        <view class="coupon-item" v-for="coupon in availableCoupons" :key="coupon._id" @tap="selectCoupon(coupon)">
          <view class="coupon-left" :class="{ 'coupon-selected': selectedCoupon && selectedCoupon._id === coupon._id }">
            <text class="coupon-amount">¥{{ coupon.amount }}</text>
            <text class="coupon-condition">满{{ coupon.minAmount }}可用</text>
          </view>
          <view class="coupon-right">
            <text class="coupon-title">{{ coupon.title }}</text>
            <text class="coupon-expire">{{ coupon.expireText }}</text>
          </view>
        </view>
      </view>

      <!-- 底部结算栏 -->
      <view class="bottom-bar">
        <view class="bar-left">
          <text class="total-label">合计:</text>
          <text class="total-price">¥{{ totalPrice }}</text>
          <text class="discount-info" v-if="discountAmount > 0">已优惠 ¥{{ discountAmount }}</text>
        </view>
        <button class="pay-btn" @tap="goPay" :disabled="!canPay">
          去支付 ({{ selectedCount }}件)
        </button>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { productApi, orderApi, couponApi } from '../../api/index.js'
import { useUserStore } from '../../stores/user.js'

const userStore = useUserStore()

const scanned = ref(false)
const stationCode = ref('')
const stationInfo = ref({})
const products = ref([])
const availableCoupons = ref([])
const selectedCoupon = ref(null)

// 计算选中商品
const selectedProducts = computed(() => products.value.filter(p => p.selected && p.quantity > 0))
const selectedCount = computed(() => selectedProducts.value.reduce((sum, p) => sum + p.quantity, 0))
const totalPrice = computed(() => {
  const total = selectedProducts.value.reduce((sum, p) => sum + p.price * p.quantity, 0)
  return (total - discountAmount.value).toFixed(2)
})
const discountAmount = computed(() => {
  if (!selectedCoupon.value) return 0
  return selectedCoupon.value.amount || 0
})
const canPay = computed(() => selectedCount.value > 0)

// 扫码回调
function onScanCode(e) {
  const code = e.detail.result
  handleScanResult(code)
}

// 相机错误
function onCameraError(e) {
  console.error('相机错误:', e)
  uni.showToast({ title: '相机权限异常，请手动输入', icon: 'none' })
}

// 手动输入站点编码
async function confirmStation() {
  if (!stationCode.value) {
    uni.showToast({ title: '请输入站点编码', icon: 'none' })
    return
  }
  await handleScanResult(stationCode.value)
}

// 处理扫码结果
async function handleScanResult(code) {
  uni.showLoading({ title: '加载中...' })
  try {
    const res = await orderApi.scanAndOrder(code)
    if (res.code === 0) {
      scanned.value = true
      stationInfo.value = res.data.station
      products.value = res.data.products.map(p => ({
        ...p,
        selected: false,
        quantity: 0
      }))
      // 加载可用优惠券
      loadCoupons()
    } else {
      uni.showToast({ title: res.message || '站点不存在', icon: 'none' })
    }
  } catch (e) {
    uni.showToast({ title: '加载失败，请重试', icon: 'none' })
  } finally {
    uni.hideLoading()
  }
}

// 加载优惠券
async function loadCoupons() {
  try {
    const res = await couponApi.getUserCoupons('ACTIVE')
    if (res.code === 0) {
      availableCoupons.value = res.data
    }
  } catch (e) {
    console.log('加载优惠券失败')
  }
}

// 选择商品
function selectProduct(product) {
  if (!product.selected) {
    addProduct(product)
  }
}

function addProduct(product) {
  product.selected = true
  product.quantity = 1
}

function changeQuantity(product, delta) {
  product.quantity += delta
  if (product.quantity <= 0) {
    product.selected = false
    product.quantity = 0
  }
}

// 选择优惠券
function selectCoupon(coupon) {
  if (selectedCoupon.value && selectedCoupon.value._id === coupon._id) {
    selectedCoupon.value = null
  } else {
    selectedCoupon.value = coupon
  }
}

// 去支付
async function goPay() {
  if (!userStore.isLoggedIn) {
    const loggedIn = await userStore.wxLogin()
    if (!loggedIn) {
      uni.showToast({ title: '请先登录', icon: 'none' })
      return
    }
  }

  const orderData = {
    stationId: stationInfo.value._id,
    stationName: stationInfo.value.name,
    products: selectedProducts.value.map(p => ({
      productId: p._id,
      productName: p.name,
      quantity: p.quantity,
      unitPrice: p.price
    })),
    couponId: selectedCoupon.value?._id || null,
    totalAmount: totalPrice.value
  }

  uni.navigateTo({
    url: `/pages/pay/index?data=${encodeURIComponent(JSON.stringify(orderData))}`
  })
}
</script>

<style lang="scss" scoped>
.scan-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.scan-container {
  position: relative;
  width: 100%;
  height: 600rpx;
}

.scan-camera {
  width: 100%;
  height: 100%;
}

.scan-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.scan-frame {
  width: 400rpx;
  height: 400rpx;
  border: 4rpx solid #FFD100;
  border-radius: 16rpx;
  position: relative;
  overflow: hidden;
}

.scan-line {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4rpx;
  background: #FFD100;
  animation: scanLine 2s linear infinite;
}

@keyframes scanLine {
  0% { top: 0; }
  100% { top: 100%; }
}

.scan-tip {
  color: #fff;
  font-size: 28rpx;
  margin-top: 24rpx;
  text-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.3);
}

.manual-input {
  padding: 32rpx 24rpx;
  background: #fff;
}

.manual-label {
  font-size: 28rpx;
  color: #666;
  display: block;
  margin-bottom: 16rpx;
}

.input-row {
  display: flex;
  gap: 16rpx;
}

.station-input {
  flex: 1;
  height: 80rpx;
  border: 2rpx solid #ddd;
  border-radius: 12rpx;
  padding: 0 24rpx;
  font-size: 28rpx;
}

.confirm-btn {
  background: #FFD100;
  color: #333;
  font-weight: 600;
  border-radius: 12rpx;
  padding: 0 32rpx;
  height: 80rpx;
  line-height: 80rpx;
  font-size: 28rpx;
}

.confirm-btn::after {
  border: none;
}

.scan-result {
  padding-bottom: 140rpx;
}

.result-header {
  display: flex;
  align-items: center;
  padding: 32rpx 24rpx;
  background: #fff;
}

.result-emoji {
  font-size: 56rpx;
  margin-right: 20rpx;
}

.result-info {
  flex: 1;
}

.result-station {
  font-size: 34rpx;
  font-weight: 700;
  color: #333;
  display: block;
}

.result-addr {
  font-size: 26rpx;
  color: #999;
  display: block;
  margin-top: 4rpx;
}

.product-list {
  margin-top: 16rpx;
}

.product-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  padding: 24rpx;
  border-bottom: 1rpx solid #f5f5f5;
}

.product-left {
  display: flex;
  align-items: center;
  flex: 1;
}

.product-emoji {
  font-size: 48rpx;
  margin-right: 20rpx;
}

.product-detail {
  flex: 1;
}

.product-name {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  display: block;
}

.product-type {
  font-size: 24rpx;
  color: #999;
  display: block;
  margin-top: 4rpx;
}

.price-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-top: 8rpx;
}

.product-price {
  font-size: 30rpx;
  font-weight: 700;
  color: #FF6B35;
}

.product-stock {
  font-size: 22rpx;
  color: #999;
}

.low-stock {
  color: #ee0a24;
}

.product-action {
  flex-shrink: 0;
}

.add-btn {
  background: #FFD100;
  color: #333;
  font-weight: 600;
  font-size: 26rpx;
  padding: 12rpx 28rpx;
  border-radius: 28rpx;
}

.quantity-control {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.btn-minus, .btn-plus {
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32rpx;
  font-weight: 600;
}

.btn-minus {
  background: #f5f5f5;
  color: #666;
}

.btn-plus {
  background: #FFD100;
  color: #333;
}

.quantity-num {
  font-size: 30rpx;
  font-weight: 600;
  min-width: 40rpx;
  text-align: center;
}

.coupon-section {
  margin-top: 24rpx;
  padding: 0 24rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 700;
  color: #333;
  display: block;
  margin-bottom: 16rpx;
}

.coupon-item {
  display: flex;
  background: #fff;
  border-radius: 12rpx;
  overflow: hidden;
  margin-bottom: 16rpx;
}

.coupon-left {
  width: 180rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #FFF9E0;
  padding: 20rpx 0;
}

.coupon-selected {
  background: #FFD100;
}

.coupon-amount {
  font-size: 40rpx;
  font-weight: 700;
  color: #FF6B35;
}

.coupon-condition {
  font-size: 20rpx;
  color: #999;
}

.coupon-right {
  flex: 1;
  padding: 16rpx 20rpx;
}

.coupon-title {
  font-size: 28rpx;
  color: #333;
  display: block;
}

.coupon-expire {
  font-size: 22rpx;
  color: #999;
  display: block;
  margin-top: 8rpx;
}

.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  padding: 20rpx 24rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  box-shadow: 0 -2rpx 12rpx rgba(0, 0, 0, 0.05);
  z-index: 100;
}

.bar-left {
  display: flex;
  align-items: baseline;
  gap: 8rpx;
}

.total-label {
  font-size: 28rpx;
  color: #333;
}

.total-price {
  font-size: 40rpx;
  font-weight: 700;
  color: #FF6B35;
}

.discount-info {
  font-size: 22rpx;
  color: #07c160;
}

.pay-btn {
  background: #FFD100;
  color: #333;
  font-weight: 700;
  font-size: 30rpx;
  border-radius: 44rpx;
  padding: 20rpx 48rpx;
  border: none;
}

.pay-btn::after {
  border: none;
}

.pay-btn[disabled] {
  background: #ddd;
  color: #999;
}
</style>
