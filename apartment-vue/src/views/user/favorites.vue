<template>
  <div class="favorites-page">
    <div class="page-header">
      <h2>我的收藏</h2>
      <el-button type="primary" @click="$router.push('/rooms')">去选房</el-button>
    </div>

    <div class="favorites-list" v-loading="loading">
      <div class="favorite-card" v-for="room in list" :key="room.id">
        <div class="favorite-img" @click="goDetail(room.id)">
          <img :src="room.detailImages || `https://picsum.photos/300/200?random=${room.id}`" alt="">
          <span class="room-tag" :class="'status-' + room.roomStatus">
            {{ room.roomStatus === 0 ? '待出租' : room.roomStatus === 1 ? '已出租' : '已预订' }}
          </span>
        </div>
        <div class="favorite-content">
          <h3 @click="goDetail(room.id)">{{ room.apartmentName }} - {{ room.roomNumber }}</h3>
          <p>{{ room.roomType }} | {{ room.orientation }} | {{ room.area }}㎡</p>
          <div class="favorite-footer">
            <div class="price">
              <span class="num">¥{{ room.rent }}</span>
              <span>/月</span>
            </div>
            <el-button type="danger" size="small" @click="handleRemove(room.id)">取消收藏</el-button>
          </div>
        </div>
      </div>

      <el-empty v-if="!loading && list.length === 0" description="暂无收藏房源">
        <el-button type="primary" @click="$router.push('/rooms')">去选房</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyFavorites, removeFavorite } from '../../api/favorite'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const list = ref([])
const loading = ref(false)

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getMyFavorites()
    list.value = res.data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleRemove = async (roomId) => {
  try {
    await ElMessageBox.confirm('确定取消收藏该房源吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await removeFavorite(roomId)
    ElMessage.success('已取消收藏')
    fetchList()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '操作失败')
    }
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
.favorites-page {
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

.favorites-list {
  min-height: 300px;
}

.favorite-card {
  display: inline-block;
  width: 280px;
  margin-right: 20px;
  margin-bottom: 20px;
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}

.favorite-img {
  position: relative;
  height: 180px;
  cursor: pointer;
}

.favorite-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.room-tag {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 4px 12px;
  font-size: 12px;
  color: #fff;
  background: #00b051;
  border-radius: 4px;
}

.room-tag.status-1 {
  background: #999;
}

.room-tag.status-2 {
  background: #ff6600;
}

.favorite-content {
  padding: 16px;
}

.favorite-content h3 {
  font-size: 15px;
  margin-bottom: 8px;
  cursor: pointer;
}

.favorite-content h3:hover {
  color: #00b051;
}

.favorite-content p {
  font-size: 13px;
  color: #999;
  margin-bottom: 12px;
}

.favorite-footer {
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