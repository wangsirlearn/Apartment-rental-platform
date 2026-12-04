<template>
  <div class="room-detail-page" v-loading="loading">
    <div class="detail-container" v-if="detail">
      <el-page-header :title="'返回'" :content="'房源详情'" @back="$router.back()" class="page-header" />

      <div class="detail-main">
        <div class="detail-left">
          <div class="gallery-box">
            <div class="main-image">
              <img :src="currentImage" alt="">
              <div class="image-nav" v-if="images.length > 1">
                <button class="nav-btn prev" @click="prevImage">❮</button>
                <button class="nav-btn next" @click="nextImage">❯</button>
              </div>
            </div>
            <div class="thumbnails" v-if="images.length > 1">
              <div 
                v-for="(img, index) in images" 
                :key="index"
                class="thumb-item"
                :class="{ active: currentImageIndex === index }"
                @click="currentImageIndex = index"
              >
                <img :src="img" alt="">
              </div>
            </div>
            <div class="room-tags">
              <span class="tag status-tag" :class="getStatusClass(detail.roomStatus)">
                <el-icon><Check v-if="detail.roomStatus === 0" /></el-icon>
                {{ getStatusText(detail.roomStatus) }}
              </span>
              <el-button class="collect-btn" :class="{ collected: isCollected }" @click="handleCollect">
                <el-icon><Collection v-if="isCollected" /><Star v-else /></el-icon>
                {{ isCollected ? '已收藏' : '收藏' }}
              </el-button>
            </div>
          </div>

          <div class="info-grid">
            <div class="info-item">
              <div class="info-icon">
                <el-icon><Location /></el-icon>
              </div>
              <div class="info-content">
                <div class="info-label">房源位置</div>
                <div class="info-value">{{ detail.apartmentName }}</div>
              </div>
            </div>
            <div class="info-item">
              <div class="info-icon">
                <el-icon><House /></el-icon>
              </div>
              <div class="info-content">
                <div class="info-label">房号</div>
                <div class="info-value">{{ detail.roomNumber }}</div>
              </div>
            </div>
            <div class="info-item">
              <div class="info-icon">
                <el-icon><Coordinate /></el-icon>
              </div>
              <div class="info-content">
                <div class="info-label">面积</div>
                <div class="info-value">{{ detail.area }}㎡</div>
              </div>
            </div>
            <div class="info-item">
              <div class="info-icon">
                <el-icon><Compass /></el-icon>
              </div>
              <div class="info-content">
                <div class="info-label">朝向</div>
                <div class="info-value">{{ detail.orientation }}</div>
              </div>
            </div>
          </div>

          <div class="section-card">
            <div class="section-header">
              <h3><el-icon><Document /></el-icon>房屋描述</h3>
            </div>
            <div class="section-body">
              {{ detail.description || '暂无详细描述，期待您的入住体验。' }}
            </div>
          </div>

          <div class="section-card" v-if="detail.facilities && detail.facilities.length">
            <div class="section-header">
              <h3><el-icon><ChatLineSquare /></el-icon>房屋配套</h3>
            </div>
            <div class="facility-grid">
              <div class="facility-tag" v-for="(item, index) in detail.facilities" :key="index">
                <el-icon><Check /></el-icon>
                {{ item }}
              </div>
            </div>
          </div>
        </div>

        <div class="detail-right">
          <div class="price-panel">
            <div class="price-header">
              <span class="price-label">月租金</span>
              <div class="price-num">
                <span class="currency">¥</span>
                <span class="num">{{ detail.rent }}</span>
                <span class="unit">/月</span>
              </div>
            </div>
            <div class="price-details">
              <div class="detail-row">
                <span>押金</span>
                <span>¥{{ detail.deposit }}</span>
              </div>
              <div class="detail-row">
                <span>支付方式</span>
                <span>{{ detail.paymentType }}</span>
              </div>
            </div>
          </div>

          <div class="info-panel">
            <div class="panel-title">基本信息</div>
            <div class="info-list">
              <div class="list-item">
                <span class="label">户型</span>
                <span class="value">{{ detail.roomType }}</span>
              </div>
              <div class="list-item">
                <span class="label">楼层</span>
                <span class="value">第{{ detail.floor }}层</span>
              </div>
              <div class="list-item">
                <span class="label">装修</span>
                <span class="value highlight">精装修</span>
              </div>
              <div class="list-item">
                <span class="label">电梯</span>
                <span class="value highlight">有</span>
              </div>
            </div>
          </div>

          <div class="action-panel">
            <el-button type="warning" size="large" class="action-btn primary" @click="handleAppointment">
              <el-icon><Calendar /></el-icon>
              预约看房
            </el-button>
            <el-button type="primary" size="large" class="action-btn" @click="handleSign">
              <el-icon><Edit /></el-icon>
              立即签约
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <el-empty v-if="!loading && !detail" description="房源不存在或已下架">
      <el-button type="primary" @click="$router.push('/rooms')">返回房源列表</el-button>
    </el-empty>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getRoomDetail } from '../../api/room'
