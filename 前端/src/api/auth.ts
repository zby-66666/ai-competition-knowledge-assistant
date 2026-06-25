import request from '@/utils/request'
import type { Result, LoginRequest, LoginResponse, UserInfo } from '@/types'

// 登录
export function login(data: LoginRequest) {
  return request.post<Result<LoginResponse>>('/auth/login', data)
}

// 获取当前用户信息
export function getCurrentUser() {
  return request.get<Result<UserInfo>>('/me')
}

// 学生注册
export interface RegisterRequest {
  studentNo: string
  name: string
  college?: string
  major?: string
  phone?: string
  email?: string
  password: string
}

export function register(data: RegisterRequest) {
  return request.post<Result<void>>('/auth/register', data)
}

// 请求重置密码验证码
export interface PasswordResetRequest {
  account: string
  channel: 'PHONE' | 'EMAIL'
  target: string
}

export function requestPasswordReset(data: PasswordResetRequest) {
  return request.post<Result<void>>('/auth/password/reset/request', data)
}

// 确认重置密码
export interface PasswordResetConfirm {
  account: string
  channel: 'PHONE' | 'EMAIL'
  target: string
  code: string
  newPassword: string
}

export function confirmPasswordReset(data: PasswordResetConfirm) {
  return request.post<Result<void>>('/auth/password/reset/confirm', data)
}

// 用户注销（将 Token 加入黑名单）
export function logout() {
  return request.post<Result<void>>('/auth/logout')
}
