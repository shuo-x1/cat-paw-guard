<script>
export default {
  onLaunch() {
    console.log('美团猫粮站点 App Launch')
    // 初始化云开发环境
    if (wx.cloud) {
      wx.cloud.init({
        env: 'cat-food-cloud-xxx',
        traceUser: true
      })
    }
    // 检查登录状态
    this.checkLogin()
  },
  onShow() {
    console.log('App Show')
  },
  onHide() {
    console.log('App Hide')
  },
  methods: {
    checkLogin() {
      const userStore = this.$pinia._s.get('user')
      if (userStore && !userStore.isLoggedIn) {
        // 静默登录 - 获取openid
        this.silentLogin()
      }
    },
    async silentLogin() {
      try {
        const res = await wx.cloud.callFunction({
          name: 'user',
          data: {
            action: 'silentLogin'
          }
        })
        if (res.result && res.result.openid) {
          const userStore = this.$pinia._s.get('user')
          userStore.setOpenId(res.result.openid)
        }
      } catch (e) {
        console.error('静默登录失败:', e)
      }
    }
  }
}
</script>

<style>
/* 全局样式 */
page {
  background-color: #f5f5f5;
  font-family: -apple-system, BlinkMacSystemFont, 'Helvetica Neue', Helvetica,
    Segoe UI, Arial, Roboto, 'PingFang SC', 'miui', 'Hiragino Sans GB',
    'Microsoft Yahei', sans-serif;
  font-size: 28rpx;
  color: #333;
  line-height: 1.6;
}

/* 主题色变量 */
:root {
  --primary-color: #FFD100;
  --primary-dark: #E6BC00;
  --secondary-color: #FF6B35;
  --success-color: #07c160;
  --warning-color: #FF9500;
  --danger-color: #ee0a24;
  --text-color: #333;
  --text-secondary: #666;
  --text-placeholder: #999;
  --bg-color: #f5f5f5;
  --border-color: #eee;
  --card-radius: 16rpx;
}

/* 公共样式 */
.container {
  padding: 24rpx;
}

.card {
  background: #fff;
  border-radius: var(--card-radius);
  padding: 24rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.btn-primary {
  background: var(--primary-color);
  color: #333;
  border: none;
  border-radius: 48rpx;
  font-weight: 600;
  font-size: 32rpx;
  padding: 24rpx 48rpx;
  text-align: center;
}

.btn-primary::after {
  border: none;
}

.btn-secondary {
  background: #fff;
  color: var(--secondary-color);
  border: 2rpx solid var(--secondary-color);
  border-radius: 48rpx;
  font-size: 28rpx;
  padding: 16rpx 32rpx;
  text-align: center;
}

.text-ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.flex-center {
  display: flex;
  align-items: center;
  justify-content: center;
}

.flex-between {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>
