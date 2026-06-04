<template>
  <view class="about-page">
    <view class="about-header">
      <text class="about-emoji">🐱</text>
      <text class="about-title">美团猫粮站点</text>
      <text class="about-version">v1.0.0</text>
    </view>
    <view class="about-content card">
      <text class="about-desc">美团猫粮站点平台致力于为流浪猫提供便捷的食物获取渠道，通过智能化的猫粮配送站点，让关爱流浪猫变得更加简单。</text>
    </view>
    <view class="about-features card">
      <text class="feature-title">核心功能</text>
      <view class="feature-item">
        <text class="feature-icon">📷</text>
        <text class="feature-text">扫码购粮 - 扫描站点二维码即可购买</text>
      </view>
      <view class="feature-item">
        <text class="feature-icon">🎫</text>
        <text class="feature-text">优惠券 - 领券购粮更实惠</text>
      </view>
      <view class="feature-item">
        <text class="feature-icon">📋</text>
        <text class="feature-text">订单管理 - 随时查看购粮记录</text>
      </view>
      <view class="feature-item">
        <text class="feature-icon">📍</text>
        <text class="feature-text">附近站点 - 发现身边猫粮站</text>
      </view>
    </view>
    <view class="about-contact card">
      <text class="feature-title">联系我们</text>
      <text class="contact-text">邮箱: support@meituan.com</text>
      <text class="contact-text">官网: www.meituan.com</text>
    </view>
  </view>
</template>

<script setup>
</script>

<style lang="scss" scoped>
.about-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.about-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60rpx 0 40rpx;
  background: linear-gradient(135deg, #FFD100, #FF9500);
}

.about-emoji {
  font-size: 100rpx;
}

.about-title {
  font-size: 40rpx;
  font-weight: 700;
  color: #333;
  margin-top: 16rpx;
}

.about-version {
  font-size: 26rpx;
  color: rgba(0, 0, 0, 0.5);
  margin-top: 8rpx;
}

.card {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin: 24rpx;
}

.about-desc {
  font-size: 28rpx;
  color: #666;
  line-height: 1.8;
}

.feature-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  display: block;
  margin-bottom: 20rpx;
}

.feature-item {
  display: flex;
  align-items: center;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}

.feature-item:last-child {
  border-bottom: none;
}

.feature-icon {
  font-size: 36rpx;
  margin-right: 16rpx;
}

.feature-text {
  font-size: 28rpx;
  color: #333;
}

.contact-text {
  font-size: 28rpx;
  color: #666;
  display: block;
  margin-bottom: 12rpx;
}
</style>
