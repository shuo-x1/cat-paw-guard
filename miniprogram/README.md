# 美团猫粮站点平台 - 微信小程序版

## 项目结构

```
miniprogram/
├── user-app/          # 用户端小程序
│   ├── src/           # 源代码
│   │   ├── pages/     # 页面
│   │   │   ├── index/     # 首页
│   │   │   ├── scan/      # 扫码购粮
│   │   │   ├── order/     # 订单管理
│   │   │   ├── coupon/    # 优惠券
│   │   │   ├── mine/      # 个人中心
│   │   │   ├── pay/       # 支付页面
│   │   │   ├── product/   # 商品详情
│   │   │   ├── about/     # 关于我们
│   │   │   ├── privacy/   # 隐私政策
│   │   │   └── terms/     # 服务条款
│   │   ├── components/    # 公共组件
│   │   ├── stores/        # Pinia状态管理
│   │   ├── api/           # API封装
│   │   ├── App.vue
│   │   ├── main.js
│   │   ├── pages.json
│   │   └── manifest.json
│   └── cloudfunctions/    # 云函数
│       ├── user/          # 用户服务
│       ├── product/       # 商品服务
│       ├── order/         # 订单服务
│       ├── coupon/        # 优惠券服务
│       └── station/       # 站点服务
│
├── hospital-app/      # 医护端小程序
│   ├── src/
│   │   ├── pages/
│   │   │   ├── index/          # 工作台
│   │   │   ├── product/        # 猫粮管理
│   │   │   ├── sterilization/  # 绝育管理
│   │   │   ├── statistics/     # 数据统计
│   │   │   └── mine/           # 我的
│   │   └── ...
│   └── cloudfunctions/
│       └── hospital/           # 医护服务
│
└── admin-app/         # 管理端小程序
    ├── src/
    │   ├── pages/
    │   │   ├── index/      # 管理概览
    │   │   ├── users/      # 用户管理
    │   │   ├── orders/     # 订单管理
    │   │   ├── stations/   # 站点管理
    │   │   ├── coupons/    # 优惠券管理
    │   │   ├── statistics/ # 数据统计
    │   │   └── mine/       # 系统设置
    │   └── ...
    └── cloudfunctions/
        └── admin/          # 管理服务
```

## 技术栈

- **前端框架**: uni-app (Vue 3 + TypeScript)
- **状态管理**: Pinia
- **后端**: 微信云开发 (云函数 + 云数据库)
- **小程序**: 微信小程序

## 快速开始

### 1. 环境准备

```bash
# 安装 HBuilderX 或使用 CLI
npm install -g @dcloudio/cli

# 安装依赖（进入各端目录）
cd miniprogram/user-app
npm install

cd ../hospital-app
npm install

cd ../admin-app
npm install
```

### 2. 配置微信云开发

1. 在[微信公众平台](https://mp.weixin.qq.com/)注册三个小程序账号
2. 开通云开发环境
3. 将云开发环境 ID 填入 `App.vue` 中的 `wx.cloud.init({ env: '你的环境ID' })`
4. 将小程序 AppID 填入 `manifest.json` 的 `mp-weixin.appid` 字段
5. 上传并部署云函数

### 3. 初始化云数据库

在云开发控制台创建以下集合：

**用户端数据库集合：**
- `users` - 用户信息
- `orders` - 订单记录
- `products` - 猫粮产品
- `stations` - 站点信息
- `user_coupons` - 用户优惠券
- `coupon_templates` - 优惠券模板

**医护端数据库集合：**
- `hospital_staff` - 医护人员
- `sterilization_records` - 绝育记录

**管理端数据库集合：**
- `system_admins` - 管理员

### 4. 运行开发

```bash
# 用户端
cd miniprogram/user-app
npm run dev:mp-weixin

# 医护端
cd miniprogram/hospital-app
npm run dev:mp-weixin

# 管理端
cd miniprogram/admin-app
npm run dev:mp-weixin
```

编译产物在 `dist/dev/mp-weixin/` 目录，用微信开发者工具打开即可预览。

### 5. 构建上线

```bash
npm run build:mp-weixin
```

编译产物在 `dist/build/mp-weixin/` 目录。

## 微信小程序上架指南

### 前置条件
1. ✅ 注册微信小程序账号（企业主体）
2. ✅ 完成微信认证（300元/年）
3. ✅ 开通微信支付商户号
4. ✅ ICP 备案（域名需备案）

### 上架流程

1. **填写小程序信息**
   - 登录微信公众平台 → 设置 → 基本信息设置
   - 名称: 美团猫粮站点 / 猫粮站点医护端 / 猫粮站点管理端
   - 类目: 生活服务 → 宠物服务
   - 简介: 智能猫粮购买/管理平台

2. **隐私协议配置**
   - 设置 → 用户隐私保护指引
   - 勾选位置信息、相机、用户信息
   - 填写使用目的说明

3. **上传代码**
   - 微信开发者工具 → 上传
   - 填写版本号和备注

4. **提交审核**
   - 登录微信公众平台 → 版本管理 → 提交审核
   - 选择服务类目
   - 填写审核说明和测试账号

5. **发布上线**
   - 审核通过后 → 版本管理 → 发布

### 合规要点

- ✅ 隐私政策页面
- ✅ 服务条款页面
- ✅ 用户隐私授权弹窗
- ✅ 关于我们页面
- ✅ 位置权限使用说明
- ✅ 相机权限使用说明
- ✅ 微信支付合规流程

## 注意事项

1. **AppID 需替换**: 所有 `manifest.json` 中的 appid 字段需要替换为你在微信公众平台注册的实际 AppID
2. **云开发环境 ID 需替换**: `App.vue` 中 `wx.cloud.init({ env: 'xxx' })` 需要替换为你的云开发环境 ID
3. **微信支付**: 需要开通微信支付商户号，并在云函数中接入微信支付统一下单接口
4. **图标资源**: TabBar 图标需要替换为实际设计的图标文件（81x81px PNG）
5. **域名白名单**: 如需请求外部接口，需在微信公众平台配置 request 合法域名
