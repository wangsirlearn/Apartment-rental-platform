import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store'

/**
 * Vue Router路由配置
 * 定义应用的路由映射关系和导航守卫
 * 
 * 路由说明:
 * - / 首页(轮播图+推荐房源)
 * - /login 登录页
 * - /rooms 房源列表页
 * - /room/:id 房源详情页
 * - /appointments 预约管理页
 * - /contracts 合同管理页
 * 
 * 导航守卫:
 * - 全局前置守卫,检查登录状态
 * - 无token且非登录页则重定向到登录页
 * 
 */

// 路由配置数组
const routes = [
  // 根路径重定向到首页
  {
    path: '/',
    redirect: '/home'
  },
  // 首页-轮播图+推荐房源
  {
    path: '/home',
    name: 'Home',
    component: () => import('../views/home/index.vue')
  },
  // 登录页-手机号+验证码登录
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/user/login.vue')
  },
  // 房源列表页-分页加载房源
  {
    path: '/rooms',
    name: 'RoomList',
    component: () => import('../views/room/list.vue')
  },
  // 房源详情页-查看房源信息
  {
    path: '/room/:id',
    name: 'RoomDetail',
    component: () => import('../views/room/detail.vue')
  },
  // 预约管理页-查看我的预约
  {
    path: '/appointments',
    name: 'AppointmentList',
    component: () => import('../views/appointment/list.vue')
  },
  // 合同管理页-查看我的合同
  {
    path: '/contracts',
    name: 'ContractList',
    component: () => import('../views/contract/list.vue')
  },
  // 发起预约页
  {
    path: '/appointment/create',
    name: 'AppointmentCreate',
    component: () => import('../views/appointment/create.vue')
  },
  // 发起签约页
  {
    path: '/contract/create',
    name: 'ContractCreate',
    component: () => import('../views/contract/create.vue')
  },
  // 个人中心页
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/user/profile.vue')
  },
// 我的收藏页
  {
    path: '/favorites',
    name: 'Favorites',
    component: () => import('../views/user/favorites.vue')
  },
  // 浏览历史页
  {
    path: '/history',
    name: 'History',
    component: () => import('../views/user/history.vue')
  },
  // 后台预约管理页
  {
    path: '/admin/appointments',
    name: 'AdminAppointments',
    component: () => import('../views/admin/appointment.vue')
  },
  // 后台用户管理页
  {
    path: '/admin/users',
    name: 'AdminUsers',
    component: () => import('../views/admin/user.vue')
  },
  // 后台合同管理页
  {
    path: '/admin/contracts',
    name: 'AdminContracts',
    component: () => import('../views/admin/contract.vue')
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(),  // 使用HTML5 History模式
  routes
})

/**
 * 全局前置守卫
 * 每次路由切换前检查登录状态
 * 
 * @param to 目标路由对象
 * @param from 来源路由对象
 * @param next 放行函数
 */
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  // 公开页面（首页、房源列表、详情、登录页）无需登录
  const publicPaths = ['/home', '/login', '/rooms', '/room']
  const isPublic = publicPaths.some(path => to.path.startsWith(path))
  
  // 登录页或公开页面或已登录则放行
  if (to.path === '/login' || isPublic || userStore.isLoggedIn) {
    next()
  } else {
    next('/login')
  }
})

// 导出路由实例
export default router