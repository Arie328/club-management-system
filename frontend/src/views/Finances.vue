<template>
  <div class="finances-page">
    <div class="page-header">
      <h1 class="page-title">{{ t('finances.title') }}</h1>
      <div class="header-actions">
        <el-button @click="handleExport" :icon="Download">
          {{ t('common.export') }}
        </el-button>
        <el-button type="primary" @click="showCreateDialog = true">
          <el-icon><Plus /></el-icon>
          {{ t('common.create') }}
        </el-button>
      </div>
    </div>
    
    <div class="warm-card">
      <el-form :model="searchForm" inline>
        <el-form-item :label="t('finances.category')">
          <el-select v-model="searchForm.type" :placeholder="t('common.pleaseSelect')" clearable style="width: 140px">
            <el-option :label="t('finances.budget')" value="BUDGET" />
            <el-option :label="t('finances.expense')" value="EXPENSE" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('common.status')">
          <el-select v-model="searchForm.status" :placeholder="t('common.pleaseSelect')" clearable style="width: 140px">
            <el-option :label="t('status.PENDING')" value="PENDING" />
            <el-option :label="t('status.APPROVED')" value="APPROVED" />
            <el-option :label="t('status.REJECTED')" value="REJECTED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadFinances">{{ t('common.search') }}</el-button>
          <el-button @click="resetSearch">{{ t('common.reset') }}</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="warm-card" style="margin-top: 20px;">
      <el-table :data="financeList" stripe style="width: 100%">
        <el-table-column prop="category" :label="t('finances.category')" width="120">
          <template #default="{ row }">{{ getCategoryText(row.category) }}</template>
        </el-table-column>
        <el-table-column prop="amount" :label="t('finances.amount')" width="120">
          <template #default="{ row }">
            <span :style="{ color: row.type === 'EXPENSE' ? '#C77B5C' : '#8BA888' }">
              {{ row.type === 'EXPENSE' ? '-' : '+' }}¥{{ row.amount }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="type" :label="t('common.status')" width="80">
          <template #default="{ row }">
            <el-tag :type="row.type === 'EXPENSE' ? 'danger' : 'success'" size="small">
              {{ row.type === 'EXPENSE' ? t('finances.expense') : t('finances.budget') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" :label="t('clubs.description')" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" :label="t('common.status')" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="t('common.actions')" width="160">
          <template #default="{ row }">
            <el-button 
              v-if="row.status === 'PENDING' && userStore.isAdmin()" 
              type="success" link size="small" 
              @click="approveFinance(row, 'APPROVED')"
            >{{ t('finances.approval') }}</el-button>
            <el-button 
              v-if="row.status === 'PENDING' && userStore.isAdmin()" 
              type="danger" link size="small" 
              @click="approveFinance(row, 'REJECTED')"
            >{{ t('common.reject') || '驳回' }}</el-button>
            <el-button type="primary" link size="small" @click="viewDetail(row)">{{ t('common.detail') }}</el-button>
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
        @current-change="loadFinances"
      />
    </div>
    
    <el-dialog v-model="showCreateDialog" title="新建经费记录" width="500px">
      <el-form :model="newFinance" label-position="top">
        <el-form-item label="类型">
          <el-select v-model="newFinance.type" style="width: 100%">
            <el-option label="预算" value="BUDGET" />
            <el-option label="支出" value="EXPENSE" />
          </el-select>
        </el-form-item>
        <el-form-item label="科目">
          <el-select v-model="newFinance.category" style="width: 100%">
            <el-option label="物料费" value="MATERIAL" />
            <el-option label="宣传费" value="PUBLISH" />
            <el-option label="交通费" value="TRANSPORT" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属社团">
          <el-select v-model="newFinance.clubId" style="width: 100%">
            <el-option v-for="club in clubList" :key="club.clubId" :label="club.name" :value="club.clubId" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联活动 (可选)">
          <el-select v-model="newFinance.activityId" clearable style="width: 100%">
            <el-option v-for="act in activityList" :key="act.activityId" :label="act.name" :value="act.activityId" />
          </el-select>
        </el-form-item>
        <el-form-item label="金额">
          <el-input-number v-model="newFinance.amount" :min="0" :step="100" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="newFinance.description" type="textarea" :rows="3" placeholder="请输入经费说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="createFinance">提交</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="showDetailDialog" title="经费详情" width="500px">
      <el-descriptions v-if="currentDetail" :column="1" border>
        <el-descriptions-item label="类型">{{ currentDetail.type === 'EXPENSE' ? '支出' : '预算' }}</el-descriptions-item>
        <el-descriptions-item label="科目">{{ getCategoryText(currentDetail.category) }}</el-descriptions-item>
        <el-descriptions-item label="金额">¥{{ currentDetail.amount }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTagType(currentDetail.status)">{{ getStatusText(currentDetail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="说明">{{ currentDetail.description }}</el-descriptions-item>
        <el-descriptions-item v-if="currentDetail.rejectReason" label="驳回原因">
          <span style="color: var(--warm-red)">{{ currentDetail.rejectReason }}</span>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Download } from '@element-plus/icons-vue'
import { financeApi, clubApi, activityApi } from '../api'
import { useUserStore } from '../stores/user'
import { exportFinances } from '../utils/export'
import { useOperationLogStore } from '../stores/operationLog'

const userStore = useUserStore()
const { t } = useI18n()
const logStore = useOperationLogStore()

const financeList = ref([])
const clubList = ref([])
const activityList = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const showCreateDialog = ref(false)
const showDetailDialog = ref(false)
const currentDetail = ref(null)

const searchForm = ref({ type: '', status: '' })

const newFinance = ref({
  type: 'EXPENSE',
  category: 'OTHER',
  clubId: null,
  activityId: null,
  amount: 0,
  description: ''
})

const loadFinances = async () => {
  try {
    const res = await financeApi.getList({
      page: currentPage.value,
      size: pageSize.value,
      type: searchForm.value.type || undefined,
      status: searchForm.value.status || undefined
    })
    financeList.value = res.data?.records || []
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

const loadActivities = async () => {
  try {
    const res = await activityApi.getList({ page: 1, size: 100 })
    activityList.value = res.data?.records || []
  } catch (e) {
    console.error(e)
  }
}

const resetSearch = () => {
  searchForm.value = { type: '', status: '' }
  currentPage.value = 1
  loadFinances()
}

const createFinance = async () => {
  try {
    await financeApi.create(newFinance.value)
    ElMessage.success(t('common.success'))
    logStore.addLog('创建', `创建经费记录：${newFinance.value.category}`)
    showCreateDialog.value = false
    newFinance.value = { type: 'EXPENSE', category: 'OTHER', clubId: null, activityId: null, amount: 0, description: '' }
    loadFinances()
  } catch (e) {
    console.error(e)
  }
}

const handleExport = () => {
  exportFinances(financeList.value)
  logStore.addLog('导出', '导出经费报表')
}

const approveFinance = async (row, status) => {
  try {
    await ElMessageBox.confirm(`${t('common.confirm')}?`, t('common.confirm'), {
      type: 'warning'
    })
    const reason = status === 'REJECTED' ? await promptRejectReason() : ''
    await financeApi.approve(row.financeId, status, reason, userStore.user?.userId)
    ElMessage.success(t('common.success'))
    logStore.addLog('审核', `${status === 'APPROVED' ? '核准' : '驳回'}经费记录：${row.category}`)
    loadFinances()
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

const viewDetail = (row) => {
  currentDetail.value = row
  showDetailDialog.value = true
}

const getCategoryText = (category) => {
  const map = { MATERIAL: '物料费', PUBLISH: '宣传费', TRANSPORT: '交通费', OTHER: '其他' }
  return map[category] || category
}

const getStatusTagType = (status) => {
  const map = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { PENDING: '待审批', APPROVED: '已核准', REJECTED: '已驳回' }
  return map[status] || status
}

onMounted(() => {
  loadClubs()
  loadActivities()
  loadFinances()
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
</style>
