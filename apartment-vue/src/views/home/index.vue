<template>
  <div class="home-page">
    <!-- 顶部Banner -->
    <section class="hero-section">
      <div class="hero-bg">
        <div class="bg-gradient"></div>
        <div class="bg-pattern"></div>
      </div>
      <div class="hero-content">
        <h1 class="hero-title">找到您的心仪之家</h1>
        <p class="hero-subtitle">海量优质房源，品质服务，让租房变得简单</p>
        
        <div class="search-box">
          <div class="search-tabs">
            <span class="tab active">租房</span>
            <span class="tab">民宿</span>
          </div>
          <div class="search-form">
            <div class="form-item">
              <label>区域</label>
              <el-select v-model="searchForm.areaId" placeholder="请选择" size="large">
                <el-option label="朝阳区" value="1" />
                <el-option label="海淀区" value="2" />
                <el-option label="东城区" value="3" />
                <el-option label="西城区" value="4" />
                <el-option label="丰台区" value="5" />
              </el-select>
            </div>
            <div class="form-item">
              <label>户型</label>
              <el-select v-model="searchForm.roomType" placeholder="请选择" size="large">
                <el-option label="不限" value="" />
                <el-option label="1室" value="1室" />
                <el-option label="2室" value="2室" />
                <el-option label="3室" value="3室" />
              </el-select>
            </div>
            <div class="form-item">
              <label>租金</label>
              <el-select v-model="searchForm.price" placeholder="请选择" size="large">
                <el-option label="不限" value="" />
                <el-option label="2000-4000元" value="2000-4000" />
                <el-option label="4000-6000元" value="4000-6000" />
                <el-option label="6000-8000元" value="6000-8000" />
                <el-option label="8000元以上" value="8000-999999" />
              </el-select>
            </div>
            <el-button type="primary" size="large" class="search-btn" @click="handleSearch">
              搜索
            </el-button>
          </div>
        </div>
        
        <div class="hero-stats">
          <div class="stat-item">
            <span class="stat-num">10,000+</span>
            <span class="stat-label">优质房源</span>
          </div>
          <div class="stat-item">
            <span class="stat-num">5,000+</span>
            <span class="stat-label">真实业主</span>
          </div>
          <div class="stat-item">
            <span class="stat-num">50,000+</span>
            <span class="stat-label">成功租客</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 热门推荐 -->
    <section class="section">
      <div class="section-header">
        <h2 class="section-title">热门推荐</h2>
        <div class="section-tags">
          <span 
            v-for="tag in tags" 
            :key="tag" 
            class="tag" 
            :class="{ active: activeTag === tag }"
            @click="activeTag = tag"
          >
            {{ tag }}
          </span>
          <!-- /**
          :class="{ active: activeTag === tag }" ✅ 动态样式（高亮核心）
          作用：动态控制 active 高亮样式是否生效
          语法：{ 类名: 条件 }
          active：高亮的样式类（比如背景色、文字颜色）
          activeTag === tag：判断条件
          如果当前选中的标签 = 当前循环的标签 → 条件为 true → 加上 active 类
          不相等 → 条件为 false → 移除 active 类

          @click="activeTag = tag" ✅ 点击事件
          作用：点击标签时，把当前标签赋值给选中变量
          @click：Vue 点击事件绑定
          activeTag = tag：将当前点击的标签 tag，存到响应式变量 activeTag 中
          赋值后，上面的动态样式会自动更新，实现高亮切换
           */ -->
        </div>
      </div>
      <div class="room-grid">
        <div 
          class="room-card" 
          v-for="room in rooms" 
          :key="room.id" 
          @click="goDetail(room.id)"
        >
          <div class="card-img">
            <img :src="room.detailImages || `https://picsum.photos/400/300?random=${room.id}`" alt="">
            <span class="room-tag" :class="'status-' + room.roomStatus">
              {{ room.roomStatus === 0 ? '待出租' : room.roomStatus === 1 ? '已出租' : '已预订' }}
            </span>
          </div>
          <div class="card-body">
            <h3 class="card-title">{{ room.apartmentName }} - {{ room.roomNumber }}</h3>
            <p class="card-desc">{{ room.roomType }} | {{ room.orientation }} | {{ room.area }}㎡</p>
            <div class="card-footer">
              <div class="card-price">
                <span class="price-num">¥{{ room.rent }}</span>
                <span class="price-unit">/月</span>
              </div>
              <span class="payment-type">{{ room.paymentType }}</span>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 品牌公寓 -->
    <section class="section brand-section">
      <div class="section-header">
        <h2 class="section-title">品牌公寓</h2>
      </div>
      <div class="brand-grid">
        <div class="brand-card" v-for="apt in apartments" :key="apt.id">
          <img :src="`https://picsum.photos/400/200?random=${apt.id + 100}`" alt="">
          <div class="brand-info">
            <h3>{{ apt.name }}</h3>
            <p>{{ apt.address }}</p>
          </div>
        </div>
      </div>
    </section>

    <!-- 优势 -->
    <section class="section advantage-section">
      <div class="section-header">
        <h2 class="section-title">为什么选择我们</h2>
      </div>
      <div class="advantage-grid">
        <div class="advantage-item" v-for="item in advantages" :key="item.title">
          <div class="advantage-icon">{{ item.icon }}</div>
          <h3>{{ item.title }}</h3>
          <p>{{ item.desc }}</p>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getRecommendRooms } from '../../api/room'

const router = useRouter()

const searchForm = reactive({
  areaId: '',
  roomType: '',
  price: ''
})

