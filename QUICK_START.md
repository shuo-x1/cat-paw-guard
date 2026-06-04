# 美团猫粮站点平台 - 快速启动指南

## 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+
- Node.js 18+
- Vue CLI / Vite

## 快速开始

### 1. 数据库设置

```bash
# 创建数据库
mysql -u root -p

# 执行schema.sql创建表结构
mysql -u root -p < database/schema.sql
```

### 2. 启动后端服务

#### 用户服务
```bash
cd backend/user-service
mvn clean install
mvn spring-boot:run
# 服务运行在 http://localhost:8081
```

#### 医护服务
```bash
cd backend/hospital-service
mvn clean install
mvn spring-boot:run
# 服务运行在 http://localhost:8082
```

#### 管理服务 (待开发完成后)
```bash
cd backend/admin-service
mvn clean install
mvn spring-boot:run
# 服务运行在 http://localhost:8083
```

### 3. 启动前端应用

#### 用户端
```bash
cd frontend/user-app
npm install
npm run dev
# 应用运行在 http://localhost:5173
```

#### 医护端 (待开发)
```bash
cd frontend/hospital-app
npm install
npm run dev
```

#### 管理端 (待开发)
```bash
cd frontend/admin-app
npm install
npm run dev
```

## 默认账户

### 用户端
- 需要自行注册用户

### 管理端
- 管理员账户: admin001
- 邮箱: admin@meituan.com
- 密码: password (需要在第一次登录后修改)

## API文档

### 用户服务API
- 基础路径: `/api/user`
- 主要接口:
  - `POST /api/user/register` - 用户注册
  - `POST /api/user/login` - 用户登录
  - `GET /api/user/{userId}` - 获取用户信息
  - `POST /api/purchase/order` - 创建订单
  - `POST /api/purchase/pay` - 支付订单
  - `GET /api/coupon/user/{userId}` - 获取用户优惠券

### 医护服务API
- 基础路径: `/api/hospital`
- 主要接口:
  - `POST /api/hospital/staff/login` - 医护登录
  - `POST /api/hospital/products/add` - 添加产品
  - `POST /api/hospital/sterilization/record` - 创建绝育记录
  - `GET /api/hospital/products/station/{stationId}` - 获取站点产品

## 项目配置

### 数据库配置
编辑各服务的 `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/数据库名
    username: 用户名
    password: 密码
  redis:
    host: localhost
    port: 6379
```

### 前端配置
编辑 `frontend/user-app/.env`:

```
VITE_API_BASE_URL=http://localhost:8081/api
VITE_API_TIMEOUT=10000
```

## 常见问题和解决方案

### 1. 数据库连接失败
**问题**: 无法连接到MySQL数据库
**解决方案**:
- 确认MySQL服务正在运行
- 检查用户名和密码是否正确
- 确认数据库已创建
- 检查防火墙设置

### 2. Redis连接失败
**问题**: 无法连接到Redis
**解决方案**:
- 确认Redis服务正在运行
- 检查Redis配置文件
- 如果使用密码，需要在配置文件中设置

### 3. 前端开发服务器无法启动
**问题**: `npm run dev`失败
**解决方案**:
- 确认Node.js版本 >= 18
- 删除node_modules并重新安装
- 检查端口是否被占用

### 4. CORS跨域问题
**问题**: 前端无法访问后端API
**解决方案**:
- 检查后端application.yml中的CORS配置
- 确保前端访问的URL正确
- 开发环境下可以使用代理

## 开发调试

### 后端调试
```bash
# 启用详细日志
mvn spring-boot:run -Dspring-boot.run.arguments="--logging.level.com.meituan=DEBUG"

# 远程调试
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005"
```

### 前端调试
```bash
# 启用Vue DevTools
npm run dev

# 代码质量检查
npm run lint
npm run format
```

## Docker部署 (推荐用于生产)

### 构建Docker镜像
```bash
# 用户服务
docker build -t cat-food-user-service backend/user-service

# 医护服务
docker build -t cat-food-hospital-service backend/hospital-service

# 用户前端
docker build -t cat-food-user-app frontend/user-app
```

### Docker Compose部署
创建 `docker-compose.yml`:

```yaml
version: '3.8'
services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: root_password
      MYSQL_DATABASE: meituan_cat_food
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql

  redis:
    image: redis:6.2
    ports:
      - "6379:6379"

  user-service:
    image: cat-food-user-service
    depends_on:
      - mysql
      - redis
    ports:
      - "8081:8081"

  hospital-service:
    image: cat-food-hospital-service
    depends_on:
      - mysql
      - redis
    ports:
      - "8082:8082"

  user-app:
    image: cat-food-user-app
    ports:
      - "80:80"

volumes:
  mysql_data:
```

启动服务:
```bash
docker-compose up -d
```

## 性能监控

### Spring Boot Actuator
- 健康检查: `GET /actuator/health`
- 应用信息: `GET /actuator/info`
- 指标: `GET /actuator/metrics`

### 前端性能
- 使用Chrome DevTools Profiler
- Vue Performance DevTools
- 网络请求分析

## 安全建议

1. **生产环境配置**
   - 修改所有默认密码
   - 启用HTTPS
   - 配置防火墙规则
   - 定期备份数据库

2. **JWT安全**
   - 使用强秘钥
   - 设置合理的过期时间
   - 实现token刷新机制

3. **数据安全**
   - 敏感数据加密存储
   - 完整的操作日志
   - 定期安全审计

## 联系和支持

如有问题或建议，请创建Issue或联系开发团队。

---

**注意**: 本项目仍在开发中，部分功能可能尚未完成。建议在实际生产环境部署前进行全面测试。