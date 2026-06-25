import axios, { AxiosError, type AxiosResponse, type InternalAxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
import type { Result } from '@/types'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 15000
})

// 请求拦截器
request.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error: AxiosError) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  (response: AxiosResponse<Result>) => {
    // blob类型直接返回
    if (response.config.responseType === 'blob') {
      return response
    }
    
    const res = response.data
    
    // 业务状态码判断（200 或 0 都视为成功）
    if (res.code !== 200 && res.code !== 0) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    
    return response
  },
  (error: AxiosError<Result>) => {
    const status = error.response?.status
    const data = error.response?.data
    const message = data?.message || error.message
    const code = data?.code
    
    // 根据 HTTP 状态码和业务错误码处理
    if (status === 401 || code === 40100) {
      // 401: 未登录或登录过期
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      ElMessage.error('登录已过期，请重新登录')
      router.push('/login')
    } else if (status === 403 || code === 40300) {
      // 403: 无权限
      ElMessage.error('无权限访问')
    } else if (status === 400) {
      // 400: 业务错误
      // 根据不同的业务错误码给出不同提示
      if (code === 40001) {
        // 参数校验失败
        ElMessage.warning(message || '参数校验失败')
      } else if (code === 40002) {
        // 证书编号重复
        ElMessage.warning(message || '证书编号已存在')
      } else if (code === 40003) {
        // 重复提交
        ElMessage.warning(message || '请勿重复提交')
      } else {
        ElMessage.warning(message || '请求参数错误')
      }
      
      // 返回带有详细信息的错误，供表单处理
      return Promise.reject({
        ...error,
        code,
        message,
        fieldErrors: data?.data // 字段错误映射
      })
    } else if (status === 500 || code === 50000) {
      // 500: 系统错误
      ElMessage.error('系统异常，请稍后重试')
    } else {
      ElMessage.error(message || '网络错误')
    }
    
    return Promise.reject(error)
  }
)

export default request
