// 云函数入口文件 - 订单服务
const cloud = require('wx-server-sdk')
cloud.init({ env: cloud.DYNAMIC_CURRENT_MSG })

const db = cloud.database()
const _ = db.command

exports.main = async (event, context) => {
  const wxContext = cloud.getWXContext()
  const { action } = event

  switch (action) {
    case 'create':
      return await createOrder(event, wxContext)
    case 'getList':
      return await getOrderList(event, wxContext)
    case 'getDetail':
      return await getOrderDetail(event)
    case 'pay':
      return await payOrder(event, wxContext)
    case 'cancel':
      return await cancelOrder(event, wxContext)
    case 'scanAndOrder':
      return await scanAndOrder(event)
    default:
      return { code: -1, message: '未知操作' }
  }
}

// 扫码下单 - 获取站点信息和商品
async function scanAndOrder(event) {
  try {
    const { qrCode } = event
    // 根据二维码查找站点
    let stationRes = await db.collection('stations').where({ qrCode }).get()
    
    if (stationRes.data.length === 0) {
      // 如果没有二维码匹配，尝试用站点编码
      stationRes = await db.collection('stations').where({ stationCode: qrCode }).get()
    }

    if (stationRes.data.length === 0) {
      return { code: -1, message: '站点不存在，请检查二维码' }
    }

    const station = stationRes.data[0]
    
    // 获取站点商品
    const productRes = await db.collection('products')
      .where({ stationId: station._id, status: 'ACTIVE', stockQuantity: _.gt(0) })
      .get()

    return {
      code: 0,
      data: {
        station: {
          _id: station._id,
          name: station.name,
          address: station.address,
          qrCode: station.qrCode
        },
        products: productRes.data.map(p => ({
          _id: p._id,
          name: p.name,
          typeName: getTypeName(p.type),
          type: p.type,
          price: p.price,
          stock: p.stockQuantity,
          emoji: getEmoji(p.type)
        }))
      }
    }
  } catch (e) {
    console.error('扫码下单失败:', e)
    return { code: -1, message: '获取站点信息失败' }
  }
}

// 创建订单
async function createOrder(event, wxContext) {
  const openid = wxContext.OPENID
  const { data } = event

  try {
    // 生成订单号
    const orderNo = 'CF' + Date.now() + Math.random().toString(36).substr(2, 4).toUpperCase()
    
    // 计算金额
    let totalAmount = 0
    const products = data.products || []
    for (const prod of products) {
      totalAmount += prod.unitPrice * prod.quantity
    }

    let discountAmount = 0
    if (data.couponId) {
      const couponRes = await db.collection('user_coupons').doc(data.couponId).get()
      if (couponRes.data && couponRes.data.status === 'ACTIVE') {
        discountAmount = couponRes.data.amount || 0
        if (couponRes.data.minAmount && totalAmount < couponRes.data.minAmount) {
          discountAmount = 0
        }
      }
    }

    const finalAmount = Math.max(0, totalAmount - discountAmount)

    // 创建订单
    const order = {
      orderNo,
      userId: openid,
      stationId: data.stationId,
      stationName: data.stationName,
      products: data.products,
      totalAmount: totalAmount.toFixed(2),
      discountAmount: discountAmount.toFixed(2),
      finalAmount: finalAmount.toFixed(2),
      couponId: data.couponId || null,
      status: 'PENDING',
      paymentMethod: null,
      paymentNo: null,
      paidAt: null,
      createdAt: db.serverDate(),
      updatedAt: db.serverDate()
    }

    const addRes = await db.collection('orders').add({ data: order })

    // 使用优惠券
    if (data.couponId && discountAmount > 0) {
      await db.collection('user_coupons').doc(data.couponId).update({
        data: { status: 'USED', usedAt: db.serverDate(), orderId: addRes._id }
      })
    }

    return {
      code: 0,
      data: {
        orderId: addRes._id,
        orderNo,
        totalAmount: totalAmount.toFixed(2),
        discountAmount: discountAmount.toFixed(2),
        finalAmount: finalAmount.toFixed(2),
        payment: null // 实际项目中需要调用微信支付统一下单接口
      }
    }
  } catch (e) {
    console.error('创建订单失败:', e)
    return { code: -1, message: '创建订单失败' }
  }
}

