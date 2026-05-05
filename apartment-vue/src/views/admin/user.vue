<template>
  <div class="admin-user-page">
    <div class="page-header">
      <div class="header-left">
        <h2>用户管理</h2>
        </div>
      <div class="header-right">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索手机号/昵称"
          clearable
          @input="debounceSearch"
          class="search-input"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>
    </div>

    <div class="stats-cards">
      <div class="stat-card">
        <div class="stat-icon total">
          <el-icon><User /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.total }}</div>
          <div class="stat-label">总用户数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon active">
          <el-icon><CircleCheck /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.active }}</div>
          <div class="stat-label">活跃用户</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon admin">
          <el-icon><Star /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.admins }}</div>
          <div class="stat-label">管理员</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon disabled">
          <el-icon><CircleClose /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.disabled }}</div>
          <div class="stat-label">已禁用</div>
        </div>
      </div>
    </div>

    <el-table :data="list" v-loading="loading" class="user-table" stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="用户信息" min-width="180">
        <template #default="{ row }">
          <div class="user-info">
            <el-avatar :size="40" :src="row.avatar">
              {{ row.nickname?.charAt(0) || '用户' }}
            </el-avatar>
            <div class="user-detail">
              <div class="nickname">{{ row.nickname || '未设置昵称' }}</div>
              <div class="phone">{{ row.phone }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="角色" width="100">
        <template #default="{ row }">
          <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'" effect="light" round>
            <el-icon><Star v-if="row.role === 'ADMIN'" /></el-icon>
            {{ row.role === 'ADMIN' ? '管理员' : '用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" effect="light" round>
            {{ row.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="lastLoginTime" label="最后登录" width="180">
        <template #default="{ row }">
          <span class="time-text">{{ row.lastLoginTime || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button 
            v-if="row.role !== 'ADMIN'" 
            :type="row.status === 1 ? 'danger' : 'success'" 
            size="small"
            link
            @click="toggleStatus(row)"
          >
            <el-icon><Switch v-if="row.status === 1" /><CirclePlus v-else /></el-icon>
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 15, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchList"
        @current-change="fetchList"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getUsers, updateUserStatus } from '../../api/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, User, CircleCheck, CircleClose, Star, Switch } from '@element-plus/icons-vue'

const list = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(15)
const total = ref(0)
const searchKeyword = ref('')

const stats = reactive({
  total: 0,
  active: 0,
  admins: 0,
  disabled: 0
})

let searchTimer = null
const debounceSearch = () => {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    page.value = 1
    fetchList()
  }, 300)
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getUsers({
      page: page.value,
      pageSize: pageSize.value,
      keyword: searchKeyword.value
    })
    const records = res.data?.records || []
    list.value = records
    total.value = res.data?.total || 0
    
    stats.total = records.length
    stats.active = records.filter(r => r.status === 1).length
    stats.admins = records.filter(r => r.role === 'ADMIN').length
    stats.disabled = records.filter(r => r.status === 0).length
  } catch (e) {
    ElMessage.error(e.message || '获取失败')
  } finally {
    loading.value = false
  }
}

const toggleStatus = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  const action = newStatus === 1 ? '启用' : '禁用'
  
  try {
    await ElMessageBox.confirm(`确定要${action}该用户吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await updateUserStatus(row.id, newStatus)
    ElMessage.success(`已${action}`)
    row.status = newStatus
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '操作失败')
    }
  }
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.admin-user-page {
  padding: 24px;
  background: #f5f7fa;
  min-height: calc(100vh - 120px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.search-input {
  width: 280px;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.stat-icon.total {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.stat-icon.active {
  background: linear-gradient(135deg, #00b051 0%, #00a045 100%);
  color: #fff;
}

.stat-icon.admin {
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a5a 100%);
  color: #fff;
}

.stat-icon.disabled {
  background: linear-gradient(135deg, #909399 0%, #707070 100%);
  color: #fff;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.user-table {
  border-radius: 12px;
  overflow: hidden;
}

.user-table :deep(.el-table__row) {
  height: 72px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-detail .nickname {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.user-detail .phone {
  font-size: 12px;
  color: #909399;
}

.time-text {
  font-size: 13px;
  color: #909399;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.pagination-wrapper :deep(.el-pagination) {
  background: #fff;
  padding: 16px 20px;
  border-radius: 8px;
}
</style>