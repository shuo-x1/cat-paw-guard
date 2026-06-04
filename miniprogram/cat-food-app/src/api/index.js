// ============================================================
// 猫爪守护 API 层 - 云开发接口封装
// 项目：美团首届 AI Hackathon 参赛项目
// 当前使用模拟数据，后续替换为真实云函数调用
// ============================================================

// ---------- 登录与权限 ----------

// 登录（手机号+验证码 或 微信一键登录）
export const login = (params) => {
  return new Promise((resolve) => {
    setTimeout(() => {
      const userId = 'uid_' + Date.now()
      resolve({
        token: 'mock_token_' + Date.now(),
        userInfo: {
          _id: userId,
          nickName: params?.phone ? '手机用户' : '微信用户',
          avatarUrl: '',
          openId: 'mock_openid_' + Date.now(),
          phone: params?.phone || '',
          role: 'user',
          isVerified: false,
          isActive: true,
          charityPoints: 0
        }
      })
    }, 500)
  })
}

// 验证用户是否有某角色的权限
// 四角色权限体系：
// - 普通用户(user)：任意微信用户可自动注册登录
// - 美团骑手(rider)：需绑定美团骑手身份，后台审核
// - 医护人员(hospital)：需合作宠物医院认证，后台审核通过
// - 管理员(admin)：需系统授权 role === 'admin' 且 isActive === true
export const checkRolePermission = (userId, role) => {
  return new Promise((resolve) => {
    setTimeout(() => {
      if (role === 'user') {
        resolve({ allowed: true })
      } else if (role === 'rider') {
        // 骑手：需绑定美团骑手身份
        resolve({
          allowed: true,  // 模拟通过
          message: ''
        })
      } else if (role === 'hospital') {
        resolve({
          allowed: true,  // 模拟通过
          message: ''
        })
      } else if (role === 'admin') {
        resolve({
          allowed: true,  // 模拟通过
          message: ''
        })
      } else {
        resolve({ allowed: false, message: '未知身份类型' })
      }
    }, 300)
  })
}

// ---------- 猫粮产品 ----------

export const getProducts = () => {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve([
        { id: 1, name: '皇家幼猫粮 2kg', price: 89, stock: 100, image: '', brand: '皇家', type: '幼猫', weight: '2kg' },
        { id: 2, name: '渴望六种鱼 5.4kg', price: 299, stock: 50, image: '', brand: '渴望', type: '全阶段', weight: '5.4kg' },
        { id: 3, name: '爱肯拿鸡肉 4.5kg', price: 189, stock: 80, image: '', brand: '爱肯拿', type: '成猫', weight: '4.5kg' },
        { id: 4, name: '冠能室内猫 3kg', price: 129, stock: 60, image: '', brand: '冠能', type: '成猫', weight: '3kg' }
      ])
    }, 300)
  })
}

// ---------- 站点 ----------

export const getStations = () => {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve([
        { id: 1, name: '北京大学信箱式救助站', address: '北京大学校内', distance: '0.8km', phone: '010-12345678', status: 'open', statusText: '运行中', cats: 5, stock: 80, hasCamera: true },
        { id: 2, name: '清华大学信箱式救助站', address: '清华大学校内', distance: '2.3km', phone: '010-87654321', status: 'open', statusText: '运行中', cats: 3, stock: 65, hasCamera: true },
        { id: 3, name: '中关村信箱式救助站', address: '海淀区中关村大街', distance: '3.5km', phone: '010-11223344', status: 'low_stock', statusText: '库存不足', cats: 2, stock: 15, hasCamera: false }
      ])
    }, 300)
  })
}

// ---------- 订单 ----------

export const getOrders = () => {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve([
        { id: 'ORD20260525001', productName: '皇家幼猫粮', quantity: 2, totalPrice: 178, status: 'completed', statusText: '已完成', createTime: '2026-05-20 14:30', stationName: '北京大学信箱式救助站', charityPoints: 18 },
        { id: 'ORD20260525002', productName: '渴望六种鱼', quantity: 1, totalPrice: 299, status: 'delivering', statusText: '骑手补货中', createTime: '2026-05-22 09:15', stationName: '清华大学信箱式救助站', riderName: '王骑手', charityPoints: 30 },
        { id: 'ORD20260525003', productName: '爱肯拿鸡肉', quantity: 3, totalPrice: 567, status: 'paid', statusText: '已支付', createTime: '2026-05-23 16:45', stationName: '中关村信箱式救助站', charityPoints: 57 }
      ])
    }, 300)
  })
}

