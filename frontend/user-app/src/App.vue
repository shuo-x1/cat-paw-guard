<template>
  <el-config-provider :locale="zhCn">
    <div id="app">
      <!-- 导航栏 -->
      <nav class="app-nav" v-if="showNav">
        <div class="nav-content">
          <div class="logo">
            <img src="/logo.png" alt="美团猫粮站点" @error="handleLogoError">
            <span>美团猫粮站点</span>
          </div>
          
          <div class="nav-links">
            <router-link to="/" class="nav-link" active-class="active">
              <el-icon><HomeFilled /></el-icon>
              <span>首页</span>
            </router-link>
            
            <router-link to="/scan" class="nav-link" active-class="active" v-if="isLoggedIn">
              <el-icon><Scan /></el-icon>
              <span>扫码</span>
            </router-link>
            
            <router-link to="/orders" class="nav-link" active-class="active" v-if="isLoggedIn">
              <el-icon><Document /></el-icon>
              <span>订单</span>
            </router-link>
            
            <router-link to="/coupons" class="nav-link" active-class="active" v-if="isLoggedIn">
              <el-icon><Ticket /></el-icon>
              <span>优惠券</span>
            </router-link>
          </div>
          
          <div class="user-section">
            <template v-if="!isLoggedIn">
              <router-link to="/login" class="login-btn">登录</router-link>
              <router-link to="/register" class="register-btn">注册</router-link>
            </template>
            <template v-else>
              <el-dropdown @command="handleCommand">
                <div class="user-info">
                  <el-avatar :size="32" :src="userAvatar" />
                  <span class="username">{{ userDisplayName }}</span>
                  <el-icon><CaretBottom /></el-icon>
                </div>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="profile">
                      <el-icon><User /></el-icon>
                      个人中心
                    </el-dropdown-item>
                    <el-dropdown-item command="orders">
                      <el-icon><Document /></el-icon>
                      我的订单
                    </el-dropdown-item>
                    <el-dropdown-item command="coupons">
                      <el-icon><Ticket /></el-icon>
                      我的优惠券
                    </el-dropdown-item>
                    <el-dropdown-item divided command="logout">
                      <el-icon><SwitchButton /></el-icon>
                      退出登录
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
          </div>
        </div>
      </nav>
      
      <!-- 主要内容区域 -->
      <main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
      
      <!-- 底部信息 -->
      <footer class="app-footer" v-if="showFooter">
        <div class="footer-content">
          <p>&copy; 2024 美团猫粮站点平台. 保留所有权利.</p>
          <div class="footer-links">
            <a href="#">关于我们</a>
            <a href="#">联系我们</a>
            <a href="#">隐私政策</a>
            <a href="#">服务条款</a>
          </div>
        </div>
      </footer>
      
      <!-- 全局消息提示 -->
      <el-message :key="messageKey" />
    </div>
  </el-config-provider>
</template>

<script setup lang="ts">
import { computed, ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from './stores/user'
import { ElMessage } from 'element-plus'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import { 
  HomeFilled, 
  Document, 
  Ticket, 
  User, 
  SwitchButton, 
  CaretBottom 
} from '@element-plus/icons-vue'

// 隐藏导航栏的路由
const hiddenNavRoutes = ['login', 'register']

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const messageKey = ref(0)

// 计算属性
const isLoggedIn = computed(() => userStore.isLoggedIn)
const userAvatar = computed(() => userStore.userAvatar || '/default-avatar.png')
const userDisplayName = computed(() => userStore.userDisplayName)

const showNav = computed(() => {
  return !hiddenNavRoutes.includes(route.name as string)
})

const showFooter = computed(() => {
  return !hiddenNavRoutes.includes(route.name as string)
})

// 监听消息变化，强制重新渲染消息组件
watch(() => ElMessage, () => {
  messageKey.value++
})

// 处理用户菜单命令
const handleCommand = (command: string) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'orders':
      router.push('/orders')
      break
    case 'coupons':
      router.push('/coupons')
      break
    case 'logout':
      userStore.logout()
      ElMessage.success('退出成功')
      router.push('/')
      break
  }
}

// 处理logo加载失败
const handleLogoError = (e: Event) => {
  const target = e.target as HTMLImageElement
  target.src = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMzIiIGhlaWdodD0iMzIiIHZpZXdCb3g9IjAgMCAzMiAzMiIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjMyIiBoZWlnaHQ9IjMyIiByeD0iOCIgZmlsbD0iIzQwOUVGRiIvPgo8dGV4dCB4PSIxNiIgeT0iMjAiIGZvbnQtZmFtaWx5PSJBcmlhbCIgZm9udC1zaXplPSIxNCIgZm9udC13ZWlnaHQ9ImJvbGQiIGZpbGw9IndoaXRlIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIj7wn46JPC90ZXh0Pgo8L3N2Zz4K'
}

// 页面加载完成后执行
onMounted(() => {
  // 检查token有效期
  if (userStore.token) {
    // 这里可以添加token验证逻辑
    console.log('User is logged in with token:', userStore.token.substring(0, 10) + '...')
  }
})
</script>

<style scoped>
#app {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.app-nav {
  background: linear-gradient(135deg, #409EFF 0%, #36A3FF 100%);
  box-shadow: 0 2px 12px rgba(64, 158, 255, 0.15);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.nav-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  color: white;
  font-size: 20px;
  font-weight: bold;
}

.logo img {
  width: 32px;
  height: 32px;
  border-radius: 8px;
}

.nav-links {
  display: flex;
  gap: 8px;
}

.nav-link {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  color: rgba(255, 255, 255, 0.9);
  text-decoration: none;
  border-radius: 8px;
  transition: all 0.3s;
  font-weight: 500;
}

.nav-link:hover {
  background: rgba(255, 255, 255, 0.1);
  color: white;
}

.nav-link.active {
  background: rgba(255, 255, 255, 0.2);
  color: white;
}

.user-section {
  display: flex;
  align-items: center;
  gap: 12px;
}

.login-btn, .register-btn {
  padding: 8px 16px;
  border-radius: 6px;
  font-weight: 500;
  transition: all 0.3s;
  text-decoration: none;
}

.login-btn {
  background: transparent;
  border: 1px solid rgba(255, 255, 255, 0.5);
  color: white;
}

.login-btn:hover {
  background: rgba(255, 255, 255, 0.1);
}

.register-btn {
  background: white;
  color: #409EFF;
}

.register-btn:hover {
  background: #f0f8ff;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  color: white;
}

.user-info:hover {
  background: rgba(255, 255, 255, 0.2);
}

.username {
  font-weight: 500;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.main-content {
  flex: 1;
  padding: 0;
  min-height: 0;
}

.app-footer {
  background: linear-gradient(135deg, #1f2937 0%, #374151 100%);
  color: #9CA3AF;
  padding: 24px 0;
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  text-align: center;
}

.footer-content p {
  margin: 0 0 12px 0;
  font-size: 14px;
}

.footer-links {
  display: flex;
  justify-content: center;
  gap: 24px;
}

.footer-links a {
  color: #D1D5DB;
  text-decoration: none;
  font-size: 14px;
  transition: color 0.3s;
}

.footer-links a:hover {
  color: white;
}

/* 路由过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .nav-content {
    height: 56px;
    padding: 0 16px;
  }
  
  .logo span {
    font-size: 16px;
  }
  
  .nav-links {
    display: none; /* 移动端可以换用底部导航 */
  }
  
  .footer-links {
    flex-wrap: wrap;
    gap: 12px;
  }
}

@media (max-width: 480px) {
  .user-info .username {
    max-width: 80px;
  }
}
</style>