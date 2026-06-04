import api, { type ApiResponse } from './api'
import type { 
  User, 
  RegisterForm, 
  LoginForm, 
  UpdateUserForm 
} from '../types/user'

// 用户认证相关API
export const userApi = {
  // 用户注册
  register: (data: RegisterForm): Promise<ApiResponse<User>> => {
    return api.post('/register', data)
  },

  // 用户登录
  login: (data: LoginForm): Promise<ApiResponse<User>> => {
    return api.post('/login', data)
  },

  // 获取用户信息
  getUserInfo: (userId: number): Promise<ApiResponse<User>> => {
    return api.get(`/${userId}`)
  },

  // 更新用户信息
  updateUserInfo: (userId: number, data: UpdateUserForm): Promise<ApiResponse<User>> => {
    return api.put(`/${userId}`, data)
  },

  // 刷新token
  refreshToken: (refreshToken: string): Promise<ApiResponse<{ token: string }>> => {
    return api.post('/refresh-token', { refreshToken })
  },

  // 修改密码
  changePassword: (data: { oldPassword: string; newPassword: string }): Promise<ApiResponse<void>> => {
    return api.post('/change-password', data)
  }
}

export default userApi