<template>
  <div class="appointment-page">
    <div class="page-header">
      <h2>我的预约</h2>
      <el-button type="primary" @click="$router.push('/rooms')">预约看房</el-button>
    </div>
    
    <el-tabs v-model="activeTab" class="appointment-tabs" @tab-change="handleTabChange">
      <el-tab-pane label="全部" name="all" />
      <el-tab-pane label="待确认" name="0" />
      <el-tab-pane label="已确认" name="1" />
      <el-tab-pane label="已完成" name="2" />
      <el-tab-pane label="已取消" name="3" />
    </el-tabs>
    
    <div class="appointment-list" v-loading="loading">
      <div class="appointment-card" v-for="item in list" :key="item.id">
        <div class="appointment-img">
          <img :src="'https://picsum.photos/200/150?random=' + item.roomId" alt="">
        </div>
        <div class="appointment-content">
          <h3>{{ item.roomNumber }}</h3>
          <p class="appointment-time">预约时间：{{ item.appointmentTime }}</p>
          <p class="appointment-contact">联系人：{{ item.contactName }} {{ item.contactPhone }}</p>
          <p class="appointment-remark" v-if="item.remark">备注：{{ item.remark }}</p>
        </div>
        <div class="appointment-status">
          <span :class="'status-' + item.status">
            {{ statusMap[item.status] }}
          </span>
        </div>
      </div>
      
      <el-empty v-if="!loading && list.length === 0" description="暂无预约记录" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyAppointments } from '../../api/appointment'

const activeTab = ref('all')
const list = ref([])
const loading = ref(false)
const allData = ref([])

const statusMap = {
  0: '待确认',
  1: '已确认',
  2: '已完成',
  3: '已取消'
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getMyAppointments()
    let records = res.data || []
    if (!Array.isArray(records)) {
      records = res.data?.records || []
    }
    allData.value = records
    filterData()
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const filterData = () => {
  if (activeTab.value === 'all') {
    list.value = allData.value
  } else {
    list.value = allData.value.filter(item => item.status === parseInt(activeTab.value))
  }
}

const handleTabChange = () => {
  filterData()
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.appointment-page {
  width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 20px;
  font-weight: 500;
}

.appointment-tabs {
  margin-bottom: 20px;
}

.appointment-tabs :deep(.el-tabs__item.is-active) {
  color: #00b051;
}

.appointment-tabs :deep(.el-tabs__active-bar) {
  background: #00b051;
}

.appointment-list {
  min-height: 300px;
}

.appointment-card {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
}

.appointment-img {
  width: 120px;
  height: 90px;
  border-radius: 4px;
  overflow: hidden;
}

.appointment-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.appointment-content {
  flex: 1;
}

.appointment-content h3 {
  font-size: 16px;
  margin-bottom: 8px;
}

.appointment-content p {
  font-size: 14px;
  color: #666;
  margin-bottom: 4px;
}

.appointment-status {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 12px;
}

.status-0 { color: #ff6600; }
.status-1 { color: #00b051; }
.status-2 { color: #999; }
.status-3 { color: #999; }
</style>