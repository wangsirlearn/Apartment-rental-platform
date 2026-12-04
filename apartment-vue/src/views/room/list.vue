<!---
 * 房源列表页面
 * 功能：
 * - 房源列表展示（支持区域、户型、租金、支付方式筛选）
 * - 价格/面积排序
 * - 分页加载
 * - 点击进入房源详情
 * 
 
--->
<template>
  <div class="room-list-page">
    <!-- 筛选区域 -->
    <section class="filter-section">
      <div class="filter-container">
        <div class="filter-item">
          <span class="filter-label">区域</span>
          <el-select v-model="filters.areaId" placeholder="不限" clearable>
            <el-option label="不限" value="" />
            <el-option label="朝阳区" value="1" />
            <el-option label="海淀区" value="2" />
            <el-option label="东城区" value="3" />
            <el-option label="西城区" value="4" />
            <el-option label="丰台区" value="5" />
          </el-select>
        </div>
        <div class="filter-item">
          <span class="filter-label">户型</span>
          <el-select v-model="filters.roomType" placeholder="不限" clearable>
            <el-option label="不限" value="" />
            <el-option label="1室" value="1室" />
            <el-option label="2室" value="2室" />
            <el-option label="3室" value="3室" />
          </el-select>
        </div>
        <div class="filter-item">
          <span class="filter-label">租金</span>
          <el-select v-model="filters.price" placeholder="不限" clearable>
            <el-option label="不限" value="" />
            <el-option label="2000元以下" value="0-2000" />
            <el-option label="2000-4000元" value="2000-4000" />
            <el-option label="4000-6000元" value="4000-6000" />
            <el-option label="6000-8000元" value="6000-8000" />
            <el-option label="8000元以上" value="8000-999999" />
          </el-select>
        </div>
        <div class="filter-item">
          <span class="filter-label">方式</span>
          <el-select v-model="filters.paymentType" placeholder="不限" clearable>
            <el-option label="不限" value="" />
            <el-option label="押一付三" value="押一付三" />
            <el-option label="押一付六" value="押一付六" />
            <el-option label="押一付十二" value="押一付十二" />
          </el-select>
        </div>
        <!-- v-throttle 节流：500ms 内多次点击只发一次请求，避免连点重复拉取 -->
        <el-button type="primary" v-throttle="handleSearch">搜索</el-button>
      </div>
    </section>

    <!-- 结果区域 -->
    <section class="result-section">
      <div class="result-header">
        <div class="result-count">共找到 <span>{{ total }}</span> 套房源</div>
        <div class="result-sort">
          <span :class="{ active: sortBy === 'default' }" @click="handleSort('default')">默认</span>
          <span :class="{ active: sortBy === 'price-asc' }" @click="handleSort('price-asc')">价格↑</span>
          <span :class="{ active: sortBy === 'price-desc' }" @click="handleSort('price-desc')">价格↓</span>
          <span :class="{ active: sortBy === 'area-desc' }" @click="handleSort('area-desc')">面积↓</span>
        </div>
      </div>

      <div class="room-grid" v-loading="loading">
        <div 
          class="room-card" 
          v-for="room in list" 
          :key="room.id" 
          @click="goDetail(room.id)"
        >
          <div class="room-img">
            <img :src="room.detailImages || 'https://picsum.photos/400/300?random=' + room.id" alt="">
            <span class="room-tag" v-if="room.roomStatus === 0">待出租</span>
            <span class="room-tag rented" v-else-if="room.roomStatus === 1">已出租</span>
            <span class="room-tag reserved" v-else>已预订</span>
          </div>
          <div class="room-content">
            <h3 class="room-title">{{ room.apartmentName }} - {{ room.roomNumber }}</h3>
            <p class="room-desc">{{ room.roomType }} | {{ room.orientation }} | {{ room.area }}㎡</p>
            <div class="room-facility">
              <span v-for="(facility, index) in (room.facilities || []).slice(0, 4)" :key="index">
                {{ facility }}
              </span>
            </div>
            <div class="room-footer">
              <div class="room-price">
                <span class="price-num">¥{{ room.rent }}</span>
                <span class="price-unit">/月</span>
              </div>
              <div class="room-payment">{{ room.paymentType }}</div>
            </div>
          </div>
        </div>
      </div>

      <el-empty v-if="!loading && list.length === 0" description="暂无符合条件的房源" />

      <div class="pagination" v-if="list.length > 0">
        <el-pagination
          v-model:current-page="page"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next, total"
          @current-change="fetchList"
        />
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getRooms } from '../../api/room'

