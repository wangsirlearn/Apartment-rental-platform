<!---
 * Pas公寓租赁系统 - 主应用组件
 * 
 * 功能说明：
 * - 顶部导航栏（根据角色显示不同菜单）
 * - 下拉菜单（个人中心、收藏、历史、预约、合同）
 * - 底部版权信息
 * - 登录状态管理
 * 
 * 路由说明：
 * - /home - 首页
 * - /rooms - 房源列表
 * - /room/:id - 房源详情
 * - /appointments - 我的预约
 * - /contracts - 我的合同
 * - /favorites - 我的收藏
 * - /history - 浏览历史
 * - /profile - 个人中心
 * - /admin/* - 后台管理（仅管理员）
 *
--->
<template>
  <div id="app">
    <!-- 顶部导航 - 登录页不显示 -->
    <header class="site-header" v-if="!isLoginPage">
      <div class="header-container">
        <div class="logo" @click="$router.push('/home')">
          <!-- /*
            @click	事件绑定	Vue 简写形式，原为 v-on:click
            $router	路由实例	Vue Router 提供的全局对象
            .push('/home')	导航方法	跳转到 /home 路由
          */ -->
          <span class="logo-icon">🏠</span>
          <span class="logo-text">Pas公寓租赁</span>
        </div>
        <nav class="main-nav">
          <router-link
            v-for="item in menuItems"
            :key="item.path"
            :to="item.path"
            class="nav-link"
            :class="{ 'admin-link': item.path.startsWith('/admin') }"
          >
            {{ item.label }}
          </router-link>
        </nav>
        <div class="header-right">
          <template v-if="token">
            <el-dropdown @command="handleCommand">
              <span class="user-dropdown">
                <span class="user-name">{{ nickname || '用户' }}</span>
                <span class="dropdown-arrow">▼</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item
                    v-for="item in dropdownItems"
                    :key="item.path"
                    :command="item.path"
                  >
                    {{ item.label }}
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" @click="$router.push('/login')">登录/注册</el-button>
          </template>
        </div>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="site-main" :class="{ 'full-height': isLoginPage }">
      <router-view />
    </main>

    <!-- 底部 - 登录页不显示 -->
    <footer class="site-footer" v-if="!isLoginPage">
      <div class="footer-container">
        <div class="footer-section">
          <h4>关于我们</h4>
          <p>Pas公寓租赁平台为您提供优质的租房服务</p>
        </div>
        <div class="footer-section">
          <h4>联系方式</h4>
          <p>客服热线：400-888-8888</p>
          <p>服务时间：9:00-21:00</p>
        </div>
        <div class="footer-section">
          <h4>关注我们</h4>
          <p>微信公众号：Pas公寓</p>
        </div>
      </div>
      <div class="footer-copyright">
        © 2023 Pas公寓租赁系统 版权所有
      </div>
    </footer>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from './store'

const router = useRouter()
const userStore = useUserStore()
const route = useRoute()

// 从 Pinia store 统一读取用户状态，不再维护独立的 localStorage ref
const token = computed(() => userStore.token)
const nickname = computed(() => userStore.userInfo?.nickname || localStorage.getItem('nickname') || '')
const isLoginPage = computed(() => route.path === '/login')
const isAdmin = computed(() => userStore.role === 'ADMIN')

// 顶部导航栏菜单数据，按角色动态过滤
const menuItems = computed(() => {
  const allItems = [
    { path: '/home', label: '首页', roles: ['USER', 'ADMIN'] },
    { path: '/rooms', label: '房源列表', roles: ['USER', 'ADMIN'] },
    { path: '/appointments', label: '预约看房', roles: ['USER'] },
    { path: '/contracts', label: '我的合同', roles: ['USER'] },
    { path: '/admin/appointments', label: '预约管理', roles: ['ADMIN'] },
    { path: '/admin/contracts', label: '合同管理', roles: ['ADMIN'] },
    { path: '/admin/users', label: '用户管理', roles: ['ADMIN'] },
  ]
  return allItems.filter(item => item.roles.includes(userStore.role))
})

// 下拉菜单数据，按角色动态过滤
const dropdownItems = computed(() => {
  const allItems = [
    { path: '/profile', label: '个人中心', roles: ['USER'] },
    { path: '/favorites', label: '我的收藏', roles: ['USER'] },
    { path: '/history', label: '浏览历史', roles: ['USER'] },
    { path: '/appointments', label: '我的预约', roles: ['USER'] },
    { path: '/contracts', label: '我的合同', roles: ['USER'] },
    { path: '/admin/appointments', label: '预约管理', roles: ['ADMIN'] },
    { path: '/admin/contracts', label: '合同管理', roles: ['ADMIN'] },
    { path: '/admin/users', label: '用户管理', roles: ['ADMIN'] },
  ]
  return allItems.filter(item => item.roles.includes(userStore.role))
})

const logout = () => {
  userStore.logout()
  localStorage.removeItem('userId')
  localStorage.removeItem('nickname')
  router.push('/login')
}

const handleCommand = (command) => {
  if (command === 'logout') {
    logout()
  } else {
    router.push(command)
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  min-height: 100vh;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', 'Helvetica Neue', Arial, sans-serif;
  background-color: #f5f5f5;
  color: #333;
}

#app {
  display: flex;
  flex-direction: column;
  min-width: 1200px;
  max-width: 100%;
  margin: 0 auto;
  background: #fff;
}

.site-header {
  position: sticky;
  top: 0;
  z-index: 1000;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
}

.header-container {
  width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: bold;
  background: linear-gradient(135deg, #00b051 0%, #00a045 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  cursor: pointer;
}

.logo-icon {
  font-size: 24px;
}

.main-nav {
  display: flex;
  gap: 32px;
}

.nav-link {
  color: #333;
  text-decoration: none;
  font-size: 15px;
  padding: 20px 0;
  border-bottom: 2px solid transparent;
  transition: all 0.3s;
}

.nav-link:hover,
.nav-link.router-link-active {
  color: #00b051;
  border-bottom-color: #00b051;
}

.nav-link.admin-link {
  color: #ff6600;
}

.nav-link.admin-link:hover,
.nav-link.admin-link.router-link-active {
  border-bottom-color: #ff6600;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-dropdown {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 4px;
}

.user-dropdown:hover {
  opacity: 0.8;
}

.user-name {
  color: #333;
}

.dropdown-arrow {
  font-size: 10px;
  color: #999;
}

.site-main {
  flex: 1;
  min-height: 500px;
}

.site-main.full-height {
  min-height: 100vh;
}

.site-footer {
  background: #333;
  color: #fff;
  padding: 40px 0 20px;
}

.footer-container {
  width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-around;
  padding: 0 20px;
}

.footer-section {
  text-align: center;
}

.footer-section h4 {
  font-size: 16px;
  margin-bottom: 12px;
  color: #fff;
}

.footer-section p {
  font-size: 14px;
  color: #999;
  line-height: 1.8;
}

.footer-copyright {
  text-align: center;
  padding-top: 20px;
  margin-top: 20px;
  border-top: 1px solid #444;
  color: #666;
  font-size: 12px;
}
</style>