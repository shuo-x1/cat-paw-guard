<template>
  <view class="edit-page">
    <view class="form-card card">
      <text class="form-title">{{ isEdit ? '编辑绝育记录' : '绝育登记' }}</text>
      
      <view class="form-item">
        <text class="form-label">猫咪名称 *</text>
        <input class="form-input" v-model="form.catName" placeholder="请输入猫咪名称" />
      </view>
      
      <view class="form-item">
        <text class="form-label">性别 *</text>
        <picker class="form-picker" :range="genderOptions" range-key="label" @change="onGenderChange">
          <text class="picker-text">{{ selectedGenderLabel || '请选择' }}</text>
        </picker>
      </view>
      
      <view class="form-item">
        <text class="form-label">绝育类型 *</text>
        <picker class="form-picker" :range="sterOptions" range-key="label" @change="onSterTypeChange">
          <text class="picker-text">{{ selectedSterLabel || '请选择' }}</text>
        </picker>
      </view>
      
      <view class="form-item">
        <text class="form-label">品种</text>
        <input class="form-input" v-model="form.breed" placeholder="请输入品种" />
      </view>
      
      <view class="form-item">
        <text class="form-label">体重(kg)</text>
        <input class="form-input" v-model="form.weight" type="digit" placeholder="请输入体重" />
      </view>
      
      <view class="form-item">
        <text class="form-label">年龄(岁)</text>
        <input class="form-input" v-model="form.age" type="number" placeholder="请输入年龄" />
      </view>
      
      <view class="form-item">
        <text class="form-label">毛色</text>
        <input class="form-input" v-model="form.color" placeholder="请输入毛色" />
      </view>
      
      <view class="form-item">
        <text class="form-label">主人姓名</text>
        <input class="form-input" v-model="form.ownerName" placeholder="请输入主人姓名" />
      </view>
      
      <view class="form-item">
        <text class="form-label">联系电话</text>
        <input class="form-input" v-model="form.ownerPhone" type="number" placeholder="请输入联系电话" />
      </view>
      
      <view class="form-item">
        <text class="form-label">手术日期</text>
        <picker class="form-picker" mode="date" @change="onDateChange">
          <text class="picker-text">{{ form.surgeryDate || '请选择日期' }}</text>
        </picker>
      </view>
      
      <view class="form-item">
        <text class="form-label">主刀医生</text>
        <input class="form-input" v-model="form.surgeonName" placeholder="请输入医生姓名" />
      </view>
      
      <view class="form-item">
        <text class="form-label">恢复状态</text>
        <picker class="form-picker" :range="recoveryOptions" range-key="label" @change="onRecoveryChange">
          <text class="picker-text">{{ selectedRecoveryLabel || '请选择' }}</text>
        </picker>
      </view>
      
      <view class="form-item">
        <text class="form-label">手术备注</text>
        <textarea class="form-textarea" v-model="form.surgeryNotes" placeholder="请输入手术备注" />
      </view>
      
      <view class="form-item">
        <text class="form-label">复查日期</text>
        <picker class="form-picker" mode="date" @change="onFollowUpDateChange">
          <text class="picker-text">{{ form.followUpDate || '请选择复查日期' }}</text>
        </picker>
      </view>
    </view>

    <button class="submit-btn" @tap="submit" :disabled="submitting">
      {{ submitting ? '保存中...' : '保存' }}
    </button>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'

const isEdit = ref(false)
const recordId = ref('')
const submitting = ref(false)

const form = ref({
  catName: '', gender: '', sterilizationType: '', breed: '', weight: '',
  age: '', color: '', ownerName: '', ownerPhone: '', surgeryDate: '',
  surgeonName: '', recoveryStatus: 'PRE_SURGERY', surgeryNotes: '', followUpDate: ''
})

const genderOptions = [{ value: 'MALE', label: '公' }, { value: 'FEMALE', label: '母' }]
const sterOptions = [{ value: 'SPAY', label: '绝育(母猫)' }, { value: 'NEUTER', label: '绝育(公猫)' }]
const recoveryOptions = [
  { value: 'PRE_SURGERY', label: '术前' }, { value: 'IN_SURGERY', label: '术中' },
  { value: 'POST_SURGERY', label: '术后' }, { value: 'RECOVERING', label: '恢复中' },
  { value: 'RECOVERED', label: '已恢复' }
]

const selectedGenderLabel = computed(() => genderOptions.find(g => g.value === form.value.gender)?.label || '')
const selectedSterLabel = computed(() => sterOptions.find(s => s.value === form.value.sterilizationType)?.label || '')
const selectedRecoveryLabel = computed(() => recoveryOptions.find(r => r.value === form.value.recoveryStatus)?.label || '')

function onGenderChange(e) { form.value.gender = genderOptions[e.detail.value].value }
function onSterTypeChange(e) { form.value.sterilizationType = sterOptions[e.detail.value].value }
function onRecoveryChange(e) { form.value.recoveryStatus = recoveryOptions[e.detail.value].value }
function onDateChange(e) { form.value.surgeryDate = e.detail.value }
function onFollowUpDateChange(e) { form.value.followUpDate = e.detail.value }

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const id = currentPage.options?.id || ''
  if (id) {
    isEdit.value = true
    recordId.value = id
    loadRecord(id)
  }
})

async function loadRecord(id) {
  try {
    const res = await wx.cloud.callFunction({ name: 'hospital', data: { action: 'getSterilizationDetail', recordId: id } })
    if (res.result && res.result.code === 0) {
      form.value = { ...form.value, ...res.result.data }
    }
  } catch (e) { console.error('加载失败') }
}

async function submit() {
  if (!form.value.catName || !form.value.gender || !form.value.sterilizationType) {
    uni.showToast({ title: '请填写必填项', icon: 'none' }); return
  }
  submitting.value = true
  try {
    const action = isEdit.value ? 'updateSterilizationRecord' : 'addSterilizationRecord'
    const data = { ...form.value }
    if (isEdit.value) data.recordId = recordId.value
    const res = await wx.cloud.callFunction({ name: 'hospital', data: { action, ...data } })
    if (res.result && res.result.code === 0) {
      uni.showToast({ title: '保存成功', icon: 'success' })
      setTimeout(() => uni.navigateBack(), 1500)
    }
  } catch (e) {
    uni.showToast({ title: '保存失败', icon: 'none' })
  } finally { submitting.value = false }
}
</script>

<style lang="scss" scoped>
.edit-page { min-height: 100vh; background: #f5f5f5; padding: 24rpx; }
.card { background: #fff; border-radius: 16rpx; padding: 24rpx; margin-bottom: 24rpx; }
.form-title { font-size: 32rpx; font-weight: 700; color: #333; display: block; margin-bottom: 24rpx; }
.form-item { margin-bottom: 24rpx; }
.form-label { font-size: 26rpx; color: #666; display: block; margin-bottom: 8rpx; }
.form-input { background: #f9f9f9; border-radius: 12rpx; padding: 20rpx; font-size: 28rpx; }
.form-picker { background: #f9f9f9; border-radius: 12rpx; padding: 20rpx; }
.picker-text { font-size: 28rpx; color: #333; }
.form-textarea { background: #f9f9f9; border-radius: 12rpx; padding: 20rpx; font-size: 28rpx; width: 100%; min-height: 160rpx; }
.submit-btn { background: #07c160; color: #fff; font-size: 32rpx; font-weight: 600; border-radius: 48rpx; padding: 24rpx; border: none; }
.submit-btn::after { border: none; }
.submit-btn[disabled] { background: #ccc; }
</style>
