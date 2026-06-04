<template>
  <view class="privacy-page">
    <view class="privacy-header">
      <text class="privacy-title">隐私政策</text>
      <text class="privacy-update">更新日期: 2026年1月1日</text>
    </view>
    <view class="privacy-content">
      <text class="section-title">一、信息收集</text>
      <text class="section-text">我们收集的信息包括：</text>
      <text class="section-text">1. 您授权的微信基本信息（头像、昵称）</text>
      <text class="section-text">2. 您的地理位置信息（用于查找附近站点）</text>
      <text class="section-text">3. 您的购买订单信息</text>
      <text class="section-text">4. 您的优惠券使用记录</text>
      
      <text class="section-title">二、信息使用</text>
      <text class="section-text">我们收集的信息将用于：</text>
      <text class="section-text">1. 提供猫粮购买服务</text>
      <text class="section-text">2. 推荐附近的猫粮站点</text>
      <text class="section-text">3. 发放优惠券和活动通知</text>
      <text class="section-text">4. 改善产品体验</text>
      
      <text class="section-title">三、信息保护</text>
      <text class="section-text">我们采取严格的安全措施保护您的个人信息，包括数据加密存储、访问控制等。</text>
      
      <text class="section-title">四、信息共享</text>
      <text class="section-text">未经您的同意，我们不会向第三方共享您的个人信息，法律法规要求除外。</text>
      
      <text class="section-title">五、您的权利</text>
      <text class="section-text">您有权查看、修改、删除您的个人信息。如需操作，请通过"我的-意见反馈"联系我们。</text>
      
      <text class="section-title">六、未成年人保护</text>
      <text class="section-text">我们高度重视未成年人个人信息保护。若您是未成年人，请在监护人陪同下使用本服务。</text>
      
      <text class="section-title">七、政策更新</text>
      <text class="section-text">我们可能会不时更新本隐私政策。更新后，我们会在小程序内通知您。</text>
      
      <text class="section-title">八、联系我们</text>
      <text class="section-text">如有任何隐私相关问题，请联系：support@meituan.com</text>
    </view>
  </view>
</template>

<script setup>
</script>

<style lang="scss" scoped>
.privacy-page {
  min-height: 100vh;
  background: #fff;
  padding: 24rpx;
}

.privacy-header {
  padding: 24rpx 0;
  border-bottom: 1rpx solid #eee;
  margin-bottom: 24rpx;
}

.privacy-title {
  font-size: 36rpx;
  font-weight: 700;
  color: #333;
  display: block;
}

.privacy-update {
  font-size: 24rpx;
  color: #999;
  display: block;
  margin-top: 8rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  display: block;
  margin-top: 32rpx;
  margin-bottom: 12rpx;
}

.section-text {
  font-size: 28rpx;
  color: #666;
  line-height: 1.8;
  display: block;
}
</style>
