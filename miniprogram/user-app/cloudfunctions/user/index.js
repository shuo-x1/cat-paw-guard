// 云函数入口文件
const cloud = require('wx-server-sdk')
cloud.init({ env: cloud.DYNAMIC_CURRENT_MSG })

const db = cloud.database()
const _ = db.command

// 云函数入口函数
exports.main = async (event, context) => {
  const wxContext = cloud.getWXContext()
  const { action } = event

  switch (action) {
    case 'silentLogin':
      return handleSilentLogin(wxContext)
    case 'login':
      return handleLogin(event, wxContext)
    case 'getUserInfo':
      return handleGetUserInfo(wxContext)
    case 'updateUserInfo':
      return handleUpdateUserInfo(event, wxContext)
    default:
      return { code: -1, message: '未知操作' }
  }
}

// 静默登录 - 仅获取openid
async function handleSilentLogin(wxContext) {
  return {
    code: 0,
    openid: wxContext.OPENID,
    appid: wxContext.APPID
  }
}

// 微信登录 - 获取/创建用户
async function handleLogin(event, wxContext) {
  const openid = wxContext.OPENID
  const { userInfo } = event

  try {
    // 查找已有用户
    const userRes = await db.collection('users').where({ openid }).get()
    
    if (userRes.data.length > 0) {
      // 更新用户信息
      const user = userRes.data[0]
      await db.collection('users').doc(user._id).update({
        data: {
          nickName: userInfo.nickName,
          avatarUrl: userInfo.avatarUrl,
          lastLoginTime: db.serverDate(),
          loginCount: _.inc(1)
        }
      })

      // 获取统计数据
      const orderCount = await db.collection('orders').where({ userId: openid, status: _.neq('CANCELLED') }).count()
      const couponCount = await db.collection('user_coupons').where({ userId: openid, status: 'ACTIVE' }).count()

      return {
        code: 0,
        data: {
          userInfo: { ...user, nickName: userInfo.nickName, avatarUrl: userInfo.avatarUrl },
          token: openid, // 简化token，实际应使用JWT
          orderCount: orderCount.total,
          couponCount: couponCount.total
        }
      }
    } else {
      // 创建新用户
      const newUser = {
        openid,
        nickName: userInfo.nickName,
        avatarUrl: userInfo.avatarUrl,
        gender: userInfo.gender || 0,
        phone: '',
        realName: '',
        status: 'ACTIVE',
        points: 0,
        totalPurchases: 0,
        totalAmount: 0,
        loginCount: 1,
        lastLoginTime: db.serverDate(),
        createdAt: db.serverDate(),
        updatedAt: db.serverDate()
      }

      const addRes = await db.collection('users').add({ data: newUser })
      
      // 新用户送优惠券
      await db.collection('user_coupons').add({
        data: {
          userId: openid,
          couponId: 'NEW_USER_5',
          title: '新人立减5元',
          type: 'AMOUNT',
          amount: 5,
          minAmount: 10,
          status: 'ACTIVE',
          createdAt: db.serverDate(),
          endAt: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000)
        }
      })

      return {
        code: 0,
        data: {
          userInfo: newUser,
          token: openid,
          orderCount: 0,
          couponCount: 1
        }
      }
    }
  } catch (e) {
    console.error('登录失败:', e)
    return { code: -1, message: '登录失败' }
  }
}

// 获取用户信息
async function handleGetUserInfo(wxContext) {
  const openid = wxContext.OPENID
  try {
    const res = await db.collection('users').where({ openid }).get()
    if (res.data.length > 0) {
      return { code: 0, data: res.data[0] }
    }
    return { code: -1, message: '用户不存在' }
  } catch (e) {
    return { code: -1, message: '获取用户信息失败' }
  }
}

// 更新用户信息
async function handleUpdateUserInfo(event, wxContext) {
  const openid = wxContext.OPENID
  const { data } = event
  try {
    await db.collection('users').where({ openid }).update({
      data: {
        ...data,
        updatedAt: db.serverDate()
      }
    })
    return { code: 0, message: '更新成功' }
  } catch (e) {
    return { code: -1, message: '更新失败' }
  }
}
