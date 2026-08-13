<template>
  <div class="activities-page">
    <div class="page-header">
      <h1 class="page-title">{{ t('activities.title') }}</h1>
      <div class="header-actions">
        <el-button @click="handleExportAll" :icon="Download">
          {{ t('common.export') }}
        </el-button>
        <el-button type="primary" @click="showCreateDialog = true">
          <el-icon><Plus /></el-icon>
          {{ t('activities.createActivity') }}
        </el-button>
      </div>
    </div>
    
    <div class="filter-bar warm-card">
      <el-select v-model="filterStatus" :placeholder="t('activities.status')" clearable style="width: 140px">
        <el-option :label="t('activities.draft')" value="DRAFT" />
        <el-option :label="t('activities.pendingReview')" value="PENDING_REVIEW" />
        <el-option :label="t('activities.approved')" value="APPROVED" />
        <el-option :label="t('activities.rejected')" value="REJECTED" />
      </el-select>
      <el-select v-model="filterClubId" :placeholder="t('nav.clubs')" clearable style="width: 160px">
        <el-option v-for="club in clubList" :key="club.clubId" :label="club.name" :value="club.clubId" />
      </el-select>
      <el-button type="primary" @click="loadActivities">{{ t('common.search') }}</el-button>
      <el-button @click="resetFilter">{{ t('common.reset') }}</el-button>
    </div>
    
    <div class="warm-card">
      <el-table :data="activityList" stripe style="width: 100%">
        <el-table-column prop="name" :label="t('activities.activityName')" min-width="200">
          <template #default="{ row }">
            <el-link type="primary" @click="viewActivity(row)">{{ row.name }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="clubName" :label="t('nav.clubs')" width="140" />
        <el-table-column prop="category" :label="t('clubs.category')" width="100">
          <template #default="{ row }">{{ getCategoryText(row.category) }}</template>
        </el-table-column>
        <el-table-column prop="startTime" :label="t('activities.startTime')" width="160">
          <template #default="{ row }">{{ formatDate(row.startTime) }}</template>
        </el-table-column>
        <el-table-column prop="budget" :label="t('activities.budget')" width="100">
          <template #default="{ row }">¥{{ row.budget || 0 }}</template>
        </el-table-column>
        <el-table-column prop="status" :label="t('activities.status')" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="t('common.actions')" width="100">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="viewActivity(row)">{{ t('common.detail') }}</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-if="total > 0"
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end; display: flex;"
        @size-change="loadActivities"
        @current-change="loadActivities"
      />
    </div>
    
    <el-dialog v-model="showCreateDialog" :title="t('activities.createActivity')" width="500px">
      <el-form :model="newActivity" label-position="top">
        <el-form-item :label="t('activities.activityName')">
          <el-input v-model="newActivity.name" :placeholder="t('activities.activityName')" />
        </el-form-item>
        <el-form-item :label="t('clubs.category')">
          <el-select v-model="newActivity.category" style="width: 100%">
            <el-option :label="t('activities.draft')" value="ACADEMIC" />
            <el-option label="文艺" value="ART" />
            <el-option label="体育" value="SPORTS" />
            <el-option label="志愿" value="VOLUNTEER" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('nav.clubs')">
          <el-select v-model="newActivity.clubId" style="width: 100%">
            <el-option v-for="club in clubList" :key="club.clubId" :label="club.name" :value="club.clubId" />
          </el-select>
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item :label="t('activities.startTime')">
              <el-date-picker v-model="newActivity.startTime" type="datetime" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="t('activities.endTime')">
              <el-date-picker v-model="newActivity.endTime" type="datetime" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item :label="t('activities.budget')">
          <el-input-number v-model="newActivity.budget" :min="0" :step="500" style="width: 100%" />
        </el-form-item>
        <el-form-item :label="t('clubs.description')">
          <el-input v-model="newActivity.description" type="textarea" :rows="4" :placeholder="t('clubs.description')" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" @click="createActivity">{{ t('common.create') }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { Plus, Download } from '@element-plus/icons-vue'
import { activityApi, clubApi } from '../api'
import { exportActivities } from '../utils/export'
import { useOperationLogStore } from '../stores/operationLog'

const router = useRouter()
const { t } = useI18n()
const logStore = useOperationLogStore()
const activityList = ref([])
const clubList = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const filterStatus = ref('')
const filterClubId = ref(null)
const showCreateDialog = ref(false)

const newActivity = ref({
  name: '',
  category: 'ACADEMIC',
  clubId: null,
  startTime: null,
  endTime: null,
  budget: 0,
  description: ''
})

const loadActivities = async () => {
  try {
    const res = await activityApi.getList({
      page: currentPage.value,
      size: pageSize.value,
      status: filterStatus.value || undefined,
      clubId: filterClubId.value || undefined
    })
    activityList.value = res.data?.records || []
    total.value = res.data?.total || 0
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

const resetFilter = () => {
  filterStatus.value = ''
  filterClubId.value = null
  currentPage.value = 1
  loadActivities()
}

const viewActivity = (row) => {
  router.push(`/activities/${row.activityId}`)
}

const createActivity = async () => {
  try {
    await activityApi.create(newActivity.value)
    ElMessage.success(t('common.success'))
    logStore.addLog('创建', `创建活动：${newActivity.value.name}`)
    showCreateDialog.value = false
    newActivity.value = { name: '', category: 'ACADEMIC', clubId: null, startTime: null, endTime: null, budget: 0, description: '' }
    loadActivities()
  } catch (e) {
    console.error(e)
  }
}

const handleExportAll = async () => {
  try {
    const res = await activityApi.getList({ page: 1, size: 1000 })
    const allActivities = res.data?.records || activityList.value
    exportActivities(allActivities)
    logStore.addLog('导出', '导出活动列表')
  } catch (e) {
    console.error(e)
    exportActivities(activityList.value)
  }
}

const getCategoryText = (category) => {
  const map = { ACADEMIC: '学术', ART: '文艺', SPORTS: '体育', VOLUNTEER: '志愿' }
  return map[category] || category
}

const getStatusTagType = (status) => {
  const map = { DRAFT: 'info', PENDING_REVIEW: 'warning', PENDING_APPROVED: 'warning', APPROVED: 'success', REJECTED: 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { DRAFT: '草稿', PENDING_REVIEW: '审核中', PENDING_APPROVED: '待审批', APPROVED: '已通过', REJECTED: '已驳回' }
  return map[status] || status
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN', {
    month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit'
  })
}

onMounted(() => {
  loadClubs()
  loadActivities()
})
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.filter-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  padding: 16px 24px;
  align-items: center;
}
</style>
