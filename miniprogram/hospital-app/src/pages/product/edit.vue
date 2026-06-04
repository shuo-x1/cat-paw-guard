<template>
  <view class="edit-page">
    <view class="form-card card">
      <text class="form-title">{{ isEdit ? '编辑产品' : '添加产品' }}</text>
      
      <view class="form-item">
        <text class="form-label">产品名称 *</text>
        <input class="form-input" v-model="form.name" placeholder="请输入产品名称" />
      </view>
      
      <view class="form-item">
        <text class="form-label">产品类型 *</text>
        <picker class="form-picker" :range="typeOptions" range-key="label" @change="onTypeChange">
          <text class="picker-text">{{ selectedTypeLabel || '请选择类型' }}</text>
        </picker>
      </view>
      
      <view class="form-item">
        <text class="form-label">价格 *</text>
        <input class="form-input" v-model="form.price" type="digit" placeholder="请输入价格" />
      </view>
      
      <view class="form-item">
        <text class="form-label">库存数量 *</text>
        <input class="form-input" v-model="form.stockQuantity" type="number" placeholder="请输入库存" />
      </view>
      
      <view class="form-item">
        <text class="form-label">最低库存预警</text>
        <input class="form-input" v-model="form.minStockLevel" type="number" placeholder="低于此数量预警" />
      </view>
      
      <view class="form-item">
        <text class="form-label">品牌</text>
        <input class="form-input" v-model="form.brand" placeholder="请输入品牌" />
      </view>
      
      <view class="form-item">
        <text class="form-label">适用年龄</text>
        <picker class="form-picker" :range="ageOptions" range-key="label" @change="onAgeChange">
          <text class="picker-text">{{ selectedAgeLabel || '请选择' }}</text>
        </picker>
      </view>
      
      <view class="form-item">
        <text class="form-label">产品描述</text>
        <textarea class="form-textarea" v-model="form.description" placeholder="请输入产品描述" />
      </view>
      
      <view class="form-item">
        <text class="form-label">成分信息</text>
        <textarea class="form-textarea" v-model="form.ingredients" placeholder="请输入成分信息" />
      </view>
    </view>

    <button class="submit-btn" @tap="submit" :disabled="submitting">
      {{ submitting ? '保存中...' : '保存' }}
    </button>

    <button class="delete-btn" v-if="isEdit" @tap="deleteProduct">
      删除产品
    </button>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'

const isEdit = ref(false)
const productId = ref('')
const submitting = ref(false)

const form = ref({
  name: '',
  type: '',
  price: '',
  stockQuantity: '',
  minStockLevel: '5',
  brand: '',
  ageGroup: '',
  description: '',
  ingredients: '',
  productCode: '',
  stationId: ''
})

const typeOptions = [
  { value: 'DRY_FOOD', label: '干粮' },
  { value: 'WET_FOOD', label: '湿粮' },
  { value: 'TREATS', label: '零食' },
  { value: 'SUPPLEMENTS', label: '保健品' }
]

const ageOptions = [
  { value: 'KITTEN', label: '幼猫' },
  { value: 'ADULT', label: '成猫' },
  { value: 'SENIOR', label: '老年猫' },
  { value: 'ALL_AGES', label: '全年龄' }
]

const selectedTypeLabel = computed(() => typeOptions.find(t => t.value === form.value.type)?.label || '')
const selectedAgeLabel = computed(() => ageOptions.find(a => a.value === form.value.ageGroup)?.label || '')

function onTypeChange(e) {
  form.value.type = typeOptions[e.detail.value].value
}

function onAgeChange(e) {
  form.value.ageGroup = ageOptions[e.detail.value].value
}

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const id = currentPage.options?.id || ''
  if (id) {
    isEdit.value = true
    productId.value = id
    loadProduct(id)
  }
})

async function loadProduct(id) {
  try {
    const res = await wx.cloud.callFunction({
      name: 'hospital',
      data: { action: 'getProductDetail', productId: id }
    })
    if (res.result && res.result.code === 0) {
      const data = res.result.data
      form.value = {
        ...data,
        price: String(data.price),
        stockQuantity: String(data.stockQuantity),
        minStockLevel: String(data.minStockLevel || 5)
      }
    }
  } catch (e) {
    console.error('加载产品失败')
  }
}

async function submit() {
  if (!form.value.name || !form.value.type || !form.value.price) {
    uni.showToast({ title: '请填写必填项', icon: 'none' })
    return
  }
  
  submitting.value = true
  try {
    const action = isEdit.value ? 'updateProduct' : 'addProduct'
    const data = {
      ...form.value,
      price: parseFloat(form.value.price),
      stockQuantity: parseInt(form.value.stockQuantity),
      minStockLevel: parseInt(form.value.minStockLevel || '5')
    }
    if (isEdit.value) data.productId = productId.value
    
    const res = await wx.cloud.callFunction({ name: 'hospital', data: { action, ...data } })
    if (res.result && res.result.code === 0) {
      uni.showToast({ title: '保存成功', icon: 'success' })
      setTimeout(() => uni.navigateBack(), 1500)
    }
  } catch (e) {
    uni.showToast({ title: '保存失败', icon: 'none' })
  } finally {
    submitting.value = false
  }
}

async function deleteProduct() {
  const { confirm } = await uni.showModal({ title: '确认删除', content: '确定要删除该产品吗？' })
  if (confirm) {
    try {
      const res = await wx.cloud.callFunction({
        name: 'hospital',
        data: { action: 'deleteProduct', productId: productId.value }
      })
      if (res.result && res.result.code === 0) {
        uni.showToast({ title: '删除成功', icon: 'success' })
        setTimeout(() => uni.navigateBack(), 1500)
      }
    } catch (e) {
      uni.showToast({ title: '删除失败', icon: 'none' })
    }
  }
}
</script>

<style lang="scss" scoped>
.edit-page { min-height: 100vh; background: #f5f5f5; padding: 24rpx; }

.card {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 24rpx;
}

.form-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #333;
  display: block;
  margin-bottom: 24rpx;
}

.form-item {
  margin-bottom: 24rpx;
}

.form-label {
  font-size: 26rpx;
  color: #666;
  display: block;
  margin-bottom: 8rpx;
}

.form-input {
  background: #f9f9f9;
  border-radius: 12rpx;
  padding: 20rpx;
  font-size: 28rpx;
}

.form-picker {
  background: #f9f9f9;
  border-radius: 12rpx;
  padding: 20rpx;
}

.picker-text {
  font-size: 28rpx;
  color: #333;
}

.form-textarea {
  background: #f9f9f9;
  border-radius: 12rpx;
  padding: 20rpx;
  font-size: 28rpx;
  width: 100%;
  min-height: 160rpx;
}

.submit-btn {
  background: #07c160;
  color: #fff;
  font-size: 32rpx;
  font-weight: 600;
  border-radius: 48rpx;
  padding: 24rpx;
  border: none;
  margin-top: 24rpx;
}

.submit-btn::after { border: none; }
.submit-btn[disabled] { background: #ccc; }

.delete-btn {
  background: #fff;
  color: #ee0a24;
  font-size: 28rpx;
  border-radius: 48rpx;
  padding: 20rpx;
  border: 1rpx solid #ee0a24;
  margin-top: 16rpx;
}

.delete-btn::after { border: none; }
</style>
