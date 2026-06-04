<template>
  <view class="edit-page">
    <text class="page-title">{{ isEdit ? '编辑绝育记录' : '新增绝育记录' }}</text>
    <view class="form"><view class="form-item"><text class="form-label">猫咪名称</text><input class="form-input" placeholder="如：小白" /></view><view class="form-item"><text class="form-label">毛色</text><input class="form-input" placeholder="如：白色" /></view><view class="form-item"><text class="form-label">性别</text><input class="form-input" placeholder="公/母" /></view><view class="form-item"><text class="form-label">年龄</text><input class="form-input" placeholder="如：1岁" /></view><view class="form-item"><text class="form-label">手术日期</text><input class="form-input" placeholder="2026-05-25" /></view><view class="form-item"><text class="form-label">操作医生</text><input class="form-input" placeholder="如：张医生" /></view><view class="form-item"><text class="form-label">合作医院</text><input class="form-input" placeholder="如：宠爱有家宠物医院" /></view><view class="form-item"><text class="form-label">费用</text><input class="form-input" type="digit" placeholder="如：500" /></view><view class="form-item"><text class="form-label">资金来源</text><input class="form-input" placeholder="公益募捐" /></view><view class="form-item"><text class="form-label">备注</text><input class="form-input" placeholder="如：恢复良好" /></view></view>
    <button class="save-btn" @click="handleSave">保存记录</button>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
const editId = ref(0)
onLoad((options) => { if (options?.id && options.id !== '0') editId.value = options.id })
const isEdit = computed(() => editId.value !== 0)
const handleSave = () => { uni.showToast({ title: '保存成功', icon: 'success' }); setTimeout(() => uni.navigateBack(), 1000) }
</script>

<style scoped>
.edit-page { padding: 32rpx; }
.page-title { font-size: 34rpx; font-weight: bold; color: #333; display: block; margin-bottom: 24rpx; }
.form { background: white; border-radius: 20rpx; padding: 24rpx; }
.form-item { margin-bottom: 20rpx; }
.form-label { font-size: 26rpx; color: #666; display: block; margin-bottom: 8rpx; }
.form-input { height: 80rpx; background: #F5F5F5; border-radius: 12rpx; padding: 0 20rpx; font-size: 28rpx; }
.save-btn { height: 88rpx; background: #07C160; color: white; font-size: 30rpx; font-weight: bold; border-radius: 44rpx; border: none; margin-top: 32rpx; }
</style>