export const getOrderDetail = (orderId) => {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve({
        id: orderId || 'ORD20260525001',
        productName: '皇家幼猫粮 2kg',
        quantity: 2,
        totalPrice: 178,
        status: 'completed',
        statusText: '已完成',
        createTime: '2026-05-20 14:30',
        stationName: '北京大学信箱式救助站',
        stationAddress: '北京大学校内',
        payTime: '2026-05-20 14:31',
        completeTime: '2026-05-20 16:00',
        charityPoints: 18,
        couponAwarded: '美团外卖满30减5券'
      })
    }, 300)
  })
}

// ---------- 优惠券 + 公益积分 ----------

export const getCoupons = () => {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve([
        { id: 1, title: '投喂公益券', amount: 5, minSpend: 30, type: 'discount', source: '公益投喂奖励', status: 'available', statusText: '可使用', expireDate: '2026-06-30' },
        { id: 2, title: '打卡积分兑换券', amount: 10, minSpend: 50, type: 'discount', source: '公益打卡积分兑换', status: 'available', statusText: '可使用', expireDate: '2026-06-15' },
        { id: 3, title: '新用户专享券', amount: 20, minSpend: 100, type: 'discount', source: '新用户注册', status: 'used', statusText: '已使用', expireDate: '2026-05-20' },
        { id: 4, title: '暑期公益特惠', amount: 15, minSpend: 80, type: 'discount', source: '暑期公益活动', status: 'expired', statusText: '已过期', expireDate: '2026-04-30' }
      ])
    }, 300)
  })
}

// 公益打卡记录
export const getCheckinRecords = () => {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve([
        { id: 1, date: '2026-05-25', stationName: '北京大学信箱式救助站', type: '投喂打卡', points: 5, catInfo: '投喂了小白' },
        { id: 2, date: '2026-05-24', stationName: '清华大学信箱式救助站', type: '状态反馈', points: 3, catInfo: '反馈橘子状态良好' },
        { id: 3, date: '2026-05-23', stationName: '北京大学信箱式救助站', type: '投喂打卡', points: 5, catInfo: '投喂了花花' }
      ])
    }, 300)
  })
}

// ---------- 流浪猫信息 ----------

export const getCatList = () => {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve([
        { id: 1, name: '小白', color: '白色', gender: '母', age: '约1岁', stationId: 1, stationName: '北京大学信箱式救助站', healthStatus: '健康', isSterilized: true, photoUrl: '', lastSeen: '2026-05-25', aiAlert: '' },
        { id: 2, name: '橘子', color: '橘色', gender: '公', age: '约2岁', stationId: 1, stationName: '北京大学信箱式救助站', healthStatus: '健康', isSterilized: true, photoUrl: '', lastSeen: '2026-05-24', aiAlert: '' },
        { id: 3, name: '花花', color: '三花', gender: '母', age: '约8个月', stationId: 2, stationName: '清华大学信箱式救助站', healthStatus: '偏瘦', isSterilized: false, photoUrl: '', lastSeen: '2026-05-25', aiAlert: 'AI检测：疑似消瘦，建议关注' },
        { id: 4, name: '黑豆', color: '黑色', gender: '公', age: '约3岁', stationId: 3, stationName: '中关村信箱式救助站', healthStatus: '外伤', isSterilized: true, photoUrl: '', lastSeen: '2026-05-23', aiAlert: 'AI检测：疑似右前肢外伤，建议就医' }
      ])
    }, 300)
  })
}

// ---------- 绝育记录 ----------

