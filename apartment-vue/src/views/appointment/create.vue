<template>
  <div class="appointment-create-page">
    <div class="page-header">
      <el-page-header :title="''" :content="'预约看房'" @back="$router.back()" />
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

      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" class="appointment-form">
        <el-form-item label="预约时间" prop="appointmentTime">
          <el-date-picker
            v-model="form.appointmentTime"
            type="datetime"
            placeholder="选择预约时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DDTHH:mm:ss"
            :picker-options="pickerOptions"
          />
        </el-form-item>

        <el-form-item label="联系人" prop="contactName">
          <el-input v-model="form.contactName" placeholder="请输入联系人姓名" />
        </el-form-item>

        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>

        <el-form-item label="备注">
          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注（选填）"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading" class="submit-btn">
            提交预约
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getRoomDetail } from '../../api/room'
import { createAppointment } from '../../api/appointment'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const roomInfo = ref({})

const form = reactive({
  appointmentTime: '',
  contactName: '',
  contactPhone: '',
  remark: ''
})

const rules = {
  appointmentTime: [
    { required: true, message: '请选择预约时间', trigger: 'change' }
  ],
  contactName: [
    { required: true, message: '请输入联系人姓名', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const pickerOptions = {
  disabledDate(time) {
    return time.getTime() < Date.now() - 8.64e7
  },
  minTime: '08:00:00',
  maxTime: '20:00:00'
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

  if (!route.params.roomId && !route.query.roomId) {
    ElMessage.warning('房源ID不存在')
    return
  }

  loading.value = true
  try {
    const roomId = route.params.roomId || route.query.roomId
    const appointmentTime = form.appointmentTime ? new Date(form.appointmentTime).toISOString() : null
    
    await createAppointment({
      roomId: parseInt(roomId),
      appointmentTime: appointmentTime,
      contactName: form.contactName,
      contactPhone: form.contactPhone,
      remark: form.remark
    })
    ElMessage.success('预约成功')
    router.replace('/appointments')
  } catch (e) {
    ElMessage.error(e.message || '预约失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchRoomInfo()
})
</script>

<style scoped>
.appointment-create-page {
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

.appointment-form {
  flex: 1;
  background: #fff;
  border-radius: 12px;
  padding: 30px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
}
</style>