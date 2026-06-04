<template>
  <view class="terms-page">
    <view class="terms-header">
      <text class="terms-title">服务条款</text>
      <text class="terms-update">更新日期: 2026年1月1日</text>
    </view>
    <view class="terms-content">
      <text class="section-title">一、服务说明</text>
      <text class="section-text">美团猫粮站点平台（以下简称"本平台"）提供智能猫粮购买、配送和管理服务。使用本平台前，请仔细阅读以下条款。</text>
      
      <text class="section-title">二、用户注册</text>
      <text class="section-text">1. 用户需通过微信授权登录使用本平台服务</text>
      <text class="section-text">2. 用户应提供真实、准确的信息</text>
      <text class="section-text">3. 用户账号仅限本人使用，不得转让</text>
      
      <text class="section-title">三、购买服务</text>
      <text class="section-text">1. 用户通过扫描站点二维码购买猫粮</text>
      <text class="section-text">2. 支付成功后请到站点取粮</text>
      <text class="section-text">3. 优惠券使用规则以券面说明为准</text>
      <text class="section-text">4. 订单支付后不支持退款</text>
      
      <text class="section-title">四、免责声明</text>
      <text class="section-text">1. 因不可抗力导致服务中断，本平台不承担责任</text>
      <text class="section-text">2. 猫粮品质由供应商负责，本平台提供渠道服务</text>
      <text class="section-text">3. 用户因不当使用造成的损失，本平台不承担责任</text>
      
      <text class="section-title">五、服务变更</text>
      <text class="section-text">本平台有权根据业务需要调整服务内容，调整后将提前通知用户。</text>
      
      <text class="section-title">六、争议解决</text>
      <text class="section-text">因使用本平台产生的争议，双方应协商解决；协商不成的，提交平台所在地人民法院管辖。</text>
      
      <text class="section-title">七、联系方式</text>
      <text class="section-text">如有疑问请联系：support@meituan.com</text>
    </view>
  </view>
</template>

<script setup>
</script>

<style lang="scss" scoped>
.terms-page {
  min-height: 100vh;
  background: #fff;
  padding: 24rpx;
}

.terms-header {
  padding: 24rpx 0;
  border-bottom: 1rpx solid #eee;
  margin-bottom: 24rpx;
}

.terms-title {
  font-size: 36rpx;
  font-weight: 700;
  color: #333;
  display: block;
}

.terms-update {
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
