<template>
  <div class="club-detail" v-if="detail">
    <div class="page-header">
      <el-button @click="$router.back()" :icon="ArrowLeft">返回</el-button>
      <h1 class="page-title">{{ detail.name }}</h1>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="16">
        <div class="warm-card">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="社团名称">{{ detail.name }}</el-descriptions-item>
            <el-descriptions-item label="社团类别">
              <el-tag :type="getCategoryTagType(detail.category)">
                {{ getCategoryText(detail.category) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="挂靠单位">{{ detail.department || '-' }}</el-descriptions-item>
            <el-descriptions-item label="年度经费">¥{{ detail.annualBudget?.toLocaleString() || '0' }}</el-descriptions-item>
            <el-descriptions-item label="成员数量">{{ detail.memberCount || 0 }} 人</el-descriptions-item>
            <el-descriptions-item label="社团状态">
              <el-tag :type="detail.status === 'ACTIVE' ? 'success' : 'danger'">
                {{ detail.status === 'ACTIVE' ? '正常' : '已注销' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="社团简介" :span="2">
              {{ detail.description || '暂无简介' }}
            </el-descriptions-item>
          </el-descriptions>
          
          <div class="action-section">
            <el-button type="primary" @click="editClub">编辑信息</el-button>
            <el-button type="success" @click="joinClub">申请加入</el-button>
          </div>
        </div>
      </el-col>
      
      <el-col :span="8">
        <div class="warm-card">
          <h3>社团图标</h3>
          <div class="club-logo" :style="{ background: getClubColor(detail.category) }">
            {{ detail.name?.[0] }}
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { clubApi } from '../api'

const route = useRoute()
const detail = ref(null)

const loadDetail = async () => {
  try {
    const res = await clubApi.getDetail(route.params.id)
    detail.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const editClub = () => {
  ElMessage.info('编辑功能开发中')
}

const joinClub = () => {
  ElMessage.success('申请已提交，请等待审核')
}

const getCategoryText = (category) => {
  const map = { SCHOOL: '校级', COLLEGE: '院级', CLUB: '社团' }
  return map[category] || category
}

const getCategoryTagType = (category) => {
  const map = { SCHOOL: 'warning', COLLEGE: 'success', CLUB: 'info' }
  return map[category] || 'info'
}

const getClubColor = (category) => {
  const map = {
    SCHOOL: 'linear-gradient(135deg, #E8A87C, #C77B5C)',
    COLLEGE: 'linear-gradient(135deg, #8BA888, #6B8EAB)',
    CLUB: 'linear-gradient(135deg, #D4C5B0, #8B7355)'
  }
  return map[category] || map.CLUB
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.action-section {
  display: flex;
  gap: 12px;
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid var(--warm-border);
}

.club-logo {
  width: 120px;
  height: 120px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 48px;
  font-weight: 600;
  margin: 16px auto;
}

:deep(.el-descriptions__label) {
  background: var(--warm-cream) !important;
  color: var(--warm-brown) !important;
}
</style>
