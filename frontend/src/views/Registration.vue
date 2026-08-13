<template>
  <div class="registration-page">
    <div class="page-header">
      <h1 class="page-title">活动报名</h1>
      <el-button type="primary" @click="showCheckInDialog = true">
        <el-icon><Ticket /></el-icon>
        扫码签到
      </el-button>
    </div>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="可报名活动" name="available">
        <div v-if="availableActivities.length === 0" class="empty-tip">
          <el-empty description="暂无可报名的活动" />
        </div>
        <el-row v-else :gutter="20">
          <el-col :span="8" v-for="act in availableActivities" :key="act.activityId">
            <div class="activity-card">
              <div class="card-header" :style="{ background: getStatusColor(act.status) }">
                <span class="activity-name">{{ act.name }}</span>
                <el-tag :type="getStatusTagType(act.status)" size="small">{{ getStatusText(act.status) }}</el-tag>
              </div>
              <div class="card-body">
                <div class="info-row">
                  <el-icon><OfficeBuilding /></el-icon>
                  <span>{{ getClubName(act.clubId) }}</span>
                </div>
                <div class="info-row">
                  <el-icon><Clock /></el-icon>
                  <span>{{ formatDate(act.startTime) }}</span>
                </div>
                <div class="info-row">
                  <el-icon><Location /></el-icon>
                  <span>{{ act.venue || '待定' }}</span>
                </div>
              </div>
              <div class="card-footer">
                <el-button
                  v-if="!regStore.isRegistered(act.activityId)"
                  type="primary"
                  size="small"
                  :loading="loadingRegister === act.activityId"
                  @click="handleRegister(act)"
                >
                  立即报名
                </el-button>
                <template v-else>
                  <el-button
                    v-if="!regStore.isCheckedIn(act.activityId)"
                    type="success"
                    size="small"
                    disabled
                  >
                    已报名
                  </el-button>
                  <el-tag v-else type="success" size="small">已签到</el-tag>
                </template>
                <el-button
                  v-if="regStore.isRegistered(act.activityId) && !regStore.isCheckedIn(act.activityId)"
                  type="danger"
                  size="small"
                  link
                  :loading="loadingCancel === act.activityId"
                  @click="handleCancel(act)"
                >
                  取消报名
                </el-button>
              </div>
            </div>
          </el-col>
        </el-row>
      </el-tab-pane>

      <el-tab-pane label="我的报名" name="registered">
        <div v-if="myRegistrations.length === 0" class="empty-tip">
          <el-empty description="暂无报名记录" />
        </div>
        <el-table v-else :data="myRegistrations" style="width: 100%" stripe>
          <el-table-column prop="activityId" label="活动ID" width="120" />
          <el-table-column prop="userName" label="报名人" width="120" />
          <el-table-column prop="status" label="状态" width="120">
            <template #default="{ row }">
              <el-tag :type="row.status === 'REGISTERED' ? 'warning' : 'success'" size="small">
                {{ row.status === 'REGISTERED' ? '已报名' : row.status === 'CHECKED_IN' ? '已签到' : '已取消' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="registeredAt" label="报名时间" width="180">
            <template #default="{ row }">
              {{ formatDate(row.registeredAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button
                v-if="row.status === 'REGISTERED'"
                type="success"
                link
                size="small"
                @click="handleCheckIn(row)"
              >签到</el-button>
              <el-button
                v-if="row.status === 'REGISTERED'"
                type="danger"
                link
                size="small"
                @click="handleCancelReg(row)"
              >取消</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="签到记录" name="checkins">
        <div v-if="myCheckIns.length === 0" class="empty-tip">
          <el-empty description="暂无签到记录" />
        </div>
        <el-table v-else :data="myCheckIns" style="width: 100%" stripe>
          <el-table-column prop="activityId" label="活动ID" width="120" />
          <el-table-column prop="userName" label="姓名" width="120" />
          <el-table-column prop="checkedInAt" label="签到时间" width="180">
            <template #default="{ row }">
              {{ formatDate(row.checkedInAt) }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default>
              <el-tag type="success" size="small">已签到</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="showCheckInDialog" title="扫码签到" width="400px">
      <div class="checkin-content">
        <div ref="qrCodeRef" class="qrcode-container"></div>
        <p class="checkin-tip">请在活动现场扫描此二维码完成签到</p>
      </div>
      <template #footer>
        <el-button @click="showCheckInDialog = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Ticket, OfficeBuilding, Clock, Location } from '@element-plus/icons-vue'
import QRCodeLib from 'qrcode'
import { activityApi, clubApi } from '../api'
import { useRegistrationStore } from '../stores/registration'
import { useOperationLogStore } from '../stores/operationLog'

const regStore = useRegistrationStore()
const logStore = useOperationLogStore()

const activeTab = ref('available')
const activities = ref([])
const clubs = ref([])
const showCheckInDialog = ref(false)
const qrCodeRef = ref(null)
const loadingRegister = ref(null)
const loadingCancel = ref(null)

const availableActivities = computed(() =>
  activities.value.filter(a => a.status === 'APPROVED')
)

const myRegistrations = computed(() =>
  regStore.registrations.filter(r => r.status === 'REGISTERED' || r.status === 'CHECKED_IN')
)

const myCheckIns = computed(() =>
  regStore.registrations.filter(r => r.status === 'CHECKED_IN')
)

const getClubName = (clubId) => {
  const club = clubs.value.find(c => c.clubId === clubId)
  return club ? club.name : `社团#${clubId}`
}

const getStatusColor = (status) => {
  const colors = {
    DRAFT: '#8B7355',
    PENDING_REVIEW: '#E8A87C',
    PENDING_APPROVED: '#D4C5B0',
    PENDING: '#D4C5B0',
    APPROVED: '#8BA888',
    REJECTED: '#C77B5C'
  }
  return colors[status] || '#8B7355'
}

const getStatusTagType = (status) => {
  const types = { APPROVED: 'success', PENDING_REVIEW: 'warning', PENDING_APPROVED: 'warning', PENDING: 'warning', REJECTED: 'danger', DRAFT: 'info' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const map = { APPROVED: '已通过', PENDING_REVIEW: '审核中', PENDING_APPROVED: '待审批', PENDING: '待审批', REJECTED: '已驳回', DRAFT: '草稿' }
  return map[status] || status
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const loadActivities = async () => {
  try {
    const res = await activityApi.getList({ page: 1, size: 100 })
    activities.value = res.data?.records || []
  } catch (e) {
    console.error(e)
  }
}

const loadClubs = async () => {
  try {
    const res = await clubApi.getList()
    clubs.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const handleRegister = async (act) => {
  loadingRegister.value = act.activityId
  try {
    const result = await regStore.registerActivity(act.activityId, act.name)
    if (result.success) {
      ElMessage.success('报名成功！')
      logStore.addLog('报名', `报名活动：${act.name}`)
    } else {
      ElMessage.error(result.message)
    }
  } finally {
    loadingRegister.value = null
  }
}

const handleCancel = async (act) => {
  loadingCancel.value = act.activityId
  try {
    const reg = regStore.registrations.find(r => r.activityId === act.activityId && r.status === 'REGISTERED')
    if (reg) {
      const result = await regStore.cancelRegistration(reg.registrationId)
      if (result.success) {
        ElMessage.success('已取消报名')
        logStore.addLog('更新', `取消报名：${act.name}`)
      } else {
        ElMessage.error(result.message)
      }
    }
  } finally {
    loadingCancel.value = null
  }
}

const handleCancelReg = async (row) => {
  try {
    const result = await regStore.cancelRegistration(row.registrationId)
    if (result.success) {
      ElMessage.success('已取消报名')
      logStore.addLog('更新', `取消报名：活动ID ${row.activityId}`)
    } else {
      ElMessage.error(result.message)
    }
  } catch (e) {
    console.error(e)
  }
}

const handleCheckIn = async (row) => {
  try {
    const result = await regStore.checkIn(row.activityId, 'manual_' + Date.now())
    if (result.success) {
      ElMessage.success(result.message)
      logStore.addLog('签到', `活动签到：活动ID ${row.activityId}`)
    } else {
      ElMessage.error(result.message)
    }
  } catch (e) {
    console.error(e)
  }
}

onMounted(async () => {
  await Promise.all([loadActivities(), loadClubs(), regStore.loadMyRegistrations()])
})
</script>

<style scoped>
.registration-page {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--warm-brown);
  margin: 0;
}

.activity-card {
  background: var(--warm-card);
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid var(--warm-border);
  margin-bottom: 16px;
}

.card-header {
  padding: 12px 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: white;
}

.activity-name {
  font-weight: 600;
  font-size: 16px;
}

.card-body {
  padding: 16px;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 0;
  color: var(--warm-text-light);
  font-size: 14px;
}

.card-footer {
  padding: 12px 16px;
  border-top: 1px solid var(--warm-border);
  display: flex;
  gap: 8px;
}

.empty-tip {
  padding: 40px;
}

.checkin-content {
  text-align: center;
}

.qrcode-container {
  display: flex;
  justify-content: center;
  margin: 20px 0;
}

.checkin-tip {
  color: var(--warm-text-light);
  font-size: 14px;
}
</style>
