<template>
  <view class="privacy-modal" v-if="show">
    <view class="modal-mask"></view>
    <view class="modal-content">
      <text class="modal-title">用户隐私保护提示</text>
      <text class="modal-desc">
        感谢您使用美团猫粮站点小程序。在使用前，我们需要获取以下权限以提供更好的服务：
      </text>
      <view class="permission-list">
        <view class="permission-item">
          <text class="perm-icon">📍</text>
          <view class="perm-info">
            <text class="perm-name">位置信息</text>
            <text class="perm-desc">用于查找附近的猫粮站点</text>
          </view>
        </view>
        <view class="permission-item">
          <text class="perm-icon">📷</text>
          <view class="perm-info">
            <text class="perm-name">相机权限</text>
            <text class="perm-desc">用于扫描站点二维码购买猫粮</text>
          </view>
        </view>
        <view class="permission-item">
          <text class="perm-icon">👤</text>
          <view class="perm-info">
            <text class="perm-name">用户信息</text>
            <text class="perm-desc">用于登录和展示个人中心</text>
          </view>
        </view>
      </view>
      <text class="modal-notice">
        你可以通过系统设置管理你的授权权限。阅读
        <text class="link" @tap="goPrivacy">《隐私政策》</text>
        和
        <text class="link" @tap="goTerms">《服务条款》</text>
        了解更多信息。
      </text>
      <view class="modal-actions">
        <text class="btn-reject" @tap="reject">拒绝</text>
        <text class="btn-accept" @tap="accept">同意</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const show = ref(false)

onMounted(() => {
  const agreed = uni.getStorageSync('privacy_agreed')
  if (!agreed) {
    show.value = true
  }
})

function accept() {
  uni.setStorageSync('privacy_agreed', 'true')
  show.value = false
}

function reject() {
  show.value = false
  uni.showToast({ title: '部分功能可能受限', icon: 'none' })
}

function goPrivacy() {
  uni.navigateTo({ url: '/pages/privacy/index' })
}

function goTerms() {
  uni.navigateTo({ url: '/pages/terms/index' })
}
</script>

<style lang="scss" scoped>
.privacy-modal {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;
}

.modal-mask {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0, 0, 0, 0.5);
}

.modal-content {
  position: relative;
  background: #fff;
  border-radius: 24rpx;
  padding: 48rpx 40rpx;
  width: 600rpx;
  max-height: 80vh;
  overflow-y: auto;
}

.modal-title {
  font-size: 36rpx;
  font-weight: 700;
  color: #333;
  display: block;
  text-align: center;
  margin-bottom: 24rpx;
}

.modal-desc {
  font-size: 28rpx;
  color: #666;
  line-height: 1.6;
  display: block;
  margin-bottom: 24rpx;
}

.permission-list {
  margin-bottom: 24rpx;
}

.permission-item {
  display: flex;
  align-items: center;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}

.perm-icon {
  font-size: 36rpx;
  margin-right: 16rpx;
}

.perm-info {
  flex: 1;
}

.perm-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  display: block;
}

.perm-desc {
  font-size: 24rpx;
  color: #999;
  display: block;
  margin-top: 4rpx;
}

.modal-notice {
  font-size: 24rpx;
  color: #999;
  line-height: 1.6;
  display: block;
  margin-bottom: 32rpx;
}

.link {
  color: #409EFF;
}

.modal-actions {
  display: flex;
  gap: 24rpx;
}

.btn-reject, .btn-accept {
  flex: 1;
  text-align: center;
  padding: 24rpx 0;
  border-radius: 48rpx;
  font-size: 30rpx;
  font-weight: 600;
}

.btn-reject {
  background: #f5f5f5;
  color: #666;
}

.btn-accept {
  background: #FFD100;
  color: #333;
}
</style>
