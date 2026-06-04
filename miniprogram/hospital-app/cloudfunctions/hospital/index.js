// 云函数入口文件 - 医护端服务
const cloud = require('wx-server-sdk')
cloud.init({ env: cloud.DYNAMIC_CURRENT_MSG })

const db = cloud.database()
const _ = db.command

exports.main = async (event, context) => {
  const wxContext = cloud.getWX_CONTEXT()
  const { action } = event

  switch (action) {
    case 'getDashboard': return await getDashboard(wxContext)
    case 'getProducts': return await getProducts(event)
    case 'getProductDetail': return await getProductDetail(event)
    case 'addProduct': return await addProduct(event, wxContext)
    case 'updateProduct': return await updateProduct(event)
    case 'deleteProduct': return await deleteProduct(event)
    case 'getSterilizationRecords': return await getSterilizationRecords(event)
    case 'getSterilizationDetail': return await getSterilizationDetail(event)
    case 'addSterilizationRecord': return await addSterilizationRecord(event, wxContext)
    case 'updateSterilizationRecord': return await updateSterilizationRecord(event)
    case 'getStatistics': return await getStatistics(event)
    case 'getStaffInfo': return await getStaffInfo(wxContext)
    default: return { code: -1, message: '未知操作' }
  }
}

async function getDashboard(wxContext) {
  try {
    const today = new Date()
    today.setHours(0, 0, 0, 0)
    
    const ordersToday = await db.collection('orders').where({ createdAt: _.gte(today), status: _.neq('CANCELLED') }).count()
    const lowStock = await db.collection('products').where({ stockQuantity: _.lte(5), status: 'ACTIVE' }).count()
    const sterToday = await db.collection('sterilization_records').where({ surgeryDate: _.gte(today) }).count()
    
    const revenueRes = await db.collection('orders').where({ createdAt: _.gte(today), status: 'PAID' }).get()
    const revenue = revenueRes.data.reduce((sum, o) => sum + parseFloat(o.finalAmount || 0), 0)

    const lowStockProducts = await db.collection('products').where({ stockQuantity: _.lte(5), status: 'ACTIVE' }).limit(10).get()
    const todayRecords = await db.collection('sterilization_records').where({ surgeryDate: _.gte(today) }).limit(10).get()

    return {
      code: 0,
      data: {
        stats: { todayOrders: ordersToday.total, lowStock: lowStock.total, todaySterilization: sterToday.total, revenue: revenue.toFixed(2) },
        lowStockProducts: lowStockProducts.data,
        todayRecords: todayRecords.data
      }
    }
  } catch (e) {
    return { code: -1, message: '获取数据失败' }
  }
}

async function getProducts(event) {
  try {
    let query = db.collection('products').where({ status: 'ACTIVE' })
    if (event.type) query = query.where({ type: event.type })
    if (event.keyword) query = query.where({ name: db.RegExp({ regexp: event.keyword, options: 'i' }) })
    const res = await query.orderBy('createdAt', 'desc').limit(50).get()
    return { code: 0, data: res.data }
  } catch (e) {
    return { code: -1, message: '获取产品列表失败' }
  }
}

async function getProductDetail(event) {
  try {
    const res = await db.collection('products').doc(event.productId).get()
    return { code: 0, data: res.data }
  } catch (e) {
    return { code: -1, message: '获取详情失败' }
  }
}

async function addProduct(event, wxContext) {
  try {
    const product = {
      productCode: 'P' + Date.now(),
      name: event.name,
      type: event.type,
      price: parseFloat(event.price),
      stockQuantity: parseInt(event.stockQuantity),
      minStockLevel: parseInt(event.minStockLevel || '5'),
      brand: event.brand || '',
      ageGroup: event.ageGroup || '',
      description: event.description || '',
      ingredients: event.ingredients || '',
      status: 'ACTIVE',
      isRecommend: false,
      sort: 0,
      createdBy: wxContext.OPENID,
      createdAt: db.serverDate(),
      updatedAt: db.serverDate()
    }
    await db.collection('products').add({ data: product })
    return { code: 0, message: '添加成功' }
  } catch (e) {
    return { code: -1, message: '添加失败' }
  }
}

async function updateProduct(event) {
  try {
    const { productId, ...data } = event
    if (data.price) data.price = parseFloat(data.price)
    if (data.stockQuantity) data.stockQuantity = parseInt(data.stockQuantity)
    if (data.minStockLevel) data.minStockLevel = parseInt(data.minStockLevel)
    data.updatedAt = db.serverDate()
    await db.collection('products').doc(productId).update({ data })
    return { code: 0, message: '更新成功' }
  } catch (e) {
    return { code: -1, message: '更新失败' }
  }
}

