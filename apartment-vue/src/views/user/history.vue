<template>
  <div class="history-page">
    <div class="page-header">
      <h2>浏览历史</h2>
      <el-button type="danger" plain @click="handleClear" :loading="clearing">清空</el-button>
    </div>

    <div class="history-list" v-loading="loading">
      <div class="history-card" v-for="room in list" :key="room.id">
        <div class="history-img" @click="goDetail(room.id)">
          <img :src="room.detailImages || `https://picsum.photos/300/200?random=${room.id}`" alt="">
        </div>
        <div class="history-content">
          <h3 @click="goDetail(room.id)">{{ room.apartmentName }} - {{ room.roomNumber }}</h3>
          <p>{{ room.roomType }} | {{ room.orientation }} | {{ room.area }}㎡</p>
          <div class="history-footer">
            <div class="price">
              <span class="num">¥{{ room.rent }}</span>
              <span>/月</span>
            </div>
            <el-button type="text" @click="handleRemove(room.id)">删除</el-button>
          </div>
        </div>
      </div>

      <el-empty v-if="!loading && list.length === 0" description="暂无浏览记录">
        <el-button type="primary" @click="$router.push('/rooms')">去选房</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyHistory, clearHistory, removeHistory } from '../../api/history'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const list = ref([])
const loading = ref(false)
const clearing = ref(false)

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getMyHistory({ page: 1, pageSize: 20 })
    let records = res.data || []

    if (!Array.isArray(records) && records.records) {
      records = records.records
    }
    
    list.value = records
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleClear = async () => {
  try {
    await ElMessageBox.confirm('确定清空所有浏览记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    clearing.value = true
    await clearHistory()
    ElMessage.success('已清空')
    list.value = []
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '操作失败')
    }
  } finally {
    clearing.value = false
  }
}

const handleRemove = async (roomId) => {
  try {
    await removeHistory(roomId)
    ElMessage.success('已删除')
    list.value = list.value.filter(item => item.id !== roomId)
  } catch (e) {
    ElMessage.error(e.message || '删除失败')
  }
}

const goDetail = (id) => {
  router.push(`/room/${id}`)
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.history-page {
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

.history-list {
  min-height: 300px;
}

.history-card {
  display: inline-block;
  width: 280px;
  margin-right: 20px;
  margin-bottom: 20px;
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}

.history-img {
  height: 180px;
  cursor: pointer;
}

.history-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.history-content {
  padding: 16px;
}

.history-content h3 {
  font-size: 15px;
  margin-bottom: 8px;
  cursor: pointer;
}

.history-content h3:hover {
  color: #00b051;
}

.history-content p {
  font-size: 13px;
  color: #999;
  margin-bottom: 12px;
}

.history-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price {
  display: flex;
  align-items: baseline;
}

.price .num {
  font-size: 20px;
  color: #ff6600;
  font-weight: 600;
}

.price span:last-child {
  font-size: 14px;
  color: #999;
}
</style>