<template>
  <div class="admin-appointment-page">
    <div class="page-header">
      <h2>预约管理</h2>
    </div>

    <div class="filter-bar">
      <el-select v-model="statusFilter" placeholder="筛选状态" clearable @change="fetchList">
        <el-option label="全部" :value="null" />
        <el-option label="待确认" :value="0" />
        <el-option label="已确认" :value="1" />
        <el-option label="已完成" :value="2" />
        <el-option label="已取消" :value="3" />
      </el-select>
    </div>

    <el-table :data="list" v-loading="loading" class="appointment-table">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column label="房源信息" min-width="180">
        <template #default="{ row }">
          {{ row.roomNumber || 'Room-' + row.roomId }}
        </template>
      </el-table-column>
      <el-table-column label="预约时间" width="160">
        <template #default="{ row }">
          {{ row.appointmentTime }}
        </template>
      </el-table-column>
      <el-table-column prop="contactName" label="联系人" width="100" />
      <el-table-column prop="contactPhone" label="联系电话" width="120" />
      <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" type="success" size="small" @click="handleConfirm(row.id)">
            确认
          </el-button>
          <el-button v-if="row.status === 1" type="warning" size="small" @click="handleComplete(row.id)">
            完成
          </el-button>
          <el-button v-if="row.status === 0" type="danger" size="small" @click="handleReject(row.id)">
            拒绝
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-if="total > pageSize"
      class="pagination"
      :current-page="page"
      :page-size="pageSize"
      :total="total"
      layout="prev, pager, next"
      @current-change="fetchList"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAppointments, confirmAppointment, completeAppointment, rejectAppointment } from '../../api/appointment'
import { ElMessage } from 'element-plus'

const list = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const statusFilter = ref(null)

const getStatusText = (status) => {
  const map = { 0: '待确认', 1: '已确认', 2: '已完成', 3: '已取消' }
  return map[status] || ''
}

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'success', 2: 'info', 3: 'danger' }
  return types[status] || ''
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getAppointments({
      page: page.value,
      pageSize: pageSize.value,
      status: statusFilter.value
    })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    ElMessage.error(e.message || '获取失败')
  } finally {
    loading.value = false
  }
}

const handleConfirm = async (id) => {
  try {
    await confirmAppointment(id)
    ElMessage.success('确认成功')
    fetchList()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

const handleComplete = async (id) => {
  try {
    await completeAppointment(id)
    ElMessage.success('已完成')
    fetchList()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

const handleReject = async (id) => {
  try {
    await rejectAppointment(id)
    ElMessage.success('已拒绝')
    fetchList()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.admin-appointment-page {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 20px;
}

.filter-bar {
  margin-bottom: 20px;
}

.appointment-table {
  width: 100%;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>