<template>
  <div class="reservations-page">
    <h1 class="page-title">场地预约</h1>
    
    <div class="warm-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="场地">
          <el-select v-model="searchForm.venueId" placeholder="选择场地" clearable style="width: 200px">
            <el-option v-for="venue in venueList" :key="venue.venueId" :label="venue.name" :value="venue.venueId" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="选择状态" clearable style="width: 140px">
            <el-option label="待审批" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已驳回" value="REJECTED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadReservations">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="warm-card" style="margin-top: 20px;">
      <el-table :data="reservationList" stripe style="width: 100%">
        <el-table-column prop="venueId" label="场地ID" width="80" />
        <el-table-column prop="userId" label="预约人" width="120" />
        <el-table-column prop="startTime" label="开始时间" width="160">
          <template #default="{ row }">{{ formatDate(row.startTime) }}</template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="160">
          <template #default="{ row }">{{ formatDate(row.endTime) }}</template>
        </el-table-column>
        <el-table-column prop="purpose" label="用途" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button 
              v-if="row.status === 'PENDING' && userStore.isAdmin()" 
              type="success" link size="small" 
              @click="approveReservation(row, 'APPROVED')"
            >通过</el-button>
            <el-button 
              v-if="row.status === 'PENDING' && userStore.isAdmin()" 
              type="danger" link size="small" 
              @click="approveReservation(row, 'REJECTED')"
            >驳回</el-button>
            <el-button 
              v-if="row.status === 'PENDING'" 
              type="warning" link size="small" 
              @click="cancelReservation(row)"
            >取消</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-if="total > 0"
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end; display: flex;"
        @current-change="loadReservations"
      />
    </div>
    
    <el-dialog v-model="showReserveDialog" title="场地预约" width="500px">
      <el-form :model="newReservation" label-position="top">
        <el-form-item label="选择场地">
          <el-select v-model="newReservation.venueId" style="width: 100%">
            <el-option v-for="venue in availableVenues" :key="venue.venueId" :label="venue.name" :value="venue.venueId" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联活动 (可选)">
          <el-select v-model="newReservation.activityId" clearable style="width: 100%">
            <el-option v-for="act in activityList" :key="act.activityId" :label="act.name" :value="act.activityId" />
          </el-select>
        </el-form-item>
        <el-form-item label="使用社团">
          <el-select v-model="newReservation.clubId" style="width: 100%">
            <el-option v-for="club in clubList" :key="club.clubId" :label="club.name" :value="club.clubId" />
          </el-select>
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="开始时间">
              <el-date-picker v-model="newReservation.startTime" type="datetime" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间">
              <el-date-picker v-model="newReservation.endTime" type="datetime" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="使用用途">
          <el-input v-model="newReservation.purpose" type="textarea" :rows="3" placeholder="请填写场地使用用途" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReserveDialog = false">取消</el-button>
        <el-button type="primary" @click="createReservation">提交预约</el-button>
      </template>
    </el-dialog>
    
    <el-button type="primary" style="margin-top: 20px;" @click="openReserveDialog">
      <el-icon><Plus /></el-icon>
      新建预约
    </el-button>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { reservationApi, venueApi, clubApi, activityApi } from '../api'
import { useUserStore } from '../stores/user'

const route = useRoute()
const userStore = useUserStore()

const reservationList = ref([])
const venueList = ref([])
const availableVenues = ref([])
const clubList = ref([])
const activityList = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const showReserveDialog = ref(false)

const searchForm = ref({
  venueId: null,
  status: ''
})

const newReservation = ref({
  venueId: null,
  activityId: null,
  clubId: null,
  startTime: null,
  endTime: null,
  purpose: ''
})

const loadReservations = async () => {
  try {
    const res = await reservationApi.getList({
      page: currentPage.value,
      size: pageSize.value,
      status: searchForm.value.status || undefined,
      venueId: searchForm.value.venueId || undefined
    })
    reservationList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  }
}

const loadVenues = async () => {
  try {
    const res = await venueApi.getList()
    venueList.value = res.data || []
    availableVenues.value = venueList.value.filter(v => v.status === 'AVAILABLE')
  } catch (e) {
    console.error(e)
  }
}

const loadClubs = async () => {
  try {
    const res = await clubApi.getList()
    clubList.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const loadActivities = async () => {
  try {
    const res = await activityApi.getList({ page: 1, size: 100 })
    activityList.value = res.data?.records || []
  } catch (e) {
    console.error(e)
  }
}

const resetSearch = () => {
  searchForm.value = { venueId: null, status: '' }
  currentPage.value = 1
  loadReservations()
}

const openReserveDialog = () => {
  const venueId = route.query.venueId
  if (venueId) {
    newReservation.value.venueId = Number(venueId)
  }
  showReserveDialog.value = true
}

const createReservation = async () => {
  try {
    await reservationApi.create({
      ...newReservation.value,
      userId: userStore.user?.userId,
      clubId: newReservation.value.clubId || clubList.value[0]?.clubId
    })
    ElMessage.success('预约成功，等待审批')
    showReserveDialog.value = false
    newReservation.value = { venueId: null, activityId: null, clubId: null, startTime: null, endTime: null, purpose: '' }
    loadReservations()
  } catch (e) {
    console.error(e)
  }
}

const approveReservation = async (row, status) => {
  try {
    const reason = status === 'REJECTED' ? await promptRejectReason() : ''
    await ElMessageBox.confirm(`确定${status === 'APPROVED' ? '通过' : '驳回'}此预约吗？`)
    await reservationApi.approve(row.reservationId, status, reason)
    ElMessage.success('操作成功')
    loadReservations()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const promptRejectReason = async () => {
  try {
    const { value } = await ElMessageBox.prompt('请输入驳回原因', '驳回')
    return value
  } catch {
    return ''
  }
}

const cancelReservation = async (row) => {
  try {
    await ElMessageBox.confirm('确定取消此预约吗？')
    await reservationApi.cancel(row.reservationId)
    ElMessage.success('已取消')
    loadReservations()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const getStatusTagType = (status) => {
  const map = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger', CANCELLED: 'info' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { PENDING: '待审批', APPROVED: '已通过', REJECTED: '已驳回', CANCELLED: '已取消' }
  return map[status] || status
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN', {
    month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit'
  })
}

onMounted(() => {
  loadVenues()
  loadClubs()
  loadActivities()
  loadReservations()
})

watch(() => route.query.venueId, () => {
  if (route.query.venueId && showReserveDialog.value) {
    newReservation.value.venueId = Number(route.query.venueId)
  }
})
</script>

<style scoped>
</style>