// 获取订单列表
async function getOrderList(event, wxContext) {
  const openid = wxContext.OPENID
  const { status, page = 1, pageSize = 10 } = event

  try {
    let query = db.collection('orders').where({ userId: openid })
    if (status) {
      query = query.where({ status })
    }

    const countRes = await query.count()
    const res = await query
      .orderBy('createdAt', 'desc')
      .skip((page - 1) * pageSize)
      .limit(pageSize)
      .get()

    return {
      code: 0,
      data: {
        list: res.data.map(o => ({ ...o, createdAt: formatTime(o.createdAt) })),
        total: countRes.total,
        page,
        pageSize
      }
    }
  } catch (e) {
    return { code: -1, message: '获取订单列表失败' }
  }
}

// 获取订单详情
async function getOrderDetail(event) {
  try {
    const { orderId } = event
    const res = await db.collection('orders').doc(orderId).get()
    return {
      code: 0,
      data: { ...res.data, createdAt: formatTime(res.data.createdAt), paidAt: formatTime(res.data.paidAt) }
    }
  } catch (e) {
    return { code: -1, message: '获取订单详情失败' }
  }
}

// 支付订单
async function payOrder(event, wxContext) {
  const openid = wxContext.OPENID
  const { orderId } = event

  try {
    const orderRes = await db.collection('orders').doc(orderId).get()
    const order = orderRes.data

    if (!order || order.userId !== openid) {
      return { code: -1, message: '订单不存在' }
    }

    if (order.status !== 'PENDING') {
      return { code: -1, message: '订单状态异常' }
    }

    // 更新订单状态为已支付
    await db.collection('orders').doc(orderId).update({
      data: {
        status: 'PAID',
        paymentMethod: 'WECHAT',
        paidAt: db.serverDate(),
        updatedAt: db.serverDate()
      }
    })

    // 扣减库存
    for (const prod of order.products) {
      await db.collection('products').doc(prod.productId).update({
        data: { stockQuantity: _.inc(-prod.quantity) }
      })
    }

    // 更新用户统计
    await db.collection('users').where({ openid }).update({
      data: {
        totalPurchases: _.inc(1),
        totalAmount: _.inc(parseFloat(order.finalAmount))
      }
    })

    return {
      code: 0,
      data: {
        payment: null // 实际项目中需要调用微信支付
      }
    }
  } catch (e) {
    console.error('支付失败:', e)
    return { code: -1, message: '支付失败' }
  }
}

// 取消订单
async function cancelOrder(event, wxContext) {
  const openid = wxContext.OPENID
  const { orderId } = event

  try {
    const orderRes = await db.collection('orders').doc(orderId).get()
    if (orderRes.data.userId !== openid) {
      return { code: -1, message: '无权操作' }
    }

    await db.collection('orders').doc(orderId).update({
      data: { status: 'CANCELLED', updatedAt: db.serverDate() }
    })

    // 退还优惠券
    if (orderRes.data.couponId) {
      await db.collection('user_coupons').doc(orderRes.data.couponId).update({
        data: { status: 'ACTIVE', usedAt: null, orderId: null }
      })
    }

    return { code: 0, message: '取消成功' }
  } catch (e) {
    return { code: -1, message: '取消失败' }
  }
}

function getTypeName(type) {
  const map = { 'DRY_FOOD': '干粮', 'WET_FOOD': '湿粮', 'TREATS': '零食', 'SUPPLEMENTS': '保健品' }
  return map[type] || '猫粮'
}

function getEmoji(type) {
  const map = { 'DRY_FOOD': '🐱', 'WET_FOOD': '🐟', 'TREATS': '🍗', 'SUPPLEMENTS': '💊' }
  return map[type] || '🐱'
}

function formatTime(date) {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}
