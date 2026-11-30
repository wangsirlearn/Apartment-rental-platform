import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store'

/**
 * Vue Router路由配置
 * 定义应用的路由映射关系和导航守卫
 * 
 * 角色鉴权说明:
 * 每个路由通过 meta.roles 定义允许访问的角色白名单
 *   - ['USER', 'ADMIN']  → 全员可访问（首页、房源列表、详情、登录页）
 *   - ['USER']           → 仅普通用户可访问（预约、合同、个人中心）
 *   - ['ADMIN']          → 仅管理员可访问（后台管理页面）
 * 
 * 导航守卫:
 * - 未登录且非公开页面 → 重定向到 /login
 * - 已登录但角色不匹配 → 重定向到 /403
 * - 已登录且角色匹配 → 正常放行
 * 
 */

// 路由配置数组
const routes = [
  // 根路径重定向到首页
  {
    path: '/',
    redirect: '/home'
  },
  // 403 无权限页-全员可访问
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('../views/error/403.vue'),
    meta: { roles: ['USER', 'ADMIN'] }
  },
  // 首页-轮播图+推荐房源
  {
    path: '/home',
    name: 'Home',
    component: () => import('../views/home/index.vue'),
    meta: { roles: ['USER', 'ADMIN'] }
  },
  // 登录页-手机号+验证码登录
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/user/login.vue'),
    meta: { roles: ['USER', 'ADMIN'] }
  },
  // 房源列表页-分页加载房源
  {
    path: '/rooms',
    name: 'RoomList',
    component: () => import('../views/room/list.vue'),
    meta: { roles: ['USER', 'ADMIN'] }
  },
  // 房源详情页-查看房源信息
  {
    path: '/room/:id',
    name: 'RoomDetail',
    component: () => import('../views/room/detail.vue'),
    meta: { roles: ['USER', 'ADMIN'] }
  },
  // 预约管理页-仅普通用户
  {
    path: '/appointments',
    name: 'AppointmentList',
    component: () => import('../views/appointment/list.vue'),
    meta: { roles: ['USER'] }
  },
  // 合同管理页-仅普通用户
  {
    path: '/contracts',
    name: 'ContractList',
    component: () => import('../views/contract/list.vue'),
    meta: { roles: ['USER'] }
  },
  // 发起预约页-仅普通用户
  {
    path: '/appointment/create',
    name: 'AppointmentCreate',
    component: () => import('../views/appointment/create.vue'),
    meta: { roles: ['USER'] }
  },
  // 发起签约页-仅普通用户
  {
    path: '/contract/create',
    name: 'ContractCreate',
    component: () => import('../views/contract/create.vue'),
    meta: { roles: ['USER'] }
  },
  // 个人中心页-仅普通用户
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/user/profile.vue'),
    meta: { roles: ['USER'] }
  },
  // 我的收藏页-仅普通用户
  {
    path: '/favorites',
    name: 'Favorites',
    component: () => import('../views/user/favorites.vue'),
    meta: { roles: ['USER'] }
  },
  // 浏览历史页-仅普通用户
  {
    path: '/history',
    name: 'History',
    component: () => import('../views/user/history.vue'),
    meta: { roles: ['USER'] }
  },
  // 后台预约管理页-仅管理员
  {
    path: '/admin/appointments',
    name: 'AdminAppointments',
    component: () => import('../views/admin/appointment.vue'),
    meta: { roles: ['ADMIN'] }
  },
  // 后台用户管理页-仅管理员
  {
    path: '/admin/users',
    name: 'AdminUsers',
    component: () => import('../views/admin/user.vue'),
    meta: { roles: ['ADMIN'] }
  },
  // 后台合同管理页-仅管理员
  {
    path: '/admin/contracts',
    name: 'AdminContracts',
    component: () => import('../views/admin/contract.vue'),
    meta: { roles: ['ADMIN'] }
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(),  // 使用HTML5 History模式
  routes
})

/**
 * 全局前置守卫
 * 每次路由切换前检查登录状态和角色权限
 * 
 * 校验流程：
 *   登录页/403页 → 直接放行
 *   未登录 → 跳转登录页
 *   已登录但角色不匹配 → 跳转403页
 *   已登录且角色匹配 → 放行
 * 
 * @param to 目标路由对象
 * @param from 来源路由对象
 * @param next 放行函数
 */
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()

  // 登录页和 403 页无需校验，直接放行
  if (to.path === '/login' || to.path === '/403') {
    return next()
  }

  // 未登录 → 跳转登录页
  if (!userStore.isLoggedIn) {
    return next('/login')
  }

  // 已登录但角色不匹配 → 跳转 403 页
  const allowedRoles = to.meta.roles
  if (allowedRoles && !allowedRoles.includes(userStore.role)) {
    return next('/403')
  }

  // 已登录且角色匹配 → 正常放行
  next()
})

// 导出路由实例
export default router