import { addHistory } from '../../api/history'
import { addFavorite, removeFavorite, checkFavorite } from '../../api/favorite'
import { ElMessage } from 'element-plus'
import { Location, House, Coordinate, Compass, Document, ChatLineSquare, Check, Calendar, Edit, Star, Collection } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const detail = ref(null)
const loading = ref(false)
const currentImageIndex = ref(0)
const isCollected = ref(false)

const images = computed(() => {
  if (!detail.value?.detailImages) return []
  return detail.value.detailImages.split(',').filter(Boolean)
})

const currentImage = computed(() => {
  if (images.value.length > 0) return images.value[currentImageIndex.value]
  return `https://picsum.photos/800/600?random=${detail.value?.id}`
})

const getStatusText = (status) => {
  const map = { 0: '待出租', 1: '已出租', 2: '已预订' }
  return map[status] || ''
}

const getStatusClass = (status) => {
  const classes = { 0: 'available', 1: 'rented', 2: 'reserved' }
  return classes[status] || ''
}

const prevImage = () => {
  currentImageIndex.value = currentImageIndex.value > 0 ? currentImageIndex.value - 1 : images.value.length - 1
}

const nextImage = () => {
  currentImageIndex.value = currentImageIndex.value < images.value.length - 1 ? currentImageIndex.value + 1 : 0
}

