<template>
  <div class="clubs-page">
    <div class="page-header">
      <h1 class="page-title">{{ t('clubs.title') }}</h1>
      <div class="header-actions">
        <el-button @click="handleExport" :icon="Download">
          {{ t('common.export') }}
        </el-button>
        <el-button type="primary" @click="showCreateDialog = true">
          <el-icon><Plus /></el-icon>
          {{ t('clubs.createClub') }}
        </el-button>
      </div>
    </div>
    
    <div class="filter-bar warm-card">
      <el-select v-model="filterCategory" :placeholder="t('clubs.category')" clearable style="width: 160px">
        <el-option :label="t('clubs.categorySchool')" value="SCHOOL" />
        <el-option :label="t('clubs.categoryCollege')" value="COLLEGE" />
        <el-option :label="t('clubs.categoryClub')" value="CLUB" />
      </el-select>
      <el-button type="primary" @click="loadClubs">{{ t('common.search') }}</el-button>
      <el-button @click="resetFilter">{{ t('common.reset') }}</el-button>
    </div>
    
    <el-row :gutter="20" class="clubs-grid">
      <el-col :span="8" v-for="club in clubList" :key="club.clubId">
        <div class="club-card" @click="viewClub(club)">
          <div class="club-header">
            <div class="club-icon" :style="{ background: getClubColor(club.category) }">
              {{ club.name?.[0] }}
            </div>
            <el-tag :type="getCategoryTagType(club.category)" size="small">
              {{ getCategoryText(club.category) }}
            </el-tag>
          </div>
          <h3 class="club-name">{{ club.name }}</h3>
          <p class="club-desc">{{ club.description || '暂无简介' }}</p>
          <div class="club-meta">
            <span>🏛 {{ club.department || '-' }}</span>
            <span>💰 ¥{{ club.annualBudget?.toLocaleString() || '0' }}</span>
          </div>
          <div class="club-actions">
            <el-button type="primary" link size="small" @click.stop="viewClub(club)">{{ t('common.detail') }}</el-button>
            <el-button type="primary" link size="small" @click.stop="editClub(club)">{{ t('common.edit') }}</el-button>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <el-empty v-if="clubList.length === 0" :description="t('common.noData')" />
    
    <el-dialog v-model="showCreateDialog" :title="t('clubs.createClub')" width="500px">
      <el-form :model="newClub" label-position="top">
        <el-form-item :label="t('clubs.clubName')">
          <el-input v-model="newClub.name" :placeholder="t('clubs.clubName')" />
        </el-form-item>
        <el-form-item :label="t('clubs.category')">
          <el-select v-model="newClub.category" style="width: 100%">
            <el-option :label="t('clubs.categorySchool')" value="SCHOOL" />
            <el-option :label="t('clubs.categoryCollege')" value="COLLEGE" />
            <el-option :label="t('clubs.categoryClub')" value="CLUB" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('clubs.department')">
          <el-input v-model="newClub.department" placeholder="如: 计算机学院" />
        </el-form-item>
        <el-form-item :label="t('clubs.budget')">
          <el-input-number v-model="newClub.annualBudget" :min="0" :step="1000" style="width: 100%" />
        </el-form-item>
        <el-form-item :label="t('clubs.description')">
          <el-input v-model="newClub.description" type="textarea" :rows="3" :placeholder="t('clubs.description')" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" @click="createClub">{{ t('common.create') }}</el-button>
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
import { clubApi } from '../api'
import { exportClubs } from '../utils/export'
import { useOperationLogStore } from '../stores/operationLog'

const router = useRouter()
const { t } = useI18n()
const logStore = useOperationLogStore()
const clubList = ref([])
const filterCategory = ref('')
const showCreateDialog = ref(false)

const newClub = ref({
  name: '',
  category: 'CLUB',
  department: '',
  annualBudget: 0,
  description: ''
})

const loadClubs = async () => {
  try {
    const res = await clubApi.getList(filterCategory.value || undefined)
    clubList.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const resetFilter = () => {
  filterCategory.value = ''
  loadClubs()
}

const viewClub = (club) => {
  router.push(`/clubs/${club.clubId}`)
}

const editClub = (club) => {
  router.push(`/clubs/${club.clubId}`)
}

const createClub = async () => {
  try {
    await clubApi.create(newClub.value)
    ElMessage.success(t('common.success'))
    logStore.addLog('创建', `创建社团：${newClub.value.name}`)
    showCreateDialog.value = false
    newClub.value = { name: '', category: 'CLUB', department: '', annualBudget: 0, description: '' }
    loadClubs()
  } catch (e) {
    console.error(e)
  }
}

const handleExport = () => {
  exportClubs(clubList.value)
  logStore.addLog('导出', '导出社团列表')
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
  loadClubs()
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

.clubs-grid {
  min-height: 400px;
}

.club-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 20px;
  border: 1px solid var(--warm-border);
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 12px rgba(93, 78, 55, 0.06);
}

.club-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(93, 78, 55, 0.12);
}

.club-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.club-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 20px;
  font-weight: 600;
}

.club-name {
  font-size: 18px;
  color: var(--warm-brown);
  margin: 0 0 8px 0;
}

.club-desc {
  color: var(--warm-text-light);
  font-size: 14px;
  margin: 0 0 16px 0;
  line-height: 1.6;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.club-meta {
  display: flex;
  gap: 20px;
  font-size: 13px;
  color: var(--warm-text-light);
  margin-bottom: 16px;
}

.club-actions {
  display: flex;
  gap: 16px;
  padding-top: 12px;
  border-top: 1px solid var(--warm-border);
}
</style>
