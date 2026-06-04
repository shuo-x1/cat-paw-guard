import { ref, computed } from 'vue'
import { defineStore } from 'pinia'
import { useLocalStorage } from '@vueuse/core'
import type { User } from '../types/user'

export const useUserStore = defineStore('user', () => {
  // State
  const user = ref<User | null>(null)
  const token = useLocalStorage('user_token', '')
  const refreshToken = useLocalStorage('refresh_token', '')
  
  // Getters
  const isLoggedIn = computed(() => !!token.value && !!user.value)
  const userAvatar = computed(() => user.value?.avatar || '/default-avatar.png')
  const userDisplayName = computed(() => user.value?.realName || user.value?.username || '用户')
  
  // Actions
  function setUser(userData: User) {
    user.value = userData
  }
  
  function setToken(newToken: string) {
    token.value = newToken
  }
  
  function setRefreshToken(newRefreshToken: string) {
    refreshToken.value = newRefreshToken
  }
  
  function login(userData: User, authToken: string, authRefreshToken: string) {
    setUser(userData)
    setToken(authToken)
    setRefreshToken(authRefreshToken)
  }
  
  function logout() {
    user.value = null
    token.value = ''
    refreshToken.value = ''
  }
  
  function updateUserInfo(updatedData: Partial<User>) {
    if (user.value) {
      user.value = { ...user.value, ...updatedData }
    }
  }
  
  function clearUser() {
    user.value = null
  }
  
  return {
    // State
    user,
    token,
    refreshToken,
    // Getters
    isLoggedIn,
    userAvatar,
    userDisplayName,
    // Actions
    setUser,
    setToken,
    setRefreshToken,
    login,
    logout,
    updateUserInfo,
    clearUser
  }
})