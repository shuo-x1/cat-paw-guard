# 猫爪守护 (Cat Paw Guard)

> 美团首届 AI Hackathon 参赛作品 | 基于微信小程序的流浪猫公益救助平台

## 🐱 项目简介

**猫爪守护**是一款面向高校及城市社区的流浪猫智能公益救助平台。通过**信箱式小型救助站**低成本部署，结合**美团骑手协同补给网络**、**AI 猫咪健康识别**、**公益打卡积分体系**和**资金透明化募捐机制**，构建"普通用户—美团骑手—医护人员—管理员"四角色协同的流浪猫便利救助生态。

## 🎯 核心亮点

| 亮点 | 描述 |
|------|------|
| 📦 信箱式小型救助站 | 体积小、易部署、低成本，优先落地高校场景 |
| 🛵 美团骑手协同补给 | 智能派单，骑手按重量配送猫粮，高效覆盖 |
| 🔒 猫箱管理（医护专属） | 仅医护人员可解锁，保障猫咪安全 |
| 🤖 AI 猫咪健康识别 | 外伤检测、消瘦评估，科学救助 |
| 🏅 公益打卡 + 积分系统 | 打卡获积分，兑换美团优惠券，形成正向激励闭环 |
| 💰 资金透明 | 募捐全流程可追溯，建立信任机制 |

## 🏗️ 技术架构

```
前端（微信小程序）         后端服务                AI & 云服务
┌─────────────────┐   ┌─────────────────┐   ┌─────────────────┐
│ uni-app 3.0     │   │ 微信云开发       │   │ CatPawAI        │
│ Vue 3 + Pinia   │◄──│ CloudBase       │◄──│ (美团内部AI工具) │
│ 四角色页面体系   │   │ 云函数 + 云数据库 │   │ AI代码生成辅助   │
└─────────────────┘   └─────────────────┘   └─────────────────┘
```

### 技术栈

- **前端**：uni-app 3.0.0 + Vue 3 + Pinia + Vite
- **后端**：微信云开发（CloudBase）— 云函数 / 云数据库 / 云存储
- **AI 辅助**：CatPawAI（美团内部 AI 编程 Agent）
- **部署**：微信开发者工具编译 → 微信小程序平台

## 👥 四角色体系

| 角色 | 核心功能 |
|------|----------|
| **普通用户** | 扫码购粮、公益打卡、积分兑换、猫咪信息登记、附近站点查看 |
| **美团骑手** | 智能派单接单、按重量补给猫粮、站点巡检打卡 |
| **医护人员** | 猫箱管理（专属解锁）、猫咪健康记录、绝育管理、AI 健康识别 |
| **管理员** | 用户管理、订单管理、站点管理、优惠券策略、资金透明看板、数据统计 |

## 📱 页面结构

```
pages/
├── role-select/        # 角色选择（入口页）
├── login/              # 登录页
├── user/               # 普通用户端
│   ├── home            # 首页（banner + 功能入口 + 猫粮商品）
│   ├── scan            # 扫码购粮
│   ├── order           # 我的订单
│   ├── coupon          # 优惠券 · 公益积分
│   ├── mine            # 个人中心
│   ├── station         # 附近站点
│   ├── cat-register   # 猫咪信息登记
│   ├── donate          # 公益募捐
│   ├── camera         # 实时查看
│   └── checkin        # 公益打卡
├── rider/              # 骑手端
│   ├── home            # 骑手工作台
│   ├── delivery-list   # 补货任务列表
│   ├── delvery-detail # 任务详情
│   └── patrol         # 巡检记录
├── hospital/           # 医护端
│   ├── home            # 医护工作台
│   ├── cat-box         # 猫箱管理
│   ├── sterilization   # 绝育记录
│   ├── hospital-consult# 在线咨询
│   ├── cat-info        # 猫咪信息
│   └── ai-alert       # AI 健康识别
└── admin/              # 管理端
    ├── home            # 管理后台首页
    ├── users           # 用户管理
    ├── orders          # 订单管理
    ├── stations        # 站点管理
    ├── coupons         # 优惠券管理
    ├── funds           # 资金透明
    ├── rider-tasks     # 骑手任务管理
    ├── ai-monitor      # AI 监控
    └── statistics     # 数据统计
```

## 🚀 快速开始

### 环境要求

- Node.js ≥ 18
- 微信开发者工具
- 微信小程序账号（AppID）

### 安装依赖

```bash
cd miniprogram/cat-food-app
npm install
```

### 编译运行

```bash
# 开发模式（H5）
npm run dev:h5

# 生产构建（微信小程序）
npm run build:mp-weixin
```

将 `dist/build/mp-weixin/` 目录导入微信开发者工具即可预览。

### 配置说明

在 `src/manifest.json` 中替换为你自己的小程序 AppID：

```json
{
  "mp-weixin": {
    "appid": "YOUR_APPID_HERE"
  }
}
```

## 📂 项目结构

```
美团猫粮站点平台/
├── miniprogram/
│   └── cat-food-app/          # 主小程序（uni-app）
│       ├── src/
│       │   ├── pages/         # 页面
│       │   ├── stores/        # Pinia 状态管理
│       │   ├── api/           # API 接口
│       │   ├── static/        # 静态资源
│       │   ├── App.vue
│       │   ├── main.js
│       │   ├── pages.json     # 页面路由 + tabBar 配置
│       │   └── manifest.json  # 应用配置
│       ├── dist/              # 编译产物
│       └── package.json
├── backend/                   # 后端服务（备用）
├── database/                  # 数据库设计
└── README.md
```

## 🏆 参赛信息

- **赛事**：美团首届 AI Hackathon 大赛
- **作品名称**：猫爪守护
- **团队**：独立开发
- **AI 工具**：CatPawAI（美团内部 AI 编程 Agent 工具）

## 📄 开源协议

MIT License

## 📮 联系

- GitHub：[@shuo-x1](https://github.com/shuo-x1)
- 项目地址：<https://github.com/shuo-x1/cat-paw-guard>