const router = useRouter()
const route = useRoute()

const list = ref([])
const loading = ref(false)
const total = ref(0)
const page = ref(1)
const pageSize = ref(12)
const sortBy = ref('default')

const filters = ref({
  areaId: route.query.areaId || '',
  roomType: route.query.roomType || '',
  price: route.query.price || '',
  paymentType: ''
})

const handleSearch = () => {
  page.value = 1
  fetchList()
}

const handleSort = (sort) => {
  sortBy.value = sort
  page.value = 1
  fetchList()
}

const goDetail = (id) => {
  router.push(`/room/${id}`)
}

const fetchList = async () => {
  loading.value = true
  try {
    let minRent, maxRent
    if (filters.value.price) {
      const parts = filters.value.price.split('-')
      minRent = parseInt(parts[0])
      maxRent = parseInt(parts[1])
    }
    
    let sortField, sortOrder
    if (sortBy.value === 'price-asc') {
      sortField = 'rent'
      sortOrder = 'asc'
    } else if (sortBy.value === 'price-desc') {
      sortField = 'rent'
      sortOrder = 'desc'
    } else if (sortBy.value === 'area-desc') {
      sortField = 'area'
      sortOrder = 'desc'
    }
    
    const res = await getRooms({
      apartmentId: filters.value.areaId || undefined,
      roomType: filters.value.roomType || undefined,
      paymentType: filters.value.paymentType || undefined,
      minRent,
      maxRent,
      sortField,
      sortOrder,
      page: page.value,
      pageSize: pageSize.value
    })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.room-list-page {
  width: 100%;
}

/* 筛选区域 */
.filter-section {
  background: #fff;
  padding: 20px 0;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
}

.filter-container {
  width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  align-items: center;
  gap: 20px;
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.filter-label {
  font-size: 14px;
  color: #999;
  white-space: nowrap;
}

.filter-item :deep(.el-select) {
  width: 140px;
}

/* 结果区域 */
.result-section {
  width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.result-count {
  font-size: 14px;
  color: #666;
}

.result-count span {
  color: #00b051;
  font-weight: 500;
}

.result-sort {
  display: flex;
  gap: 16px;
}

.result-sort span {
  font-size: 14px;
  color: #666;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
}

.result-sort span:hover,
.result-sort span.active {
  background: #00b051;
  color: #fff;
}

/* 房源卡片 */
.room-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
  min-height: 400px;
}

.room-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  cursor: pointer;
  transition: all 0.3s;
}

.room-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 32px rgba(0,0,0,0.12);
}

.room-img {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.room-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.room-card:hover .room-img img {
  transform: scale(1.05);
}

.room-tag {
  position: absolute;
  top: 12px;
  right: 12px;
  background: linear-gradient(135deg, #00b051, #00a045);
  color: #fff;
  font-size: 12px;
  font-weight: 500;
  padding: 6px 14px;
  border-radius: 6px;
  box-shadow: 0 2px 8px rgba(0,176,81,0.3);
}

.room-tag.rented {
  background: #999;
}

.room-tag.reserved {
  background: #ff6600;
}

.room-content {
  padding: 20px;
}

.room-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.room-desc {
  font-size: 13px;
  color: #999;
  margin-bottom: 12px;
}

.room-facility {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 12px;
}

.room-facility span {
  font-size: 12px;
  color: #666;
  background: #f0f2f5;
  padding: 4px 10px;
  border-radius: 4px;
}

.room-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.room-price {
  display: flex;
  align-items: baseline;
}

.price-num {
  font-size: 24px;
  color: #ff6600;
  font-weight: 700;
}

.price-unit {
  font-size: 14px;
  color: #999;
}

.room-payment {
  font-size: 12px;
  color: #999;
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  padding: 40px 0;
}

.pagination :deep(.el-pagination .el-pager li.is-active) {
  color: #00b051;
}

.pagination :deep(.el-pagination button:hover) {
  color: #00b051;
}
</style>