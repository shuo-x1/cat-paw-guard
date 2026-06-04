<template>
  <view class="login-page">
    <view class="login-bg">
      <view class="back-btn" @click="goBack">
        <text class="back-arrow">‹</text>
        <text class="back-text">返回</text>
      </view>
      <view class="logo-section">
        <view class="logo-circle"><text class="logo-icon">{{ roleIcon }}</text></view>
        <text class="app-title">{{ roleTitle }}</text>
        <text class="app-subtitle">{{ roleSubtitle }}</text>
      </view>
    </view>

    <view class="login-form">
      <view class="form-card">
        <text class="form-title">{{ roleLoginText }}</text>

        <view class="input-group">
          <text class="input-label">手机号</text>
          <input class="input-field" type="number" v-model="phone" placeholder="请输入手机号" maxlength="11" />
        </view>

        <view class="input-group">
          <text class="input-label">验证码</text>
          <view class="verify-row">
            <input class="input-field verify-input" type="number" v-model="verifyCode" placeholder="请输入验证码" maxlength="6" />
            <button class="verify-btn" :disabled="countdown > 0" @click="sendVerifyCode">
              {{ countdown > 0 ? countdown + 's' : '获取验证码' }}
            </button>
          </view>
        </view>

        <button class="login-btn" :loading="loading" @click="handleLogin">登录验证</button>

        <view class="divider">
          <view class="line"></view>
          <text class="divider-text">或</text>
          <view class="line"></view>
        </view>

        <button class="wx-login-btn" @click="handleWxLogin">
          <text class="wx-icon">💬</text>
          <text>微信一键登录</text>
        </button>

        <view class="permission-tip" v-if="role !== 'user'">
          <text class="tip-icon">🔒</text>
          <text class="tip-content">{{ permissionTip }}</text>
        </view>
      </view>
    </view>

    <view class="agreement">
      <checkbox :checked="agreed" @click="agreed = !agreed" color="#FFD100" />
      <text class="agreement-text">
        我已阅读并同意
        <text class="link" @click="goPage('privacy')">《隐私政策》</text>和
        <text class="link" @click="goPage('terms')">《服务条款》</text>
      </text>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/user.js'
import { login, checkRolePermission } from '@/api/index.js'

const userStore = useUserStore()
const phone = ref('')
const verifyCode = ref('')
const countdown = ref(0)
const agreed = ref(false)
const loading = ref(false)
const role = ref('user')

onLoad((options) => {
  if (options.role) role.value = options.role
})

const roleIcon = computed(() => ({ user: '😺', rider: '🏍️', hospital: '👨‍⚕️', admin: '⚙️' }[role.value] || '😺'))
const roleTitle = computed(() => ({ user: '普通用户登录', rider: '骑手身份登录', hospital: '医护人员登录', admin: '管理员登录' }[role.value] || '登录'))
const roleSubtitle = computed(() => ({ user: '扫码购粮，关爱流浪猫', rider: '补货配送，智能派单', hospital: '猫箱管理，AI健康识别', admin: '系统管理与资金透明' }[role.value] || ''))
const roleLoginText = computed(() => ({ user: '欢迎回来', rider: '骑手身份验证', hospital: '医护身份验证', admin: '管理员身份验证' }[role.value] || '欢迎登录'))
const permissionTip = computed(() => {
  if (role.value === 'rider') return '美团骑手需绑定骑手身份，验证通过后可接单配送补货任务'
  if (role.value === 'hospital') return '医护人员需合作宠物医院认证通过后才能登录，首次登录将自动提交认证申请'
  if (role.value === 'admin') return '管理员需要系统授权才能登录，未授权账号将无法进入'
  return ''
})

const goBack = () => uni.navigateBack({ delta: 1 })

const sendVerifyCode = () => {
  if (!phone.value || phone.value.length !== 11) { uni.showToast({ title: '请输入正确的手机号', icon: 'none' }); return }
  countdown.value = 60
  const timer = setInterval(() => { countdown.value--; if (countdown.value <= 0) clearInterval(timer) }, 1000)
  uni.showToast({ title: '验证码已发送', icon: 'success' })
}

const doLoginAndVerify = async (loginResult) => {
  userStore.setToken(loginResult.token)
  userStore.setUserInfo(loginResult.userInfo)
  const hasPermission = await checkRolePermission(loginResult.userInfo._id, role.value)
  if (!hasPermission.allowed) {
    uni.hideLoading()
    userStore.logout()
    uni.showModal({ title: '权限验证失败', content: hasPermission.message || '您没有权限使用该身份，请联系管理员', showCancel: false })
    return
  }
  userStore.setUserRole(role.value)
  uni.hideLoading()
  uni.showToast({ title: '登录成功', icon: 'success' })
  setTimeout(() => redirectByRole(role.value), 1000)
}

const handleLogin = async () => {
  if (!agreed.value) { uni.showToast({ title: '请先同意隐私政策', icon: 'none' }); return }
  if (!phone.value || phone.value.length !== 11) { uni.showToast({ title: '请输入正确的手机号', icon: 'none' }); return }
  if (!verifyCode.value) { uni.showToast({ title: '请输入验证码', icon: 'none' }); return }
  loading.value = true
  uni.showLoading({ title: '登录验证中...' })
  try {
    const res = await login({ phone: phone.value, code: verifyCode.value })
    await doLoginAndVerify(res)
  } catch (e) { uni.hideLoading(); uni.showToast({ title: '登录失败，请重试', icon: 'none' }) }
  finally { loading.value = false }
}

