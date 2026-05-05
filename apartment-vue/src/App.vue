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
 * @author Pas
 * @date 2023-01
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
          <template v-if="isAdmin">
            <router-link to="/admin/appointments" class="nav-link admin-link">预约管理</router-link>
            <router-link to="/admin/contracts" class="nav-link admin-link">合同管理</router-link>
            <router-link to="/admin/users" class="nav-link admin-link">用户管理</router-link>
          </template>
          <template v-else>
            <router-link to="/home" class="nav-link">首页</router-link>
            <router-link to="/rooms" class="nav-link">房源列表</router-link>
            <router-link to="/appointments" class="nav-link">预约看房</router-link>
            <router-link to="/contracts" class="nav-link">我的合同</router-link>
          </template>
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
                  <template v-if="isAdmin">
                    <el-dropdown-item command="/admin/appointments">预约管理</el-dropdown-item>
                    <el-dropdown-item command="/admin/contracts">合同管理</el-dropdown-item>
                    <el-dropdown-item command="/admin/users">用户管理</el-dropdown-item>
                  </template>
                  <template v-else>
                    <el-dropdown-item command="/profile">个人中心</el-dropdown-item>
                    <el-dropdown-item command="/favorites">我的收藏</el-dropdown-item>
                    <el-dropdown-item command="/history">浏览历史</el-dropdown-item>
                    <el-dropdown-item command="/appointments">我的预约</el-dropdown-item>
                    <el-dropdown-item command="/contracts">我的合同</el-dropdown-item>
                  </template>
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
import { ref, computed, onMounted, watch, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()
/**
 * 声明时赋值	ref(localStorage.getItem('token') || '')	同步获取
    onMounted赋值	ref('') + onMounted(updateUserInfo)	延迟获取
 * const token = ref(localStorage.getItem('')
 * const nickname = ref(localStorage.getItem('')
 * const role = ref(localStorage.getItem('')
 * 
 * 防止闪烁一下
 */
const token = ref(localStorage.getItem('token'))
const nickname = ref(localStorage.getItem('nickname') || '')
const role = ref(localStorage.getItem('role') || 'USER')

const isLoginPage = computed(() => route.path === '/login')
const isAdmin = computed(() => role.value === 'ADMIN')

// 更新用户信息（登录状态、昵称、角色）实现数据同步
const updateUserInfo = () => {
  token.value = localStorage.getItem('token')
  nickname.value = localStorage.getItem('nickname') || ''
  role.value = localStorage.getItem('role') || 'USER'
}

onMounted(() => {
  updateUserInfo()
  window.addEventListener('storage', updateUserInfo)
  /**
   *  watch/computed：解决"本页面"数据同步问题
      storage事件：解决"多标签页"数据同步问题
      watch/computed	当前组件的响应式数据变化	其他标签页修改 localStorage
      addEventListener	跨标签页的 storage 事件	不能监听本地响应式数据
   */
})

onUnmounted(() => {
  window.removeEventListener('storage', updateUserInfo)
})


watch(() => route.path, updateUserInfo)

const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userId')
  localStorage.removeItem('nickname')
  localStorage.removeItem('role')
  token.value = ''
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