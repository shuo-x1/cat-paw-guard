// 云函数入口文件 - 商品服务
const cloud = require('wx-server-sdk')
cloud.init({ env: cloud.DYNAMIC_CURRENT_MSG })

const db = cloud.database()
const _ = db.command

exports.main = async (event, context) => {
  const { action } = event

  switch (action) {
    case 'getByStation':
      return await getByStation(event)
    case 'getDetail':
      return await getDetail(event)
    case 'search':
      return await searchProducts(event)
    case 'getRecommend':
      return await getRecommend()
    default:
      return { code: -1, message: '未知操作' }
  }
}

// 获取站点商品列表
async function getByStation(event) {
  try {
    const { stationId } = event
    const res = await db.collection('products')
      .where({ stationId, status: 'ACTIVE' })
      .orderBy('sort', 'asc')
      .get()
    
    return {
      code: 0,
      data: res.data.map(p => ({
        ...p,
        typeName: getTypeName(p.type),
        emoji: getEmoji(p.type)
      }))
    }
  } catch (e) {
    return { code: -1, message: '获取商品列表失败' }
  }
}

// 获取商品详情
async function getDetail(event) {
  try {
    const { productId } = event
    const res = await db.collection('products').doc(productId).get()
    return {
      code: 0,
      data: { ...res.data, typeName: getTypeName(res.data.type), emoji: getEmoji(res.data.type) }
    }
  } catch (e) {
    return { code: -1, message: '获取商品详情失败' }
  }
}

// 搜索商品
async function searchProducts(event) {
  try {
    const { keyword } = event
    const res = await db.collection('products')
      .where(_.or([
        { name: db.RegExp({ regexp: keyword, options: 'i' }) },
        { brand: db.RegExp({ regexp: keyword, options: 'i' }) }
      ]))
      .where({ status: 'ACTIVE' })
      .limit(20)
      .get()
    
    return {
      code: 0,
      data: res.data.map(p => ({ ...p, typeName: getTypeName(p.type), emoji: getEmoji(p.type) }))
    }
  } catch (e) {
    return { code: -1, message: '搜索失败' }
  }
}

// 获取推荐商品
async function getRecommend() {
  try {
    const res = await db.collection('products')
      .where({ status: 'ACTIVE', isRecommend: true })
      .limit(8)
      .get()
    
    if (res.data.length === 0) {
      // 如果没有推荐标记，返回最新商品
      const allRes = await db.collection('products')
        .where({ status: 'ACTIVE' })
        .orderBy('createdAt', 'desc')
        .limit(8)
        .get()
      return {
        code: 0,
        data: allRes.data.map(p => ({ ...p, typeName: getTypeName(p.type), emoji: getEmoji(p.type) }))
      }
    }

    return {
      code: 0,
      data: res.data.map(p => ({ ...p, typeName: getTypeName(p.type), emoji: getEmoji(p.type) }))
    }
  } catch (e) {
    return { code: -1, message: '获取推荐失败' }
  }
}

function getTypeName(type) {
  const map = {
    'DRY_FOOD': '干粮',
    'WET_FOOD': '湿粮',
    'TREATS': '零食',
    'SUPPLEMENTS': '保健品'
  }
  return map[type] || '猫粮'
}

function getEmoji(type) {
  const map = {
    'DRY_FOOD': '🐱',
    'WET_FOOD': '🐟',
    'TREATS': '🍗',
    'SUPPLEMENTS': '💊'
  }
  return map[type] || '🐱'
}
