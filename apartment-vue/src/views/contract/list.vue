<template>
  <div class="contract-page">
    <div class="page-header">
      <h2>我的合同</h2>
      <p class="subtitle">查看和管理您的租赁合同</p>
    </div>

    <div class="contract-container" v-loading="loading">
      <el-empty v-if="!loading && list.length === 0" description="暂无合同记录">
        <el-button type="primary" @click="$router.push('/rooms')">去租房</el-button>
      </el-empty>

      <div v-else class="contract-grid">
        <div class="contract-card" v-for="item in list" :key="item.id">
          <div class="card-header">
            <div class="contract-no">
              <span class="label">合同编号</span>
              <span class="value">{{ item.contractNo }}</span>
            </div>
            <el-tag :type="getStatusType(item.status)" size="large">{{ getStatusText(item.status) }}</el-tag>
          </div>

          <div class="card-body">
            <div class="info-row">
              <div class="info-item">
                <span class="info-label">房源信息</span>
                <span class="info-value">{{ item.apartmentName }} - {{ item.roomNumber }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">建筑面积</span>
                <span class="info-value">{{ item.area }}㎡</span>
              </div>
            </div>
            <div class="info-row">
              <div class="info-item">
                <span class="info-label">租金</span>
                <span class="info-value highlight">¥{{ item.monthlyRent }}/月</span>
              </div>
              <div class="info-item">
                <span class="info-label">租期</span>
                <span class="info-value">{{ item.startDate }} 至 {{ item.endDate }}</span>
              </div>
            </div>
            <div class="info-row">
              <div class="info-item">
                <span class="info-label">签约时间</span>
                <span class="info-value">{{ item.createTime }}</span>
              </div>
            </div>
          </div>

          <div class="card-footer">
            <el-button type="primary" plain size="small">查看详情</el-button>
            <el-button v-if="item.status === 1" type="success" plain size="small">续租</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyContracts } from '../../api/contract'

const list = ref([])
const loading = ref(false)

const getStatusText = (status) => {
  const map = { 0: '待审核', 1: '生效中', 2: '已到期', 3: '已解约' }
  return map[status] || ''
}

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'success', 2: 'info', 3: 'danger' }
  return types[status] || ''
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getMyContracts()
    list.value = res.data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.contract-page {
  width: 100%;
  min-height: 600px;
  background: #f5f5f5;
  padding-bottom: 40px;
}

.page-header {
  width: 1200px;
  margin: 0 auto;
  padding: 30px 20px 20px;
}

.page-header h2 {
  font-size: 24px;
  color: #333;
  margin-bottom: 8px;
}

.subtitle {
  font-size: 14px;
  color: #999;
}

.contract-container {
  width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.contract-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24px;
}

.contract-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  overflow: hidden;
  transition: all 0.3s;
}

.contract-card:hover {
  box-shadow: 0 8px 24px rgba(0,0,0,0.12);
  transform: translateY(-2px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
  background: linear-gradient(135deg, #00b051 0%, #00a045 100%);
}

.contract-no .label {
  display: block;
  font-size: 12px;
  color: rgba(255,255,255,0.8);
  margin-bottom: 4px;
}

.contract-no .value {
  font-size: 16px;
  color: #fff;
  font-weight: 500;
  font-family: 'Monaco', 'Consolas', monospace;
}

.card-header :deep(.el-tag) {
  font-size: 14px;
  padding: 8px 16px;
}

.card-body {
  padding: 24px;
}

.info-row {
  display: flex;
  gap: 40px;
  margin-bottom: 16px;
}

.info-row:last-child {
  margin-bottom: 0;
}

.info-item {
  flex: 1;
}

.info-label {
  display: block;
  font-size: 12px;
  color: #999;
  margin-bottom: 6px;
}

.info-value {
  font-size: 14px;
  color: #333;
}

.info-value.highlight {
  font-size: 18px;
  color: #ff6600;
  font-weight: 600;
}

.card-footer {
  display: flex;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid #f0f0f0;
  background: #fafafa;
}

.card-footer .el-button {
  flex: 1;
}

:deep(.el-empty) {
  padding: 60px 0;
}
</style>