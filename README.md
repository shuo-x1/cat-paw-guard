# 美团猫粮站点平台

一个智能化猫粮配送管理平台，包含：
- 用户端：扫码购买猫粮、领取优惠券
- 医护端：猫粮管理、绝育事项管理
- 管理端：数据存储、权限管理、数据分析

## 项目结构

```
美团猫粮站点平台/
├── backend/                 # 后端服务
│   ├── user-service/       # 用户服务
│   ├── hospital-service/   # 医院服务
│   └── admin-service/      # 管理服务
├── frontend/               # 前端应用
│   ├── user-app/          # 用户端应用
│   ├── hospital-app/      # 医护端应用
│   └── admin-app/         # 管理端应用
├── database/              # 数据库设计
├── docs/                  # 项目文档
└── config/                # 配置文件
```

## 核心功能

### 用户端功能
- 二维码扫描购买猫粮
- 自动获取对应猫粮类型
- 优惠券系统
- 购买历史记录

### 医护端功能
- 猫粮库存管理
- 添加/编辑猫粮信息
- 小猫绝育记录管理
- 数据统计报表

### 管理端功能
- 用户权限管理
- 数据统计分析
- 系统配置管理
- 优惠券策略管理

## 技术栈

### 后端
- Spring Boot (Java)
- MySQL数据库
- Redis缓存
- 微信小程序API
- 二维码生成

### 前端
- Vue 3 + TypeScript
- Element Plus UI组件
- uni-app (移动端)
- Axios请求库

## 快速开始

1. 克隆项目
```bash
git clone <repository-url>
cd 美团猫粮站点平台
```

2. 安装依赖
```bash
# 后端
cd backend/user-service
mvn install

cd ../hospital-service  
mvn install

cd ../admin-service
mvn install

# 前端
cd frontend/user-app
npm install

cd ../hospital-app
npm install

cd ../admin-app
npm install
```

3. 配置数据库
- 导入 database/schema.sql
- 配置 application.yml 文件

4. 启动服务
```bash
# 启动后端服务
cd backend/user-service && mvn spring-boot:run
cd backend/hospital-service && mvn spring-boot:run  
cd backend/admin-service && mvn spring-boot:run

# 启动前端应用
cd frontend/user-app && npm run dev
cd frontend/hospital-app && npm run dev
cd frontend/admin-app && npm run dev
```

## 扩展功能规划

- [ ] 微信小程序集成
- [ ] 消息推送系统
- [ ] 订单追踪功能
- [ ] 数据可视化大屏
- [ ] AI推荐算法
- [ ] 智能库存预警
- [ ] 多级权限体系
- [ ] 移动端APP适配

## 项目状态

✅ 项目架构设计完成  
⏳ 后端服务开发中  
⏳ 前端界面开发中  
⏳ 数据库设计完善中  

## 贡献指南

欢迎提交 Pull Request 或创建 Issue 来参与项目开发。

## 许可证

MIT License