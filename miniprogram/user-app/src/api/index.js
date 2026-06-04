/**
 * 云开发 API 封装
 * 统一调用云函数，处理错误和返回数据
 */

// 调用云函数
function callCloud(name, data = {}) {
  return new Promise((resolve, reject) => {
    wx.cloud.callFunction({
      name,
      data
    }).then(res => {
      if (res.result) {
        resolve(res.result)
      } else {
        reject(new Error('云函数返回数据为空'))
      }
    }).catch(err => {
      console.error(`云函数 ${name} 调用失败:`, err)
      reject(err)
    })
  })
}

// ========== 用户相关 API ==========
export const userApi = {
  // 微信登录
  login(userInfo) {
    return callCloud('user', { action: 'login', userInfo })
  },

  // 静默登录
  silentLogin() {
    return callCloud('user', { action: 'silentLogin' })
  },

  // 获取用户信息
  getUserInfo() {
    return callCloud('user', { action: 'getUserInfo' })
  },

  // 更新用户信息
  updateUserInfo(data) {
    return callCloud('user', { action: 'updateUserInfo', data })
  }
}

// ========== 商品相关 API ==========
export const productApi = {
  // 获取站点商品列表
  getProductsByStation(stationId) {
    return callCloud('product', { action: 'getByStation', stationId })
  },

  // 获取商品详情
  getProductDetail(productId) {
    return callCloud('product', { action: 'getDetail', productId })
  },

  // 搜索商品
  searchProducts(keyword) {
    return callCloud('product', { action: 'search', keyword })
  },

  // 获取推荐商品
  getRecommendProducts() {
    return callCloud('product', { action: 'getRecommend' })
  }
}

// ========== 订单相关 API ==========
export const orderApi = {
  // 创建订单
  createOrder(data) {
    return callCloud('order', { action: 'create', data })
  },

  // 获取订单列表
  getOrderList(status, page = 1, pageSize = 10) {
    return callCloud('order', { action: 'getList', status, page, pageSize })
  },

  // 获取订单详情
  getOrderDetail(orderId) {
    return callCloud('order', { action: 'getDetail', orderId })
  },

  // 支付订单
  payOrder(orderId) {
    return callCloud('order', { action: 'pay', orderId })
  },

  // 取消订单
  cancelOrder(orderId) {
    return callCloud('order', { action: 'cancel', orderId })
  },

  // 扫码下单
  scanAndOrder(qrCode) {
    return callCloud('order', { action: 'scanAndOrder', qrCode })
  }
}

// ========== 优惠券相关 API ==========
export const couponApi = {
  // 获取用户优惠券列表
  getUserCoupons(status = 'all') {
    return callCloud('coupon', { action: 'getUserCoupons', status })
  },

  // 领取优惠券
  claimCoupon(couponId) {
    return callCloud('coupon', { action: 'claim', couponId })
  },

  // 获取可领取的优惠券
  getAvailableCoupons() {
    return callCloud('coupon', { action: 'getAvailable' })
  },

  // 使用优惠券
  useCoupon(couponId, orderId) {
    return callCloud('coupon', { action: 'use', couponId, orderId })
  }
}

// ========== 站点相关 API ==========
export const stationApi = {
  // 获取附近站点
  getNearbyStations(latitude, longitude) {
    return callCloud('station', { action: 'getNearby', latitude, longitude })
  },

  // 获取站点详情
  getStationDetail(stationId) {
    return callCloud('station', { action: 'getDetail', stationId })
  }
}

export default {
  userApi,
  productApi,
  orderApi,
  couponApi,
  stationApi
}
