import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'
import { useUserStore } from '../store'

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
 */
// 创建axios实例
// 参考 mk-srs-ts/.env.development 的做法：baseURL 由环境变量提供，切环境不改代码
const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || '/api',  // 基础URL,来自 .env，开发走 vite 代理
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
      // Token 过期或无效，清除登录态并使用 Vue Router 跳转登录页
      // 使用 router.push 而非 window.location.href 可避免整页刷新，
      // 保持 SPA 状态连续性和用户体验
      useUserStore().logout()
      router.push('/login')
      return Promise.reject(new Error(res.message))
    } else {
      // 其他错误-显示提示消息
      ElMessage.error(res.message)
      return Promise.reject(new Error(res.message))
    }
  },
  // 网络错误处理（请求超时、断网等场景）
  error => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

// 导出axios实例
export default request