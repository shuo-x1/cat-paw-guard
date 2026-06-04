// 云函数入口文件 - 优惠券服务
const cloud = require('wx-server-sdk')
cloud.init({ env: cloud.DYNAMIC_CURRENT_MSG })

const db = cloud.database()
const _ = db.command

exports.main = async (event, context) => {
  const wxContext = cloud.getWXContext()
  const { action } = event

  switch (action) {
    case 'getUserCoupons':
      return await getUserCoupons(event, wxContext)
    case 'claim':
      return await claimCoupon(event, wxContext)
    case 'getAvailable':
      return await getAvailableCoupons(wxContext)
    case 'use':
      return await useCoupon(event, wxContext)
    default:
      return { code: -1, message: '未知操作' }
  }
}

// 获取用户优惠券
async function getUserCoupons(event, wxContext) {
  const openid = wxContext.OPENID
  const { status } = event

  try {
    let query = db.collection('user_coupons').where({ userId: openid })
    if (status && status !== 'all') {
      query = query.where({ status })
    }

    const res = await query.orderBy('createdAt', 'desc').get()
    return {
      code: 0,
      data: res.data.map(c => ({
        ...c,
        expireText: formatExpire(c.endAt)
      }))
    }
  } catch (e) {
    return { code: -1, message: '获取优惠券失败' }
  }
}

// 领取优惠券
async function claimCoupon(event, wxContext) {
  const openid = wxContext.OPENID
  const { couponId } = event

  try {
    // 检查是否已领取
    const existRes = await db.collection('user_coupons').where({
      userId: openid,
      couponId
    }).get()

    if (existRes.data.length > 0) {
      return { code: -1, message: '您已领取过该优惠券' }
    }

    // 获取优惠券模板
    const templateRes = await db.collection('coupon_templates').doc(couponId).get()
    if (!templateRes.data) {
      return { code: -1, message: '优惠券不存在' }
    }

    const template = templateRes.data
    if (template.remainCount <= 0) {
      return { code: -1, message: '优惠券已被领完' }
    }

    // 创建用户优惠券
    await db.collection('user_coupons').add({
      data: {
        userId: openid,
        couponId: template._id,
        title: template.title,
        description: template.description,
        type: template.type,
        amount: template.amount,
        minAmount: template.minAmount || 0,
        status: 'ACTIVE',
        createdAt: db.serverDate(),
        endAt: new Date(Date.now() + (template.validDays || 30) * 24 * 60 * 60 * 1000)
      }
    })

    // 减少库存
    await db.collection('coupon_templates').doc(couponId).update({
      data: { remainCount: _.inc(-1), claimedCount: _.inc(1) }
    })

    return { code: 0, message: '领取成功' }
  } catch (e) {
    console.error('领取优惠券失败:', e)
    return { code: -1, message: '领取失败' }
  }
}

// 获取可领取优惠券
async function getAvailableCoupons(wxContext) {
  try {
    const now = new Date()
    const res = await db.collection('coupon_templates')
      .where({
        status: 'ACTIVE',
        remainCount: _.gt(0),
        startTime: _.lte(now),
        endTime: _.gte(now)
      })
      .orderBy('sort', 'asc')
      .get()

    return { code: 0, data: res.data }
  } catch (e) {
    return { code: -1, message: '获取可领券失败' }
  }
}

// 使用优惠券
async function useCoupon(event, wxContext) {
  const openid = wxContext.OPENID
  const { couponId, orderId } = event

  try {
    await db.collection('user_coupons').doc(couponId).update({
      data: {
        status: 'USED',
        usedAt: db.serverDate(),
        orderId
      }
    })
    return { code: 0, message: '使用成功' }
  } catch (e) {
    return { code: -1, message: '使用失败' }
  }
}

function formatExpire(date) {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} 到期`
}
