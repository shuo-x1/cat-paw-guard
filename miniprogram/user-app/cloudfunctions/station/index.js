// 云函数入口文件 - 站点服务
const cloud = require('wx-server-sdk')
cloud.init({ env: cloud.DYNAMIC_CURRENT_MSG })

const db = cloud.database()
const _ = db.command

exports.main = async (event, context) => {
  const { action } = event

  switch (action) {
    case 'getNearby':
      return await getNearbyStations(event)
    case 'getDetail':
      return await getStationDetail(event)
    default:
      return { code: -1, message: '未知操作' }
  }
}

// 获取附近站点
async function getNearbyStations(event) {
  try {
    const { latitude, longitude } = event
    
    // 获取所有站点（云数据库不支持地理查询，需在客户端排序）
    const res = await db.collection('stations')
      .where({ status: 'ACTIVE' })
      .limit(50)
      .get()

    // 计算距离并排序
    const stations = res.data.map(s => {
      const distance = getDistance(latitude, longitude, s.latitude, s.longitude)
      return {
        ...s,
        distance: distance < 1000 ? `${Math.round(distance)}m` : `${(distance / 1000).toFixed(1)}km`
      }
    }).sort((a, b) => {
      const distA = parseFloat(a.distance)
      const distB = parseFloat(b.distance)
      return distA - distB
    })

    return { code: 0, data: stations.slice(0, 10) }
  } catch (e) {
    return { code: -1, message: '获取站点失败' }
  }
}

// 获取站点详情
async function getStationDetail(event) {
  try {
    const { stationId } = event
    const res = await db.collection('stations').doc(stationId).get()
    return { code: 0, data: res.data }
  } catch (e) {
    return { code: -1, message: '获取站点详情失败' }
  }
}

// 计算两点间距离（Haversine公式）
function getDistance(lat1, lng1, lat2, lng2) {
  const rad = Math.PI / 180
  const dLat = (lat2 - lat1) * rad
  const dLng = (lng2 - lng1) * rad
  const a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
    Math.cos(lat1 * rad) * Math.cos(lat2 * rad) *
    Math.sin(dLng / 2) * Math.sin(dLng / 2)
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
  return 6371000 * c // 返回米
}
