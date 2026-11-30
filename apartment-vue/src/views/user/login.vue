<!---
 * 用户登录页面
 * 功能：
 * - 手机号+密码登录
 * - 手机号+验证码登录
 * - 发送短信验证码
 * - 登录成功后跳转首页
 * 
 * 
--->
<template>
  <div class="login-page">
    <div class="login-bg">
      <div class="bg-shape shape-1"></div>
      <div class="bg-shape shape-2"></div>
      <div class="bg-shape shape-3"></div>
      <div class="bg-line line-1"></div>
      <div class="bg-line line-2"></div>
    </div>
    
    <div class="login-container">
      <!-- 左侧装饰 -->
      <div class="login-left">
        <div class="left-content">
          <div class="brand-badge">Pas Apartment</div>
          <h1 class="slogan">品质租房<br/>轻松生活</h1>
          <p class="sub-slogan">告别租房烦恼，开启品质居住新体验</p>
          <div class="features">
            <div class="feature-item">
              <span class="feature-icon">✓</span>
              <span>真实房源·实地拍摄</span>
            </div>
            <div class="feature-item">
              <span class="feature-icon">✓</span>
              <span>房东直租·无中介费</span>
            </div>
            <div class="feature-item">
              <span class="feature-icon">✓</span>
              <span>在线签约·省心快捷</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 右侧登录表单 -->
      <div class="login-right">
        <div class="login-card">
          <div class="card-header">
            <div class="logo" @click="$router.push('/home')">
              <span class="logo-text">Pas公寓</span>
            </div>
          </div>
          
          <div class="card-body">
            <h2 class="card-title">欢迎回来</h2>
            <p class="card-subtitle">登录后开始您的品质租房之旅</p>
            
            <el-form :model="form" class="login-form">
              <el-form-item>
                <el-input 
                  v-model="form.phone" 
                  placeholder="请输入手机号" 
                  size="large"
                  :prefix-icon="Phone"
                />
              </el-form-item>
              <el-form-item>
                <el-input 
                  v-model="form.password" 
                  type="password"
                  placeholder="请输入密码" 
                  size="large"
                  :prefix-icon="Lock"
                  show-password
                  @keyup.enter="handleLogin"
                />
              </el-form-item>
              
              <div class="form-options">
                <el-checkbox v-model="rememberPwd">记住我</el-checkbox>
                <span class="forgot-link">忘记密码？</span>
              </div>
              
              <el-button 
                type="primary" 
                @click="handleLogin" 
                :loading="loading" 
                size="large"
                class="login-btn"
              >
                立即登录
              </el-button>
            </el-form>
            
            <div class="card-footer">
              <span>还没有账号？</span>
              <span class="register-link">立即注册</span>
            </div>
          </div>
          
          <div class="card-footer-info">
            <span>登录即代表同意</span>
            <a href="#">《用户协议》</a>
            <span>和</span>
            <a href="#">《隐私政策》</a>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store'
import { sendSmsCode, login } from '../../api/user'
import { ElMessage } from 'element-plus'
import { Phone, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const form = reactive({
  phone: '',
  code: '',
  password: ''
})
const rememberPwd = ref(false)
const countDown = ref(0)
const loading = ref(false)

const sendCode = async () => {
  if (!form.phone || form.phone.length !== 11) {
    ElMessage.warning('请输入正确的手机号')
    return
  }
  try {
    await sendSmsCode(form.phone)
    ElMessage.success('验证码已发送')
    countDown.value = 60
    const timer = setInterval(() => {
      countDown.value--
      if (countDown.value <= 0) clearInterval(timer)
    }, 1000)
  } catch (e) {
    console.error(e)
  }
}

const handleLogin = async () => {
  if (!form.phone) {
    ElMessage.warning('请填写手机号')
    return
  }
  
  if (!form.password) {
    ElMessage.warning('请填写密码')
    return
  }
  
  loading.value = true
  try {
    const res = await login(form.phone, form.code, form.password)
    if (res && res.data && res.data.token) {
      // 通过 Pinia store 保存登录状态，同步更新 store 和 localStorage
      userStore.setToken(res.data.token, res.data.role)
      //登录成功后同步更新 userStore.userInfo
      userStore.userInfo = {
        nickname: res.data.nickname,
        userId: res.data.userId,
        role: res.data.role
      }
      localStorage.setItem('userId', res.data.userId)
      localStorage.setItem('nickname', res.data.nickname)
      ElMessage.success('登录成功')
      
      if (res.data.role === 'ADMIN') {
        router.replace('/admin/appointments')
      } else {
        router.replace('/home')
      }
    } else {
      ElMessage.error('登录失败：' + (res?.message || '未知错误'))
    }
  } catch (e) {
    console.error(e)
    ElMessage.error(e.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 2000;
  background: #0f0f0f;
  overflow: hidden;
}

/* 背景装饰 */
.login-bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.bg-shape {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.6;
}

.shape-1 {
  width: 600px;
  height: 600px;
  background: linear-gradient(135deg, #00b051 0%, #00a045 100%);
  top: -200px;
  right: -100px;
  animation: float1 20s ease-in-out infinite;
}

.shape-2 {
  width: 400px;
  height: 400px;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  bottom: -100px;
  left: -100px;
  animation: float2 15s ease-in-out infinite;
}

.shape-3 {
  width: 300px;
  height: 300px;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  top: 50%;
  left: 30%;
  transform: translate(-50%, -50%);
  animation: float3 18s ease-in-out infinite;
}

.bg-line {
  position: absolute;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.1), transparent);
  height: 1px;
}

.line-1 {
  width: 100%;
  top: 30%;
  animation: lineMove 8s linear infinite;
}

.line-2 {
  width: 100%;
  bottom: 30%;
  animation: lineMove 12s linear infinite reverse;
}

@keyframes float1 {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(-30px, 30px) scale(1.1); }
}

@keyframes float2 {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(30px, -20px) scale(1.05); }
}

