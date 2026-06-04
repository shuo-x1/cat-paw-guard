<template>
  <view class="pay-page">
    <view class="product-card">
      <view class="product-img">{{ product.brand?.[0] || '🐱' }}</view>
      <view class="product-info"><text class="product-name">{{ product.name }}</text><text class="product-type">{{ product.type }} · {{ product.weight }}</text></view>
      <text class="product-price">¥{{ product.price }}</text>
    </view>
    <view class="quantity-row"><text class="quantity-label">购买数量</text><view class="quantity-ctrl"><text class="minus" @click="quantity > 1 && quantity--">-</text><text class="quantity-num">{{ quantity }}</text><text class="plus" @click="quantity++">+</text></view></view>
    <view class="station-row"><text class="row-label">配送站点</text><text class="row-value">北京大学信箱式救助站</text></view>
    <view class="rider-tip"><text class="tip-icon">🏍️</text><text class="tip-text">骑手将根据猫粮重量智能派发补货任务，配送至站点</text></view>
    <view class="summary"><view class="summary-row"><text class="summary-label">商品金额</text><text class="summary-value">¥{{ product.price * quantity }}</text></view><view class="summary-row"><text class="summary-label">公益积分</text><text class="summary-value points">+{{ Math.floor(product.price * quantity / 10) }}</text></view><view class="summary-row"><text class="summary-label">优惠券奖励</text><text class="summary-value coupon">美团外卖满30减5</text></view></view>
    <view class="pay-bar"><text class="pay-total">¥{{ product.price * quantity }}</text><button class="pay-btn" @click="handlePay">立即支付</button></view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getProducts } from '@/api/index.js'
import { useUserStore } from '@/stores/user.js'
const userStore = useUserStore()
const product = ref({ name: '猫粮', price: 89, brand: '猫', type: '', weight: '' })
const quantity = ref(1)
onLoad(async (options) => {
  if (options?.id) {
    const products = await getProducts()
    const found = products.find(p => p.id === Number(options.id))
    if (found) product.value = found
  }
})
const handlePay = () => {
  uni.showLoading({ title: '支付中...' })
  setTimeout(() => {
    uni.hideLoading()
    userStore.addCharityPoints(Math.floor(product.value.price * quantity.value / 10))
    uni.showToast({ title: '支付成功！骑手将配送', icon: 'success' })
    setTimeout(() => uni.switchTab({ url: '/pages/user/order' }), 1500)
  }, 1000)
}
</script>

<style scoped>
.pay-page { padding: 32rpx; padding-bottom: 180rpx; }
.product-card { display: flex; align-items: center; gap: 20rpx; background: white; border-radius: 20rpx; padding: 24rpx; margin-bottom: 24rpx; }
.product-img { width: 120rpx; height: 120rpx; background: #FFF8E1; border-radius: 16rpx; display: flex; align-items: center; justify-content: center; font-size: 44rpx; color: #FFA500; }
.product-info { flex: 1; }
.product-name { font-size: 28rpx; font-weight: bold; color: #333; display: block; }
.product-type { font-size: 24rpx; color: #999; }
.product-price { font-size: 32rpx; font-weight: bold; color: #FF6B00; }
.quantity-row, .station-row { display: flex; justify-content: space-between; align-items: center; background: white; border-radius: 16rpx; padding: 24rpx; margin-bottom: 16rpx; }
.quantity-label, .row-label { font-size: 28rpx; color: #333; }
.row-value { font-size: 28rpx; color: #666; }
.quantity-ctrl { display: flex; align-items: center; gap: 20rpx; }
.minus, .plus { width: 56rpx; height: 56rpx; background: #F5F5F5; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 32rpx; color: #333; }
.quantity-num { font-size: 32rpx; font-weight: bold; }
.rider-tip { display: flex; align-items: center; gap: 8rpx; padding: 16rpx 20rpx; background: #FFF3E0; border-radius: 12rpx; margin-bottom: 24rpx; }
.tip-icon { font-size: 28rpx; }
.tip-text { font-size: 24rpx; color: #8D6E63; }
.summary { background: white; border-radius: 16rpx; padding: 24rpx; }
.summary-row { display: flex; justify-content: space-between; padding: 12rpx 0; }
.summary-label { font-size: 26rpx; color: #999; }
.summary-value { font-size: 26rpx; color: #333; }
.points { color: #FF6B00; font-weight: bold; }
.coupon { color: #07C160; }
.pay-bar { position: fixed; bottom: 0; left: 0; right: 0; background: white; padding: 20rpx 32rpx; display: flex; align-items: center; justify-content: space-between; box-shadow: 0 -4rpx 16rpx rgba(0,0,0,0.06); }
.pay-total { font-size: 36rpx; font-weight: bold; color: #FF6B00; }
.pay-btn { padding: 0 60rpx; height: 80rpx; background: linear-gradient(135deg, #FFD100, #FFA500); color: #333; font-size: 30rpx; font-weight: bold; border-radius: 40rpx; border: none; }
</style>
