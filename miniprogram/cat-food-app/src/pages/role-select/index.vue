<template>
  <view class="role-page">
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
</template>

<script setup>
const selectRole = (role) => {
  uni.navigateTo({ url: '/pages/login/index?role=' + role })
}
</script>

<style scoped>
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
.role-event { font-size: 22rpx; color: #FF6B00; display: block; margin-top: 8rpx; padding: 4rpx 16rpx; background: rgba(255,107,0,0.1); border-radius: 20rpx; display: inline-block; }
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
.role-tag { font-size: 22rpx; color: #07C160; display: inline-block; padding: 2rpx 12rpx; background: #E8F5E9; border-radius: 8rpx; }
.verify-tag { color: #E6A23C; background: #FDF6EC; }
.arrow { font-size: 40rpx; color: #CCC; flex-shrink: 0; }
.role-tip { margin-top: 40rpx; text-align: center; }
.tip-text { font-size: 24rpx; color: #999; }
</style>
