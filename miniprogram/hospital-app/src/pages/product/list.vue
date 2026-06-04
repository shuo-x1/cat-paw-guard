<template>
  <view class="product-list-page">
    <!-- 搜索和筛选 -->
    <view class="filter-bar">
      <view class="search-row">
        <input class="search-input" v-model="keyword" placeholder="搜索猫粮名称" confirm-type="search" @confirm="search" />
      </view>
      <view class="filter-row">
        <text class="filter-tag" :class="{ active: typeFilter === '' }" @tap="filterByType('')">全部</text>
        <text class="filter-tag" :class="{ active: typeFilter === 'DRY_FOOD' }" @tap="filterByType('DRY_FOOD')">干粮</text>
        <text class="filter-tag" :class="{ active: typeFilter === 'WET_FOOD' }" @tap="filterByType('WET_FOOD')">湿粮</text>
        <text class="filter-tag" :class="{ active: typeFilter === 'TREATS' }" @tap="filterByType('TREATS')">零食</text>
        <text class="filter-tag" :class="{ active: typeFilter === 'SUPPLEMENTS' }" @tap="filterByType('SUPPLEMENTS')">保健品</text>
      </view>
    </view>

    <!-- 产品列表 -->
    <scroll-view scroll-y class="product-list" @scrolltolower="loadMore" refresher-enabled :refresher-triggered="refreshing" @refresherrefresh="onRefresh">
      <view class="product-item" v-for="prod in products" :key="prod._id" @tap="goEdit(prod._id)">
        <view class="product-left">
          <text class="product-emoji">{{ getEmoji(prod.type) }}</text>
          <view class="product-info">
            <text class="product-name">{{ prod.name }}</text>
            <view class="product-meta">
              <text class="product-type">{{ getTypeName(prod.type) }}</text>
              <text class="product-brand" v-if="prod.brand">{{ prod.brand }}</text>
            </view>
            <text class="product-price">¥{{ prod.price }}</text>
          </view>
        </view>
        <view class="product-right">
          <text class="stock-num" :class="{ 'low': prod.stockQuantity <= (prod.minStockLevel || 5) }">
            库存: {{ prod.stockQuantity }}
          </text>
          <text class="edit-link">编辑 ></text>
        </view>
      </view>

      <view class="empty" v-if="products.length === 0 && !loading">
        <text class="empty-emoji">📦</text>
        <text>暂无产品</text>
      </view>
    </scroll-view>

    <!-- 添加按钮 -->
    <view class="fab" @tap="goAdd">
      <text class="fab-icon">+</text>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const products = ref([])
const keyword = ref('')
const typeFilter = ref('')
const loading = ref(false)
const refreshing = ref(false)

async function loadProducts(reset = false) {
  loading.value = true
  try {
    const res = await wx.cloud.callFunction({
      name: 'hospital',
      data: {
        action: 'getProducts',
        type: typeFilter.value,
        keyword: keyword.value
      }
    })
    if (res.result && res.result.code === 0) {
      products.value = res.result.data
    }
  } catch (e) {
    console.log('加载产品失败')
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

function search() { loadProducts(true) }
function filterByType(type) { typeFilter.value = type; loadProducts(true) }
function loadMore() {}
function onRefresh() { refreshing.value = true; loadProducts(true) }
function goEdit(id) { uni.navigateTo({ url: `/pages/product/edit?id=${id}` }) }
function goAdd() { uni.navigateTo({ url: '/pages/product/edit' }) }

function getTypeName(type) {
  const map = { 'DRY_FOOD': '干粮', 'WET_FOOD': '湿粮', 'TREATS': '零食', 'SUPPLEMENTS': '保健品' }
  return map[type] || '猫粮'
}

function getEmoji(type) {
  const map = { 'DRY_FOOD': '🐱', 'WET_FOOD': '🐟', 'TREATS': '🍗', 'SUPPLEMENTS': '💊' }
  return map[type] || '🐱'
}

onMounted(() => { loadProducts() })
onPullDownRefresh(() => { loadProducts().finally(() => uni.stopPullDownRefresh()) })
</script>

<style lang="scss" scoped>
.product-list-page { min-height: 100vh; background: #f5f5f5; }

.filter-bar {
  background: #fff;
  padding: 16rpx 24rpx;
}

.search-row {
  margin-bottom: 12rpx;
}

.search-input {
  background: #f5f5f5;
  border-radius: 36rpx;
  padding: 16rpx 24rpx;
  font-size: 28rpx;
}

.filter-row {
  display: flex;
  gap: 12rpx;
}

.filter-tag {
  font-size: 24rpx;
  color: #666;
  padding: 8rpx 20rpx;
  border-radius: 20rpx;
  background: #f5f5f5;
}

.filter-tag.active {
  background: #07c160;
  color: #fff;
}

.product-list {
  height: calc(100vh - 200rpx);
  padding: 16rpx 24rpx;
}

.product-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
  border-radius: 12rpx;
  padding: 20rpx;
  margin-bottom: 12rpx;
}

.product-left {
  display: flex;
  align-items: center;
  flex: 1;
}

.product-emoji {
  font-size: 44rpx;
  margin-right: 16rpx;
}

.product-info { flex: 1; }

.product-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  display: block;
}

.product-meta {
  display: flex;
  gap: 8rpx;
  margin-top: 4rpx;
}

.product-type, .product-brand {
  font-size: 22rpx;
  color: #999;
}

.product-price {
  font-size: 28rpx;
  font-weight: 600;
  color: #FF6B35;
  display: block;
  margin-top: 4rpx;
}

.product-right {
  text-align: right;
  flex-shrink: 0;
}

.stock-num {
  font-size: 24rpx;
  color: #07c160;
  display: block;
}

.stock-num.low {
  color: #ee0a24;
}

.edit-link {
  font-size: 24rpx;
  color: #07c160;
  margin-top: 4rpx;
  display: block;
}

.fab {
  position: fixed;
  right: 40rpx;
  bottom: 120rpx;
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  background: #07c160;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4rpx 16rpx rgba(7, 193, 96, 0.4);
  z-index: 100;
}

.fab-icon {
  font-size: 48rpx;
  color: #fff;
  font-weight: 300;
}

.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 160rpx;
  color: #999;
}

.empty-emoji {
  font-size: 80rpx;
  margin-bottom: 16rpx;
}
</style>
