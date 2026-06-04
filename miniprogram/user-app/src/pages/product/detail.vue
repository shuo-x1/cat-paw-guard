<template>
  <view class="detail-page">
    <view class="product-header">
      <view class="product-img">
        <text class="product-emoji">{{ product.emoji || '🐱' }}</text>
      </view>
    </view>
    <view class="product-info card">
      <text class="product-name">{{ product.name }}</text>
      <view class="price-row">
        <text class="product-price">¥{{ product.price }}</text>
        <text class="product-original" v-if="product.originalPrice">¥{{ product.originalPrice }}</text>
      </view>
      <view class="product-tags">
        <text class="tag">{{ product.typeName }}</text>
        <text class="tag" v-if="product.ageGroup">{{ product.ageGroup }}</text>
      </view>
    </view>

    <view class="product-detail card" v-if="product.description">
      <text class="detail-title">商品介绍</text>
      <text class="detail-desc">{{ product.description }}</text>
    </view>

    <view class="product-detail card" v-if="product.ingredients">
      <text class="detail-title">成分信息</text>
      <text class="detail-desc">{{ product.ingredients }}</text>
    </view>

    <view class="product-detail card" v-if="product.nutritionInfo">
      <text class="detail-title">营养信息</text>
      <text class="detail-desc">{{ product.nutritionInfo }}</text>
    </view>

    <view class="bottom-bar">
      <text class="stock-info" :class="{ 'low': product.stock < 5 }">
        库存: {{ product.stock || 0 }}
      </text>
      <button class="buy-btn" @tap="goScanBuy" :disabled="!product.stock || product.stock <= 0">
        {{ product.stock > 0 ? '扫码购买' : '暂无库存' }}
      </button>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { productApi } from '../../api/index.js'

const product = ref({})
const productId = ref('')

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  productId.value = currentPage.options?.id || ''
  if (productId.value) {
    loadProduct()
  }
})

async function loadProduct() {
  try {
    const res = await productApi.getProductDetail(productId.value)
    if (res.code === 0) {
      product.value = res.data
    }
  } catch (e) {
    console.error('加载商品失败')
  }
}

function goScanBuy() {
  uni.switchTab({ url: '/pages/scan/index' })
}
</script>

<style lang="scss" scoped>
.detail-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 140rpx;
}

.product-header {
  background: linear-gradient(135deg, #FFF9E0, #FFF3CC);
  height: 400rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.product-emoji {
  font-size: 120rpx;
}

.card {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin: 16rpx 24rpx;
}

.product-name {
  font-size: 36rpx;
  font-weight: 700;
  color: #333;
  display: block;
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 12rpx;
  margin-top: 12rpx;
}

.product-price {
  font-size: 44rpx;
  font-weight: 700;
  color: #FF6B35;
}

.product-original {
  font-size: 26rpx;
  color: #ccc;
  text-decoration: line-through;
}

.product-tags {
  display: flex;
  gap: 12rpx;
  margin-top: 16rpx;
}

.tag {
  font-size: 22rpx;
  color: #FFD100;
  background: rgba(255, 209, 0, 0.1);
  padding: 4rpx 16rpx;
  border-radius: 8rpx;
}

.detail-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  display: block;
  margin-bottom: 12rpx;
}

.detail-desc {
  font-size: 28rpx;
  color: #666;
  line-height: 1.8;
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
}

.stock-info {
  font-size: 28rpx;
  color: #999;
}

.stock-info.low {
  color: #ee0a24;
}

.buy-btn {
  background: #FFD100;
  color: #333;
  font-weight: 700;
  font-size: 30rpx;
  border-radius: 44rpx;
  padding: 20rpx 56rpx;
  border: none;
}

.buy-btn::after {
  border: none;
}

.buy-btn[disabled] {
  background: #ddd;
  color: #999;
}
</style>
