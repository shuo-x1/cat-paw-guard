import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  // 状态
  const openid = ref('')
  const userInfo = ref(null)
  const token = ref('')
  const couponCount = ref(0)
  const orderCount = ref(0)

  // 计算属性
  const isLoggedIn = computed(() => !!userInfo.value)
  const userAvatar = computed(() => userInfo.value?.avatarUrl || '')
  const userDisplayName = computed(() => userInfo.value?.nickName || '未登录')

  // 设置 OpenID
  function setOpenId(id) {
    openid.value = id
  }

  // 微信登录
  async function wxLogin() {
    try {
      // 获取用户信息
      const { userInfo: info } = await wx.getUserProfile({
        desc: '用于完善用户资料'
      })
      
      // 调用云函数登录
      const res = await wx.cloud.callFunction({
        name: 'user',
        data: {
          action: 'login',
          userInfo: info
        }
      })
      
      if (res.result && res.result.code === 0) {
        userInfo.value = res.result.data.userInfo
        token.value = res.result.data.token
        couponCount.value = res.result.data.couponCount || 0
        orderCount.value = res.result.data.orderCount || 0
        // 缓存到本地
        wx.setStorageSync('token', token.value)
        wx.setStorageSync('userInfo', JSON.stringify(res.result.data.userInfo))
        return true
      }
      return false
    } catch (e) {
      console.error('登录失败:', e)
      return false
    }
  }

  // 静默登录（仅获取openid）
  async function silentLogin() {
    try {
      const res = await wx.cloud.callFunction({
        name: 'user',
        data: { action: 'silentLogin' }
      })
      if (res.result && res.result.openid) {
        openid.value = res.result.openid
        // 如果有已保存的用户信息
        const cached = wx.getStorageSync('userInfo')
        if (cached) {
          userInfo.value = JSON.parse(cached)
        }
        const cachedToken = wx.getStorageSync('token')
        if (cachedToken) {
          token.value = cachedToken
        }
      }
    } catch (e) {
      console.error('静默登录失败:', e)
    }
  }

  // 退出登录
  function logout() {
    userInfo.value = null
    token.value = ''
    openid.value = ''
    couponCount.value = 0
    orderCount.value = 0
    wx.removeStorageSync('token')
    wx.removeStorageSync('userInfo')
  }

  // 更新优惠券数量
  function updateCouponCount(count) {
    couponCount.value = count
  }

  // 更新订单数量
  function updateOrderCount(count) {
    orderCount.value = count
  }

  return {
    openid,
    userInfo,
    token,
    couponCount,
    orderCount,
    isLoggedIn,
    userAvatar,
    userDisplayName,
    setOpenId,
    wxLogin,
    silentLogin,
    logout,
    updateCouponCount,
    updateOrderCount
  }
})
