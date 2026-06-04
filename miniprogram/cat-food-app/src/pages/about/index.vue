<template>
  <view class="about-page">
    <view class="about-header">
      <view class="logo-circle"><text class="logo-icon">🐾</text></view>
      <text class="app-name">猫爪守护</text>
      <text class="app-version">v1.0.0</text>
    </view>
    <view class="about-section">
      <text class="section-title">🏆 美团首届 AI Hackathon 参赛项目</text>
      <text class="section-desc">低成本流浪猫便利救助站平台，通过信箱式小型站点、美团生态联动、骑手协同补给、资金透明、高校易落地、轻量化AI赋能、公益激励闭环，实现流浪猫救助的创新模式。</text>
    </view>
    <view class="about-section">
      <text class="section-title">🎯 项目亮点</text>
      <text class="feature">📍 信箱式小型救助站 - 体积小、易部署、成本低</text>
      <text class="feature">🏍️ 美团骑手协同补给 - 智能派单配送</text>
      <text class="feature">💰 资金透明可追溯 - 募捐全流程公开</text>
      <text class="feature">🤖 AI猫咪健康识别 - 轻量化AI赋能</text>
      <text class="feature">✅ 高校公益打卡 - 积分兑换美团优惠券</text>
      <text class="feature">🐱 流浪猫信息登记 - 统一管理救助</text>
    </view>
    <view class="about-section">
      <text class="section-title">👥 角色体系</text>
      <text class="feature">😺 普通用户 - 扫码购粮、公益打卡、领券</text>
      <text class="feature">🏍️ 美团骑手 - 补货配送、站点巡检</text>
      <text class="feature">👨‍⚕️ 医护人员 - 猫箱管理、绝育记录、AI识别</text>
      <text class="feature">⚙️ 管理员 - 权限分配、资金透明、站点运维</text>
    </view>
  </view>
</template>

<script setup></script>

<style scoped>
.about-page { padding: 32rpx; }
.about-header { text-align: center; padding: 40rpx 0; }
.logo-circle { width: 120rpx; height: 120rpx; background: #FFD100; border-radius: 50%; display: flex; align-items: center; justify-content: center; margin: 0 auto 20rpx; }
.logo-icon { font-size: 60rpx; }
.app-name { font-size: 40rpx; font-weight: bold; color: #333; display: block; }
.app-version { font-size: 24rpx; color: #999; }
.about-section { background: white; border-radius: 20rpx; padding: 28rpx; margin-bottom: 20rpx; }
.section-title { font-size: 30rpx; font-weight: bold; color: #333; display: block; margin-bottom: 16rpx; }
.section-desc { font-size: 26rpx; color: #666; line-height: 1.8; display: block; }
.feature { font-size: 26rpx; color: #666; display: block; margin-top: 8rpx; line-height: 1.6; }
</style>