export const getSterilizationRecords = () => {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve([
        { id: 1, catName: '小白', color: '白色', gender: '母', age: '1岁', operationDate: '2026-05-10', operator: '张医生', hospital: '宠爱有家宠物医院', status: 'completed', statusText: '已完成', notes: '恢复良好', fundSource: '公益募捐', fundAmount: 500 },
        { id: 2, catName: '橘子', color: '橘色', gender: '公', age: '2岁', operationDate: '2026-05-15', operator: '李医生', hospital: '宠爱有家宠物医院', status: 'completed', statusText: '已完成', notes: '已拆线', fundSource: '公益募捐', fundAmount: 300 },
        { id: 3, catName: '花花', color: '三花', gender: '母', age: '8个月', operationDate: '2026-05-20', operator: '张医生', hospital: '瑞鹏宠物医院', status: 'recovering', statusText: '恢复中', notes: '观察中', fundSource: '公益募捐', fundAmount: 500 }
      ])
    }, 300)
  })
}

// ---------- 募捐与资金透明 ----------

export const getDonations = () => {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve({
        totalRaised: 125680,
        totalSpent: 89750,
        balance: 35930,
        projects: [
          { id: 1, title: '花花绝育手术费', target: 800, raised: 800, status: 'completed', statusText: '已完成', catName: '花花', hospital: '瑞鹏宠物医院', date: '2026-05-18' },
          { id: 2, title: '黑豆外伤治疗费', target: 1500, raised: 1200, status: 'funding', statusText: '募捐中', catName: '黑豆', hospital: '宠爱有家宠物医院', date: '2026-05-22' },
          { id: 3, title: '北京大学站点补粮', target: 500, raised: 500, status: 'completed', statusText: '已完成', catName: '站点运营', hospital: '-', date: '2026-05-20' }
        ],
        flowRecords: [
          { id: 1, type: 'income', amount: 200, source: '用户捐赠', desc: '花花绝育手术费', date: '2026-05-18' },
          { id: 2, type: 'expense', amount: 500, source: '绝育手术', desc: '花花绝育手术 - 瑞鹏宠物医院', date: '2026-05-20' },
          { id: 3, type: 'income', amount: 300, source: '用户捐赠', desc: '黑豆外伤治疗费', date: '2026-05-22' },
          { id: 4, type: 'expense', amount: 350, source: '猫粮补货', desc: '北京大学站点补粮 - 美团骑手配送', date: '2026-05-21' }
        ]
      })
    }, 300)
  })
}

// ---------- AI 健康识别 ----------

export const getAiAlerts = () => {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve([
        { id: 1, catName: '花花', stationName: '清华大学信箱式救助站', alertType: '消瘦', confidence: 0.82, description: 'AI检测：猫咪体型偏瘦，建议增加投喂量并关注健康', status: 'pending', statusText: '待处理', createTime: '2026-05-25 08:30', imageSnapshot: '' },
        { id: 2, catName: '黑豆', stationName: '中关村信箱式救助站', alertType: '外伤', confidence: 0.91, description: 'AI检测：疑似右前肢外伤，建议联系合作宠物医院', status: 'processing', statusText: '处理中', createTime: '2026-05-23 14:15', imageSnapshot: '' },
        { id: 3, catName: '小白', stationName: '北京大学信箱式救助站', alertType: '正常', confidence: 0.95, description: 'AI检测：猫咪状态正常', status: 'resolved', statusText: '已解除', createTime: '2026-05-22 10:00', imageSnapshot: '' }
      ])
    }, 300)
  })
}

// ---------- 骑手补货任务 ----------

export const getRiderTasks = () => {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve([
        { id: 1, type: '补货', stationName: '北京大学信箱式救助站', productName: '皇家幼猫粮 2kg', quantity: 5, weight: '10kg', status: 'pending', statusText: '待取货', createTime: '2026-05-25 09:00', deadline: '2026-05-25 12:00', reward: 8 },
        { id: 2, type: '补货', stationName: '清华大学信箱式救助站', productName: '渴望六种鱼 5.4kg', quantity: 2, weight: '10.8kg', status: 'delivering', statusText: '配送中', createTime: '2026-05-25 08:30', deadline: '2026-05-25 11:30', reward: 10 },
        { id: 3, type: '巡检', stationName: '中关村信箱式救助站', productName: '-', quantity: 0, weight: '-', status: 'completed', statusText: '已完成', createTime: '2026-05-24 15:00', deadline: '2026-05-24 18:00', reward: 5 }
      ])
    }, 300)
  })
}

// ---------- 骑手巡检 ----------

