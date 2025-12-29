import axios from 'axios'
import type { AxiosInstance, AxiosRequestConfig, AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

// 创建 axios 实例
const service: AxiosInstance = axios.create({
  baseURL: 'http://localhost:8080/api', // API 基础路径
  timeout: 15000, // 请求超时时间
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  }
})

// 请求拦截器 - 自动添加 Token
service.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    console.error('请求错误：', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response: AxiosResponse) => {
    // 如果是 blob 或 arraybuffer 响应（文件下载/PDF预览），直接返回 data
    if (response.config.responseType === 'blob' || response.config.responseType === 'arraybuffer') {
      return response.data
    }
    
    const res = response.data
    
    // 统一的响应格式处理 Result<T>
    if (res.code !== 200) {
      // 401 未授权或 403 禁止访问，跳转到登录页
      if (res.code === 401 || res.code === 403) {
        ElMessage.warning('登录已过期，请重新登录')
        localStorage.clear()
        router.push('/login')
        return Promise.reject(new Error('登录已过期'))
      }
      
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    
    return res
  },
  (error) => {
    console.error('响应错误：', error)
    
    const status = error.response?.status
    
    // 处理 401 未授权 或 403 禁止访问
    if (status === 401 || status === 403) {
      ElMessage.warning('登录已过期，请重新登录')
      localStorage.clear()
      router.push('/login')
    } else if (status === 500) {
      ElMessage.error('服务器内部错误，请稍后重试')
    } else if (status === 404) {
      ElMessage.error('请求的资源不存在')
    } else {
      ElMessage.error(error.response?.data?.message || error.message || '网络请求失败')
    }
    
    return Promise.reject(error)
  }
)

export default service