@keyframes float3 {
  0%, 100% { transform: translate(-50%, -50%) scale(1); }
  50% { transform: translate(-40%, -60%) scale(1.2); }
}

@keyframes lineMove {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100%); }
}

/* 主容器 */
.login-container {
  position: relative;
  width: 100%;
  height: 100%;
  display: flex;
}

/* 左侧 */
.login-left {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
}

.left-content {
  max-width: 480px;
}

.brand-badge {
  display: inline-block;
  padding: 8px 16px;
  background: rgba(255,255,255,0.1);
  border: 1px solid rgba(255,255,255,0.2);
  border-radius: 20px;
  font-size: 14px;
  color: rgba(255,255,255,0.8);
  letter-spacing: 2px;
  margin-bottom: 40px;
}

.slogan {
  font-size: 56px;
  font-weight: 700;
  color: #fff;
  line-height: 1.2;
  margin-bottom: 20px;
}

.sub-slogan {
  font-size: 18px;
  color: rgba(255,255,255,0.6);
  margin-bottom: 50px;
}

.features {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  color: rgba(255,255,255,0.7);
  font-size: 16px;
}

.feature-icon {
  width: 24px;
  height: 24px;
  background: rgba(255,255,255,0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
}

/* 右侧 */
.login-right {
  width: 520px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: rgba(255,255,255,0.95);
  backdrop-filter: blur(20px);
}

.login-card {
  width: 380px;
}

.card-header {
  margin-bottom: 40px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
}

.logo-img {
  width: 32px;
  height: 32px;
}

.logo-text {
  font-size: 22px;
  font-weight: 700;
  background: linear-gradient(135deg, #00b051 0%, #00a045 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.card-body {
  margin-bottom: 24px;
}

.card-title {
  font-size: 28px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 8px;
}

.card-subtitle {
  font-size: 14px;
  color: #999;
  margin-bottom: 32px;
}

.login-form :deep(.el-input__wrapper) {
  border-radius: 8px;
  padding: 4px 12px;
  box-shadow: none;
  background: #f5f5f5;
}

.login-form :deep(.el-input__wrapper:hover) {
  box-shadow: none;
  background: #eee;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.2);
  background: #fff;
}

.login-form :deep(.el-input__inner) {
  height: 44px;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.form-options :deep(.el-checkbox__label) {
  color: #666;
}

.forgot-link {
  font-size: 14px;
  color: #667eea;
  cursor: pointer;
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 500;
  background: linear-gradient(135deg, #00b051 0%, #00a045 100%);
  border: none;
  border-radius: 8px;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

.card-footer {
  text-align: center;
  margin-top: 24px;
  font-size: 14px;
  color: #999;
}

.register-link {
  color: #667eea;
  cursor: pointer;
  margin-left: 4px;
}

.card-footer-info {
  text-align: center;
  margin-top: 20px;
  font-size: 12px;
  color: #bbb;
}

.card-footer-info a {
  color: #667eea;
  text-decoration: none;
}
</style>