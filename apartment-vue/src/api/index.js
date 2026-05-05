import axios from 'axios'
import { showToast } from 'vant'

/**
 * Axios请求封装
 * 基于axios创建的统一请求方法,处理以下功能:
 * - 基础URL配置(/api)
 * - 请求超时设置(10秒)
 * - 自动 Token 注入
 * - 统一错误处理
 * 
 * 响应格式要求:
 * {
 *   "code": 200,        // 状态码
 *   "message": "...",   // 提示信息
 *   "data": {...},      // 数据
 *   "timestamp": ...    // 时间戳
 * }
 * 
 * @author Pas
 * @date 2023/01
 */

// 创建axios实例
const request = axios.create({
  baseURL: '/api',  // 基础URL,与vite代理配置一致
  timeout: 10000    // 请求超时10秒
})

/**
 * 请求拦截器
 * 每次请求自动注入Token到Authorization头
 */
request.interceptors.request.use(config => {
  // 从本地存储获取Token
  const token = localStorage.getItem('token')
  if (token) {
    // 注入Bearer Token
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

/**
 * 响应拦截器
 * 统一处理响应数据和错误
 */
request.interceptors.response.use(
  // 成功响应处理
  response => {
    const res = response.data
    // 判断响应码
    if (res.code === 200 || res.code === 201) {
      return res
    } else if (res.code === 401) {
      // 未授权-清除Token并跳转登录
      localStorage.removeItem('token')
      window.location.href = '/login'
      return Promise.reject(new Error(res.message))
    } else {
      // 其他错误-显示提示Toast
      showToast(res.message)
      return Promise.reject(new Error(res.message))
    }
  },
  // 网络错误处理
  error => {
    showToast(error.message || '网络错误')
    return Promise.reject(error)
  }
)

// 导出axios实例
export default request