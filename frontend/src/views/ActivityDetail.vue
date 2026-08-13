<template>
  <div class="activity-detail" v-if="detail">
    <div class="page-header">
      <el-button @click="$router.back()" :icon="ArrowLeft">返回</el-button>
      <h1 class="page-title">{{ detail.name }}</h1>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="16">
        <div class="warm-card">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="活动名称">{{ detail.name }}</el-descriptions-item>
            <el-descriptions-item label="所属社团">{{ detail.clubName }}</el-descriptions-item>
            <el-descriptions-item label="活动类别">
              {{ getCategoryText(detail.category) }}
            </el-descriptions-item>
            <el-descriptions-item label="活动状态">
              <el-tag :type="getStatusTagType(detail.status)">{{ getStatusText(detail.status) }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="开始时间">{{ formatDate(detail.startTime) }}</el-descriptions-item>
            <el-descriptions-item label="结束时间">{{ formatDate(detail.endTime) }}</el-descriptions-item>
            <el-descriptions-item label="预算金额">¥{{ detail.budget?.toLocaleString() || '0' }}</el-descriptions-item>
            <el-descriptions-item label="参与人数">{{ detail.participantCount || 0 }}</el-descriptions-item>
            <el-descriptions-item label="活动描述" :span="2">
              {{ detail.description || '暂无描述' }}
            </el-descriptions-item>
            <el-descriptions-item label="驳回意见" :span="2" v-if="detail.rejectReason">
              <span style="color: var(--warm-red)">{{ detail.rejectReason }}</span>
            </el-descriptions-item>
          </el-descriptions>
          
          <div class="action-buttons" v-if="canEdit">
            <el-button type="primary" @click="editActivity">编辑活动</el-button>
            <el-button type="success" @click="submitForApproval" v-if="detail.status === 'DRAFT'">提交审批</el-button>
            <el-button type="danger" @click="deleteActivity">删除活动</el-button>
          </div>
          
          <div class="approval-section" v-if="userStore.isAdmin() && detail.status !== 'APPROVED'">
            <h3>审批操作</h3>
            <el-form :model="approvalForm" label-position="top">
              <el-form-item label="驳回原因" v-if="approvalForm.status === 'REJECTED'">
                <el-input v-model="approvalForm.rejectReason" type="textarea" :rows="3" placeholder="请输入驳回原因" />
              </el-form-item>
              <div class="approval-buttons">
                <el-button type="success" @click="approveActivity('APPROVED')">通过</el-button>
                <el-button type="danger" @click="approveActivity('REJECTED')">驳回</el-button>
              </div>
            </el-form>
          </div>
        </div>
      </el-col>
      
      <el-col :span="8">
        <div class="warm-card">
          <h3>活动进度</h3>
          <el-steps :active="activeStep" finish-status="success" align-center>
            <el-step title="创建" />
            <el-step title="提交审批" />
            <el-step title="审核中" />
            <el-step title="审批完成" />
          </el-steps>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { activityApi } from '../api'
import { useUserStore } from '../stores/user'

const route = useRoute()
const userStore = useUserStore()
const detail = ref(null)

const approvalForm = ref({
  status: 'APPROVED',
  rejectReason: ''
})

const canEdit = computed(() => {
  return userStore.isLeader() && ['DRAFT', 'REJECTED'].includes(detail.value?.status)
})

const activeStep = computed(() => {
  const status = detail.value?.status
  const steps = { DRAFT: 0, PENDING_REVIEW: 2, PENDING_APPROVED: 2, APPROVED: 4, REJECTED: 2 }
  return steps[status] ?? 0
})

const loadDetail = async () => {
  try {
    const res = await activityApi.getDetail(route.params.id)
    detail.value = res.data
  } catch (e) {
    console.error(e)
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
  return new Date(dateStr).toLocaleString('zh-CN')
}

const editActivity = () => {
  ElMessage.info('编辑功能开发中')
}

const submitForApproval = async () => {
  try {
    await ElMessageBox.confirm('确定提交审批吗？')
    await activityApi.approve(detail.value.activityId, 'PENDING_REVIEW')
    ElMessage.success('已提交审批')
    loadDetail()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const deleteActivity = async () => {
  try {
    await ElMessageBox.confirm('确定删除此活动吗？', '警告', { type: 'warning' })
    await activityApi.delete(detail.value.activityId)
    ElMessage.success('删除成功')
    window.history.back()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const approveActivity = async (status) => {
  try {
    await ElMessageBox.confirm(`确定${status === 'APPROVED' ? '通过' : '驳回'}此活动吗？`)
    await activityApi.approve(detail.value.activityId, status, approvalForm.value.rejectReason)
    ElMessage.success('操作成功')
    loadDetail()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.action-buttons {
  display: flex;
  gap: 12px;
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid var(--warm-border);
}

.approval-section {
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid var(--warm-border);
}

.approval-section h3 {
  margin: 0 0 16px 0;
  color: var(--warm-brown);
}

.approval-buttons {
  display: flex;
  gap: 12px;
}

:deep(.el-descriptions__label) {
  background: var(--warm-cream) !important;
  color: var(--warm-brown) !important;
}
</style>
