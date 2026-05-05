<template>
  <div class="contract-create-page">
    <div class="page-header">
      <el-page-header :title="'返回'" :content="'发起签约'" @back="$router.back()" />
    </div>

    <div class="form-container">
      <div class="room-preview">
        <img :src="roomInfo.detailImages || `https://picsum.photos/300/200?random=${roomInfo.id}`" alt="">
        <div class="room-info">
          <h3>{{ roomInfo.apartmentName }} - {{ roomInfo.roomNumber }}</h3>
          <p>{{ roomInfo.roomType }} | {{ roomInfo.orientation }} | {{ roomInfo.area }}㎡</p>
          <div class="price">
            <span class="num">¥{{ roomInfo.rent }}</span>
            <span>/月</span>
          </div>
        </div>
      </div>

      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" class="contract-form">
        <el-form-item label="租期开始" prop="startDate">
          <el-date-picker
            v-model="form.startDate"
            type="date"
            placeholder="选择开始日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            :picker-options="startPickerOptions"
            @change="calcEndDate"
          />
        </el-form-item>

        <el-form-item label="租期时长" prop="duration">
          <el-select v-model="form.duration" placeholder="选择租期时长" @change="calcEndDate">
            <el-option label="1个月" :value="1" />
            <el-option label="3个月" :value="3" />
            <el-option label="6个月" :value="6" />
            <el-option label="12个月" :value="12" />
          </el-select>
          <!-- 不加 : 是字符串 '1'，加 : 是数字 1，后端接口一般需要数字类型 -->
        </el-form-item>

        <el-form-item label="月租金">
          <div class="readonly-value">¥{{ roomInfo.rent || 0 }}</div>
        </el-form-item>

        <el-form-item label="押金">
          <div class="readonly-value">¥{{ roomInfo.deposit || 0 }}</div>
        </el-form-item>

        <el-form-item label="支付方式" prop="paymentType">
          <el-select v-model="form.paymentType" placeholder="选择支付方式">
            <el-option label="押一付一" value="押一付一" />
            <el-option label="押一付三" value="押一付三" />
            <el-option label="押一付六" value="押一付六" />
            <el-option label="押一付十二" value="押一付十二" />
          </el-select>
        </el-form-item>

        <el-form-item label="合同金额">
          <div class="readonly-value total">¥{{ totalAmount }}</div>
        </el-form-item>

        <el-form-item label="备注">
          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注（选填）"
          />
        </el-form-item>

        <div class="agreement">
          <el-checkbox v-model="agreed">我已阅读并同意签署</el-checkbox>
          <a href="#" class="link">《租赁合同》</a>
        </div>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading" :disabled="!agreed" class="submit-btn">
            确认签约
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getRoomDetail } from '../../api/room'
import { createContract } from '../../api/contract'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const agreed = ref(false)
const roomInfo = ref({})

const form = reactive({
  startDate: '',
  duration: 12,
  paymentType: '押一付三',
  remark: ''
})

const rules = {
  startDate: [
    { required: true, message: '请选择租期开始日期', trigger: 'change' }
  ],
  duration: [
    { required: true, message: '请选择租期时长', trigger: 'change' }
  ],
  paymentType: [
    { required: true, message: '请选择支付方式', trigger: 'change' }
  ]
}

const startPickerOptions = {
  disabledDate(time) {
    return time.getTime() < Date.now() - 8.64e7
  }
}

const totalAmount = computed(() => {
  if (!roomInfo.value.rent || !form.duration) return 0
  const deposit = parseFloat(roomInfo.value.deposit || 0)
  const rent = parseFloat(roomInfo.value.rent || 0)
  return (rent * form.duration + deposit).toFixed(2)
})

const calcEndDate = () => {
}

const fetchRoomInfo = async () => {
  try {
    const res = await getRoomDetail(route.params.roomId || route.query.roomId)
    roomInfo.value = res.data || {}
  } catch (e) {
    console.error(e)
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  if (!agreed.value) {
    ElMessage.warning('请先阅读并同意签署合同')
    return
  }

  loading.value = true
  try {
    const roomId = route.params.roomId || route.query.roomId
    const startDate = new Date(form.startDate)
    const endDate = new Date(startDate)
    endDate.setMonth(endDate.getMonth() + form.duration)

    await createContract({
      roomId: parseInt(roomId),
      startDate: startDate.toISOString().split('T')[0],
      endDate: endDate.toISOString().split('T')[0],
      monthlyRent: roomInfo.value.rent,
      deposit: roomInfo.value.deposit,
      paymentType: form.paymentType,
      remark: form.remark
    })
    ElMessage.success('签约成功')
    router.replace('/contracts')
  } catch (e) {
    ElMessage.error(e.message || '签约失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchRoomInfo()
})
</script>

<style scoped>
.contract-create-page {
  width: 100%;
  min-height: 600px;
  background: #f5f5f5;
  padding-bottom: 40px;
}

.page-header {
  width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.form-container {
  width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  gap: 24px;
}

.room-preview {
  width: 400px;
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
}

.room-preview img {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.room-info {
  padding: 20px;
}

.room-info h3 {
  font-size: 18px;
  margin-bottom: 8px;
}

.room-info p {
  font-size: 14px;
  color: #999;
  margin-bottom: 12px;
}

.price {
  display: flex;
  align-items: baseline;
}

.price .num {
  font-size: 24px;
  color: #ff6600;
  font-weight: 600;
}

.price span:last-child {
  font-size: 14px;
  color: #999;
}

.contract-form {
  flex: 1;
  background: #fff;
  border-radius: 12px;
  padding: 30px;
}

.readonly-value {
  font-size: 16px;
  color: #333;
}

.readonly-value.total {
  font-size: 20px;
  color: #ff6600;
  font-weight: 600;
}

.agreement {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 20px;
}

.link {
  color: #667eea;
}

.submit-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
}
</style>