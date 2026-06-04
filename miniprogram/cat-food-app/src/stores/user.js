import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  // State
  const userInfo = ref(null)
  const isLoggedIn = ref(false)
  const userRole = ref('')     // 'user' | 'rider' | 'hospital' | 'admin'
  const token = ref('')
  const charityPoints = ref(0) // 公益积分

  // Getters
  const isUser = computed(() => userRole.value === 'user')
  const isRider = computed(() => userRole.value === 'rider')
  const isHospital = computed(() => userRole.value === 'hospital')
  const isAdmin = computed(() => userRole.value === 'admin')

  // Actions
  const setUserInfo = (info) => {
    userInfo.value = info
    isLoggedIn.value = true
    uni.setStorageSync('userInfo', info)
    uni.setStorageSync('isLoggedIn', true)
  }

  const setUserRole = (role) => {
    userRole.value = role
    uni.setStorageSync('userRole', role)
  }

  const setToken = (t) => {
    token.value = t
    uni.setStorageSync('token', t)
  }

  const setCharityPoints = (pts) => {
    charityPoints.value = pts
    uni.setStorageSync('charityPoints', pts)
  }

  const addCharityPoints = (pts) => {
    charityPoints.value += pts
    uni.setStorageSync('charityPoints', charityPoints.value)
  }

  const loadFromStorage = () => {
    const storedUserInfo = uni.getStorageSync('userInfo')
    const storedRole = uni.getStorageSync('userRole')
    const storedToken = uni.getStorageSync('token')
    const storedLoggedIn = uni.getStorageSync('isLoggedIn')
    const storedPoints = uni.getStorageSync('charityPoints')

    if (storedUserInfo) userInfo.value = storedUserInfo
    if (storedRole) userRole.value = storedRole
    if (storedToken) token.value = storedToken
    if (storedLoggedIn) isLoggedIn.value = storedLoggedIn
    if (storedPoints) charityPoints.value = storedPoints
  }

  const logout = () => {
    userInfo.value = null
    isLoggedIn.value = false
    userRole.value = ''
    token.value = ''
    charityPoints.value = 0
    uni.removeStorageSync('userInfo')
    uni.removeStorageSync('userRole')
    uni.removeStorageSync('token')
    uni.removeStorageSync('isLoggedIn')
    uni.removeStorageSync('charityPoints')
  }

  return {
    userInfo, isLoggedIn, userRole, token, charityPoints,
    isUser, isRider, isHospital, isAdmin,
    setUserInfo, setUserRole, setToken, setCharityPoints, addCharityPoints,
    loadFromStorage, logout
  }
})
