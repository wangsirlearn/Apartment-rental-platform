<template>
  <div class="admin-contract-page">
    <div class="page-header">
      <h2>合同管理</h2>
    </div>

    <div class="filter-bar">
      <el-select v-model="statusFilter" placeholder="筛选状态" clearable @change="fetchList">
        <el-option label="全部" :value="null" />
        <el-option label="待审核" :value="0" />
        <el-option label="生效中" :value="1" />
        <el-option label="已到期" :value="2" />
        <el-option label="已解约" :value="3" />
      </el-select>
    </div>

    <el-table :data="list" :loading="loading" class="contract-table">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="contractNo" label="合同编号" width="160" />
      <el-table-column label="房源信息" min-width="150">
        <template #default="{ row }">
          Room-{{ row.roomId }}
        </template>
      </el-table-column>
      <el-table-column label="租期" width="200">
        <template #default="{ row }">
          {{ row.startDate }} ~ {{ row.endDate }}
        </template>
      </el-table-column>
      <el-table-column prop="monthlyRent" label="月租金" width="100" />
      <el-table-column prop="paymentType" label="支付方式" width="100" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" type="success" size="small" @click="handleConfirm(row.id)">
            审核通过
          </el-button>
          <el-button v-if="row.status === 1" type="danger" size="small" @click="handleTerminate(row.id)">
            解约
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
import { getContracts, confirmContract, terminateContract } from '../../api/contract'
import { ElMessage } from 'element-plus'

const list = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const statusFilter = ref(null)

const getStatusText = (status) => {
  const map = { 0: '待审核', 1: '生效中', 2: '已到期', 3: '已解约' }
  return map[status] || ''
}

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'success', 2: 'info', 3: 'danger' }
  return types[status] || ''
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getContracts({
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
    await confirmContract(id)
    ElMessage.success('审核通过')
    fetchList()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

const handleTerminate = async (id) => {
  try {
    await terminateContract(id)
    ElMessage.success('已解约')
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
.admin-contract-page {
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

.contract-table {
  width: 100%;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>