const fetchDetail = async () => {
  loading.value = true
  try {
    const res = await getRoomDetail(route.params.id)
    detail.value = res.data
    
    if (detail.value?.id) {
      addHistory(detail.value.id).catch(() => {})
      checkCollected()
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const checkCollected = async () => {
  try {
    const res = await checkFavorite(detail.value.id)
    isCollected.value = res.data || false
  } catch (e) {
    isCollected.value = false
  }
}

const handleCollect = async () => {
  try {
    if (isCollected.value) {
      await removeFavorite(detail.value.id)
      isCollected.value = false
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite(detail.value.id)
      isCollected.value = true
      ElMessage.success('收藏成功')
    }
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

const handleAppointment = () => {
  router.push({ path: '/appointment/create', query: { roomId: detail.value.id } })
}

const handleSign = () => {
  router.push({ path: '/contract/create', query: { roomId: detail.value.id } })
}

onMounted(() => {
  fetchDetail()
})
</script>

<style scoped>
.room-detail-page {
  width: 100%;
  min-height: 100vh;
  background: linear-gradient(180deg, #f5f7fa 0%, #fff 100%);
  padding-bottom: 60px;
}

.detail-container {
  width: 1200px;
  margin: 0 auto;
  padding: 24px;
}

.page-header {
  margin-bottom: 24px;
  background: #fff;
  padding: 16px 24px;
  border-radius: 12px;
}

.detail-main {
  display: flex;
  gap: 24px;
}

.detail-left {
  flex: 1;
}

.gallery-box {
  position: relative;
  margin-bottom: 20px;
}

.main-image {
  position: relative;
  width: 100%;
  height: 440px;
  border-radius: 16px;
  overflow: hidden;
  background: #fff;
  box-shadow: 0 8px 32px rgba(0,0,0,0.1);
}

.main-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-nav {
  position: absolute;
  top: 50%;
  left: 0;
  right: 0;
  transform: translateY(-50%);
  display: flex;
  justify-content: space-between;
  padding: 0 12px;
  opacity: 0;
  transition: opacity 0.3s;
}

.main-image:hover .image-nav {
  opacity: 1;
}

.nav-btn {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  border: none;
  background: rgba(255,255,255,0.9);
  color: #333;
  font-size: 18px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.nav-btn:hover {
  background: #fff;
  transform: scale(1.1);
}

.thumbnails {
  display: flex;
  gap: 12px;
  margin-top: 12px;
}

.thumb-item {
  width: 80px;
  height: 60px;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  opacity: 0.6;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.thumb-item.active {
  opacity: 1;
  border-color: #00b051;
}

.thumb-item:hover {
  opacity: 1;
}

.thumb-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.room-tags {
  position: absolute;
  top: 20px;
  left: 20px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.status-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  border-radius: 25px;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  box-shadow: 0 4px 16px rgba(0,0,0,0.2);
}

.status-tag.available {
  background: linear-gradient(135deg, #00b051, #00c566);
}

.status-tag.rented {
  background: linear-gradient(135deg, #909399, #72747b);
}

.status-tag.reserved {
  background: linear-gradient(135deg, #ff6b6b, #ee5a5a);
}

.collect-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 18px;
  border-radius: 25px;
  font-size: 14px;
  font-weight: 600;
  background: rgba(255,255,255,0.95);
  border: none;
  color: #666;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.collect-btn:hover {
  background: #fff;
  transform: scale(1.05);
}

.collect-btn.collected {
  background: linear-gradient(135deg, #ff9500, #ff6a00);
  color: #fff;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.info-item {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 14px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.06);
  transition: all 0.3s;
}

.info-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.1);
}

.info-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  color: #00b051;
}

.info-content {
  flex: 1;
}

.info-label {
  font-size: 13px;
  color: #999;
  margin-bottom: 4px;
}

.info-value {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.section-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(0,0,0,0.06);
  margin-bottom: 24px;
}

.section-header {
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
}

.section-header h3 {
  font-size: 17px;
  font-weight: 600;
  color: #333;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-body {
  padding: 24px;
  font-size: 15px;
  color: #666;
  line-height: 2;
}

.facility-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  padding: 24px;
}

.facility-tag {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  background: #f5f7fa;
  border-radius: 8px;
  font-size: 14px;
  color: #666;
}

.facility-tag .el-icon {
  color: #00b051;
}

.detail-right {
  width: 380px;
}

.price-panel {
  background: linear-gradient(135deg, #00b051 0%, #00a045 100%);
  border-radius: 16px;
  padding: 28px;
  color: #fff;
  margin-bottom: 20px;
  box-shadow: 0 8px 32px rgba(0,176,81,0.3);
}

.price-header {
  margin-bottom: 20px;
}

.price-label {
  font-size: 14px;
  opacity: 0.85;
  display: block;
  margin-bottom: 8px;
}

.price-num {
  display: flex;
  align-items: baseline;
}

.currency {
  font-size: 22px;
  font-weight: 500;
}

.num {
  font-size: 48px;
  font-weight: 700;
  margin: 0 6px;
  letter-spacing: -1px;
}

.unit {
  font-size: 16px;
  opacity: 0.85;
}

.price-details {
  background: rgba(255,255,255,0.15);
  border-radius: 10px;
  padding: 16px;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  font-size: 14px;
}

.detail-row:first-child {
  border-bottom: 1px solid rgba(255,255,255,0.2);
  margin-bottom: 8px;
  padding-bottom: 12px;
}

.info-panel {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 20px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.06);
}

.panel-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.info-list .list-item {
  display: flex;
  justify-content: space-between;
  padding: 14px 0;
  border-bottom: 1px solid #f5f5f5;
}

.info-list .list-item:last-child {
  border-bottom: none;
}

.info-list .label {
  color: #999;
  font-size: 14px;
}

.info-list .value {
  color: #333;
  font-size: 14px;
  font-weight: 500;
}

.info-list .value.highlight {
  color: #00b051;
}

.action-panel {
  display: flex;
  flex-direction: column;
  align-items: stretch;
  gap: 12px;
}

/* 修正 Element Plus 相邻按钮默认 margin-left 在纵向排列下导致第二个按钮右偏、未对齐 */
.action-panel :deep(.el-button + .el-button) {
  margin-left: 0;
}

.action-btn {
  width: 100%;
  height: 54px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
}

.action-btn.primary {
  background: linear-gradient(135deg, #ff9500, #ff6a00);
  border: none;
}

.action-btn.primary:hover {
  background: linear-gradient(135deg, #ffa500, #ff7500);
}

:deep(.el-page-header__content) {
  font-size: 20px;
  font-weight: 600;
  color: #333;
}
</style>