export const getPatrolRecords = () => {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve([
        { id: 1, stationName: '北京大学信箱式救助站', patrolTime: '2026-05-25 10:30', riderName: '王骑手', result: '正常', notes: '站点运行正常，库存充足', photos: [] },
        { id: 2, stationName: '清华大学信箱式救助站', patrolTime: '2026-05-24 16:00', riderName: '王骑手', result: '异常', notes: '摄像头信号不稳定，已报修', photos: [] },
        { id: 3, stationName: '中关村信箱式救助站', patrolTime: '2026-05-24 15:00', riderName: '王骑手', result: '正常', notes: '库存偏低，已创建补货任务', photos: [] }
      ])
    }, 300)
  })
}

// ---------- 统计 ----------

export const getStatistics = () => {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve({
        totalUsers: 1256,
        totalOrders: 3892,
        totalRevenue: 156780,
        totalCats: 567,
        sterilizedCats: 423,
        totalStations: 15,
        totalRiders: 28,
        totalDonation: 125680,
        totalCharityPoints: 45600,
        monthlyData: [
          { month: '1月', orders: 280, revenue: 11200, donations: 8500 },
          { month: '2月', orders: 320, revenue: 12800, donations: 9200 },
          { month: '3月', orders: 350, revenue: 14000, donations: 10800 },
          { month: '4月', orders: 380, revenue: 15200, donations: 11500 },
          { month: '5月', orders: 420, revenue: 16800, donations: 12600 }
        ]
      })
    }, 300)
  })
}

// ---------- 用户管理 ----------

export const getUsers = () => {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve([
        { id: 1, nickName: '爱猫人士', avatar: '', phone: '138****1234', role: 'user', roleText: '用户', registerTime: '2026-01-15', orderCount: 12, isVerified: true, isActive: true, charityPoints: 85 },
        { id: 2, nickName: '王骑手', avatar: '', phone: '139****5678', role: 'rider', roleText: '骑手', registerTime: '2026-02-20', orderCount: 0, isVerified: true, isActive: true, charityPoints: 0 },
        { id: 3, nickName: '张医生', avatar: '', phone: '137****9012', role: 'hospital', roleText: '医护', registerTime: '2026-01-01', orderCount: 0, isVerified: true, isActive: true, charityPoints: 0 },
        { id: 4, nickName: '管理员小王', avatar: '', phone: '136****3456', role: 'admin', roleText: '管理员', registerTime: '2026-01-01', orderCount: 0, isVerified: true, isActive: true, charityPoints: 0 },
        { id: 5, nickName: '李护士', avatar: '', phone: '135****7890', role: 'hospital', roleText: '医护', registerTime: '2026-03-10', orderCount: 0, isVerified: false, isActive: true, charityPoints: 0 }
      ])
    }, 300)
  })
}

// ---------- 猫箱管理 ----------

export const getCatBoxes = () => {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve([
        { id: 1, stationName: '北京大学信箱式救助站', boxNo: 'A1', status: 'occupied', statusText: '使用中', catName: '花花', lockedBy: '张医生', unlockTime: '2026-05-25 09:00' },
        { id: 2, stationName: '北京大学信箱式救助站', boxNo: 'A2', status: 'available', statusText: '空闲', catName: '', lockedBy: '', unlockTime: '' },
        { id: 3, stationName: '清华大学信箱式救助站', boxNo: 'B1', status: 'occupied', statusText: '使用中', catName: '黑豆', lockedBy: '李医生', unlockTime: '2026-05-24 14:00' }
      ])
    }, 300)
  })
}

// ---------- 在线咨询 ----------

export const getConsultations = () => {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve([
        { id: 1, userName: '爱猫人士', hospitalName: '宠爱有家宠物医院', catName: '花花', type: '绝育咨询', status: 'replied', statusText: '已回复', createTime: '2026-05-24 10:00', replyTime: '2026-05-24 10:30' },
        { id: 2, userName: '校园志愿者', hospitalName: '瑞鹏宠物医院', catName: '黑豆', type: '外伤治疗', status: 'pending', statusText: '待回复', createTime: '2026-05-25 08:00', replyTime: '' }
      ])
    }, 300)
  })
}
