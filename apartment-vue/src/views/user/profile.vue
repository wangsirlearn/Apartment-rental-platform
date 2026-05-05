<template>
  <div class="profile-page">
    <div class="page-header">
      <h2>个人中心</h2>
    </div>

    <div class="profile-container">
      <div class="profile-sidebar">
        <div class="user-info">
          <div class="avatar">
            <img v-if="userInfo.avatar" :src="userInfo.avatar" alt="">
            <span v-else class="avatar-placeholder">{{ userInfo.nickname?.charAt(0) || '我' }}</span>
          </div>
          <h3>{{ userInfo.nickname || '用户' }}</h3>
          <p>{{ userInfo.phone || '' }}</p>
        </div>
        
        <div class="menu-list">
          <div 
            class="menu-item" 
            :class="{ active: activeMenu === 'info' }"
            @click="activeMenu = 'info'"
          >
            <span class="icon">👤</span> 个人信息
          </div>
          <div 
            class="menu-item" 
            :class="{ active: activeMenu === 'favorites' }"
            @click="$router.push('/favorites')"
          >
            <span class="icon">❤️</span> 我的收藏
          </div>
          <div 
            class="menu-item" 
            :class="{ active: activeMenu === 'history' }"
            @click="$router.push('/history')"
          >
            <span class="icon">📜</span> 浏览历史
          </div>
          <div 
            class="menu-item" 
            :class="{ active: activeMenu === 'appointments' }"
            @click="$router.push('/appointments')"
          >
            <span class="icon">📅</span> 我的预约
          </div>
          <div 
            class="menu-item" 
            :class="{ active: activeMenu === 'contracts' }"
            @click="$router.push('/contracts')"
          >
            <span class="icon">📄</span> 我的合同
          </div>
        </div>
      </div>

      <div class="profile-main">
        <div v-if="activeMenu === 'info'" class="info-panel">
          <el-form :model="userInfo" :rules="rules" ref="formRef" label-width="100px">
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="userInfo.nickname" placeholder="请输入昵称" />
            </el-form-item>
            
            <el-form-item label="头像">
              <el-upload
                class="avatar-uploader"
                action="/api/upload"
                :show-file-list="false"
                :on-success="handleAvatarSuccess"
              >
                <img v-if="userInfo.avatar" :src="userInfo.avatar" class="avatar">
                <i v-else class="el-icon-plus avatar-uploader-icon"></i>
              </el-upload>
            </el-form-item>
            
            <el-form-item label="性别">
              <el-radio-group v-model="userInfo.gender">
                <el-radio :label="0">未知</el-radio>
                <el-radio :label="1">男</el-radio>
                <el-radio :label="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="handleSave" :loading="saving">保存修改</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getUserInfo, updateUserInfo } from '../../api/user'
import { ElMessage } from 'element-plus'

const formRef = ref(null)
const saving = ref(false)
const activeMenu = ref('info')

const userInfo = reactive({
  id: null,
  nickname: '',
  phone: '',
  avatar: '',
  gender: 0
})

const rules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 2, max: 20, message: '昵称长度为2-20个字符', trigger: 'blur' }
  ]
}

const fetchUserInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res.data) {
      Object.assign(userInfo, res.data)
    }
  } catch (e) {
    console.error(e)
  }
}

const handleAvatarSuccess = (res, file) => {
  userInfo.avatar = URL.createObjectURL(file.raw)
}

const handleSave = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    await updateUserInfo(userInfo)
    ElMessage.success('保存成功')
  } catch (e) {
    ElMessage.error(e.message || '保存失败')
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  fetchUserInfo()
})
</script>

<style scoped>
.profile-page {
  width: 1200px;
  margin: 0 auto;
  padding: 20px;
  min-height: 600px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 20px;
  font-weight: 500;
}

.profile-container {
  display: flex;
  gap: 24px;
}

.profile-sidebar {
  width: 240px;
  background: #fff;
  border-radius: 12px;
  padding: 24px;
}

.user-info {
  text-align: center;
  padding-bottom: 24px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 24px;
}

.avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  overflow: hidden;
  margin: 0 auto 16px;
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #00b051, #00a045);
  color: #fff;
  font-size: 32px;
}

.user-info h3 {
  font-size: 18px;
  margin-bottom: 8px;
}

.user-info p {
  font-size: 14px;
  color: #999;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  margin-bottom: 8px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.menu-item:hover {
  background: #f5f5f5;
}

.menu-item.active {
  background: #00b051;
  color: #fff;
}

.menu-item .icon {
  font-size: 18px;
}

.profile-main {
  flex: 1;
  background: #fff;
  border-radius: 12px;
  padding: 24px;
}

.info-panel {
  max-width: 500px;
}

.avatar-uploader {
  display: inline-block;
}

.avatar-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}

.avatar-uploader .el-upload:hover {
  border-color: #409eff;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  line-height: 100px;
  text-align: center;
}

.avatar {
  width: 100px;
  height: 100px;
  display: block;
}
</style>