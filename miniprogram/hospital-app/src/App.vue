<script>
export default {
  onLaunch() {
    if (wx.cloud) {
      wx.cloud.init({
        env: 'cat-food-cloud-xxx',
        traceUser: true
      })
    }
  }
}
</script>

<style>
page {
  background-color: #f5f5f5;
  font-family: -apple-system, BlinkMacSystemFont, 'Helvetica Neue', Helvetica, 'PingFang SC', 'Microsoft Yahei', sans-serif;
  font-size: 28rpx;
  color: #333;
  line-height: 1.6;
}

:root {
  --primary-color: #07c160;
  --primary-dark: #0a9d3e;
  --warning-color: #FF9500;
  --danger-color: #ee0a24;
  --bg-color: #f5f5f5;
  --card-radius: 16rpx;
}

.container { padding: 24rpx; }
.card {
  background: #fff;
  border-radius: var(--card-radius);
  padding: 24rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}
</style>