async function deleteProduct(event) {
  try {
    await db.collection('products').doc(event.productId).update({ data: { status: 'DISCONTINUED', updatedAt: db.serverDate() } })
    return { code: 0, message: '删除成功' }
  } catch (e) {
    return { code: -1, message: '删除失败' }
  }
}

async function getSterilizationRecords(event) {
  try {
    let query = db.collection('sterilization_records').where({ status: 'ACTIVE' })
    if (event.status) query = query.where({ recoveryStatus: event.status })
    const res = await query.orderBy('createdAt', 'desc').limit(50).get()
    return { code: 0, data: res.data }
  } catch (e) {
    return { code: -1, message: '获取记录失败' }
  }
}

async function getSterilizationDetail(event) {
  try {
    const res = await db.collection('sterilization_records').doc(event.recordId).get()
    return { code: 0, data: res.data }
  } catch (e) {
    return { code: -1, message: '获取详情失败' }
  }
}

async function addSterilizationRecord(event, wxContext) {
  try {
    const record = {
      recordNo: 'SR' + Date.now(),
      catName: event.catName,
      gender: event.gender,
      sterilizationType: event.sterilizationType,
      breed: event.breed || '',
      weight: event.weight ? parseFloat(event.weight) : null,
      age: event.age ? parseInt(event.age) : null,
      color: event.color || '',
      ownerName: event.ownerName || '',
      ownerPhone: event.ownerPhone || '',
      surgeryDate: event.surgeryDate ? new Date(event.surgeryDate) : null,
      surgeonName: event.surgeonName || '',
      recoveryStatus: event.recoveryStatus || 'PRE_SURGERY',
      surgeryNotes: event.surgeryNotes || '',
      followUpDate: event.followUpDate ? new Date(event.followUpDate) : null,
      status: 'ACTIVE',
      createdBy: wxContext.OPENID,
      createdAt: db.serverDate(),
      updatedAt: db.serverDate()
    }
    await db.collection('sterilization_records').add({ data: record })
    return { code: 0, message: '添加成功' }
  } catch (e) {
    return { code: -1, message: '添加失败' }
  }
}

async function updateSterilizationRecord(event) {
  try {
    const { recordId, ...data } = event
    if (data.weight) data.weight = parseFloat(data.weight)
    if (data.age) data.age = parseInt(data.age)
    if (data.surgeryDate) data.surgeryDate = new Date(data.surgeryDate)
    if (data.followUpDate) data.followUpDate = new Date(data.followUpDate)
    data.updatedAt = db.serverDate()
    await db.collection('sterilization_records').doc(recordId).update({ data })
    return { code: 0, message: '更新成功' }
  } catch (e) {
    return { code: -1, message: '更新失败' }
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
    const products = await db.collection('products').where({ status: 'ACTIVE' }).count()
    const records = await db.collection('sterilization_records').where({ createdAt: _.gte(startDate) }).get()

    const totalRevenue = orders.data.reduce((sum, o) => sum + parseFloat(o.finalAmount || 0), 0)

    // 销量排行
    const salesMap = {}
    orders.data.forEach(o => {
      (o.products || []).forEach(p => {
        salesMap[p.productName] = (salesMap[p.productName] || 0) + (p.quantity || 0)
      })
    })
    const salesRank = Object.entries(salesMap).map(([name, sales]) => ({ name, sales })).sort((a, b) => b.sales - a.sales).slice(0, 5)

    // 绝育统计
    const male = records.data.filter(r => r.sterilizationType === 'NEUTER').length
    const female = records.data.filter(r => r.sterilizationType === 'SPAY').length
    const recovering = records.data.filter(r => r.recoveryStatus === 'RECOVERING').length
    const recovered = records.data.filter(r => r.recoveryStatus === 'RECOVERED').length

    return {
      code: 0,
      data: {
        metrics: { totalOrders: orders.data.length, totalRevenue: totalRevenue.toFixed(2), totalProducts: products.total, totalSterilization: records.data.length },
        salesRank,
        sterStats: { male, female, recovering, recovered }
      }
    }
  } catch (e) {
    return { code: -1, message: '获取统计失败' }
  }
}

async function getStaffInfo(wxContext) {
  try {
    const res = await db.collection('hospital_staff').where({ openid: wxContext.OPENID }).get()
    if (res.data.length > 0) return { code: 0, data: res.data[0] }
    return { code: 0, data: { name: '医护端', role: 'DOCTOR' } }
  } catch (e) {
    return { code: -1, message: '获取信息失败' }
  }
}