const handleWxLogin = () => {
  if (!agreed.value) { uni.showToast({ title: '请先同意隐私政策', icon: 'none' }); return }
  uni.showLoading({ title: '微信登录中...' })
  uni.login({
    provider: 'weixin',
    success: async (loginRes) => {
      // 游客模式下 loginRes 可能为 undefined 或没有 code
      if (!loginRes || !loginRes.code) {
        uni.hideLoading()
        uni.showToast({ title: '游客模式请使用手机号登录', icon: 'none' })
        return
      }
      try { const res = await login({ code: loginRes.code }); await doLoginAndVerify(res) }
      catch (e) { uni.hideLoading(); uni.showToast({ title: '登录失败', icon: 'none' }) }
    },
    fail: (err) => {
      uni.hideLoading()
      console.log('微信登录失败:', err)
      uni.showToast({ title: '游客模式请使用手机号登录', icon: 'none' })
    }
  })
}

const redirectByRole = (r) => {
  if (r === 'user') {
    // 用户首页是 tabBar 首页，用 reLaunch 确保页面栈干净
    uni.reLaunch({ url: '/pages/user/home' })
  } else if (r === 'rider') uni.reLaunch({ url: '/pages/rider/home' })
  else if (r === 'hospital') uni.reLaunch({ url: '/pages/hospital/home' })
  else if (r === 'admin') uni.reLaunch({ url: '/pages/admin/home' })
}

const goPage = (type) => uni.navigateTo({ url: type === 'privacy' ? '/pages/privacy/index' : '/pages/terms/index' })
</script>

<style scoped>
.login-page { min-height: 100vh; background: #F5F5F5; }
.login-bg { background: linear-gradient(180deg, #FFD100 0%, #FFA500 100%); padding: 40rpx 40rpx 80rpx; position: relative; }
.back-btn { display: flex; align-items: center; gap: 8rpx; padding: 20rpx 0; }
.back-arrow { font-size: 44rpx; color: white; font-weight: bold; }
.back-text { font-size: 28rpx; color: white; }
.logo-section { display: flex; flex-direction: column; align-items: center; padding-top: 20rpx; }
.logo-circle { width: 140rpx; height: 140rpx; background: white; border-radius: 50%; display: flex; align-items: center; justify-content: center; box-shadow: 0 8rpx 32rpx rgba(0,0,0,0.15); margin-bottom: 24rpx; }
.logo-icon { font-size: 72rpx; }
.app-title { font-size: 40rpx; font-weight: bold; color: #333; margin-bottom: 12rpx; }
.app-subtitle { font-size: 28rpx; color: rgba(0,0,0,0.5); }
.login-form { margin: -40rpx 32rpx 32rpx; }
.form-card { background: white; border-radius: 24rpx; padding: 50rpx 40rpx; box-shadow: 0 8rpx 32rpx rgba(0,0,0,0.1); }
.form-title { font-size: 40rpx; font-weight: bold; color: #333; text-align: center; margin-bottom: 40rpx; display: block; }
.input-group { margin-bottom: 28rpx; }
.input-label { font-size: 28rpx; color: #666; margin-bottom: 12rpx; display: block; }
.input-field { height: 88rpx; background: #F5F5F5; border-radius: 16rpx; padding: 0 24rpx; font-size: 30rpx; color: #333; }
.verify-row { display: flex; gap: 16rpx; }
.verify-input { flex: 1; }
.verify-btn { width: 200rpx; height: 88rpx; background: #FFD100; color: #333; font-size: 26rpx; border-radius: 16rpx; display: flex; align-items: center; justify-content: center; border: none; flex-shrink: 0; }
.verify-btn[disabled] { background: #DDD; color: #999; }
.login-btn { height: 96rpx; background: linear-gradient(135deg, #FFD100 0%, #FFA500 100%); color: #333; font-size: 32rpx; font-weight: bold; border-radius: 48rpx; margin-top: 36rpx; display: flex; align-items: center; justify-content: center; border: none; }
.divider { display: flex; align-items: center; margin: 36rpx 0; }
.line { flex: 1; height: 2rpx; background: #EEE; }
.divider-text { margin: 0 20rpx; font-size: 26rpx; color: #999; }
.wx-login-btn { height: 96rpx; background: #07C160; color: white; font-size: 32rpx; border-radius: 48rpx; display: flex; align-items: center; justify-content: center; gap: 12rpx; border: none; }
.wx-icon { font-size: 36rpx; }
.permission-tip { display: flex; align-items: flex-start; gap: 12rpx; margin-top: 30rpx; padding: 20rpx; background: #FFF8E1; border-radius: 12rpx; border: 2rpx solid #FFE082; }
.tip-icon { font-size: 28rpx; flex-shrink: 0; }
.tip-content { font-size: 24rpx; color: #8D6E63; line-height: 1.5; }
.agreement { display: flex; align-items: center; justify-content: center; padding: 20rpx 40rpx; gap: 12rpx; }
.agreement-text { font-size: 24rpx; color: #999; }
.link { color: #FFA500; text-decoration: underline; }
</style>
