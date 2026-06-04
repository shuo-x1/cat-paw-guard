<template>
  <view class="edit-page">
    <view class="form-card card">
      <text class="form-title">创建优惠券</text>
      <view class="form-item"><text class="form-label">优惠券名称 *</text><input class="form-input" v-model="form.title" placeholder="如: 新人立减5元" /></view>
      <view class="form-item"><text class="form-label">优惠金额 *</text><input class="form-input" v-model="form.amount" type="digit" placeholder="请输入金额" /></view>
      <view class="form-item"><text class="form-label">最低消费</text><input class="form-input" v-model="form.minAmount" type="digit" placeholder="满多少可用" /></view>
      <view class="form-item"><text class="form-label">发放数量 *</text><input class="form-input" v-model="form.totalCount" type="number" placeholder="请输入总数量" /></view>
      <view class="form-item"><text class="form-label">有效天数</text><input class="form-input" v-model="form.validDays" type="number" placeholder="领取后多少天有效" /></view>
      <view class="form-item"><text class="form-label">描述</text><textarea class="form-textarea" v-model="form.description" placeholder="请输入描述" /></view>
    </view>
    <button class="submit-btn" @tap="submit" :disabled="submitting">{{ submitting ? '创建中...' : '创建优惠券' }}</button>
  </view>
</template>

<script setup>
import { ref } from 'vue'
const form = ref({ title: '', amount: '', minAmount: '0', totalCount: '', validDays: '30', description: '' })
const submitting = ref(false)

async function submit() {
  if (!form.value.title || !form.value.amount || !form.value.totalCount) {
    uni.showToast({ title: '请填写必填项', icon: 'none' }); return
  }
  submitting.value = true
  try {
    const res = await wx.cloud.callFunction({
      name: 'admin',
      data: {
        action: 'createCoupon',
        ...form.value,
        amount: parseFloat(form.value.amount),
        minAmount: parseFloat(form.value.minAmount || '0'),
        totalCount: parseInt(form.value.totalCount),
        validDays: parseInt(form.value.validDays || '30')
      }
    })
    if (res.result && res.result.code === 0) {
      uni.showToast({ title: '创建成功', icon: 'success' })
      setTimeout(() => uni.navigateBack(), 1500)
    }
  } catch (e) { uni.showToast({ title: '创建失败', icon: 'none' }) }
  finally { submitting.value = false }
}
</script>

<style lang="scss" scoped>
.edit-page { min-height: 100vh; background: #f5f5f5; padding: 24rpx; }
.card { background: #fff; border-radius: 16rpx; padding: 24rpx; margin-bottom: 24rpx; }
.form-title { font-size: 32rpx; font-weight: 700; color: #333; display: block; margin-bottom: 24rpx; }
.form-item { margin-bottom: 24rpx; }
.form-label { font-size: 26rpx; color: #666; display: block; margin-bottom: 8rpx; }
.form-input { background: #f9f9f9; border-radius: 12rpx; padding: 20rpx; font-size: 28rpx; }
.form-textarea { background: #f9f9f9; border-radius: 12rpx; padding: 20rpx; font-size: 28rpx; width: 100%; min-height: 120rpx; }
.submit-btn { background: #409EFF; color: #fff; font-size: 32rpx; font-weight: 600; border-radius: 48rpx; padding: 24rpx; border: none; }
.submit-btn::after { border: none; }
.submit-btn[disabled] { background: #ccc; }
</style>