const activeTag = ref('全部')
const tags = ['全部', '朝阳区', '海淀区', '东城区', '西城区']
const rooms = ref([])
const apartments = ref([
  { id: 1, name: '阳光公寓', address: '朝阳区望京SOHO南侧' },
  { id: 2, name: '海淀花园', address: '海淀区中关村大街1号' },
  { id: 3, name: '东城公馆', address: '东城区王府井大街88号' },
  { id: 4, name: '西城世家', address: '西城区金融街19号' }
])

const advantages = [
  { icon: '🏠', title: '真实房源', desc: '实地拍摄，所见即所得' },
  { icon: '📱', title: '在线签约', desc: '电子合同，便捷高效' },
  { icon: '🛡', title: '资金保障', desc: '押金托管，安全放心' },
  { icon: '💰', title: '透明价格', desc: '明码标价，无隐形费用' }
]

const handleSearch = () => {
  router.push({
    path: '/rooms',
    query: {
      areaId: searchForm.areaId,
      roomType: searchForm.roomType,
      price: searchForm.price
    }
  })
}

const goDetail = (id) => {
  router.push(`/room/${id}`)
}

const fetchRooms = async () => {
  try {
    const res = await getRecommendRooms(8)
    rooms.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  fetchRooms()
})
</script>

<style scoped>
.home-page {
  width: 100%;
}

/* Hero区域 */
.hero-section {
  position: relative;
  min-height: 420px;
  overflow: hidden;
}

.hero-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 0;
}

.bg-gradient {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
}

.bg-pattern {
  position: absolute;
  inset: 0;
  background-image: 
  radial-gradient(circle at 20% 80%, rgba(102, 126, 234, 0.15) 0%, transparent 50%),
  radial-gradient(circle at 80% 20%, rgba(240, 147, 251, 0.1) 0%, transparent 50%),
  linear-gradient(60deg, transparent 40%, rgba(255,255,255,0.02) 40%, transparent 60%);
  background-size: 100% 100%, 100% 100%, 20px 20px;
}

.hero-content {
  position: relative;
  width: 1200px;
  margin: 0 auto;
  padding: 60px 20px;
  text-align: center;
  z-index: 1;
}

.hero-title {
  font-size: 48px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 16px;
}

.hero-subtitle {
  font-size: 18px;
  color: rgba(255,255,255,0.7);
  margin-bottom: 40px;
}

/* 搜索框 */
.search-box {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.3);
}

.search-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}

.tab {
  padding: 8px 20px;
  color: #666;
  cursor: pointer;
  border-radius: 20px;
  transition: all 0.3s;
}

.tab.active {
  background: #667eea;
  color: #fff;
}

.search-form {
  display: flex;
  gap: 16px;
  align-items: flex-end;
}

.form-item {
  flex: 1;
}

.form-item label {
  display: block;
  font-size: 13px;
  color: #999;
  margin-bottom: 8px;
  text-align: left;
}

.form-item :deep(.el-select) {
  width: 100%;
}

.search-btn {
  height: 42px;
  padding: 0 40px;
  font-size: 16px;
  background: linear-gradient(135deg, #00b051 0%, #00a045 100%);
  border: none;
}

/* 统计 */
.hero-stats {
  display: flex;
  justify-content: center;
  gap: 80px;
  margin-top: 60px;
  position: relative;
  z-index: 1;
}

.stat-item {
  text-align: center;
}

.stat-num {
  display: block;
  font-size: 32px;
  font-weight: 700;
  color: #fff;
}

.stat-label {
  font-size: 14px;
  color: rgba(255,255,255,0.7);
}

/* 通用区块 */
.section {
  width: 1200px;
  margin: 60px auto;
  padding: 0 20px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 30px;
}

.section-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
}

.section-tags {
  display: flex;
  gap: 12px;
}

.tag {
  padding: 6px 16px;
  font-size: 14px;
  color: #666;
  cursor: pointer;
  border-radius: 20px;
  transition: all 0.3s;
}

.tag.active {
  background: #667eea;
  color: #fff;
}

/* 房源卡片 */
.room-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.room-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
  cursor: pointer;
  transition: all 0.3s;
}

.room-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 32px rgba(0,0,0,0.15);
}

.card-img {
  position: relative;
  height: 180px;
}

.card-img img {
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
  background: #667eea;
  border-radius: 4px;
}

.room-tag.status-1 {
  background: #999;
}

.room-tag.status-2 {
  background: #ff6600;
}

.card-body {
  padding: 16px;
}

.card-title {
  font-size: 15px;
  font-weight: 500;
  color: #333;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-desc {
  font-size: 13px;
  color: #999;
  margin-bottom: 12px;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price-num {
  font-size: 22px;
  font-weight: 600;
  color: #ff6600;
}

.price-unit {
  font-size: 14px;
  color: #999;
}

.payment-type {
  font-size: 12px;
  color: #bbb;
}

/* 品牌公寓 */
.brand-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.brand-card {
  position: relative;
  height: 160px;
  border-radius: 12px;
  overflow: hidden;
}

.brand-card img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.brand-card:hover img {
  transform: scale(1.1);
}

.brand-info {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 16px;
  background: linear-gradient(transparent, rgba(0,0,0,0.8));
  color: #fff;
}

.brand-info h3 {
  font-size: 16px;
  margin-bottom: 4px;
}

.brand-info p {
  font-size: 12px;
  opacity: 0.8;
}

/* 优势 */
.advantage-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 40px;
  text-align: center;
}

.advantage-item {
  padding: 40px 20px;
}

.advantage-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.advantage-item h3 {
  font-size: 18px;
  margin-bottom: 12px;
  color: #333;
}

.advantage-item p {
  font-size: 14px;
  color: #999;
}
</style>