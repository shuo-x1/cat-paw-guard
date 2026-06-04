// 云函数入口文件 - 管理端服务
const cloud = require('wx-server-sdk')
cloud.init({ env: cloud.DYNAMIC_CURRENT_MSG })

const db = cloud.database()
const _ = db.command

exports.main = async (event, context) => {
  const wxContext = cloud.getWX_CONTEXT()
  const { action } = event

  switch (action) {
    case 'getDashboard': return await getDashboard()
    case 'getUsers': return await getUsers(event)
    case 'getOrders': return await getOrders(event)
    case 'getStations': return await getStations()
    case 'getCoupons': return await getCoupons()
    case 'createCoupon': return await createCoupon(event)
    case 'getStatistics': return await getStatistics(event)
    case 'getAdminInfo': return await getAdminInfo(wxContext)
    default: return { code: -1, message: '未知操作' }
  }
}

async function getDashboard() {
  try {
    const totalUsers = await db.collection('users').count()
    const totalOrders = await db.collection('orders').where({ status: _.neq('CANCELLED') }).count()
    const totalStations = await db.collection('stations').count()
    
    const ordersRes = await db.collection('orders').where({ status: 'PAID' }).get()
    const totalRevenue = ordersRes.data.reduce((sum, o) => sum + parseFloat(o.finalAmount || 0), 0)

    const today = new Date(); today.setHours(0, 0, 0, 0)
    const newUsers = await db.collection('users').where({ createdAt: _.gte(today) }).count()
    const newOrders = await db.collection('orders').where({ createdAt: _.gte(today) }).count()
    const todayOrdersRes = await db.collection('orders').where({ createdAt: _.gte(today), status: 'PAID' }).get()
    const todayRevenue = todayOrdersRes.data.reduce((sum, o) => sum + parseFloat(o.finalAmount || 0), 0)

    const recentOrders = await db.collection('orders').orderBy('createdAt', 'desc').limit(5).get()

    return {
      code: 0,
      data: {
        overview: { totalUsers: totalUsers.total, totalOrders: totalOrders.total, totalRevenue: totalRevenue.toFixed(2), totalStations: totalStations.total },
        today: { newUsers: newUsers.total, newOrders: newOrders.total, revenue: todayRevenue.toFixed(2) },
        recentOrders: recentOrders.data
      }
    }
  } catch (e) {
    return { code: -1, message: '获取数据失败' }
  }
}

async function getUsers(event) {
  try {
    let query = db.collection('users')
    if (event.keyword) query = query.where({ nickName: db.RegExp({ regexp: event.keyword, options: 'i' }) })
    const res = await query.orderBy('createdAt', 'desc').limit(50).get()
    return { code: 0, data: res.data }
  } catch (e) {
    return { code: -1, message: '获取用户列表失败' }
  }
}

async function getOrders(event) {
  try {
    let query = db.collection('orders')
    if (event.status) query = query.where({ status: event.status })
    const res = await query.orderBy('createdAt', 'desc').limit(50).get()
    return { code: 0, data: res.data }
  } catch (e) {
    return { code: -1, message: '获取订单列表失败' }
  }
}

async function getStations() {
  try {
    const res = await db.collection('stations').orderBy('createdAt', 'desc').get()
    return { code: 0, data: res.data }
  } catch (e) {
    return { code: -1, message: '获取站点列表失败' }
  }
}

async function getCoupons() {
  try {
    const res = await db.collection('coupon_templates').orderBy('createdAt', 'desc').get()
    return { code: 0, data: res.data }
  } catch (e) {
    return { code: -1, message: '获取优惠券列表失败' }
  }
}

async function createCoupon(event) {
  try {
    const coupon = {
      title: event.title,
      description: event.description || '',
      type: 'AMOUNT',
      amount: event.amount,
      minAmount: event.minAmount || 0,
      totalCount: event.totalCount,
      remainCount: event.totalCount,
      claimedCount: 0,
      validDays: event.validDays || 30,
      status: 'ACTIVE',
      sort: 0,
      startTime: db.serverDate(),
      endTime: new Date(Date.now() + 365 * 24 * 60 * 60 * 1000),
      createdAt: db.serverDate(),
      updatedAt: db.serverDate()
    }
    await db.collection('coupon_templates').add({ data: coupon })
    return { code: 0, message: '创建成功' }
  } catch (e) {
    return { code: -1, message: '创建失败' }
  }
}

async function getStatistics(event) {
  try {
    const now = new Date()
    let startDate = new Date(now)
    if (event.period === 'week') startDate.setDate(now.getDate() - 7)
    else if (event.period === 'month') startDate.setMonth(now.getMonth() - 1)
    else startDate.setFullYear(now.getFullYear() - 1)

    const orders = await db.collection('orders').where({ createdAt: _.gte(startDate), status: _.neq('CANCELLED') }).get()
    const newUsers = await db.collection('users').where({ createdAt: _.gte(startDate) }).count()

    const totalRevenue = orders.data.reduce((sum, o) => sum + parseFloat(o.finalAmount || 0), 0)
    const avgOrderAmount = orders.data.length > 0 ? (totalRevenue / orders.data.length).toFixed(2) : '0.00'

    // 站点排行
    const stationMap = {}
    orders.data.forEach(o => {
      const key = o.stationName || '未知站点'
      stationMap[key] = (stationMap[key] || 0) + parseFloat(o.finalAmount || 0)
    })
    const stationRank = Object.entries(stationMap).map(([name, revenue]) => ({ name, revenue: revenue.toFixed(2) })).sort((a, b) => b.revenue - a.revenue)

    return {
      code: 0,
      data: {
        metrics: { totalOrders: orders.data.length, totalRevenue: totalRevenue.toFixed(2), avgOrderAmount, newUsers: newUsers.total },
        stationRank
      }
    }
  } catch (e) {
    return { code: -1, message: '获取统计失败' }
  }
}

async function getAdminInfo(wxContext) {
  try {
    const res = await db.collection('system_admins').where({ openid: wxContext.OPENID }).get()
    if (res.data.length > 0) return { code: 0, data: res.data[0] }
    return { code: 0, data: { name: '管理员', role: 'SUPER_ADMIN' } }
  } catch (e) {
    return { code: -1, message: '获取信息失败' }
  }
}
