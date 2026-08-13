<template>
  <div class="dashboard">
    <div class="welcome-section">
      <h1 class="page-title">{{ t('dashboard.welcome') }}，{{ userStore.user?.name }}！</h1>
      <p class="welcome-text">{{ getRoleText(userStore.user?.role) }} · {{ t('dashboard.haveNiceDay') }}</p>
    </div>

    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: linear-gradient(135deg, #E8A87C, #C77B5C);">
            <el-icon :size="28"><OfficeBuilding /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.clubCount }}</div>
            <div class="stat-label">{{ t('dashboard.clubCount') }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: linear-gradient(135deg, #8BA888, #6B8EAB);">
            <el-icon :size="28"><Calendar /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.activityCount }}</div>
            <div class="stat-label">{{ t('dashboard.activityCount') }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: linear-gradient(135deg, #D4C5B0, #8B7355);">
            <el-icon :size="28"><Location /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.venueCount }}</div>
            <div class="stat-label">{{ t('dashboard.venueCount') }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: linear-gradient(135deg, #C77B5C, #C75B5B);">
            <el-icon :size="28"><Bell /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.unreadCount }}</div>
            <div class="stat-label">{{ t('dashboard.unreadCount') }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="charts-row">
      <el-col :span="12">
        <div class="warm-card chart-card">
          <h3 class="chart-title">{{ t('dashboard.activityTrend') || '活动趋势' }}</h3>
          <div ref="trendChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="warm-card chart-card">
          <h3 class="chart-title">{{ t('dashboard.clubCategory') || '社团类别分布' }}</h3>
          <div ref="pieChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="charts-row">
      <el-col :span="12">
        <div class="warm-card chart-card">
          <h3 class="chart-title">{{ t('dashboard.activityStatus') || '活动状态分布' }}</h3>
          <div ref="statusChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="warm-card chart-card">
          <h3 class="chart-title">{{ t('dashboard.budgetOverview') || '经费概览' }}</h3>
          <div ref="budgetChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="content-row">
      <el-col :span="16">
        <div class="warm-card">
          <h2 class="section-title">{{ t('dashboard.recentActivity') }}</h2>
          <el-table :data="recentActivities" style="width: 100%" stripe>
            <el-table-column prop="name" :label="t('activities.activityName')" min-width="180" />
            <el-table-column prop="clubName" :label="t('nav.clubs')" width="120" />
            <el-table-column prop="startTime" :label="t('activities.startTime')" width="160">
              <template #default="{ row }">
                {{ formatDate(row.startTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" :label="t('dashboard.status')" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusTagType(row.status)" size="small">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column :label="t('common.actions')" width="80">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="viewActivity(row)">{{ t('common.detail') }}</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>

      <el-col :span="8">
        <div class="warm-card">
          <h2 class="section-title">{{ t('dashboard.quickActions') }}</h2>
          <div class="quick-actions">
            <div class="action-item" @click="$router.push('/clubs')">
              <el-icon :size="24"><OfficeBuilding /></el-icon>
              <span>{{ t('dashboard.clubManage') }}</span>
            </div>
            <div class="action-item" @click="$router.push('/activities')">
              <el-icon :size="24"><Calendar /></el-icon>
              <span>{{ t('dashboard.activityCreate') }}</span>
            </div>
            <div class="action-item" @click="$router.push('/venues')">
              <el-icon :size="24"><Location /></el-icon>
              <span>{{ t('dashboard.venueReserve') }}</span>
            </div>
            <div class="action-item" @click="$router.push('/finances')">
              <el-icon :size="24"><Money /></el-icon>
              <span>{{ t('dashboard.financeReport') }}</span>
            </div>
          </div>
        </div>

        <div class="warm-card" style="margin-top: 20px;">
          <h2 class="section-title">{{ t('dashboard.myMessages') }}</h2>
          <div v-if="recentMessages.length === 0" class="empty-tip">{{ t('dashboard.noMessages') }}</div>
          <div v-else class="message-list">
            <div v-for="msg in recentMessages" :key="msg.messageId" class="message-item">
              <div class="message-title">{{ msg.title }}</div>
              <div class="message-preview">{{ msg.content }}</div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import * as echarts from 'echarts'
import { OfficeBuilding, Calendar, Location, Bell } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { clubApi, activityApi, venueApi, messageApi, financeApi } from '../api'

const router = useRouter()
const userStore = useUserStore()
const { t, locale } = useI18n()

const stats = ref({
  clubCount: 0,
  activityCount: 0,
  venueCount: 0,
  unreadCount: 0
})

const recentActivities = ref([])
const recentMessages = ref([])

const trendChartRef = ref(null)
const pieChartRef = ref(null)
const statusChartRef = ref(null)
const budgetChartRef = ref(null)

let trendChart = null
let pieChart = null
let statusChart = null
let budgetChart = null

const warmColors = ['#E8A87C', '#8BA888', '#D4C5B0', '#C77B5C', '#6B8EAB', '#C75B5B', '#8B7355', '#6B5D4E']

const initCharts = async () => {
  await nextTick()
  if (trendChartRef.value) {
    trendChart = echarts.init(trendChartRef.value)
  }
  if (pieChartRef.value) {
    pieChart = echarts.init(pieChartRef.value)
  }
  if (statusChartRef.value) {
    statusChart = echarts.init(statusChartRef.value)
  }
  if (budgetChartRef.value) {
    budgetChart = echarts.init(budgetChartRef.value)
  }
  updateCharts()
}

const updateCharts = async () => {
  try {
    const [clubsRes, activitiesRes, financesRes] = await Promise.all([
      clubApi.getList(),
      activityApi.getList({ page: 1, size: 100 }),
      financeApi.getList({ page: 1, size: 100 })
    ])

    const clubs = clubsRes.data || []
    const activities = activitiesRes.data?.records || []
    const finances = financesRes.data?.records || []

    if (trendChart) {
      const monthlyData = getMonthlyActivityData(activities)
      trendChart.setOption({
        tooltip: { trigger: 'axis' },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: { type: 'category', data: monthlyData.months, boundaryGap: false },
        yAxis: { type: 'value' },
        series: [{
          name: locale.value === 'zh' ? '活动数量' : 'Activities',
          type: 'line',
          data: monthlyData.counts,
          smooth: true,
          areaStyle: { color: 'rgba(231, 168, 124, 0.3)' },
          lineStyle: { color: '#E8A87C', width: 3 },
          itemStyle: { color: '#E8A87C' }
        }]
      })
    }

    if (pieChart) {
      const categoryData = getCategoryData(clubs)
      pieChart.setOption({
        tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
        legend: { bottom: '0%', left: 'center' },
        series: [{
          name: locale.value === 'zh' ? '社团类别' : 'Category',
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
          label: { show: false, position: 'center' },
          emphasis: { label: { show: true, fontSize: 16, fontWeight: 'bold' } },
          labelLine: { show: false },
          data: categoryData
        }],
        color: warmColors
      })
    }

    if (statusChart) {
      const statusData = getStatusData(activities)
      statusChart.setOption({
        tooltip: { trigger: 'item' },
        legend: { orient: 'vertical', right: '5%', top: 'center' },
        series: [{
          name: locale.value === 'zh' ? '活动状态' : 'Status',
          type: 'pie',
          radius: ['0%', '60%'],
          center: ['40%', '50%'],
          data: statusData,
          emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' } }
        }],
        color: ['#8BA888', '#E8A87C', '#D4C5B0', '#6B8EAB', '#C77B5C']
      })
    }

    if (budgetChart) {
      const budgetData = getBudgetData(finances)
      budgetChart.setOption({
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: { type: 'category', data: budgetData.categories },
        yAxis: { type: 'value' },
        series: [
          {
            name: locale.value === 'zh' ? '预算' : 'Budget',
            type: 'bar',
            data: budgetData.budgets,
            itemStyle: { color: '#8BA888', borderRadius: [4, 4, 0, 0] }
          },
          {
            name: locale.value === 'zh' ? '支出' : 'Expense',
            type: 'bar',
            data: budgetData.expenses,
            itemStyle: { color: '#C77B5C', borderRadius: [4, 4, 0, 0] }
          }
        ]
      })
    }
  } catch (e) {
    console.error('Chart update error:', e)
  }
}

const getMonthlyActivityData = (activities) => {
  const monthMap = {}
  const now = new Date()
  for (let i = 5; i >= 0; i--) {
    const date = new Date(now.getFullYear(), now.getMonth() - i, 1)
    const key = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`
    monthMap[key] = 0
  }
  activities.forEach(a => {
    if (a.startTime) {
      const date = new Date(a.startTime)
      const key = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`
      if (monthMap[key] !== undefined) {
        monthMap[key]++
      }
    }
  })
  return {
    months: Object.keys(monthMap).map(k => {
      const [y, m] = k.split('-')
      return locale.value === 'zh' ? `${m}月` : `${m}`
    }),
    counts: Object.values(monthMap)
  }
}

const getCategoryData = (clubs) => {
  const categoryMap = {}
  const labels = {
    SCHOOL: locale.value === 'zh' ? '校级' : 'School',
    COLLEGE: locale.value === 'zh' ? '院级' : 'College',
    CLUB: locale.value === 'zh' ? '社团' : 'Club'
  }
  clubs.forEach(c => {
    const cat = c.category || 'CLUB'
    categoryMap[cat] = (categoryMap[cat] || 0) + 1
  })
  return Object.entries(categoryMap).map(([key, value]) => ({
    name: labels[key] || key,
    value
  }))
}

const getStatusData = (activities) => {
  const statusMap = {}
  const labels = {
    DRAFT: locale.value === 'zh' ? '草稿' : 'Draft',
    PENDING_REVIEW: locale.value === 'zh' ? '审核中' : 'Reviewing',
    PENDING_APPROVED: locale.value === 'zh' ? '待审批' : 'Pending',
    APPROVED: locale.value === 'zh' ? '已通过' : 'Approved',
    REJECTED: locale.value === 'zh' ? '已驳回' : 'Rejected'
  }
  activities.forEach(a => {
    const status = a.status || 'DRAFT'
    statusMap[status] = (statusMap[status] || 0) + 1
  })
  return Object.entries(statusMap).map(([key, value]) => ({
    name: labels[key] || key,
    value
  }))
}

const getBudgetData = (finances) => {
  const categoryMap = {}
  finances.forEach(f => {
    const cat = f.category || 'OTHER'
    if (!categoryMap[cat]) {
      categoryMap[cat] = { budget: 0, expense: 0 }
    }
    if (f.type === 'BUDGET') {
      categoryMap[cat].budget += f.amount || 0
    } else {
      categoryMap[cat].expense += f.amount || 0
    }
  })
  const catLabels = {
    ACTIVITY: locale.value === 'zh' ? '活动经费' : 'Activity',
    EQUIPMENT: locale.value === 'zh' ? '设备采购' : 'Equipment',
    TRAVEL: locale.value === 'zh' ? '差旅费用' : 'Travel',
    OTHER: locale.value === 'zh' ? '其他' : 'Other'
  }
  const categories = Object.keys(categoryMap)
  return {
    categories: categories.map(c => catLabels[c] || c),
    budgets: categories.map(c => categoryMap[c].budget),
    expenses: categories.map(c => categoryMap[c].expense)
  }
}

const loadStats = async () => {
  try {
    const [clubsRes, activitiesRes, venuesRes, messagesRes] = await Promise.all([
      clubApi.getList(),
      activityApi.getList({ page: 1, size: 5 }),
      venueApi.getList(),
      messageApi.getUnreadCount()
    ])
    stats.value.clubCount = clubsRes.data?.length || 0
    stats.value.activityCount = activitiesRes.data?.total || 0
    stats.value.venueCount = venuesRes.data?.length || 0
    stats.value.unreadCount = messagesRes.data || 0
    recentActivities.value = activitiesRes.data?.records || []
  } catch (e) {
    console.error(e)
  }
}

const loadMessages = async () => {
  try {
    const res = await messageApi.getList({ page: 1, size: 5 })
    recentMessages.value = res.data?.records || []
  } catch (e) {
    console.error(e)
  }
}

const getRoleText = (role) => {
  const key = `roles.${role}`
  const translated = t(key)
  return translated === key ? t('common.user') || 'User' : translated
}

const getStatusTagType = (status) => {
  const map = {
    DRAFT: 'info',
    PENDING_REVIEW: 'warning',
    PENDING_APPROVED: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const key = `status.${status}`
  const translated = t(key)
  return translated === key ? status : translated
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  const localeStr = locale.value === 'zh' ? 'zh-CN' : 'en-US'
  return date.toLocaleString(localeStr, {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const viewActivity = (row) => {
  router.push(`/activities/${row.activityId}`)
}

const handleResize = () => {
  trendChart?.resize()
  pieChart?.resize()
  statusChart?.resize()
  budgetChart?.resize()
}

onMounted(async () => {
  loadStats()
  loadMessages()
  await initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  pieChart?.dispose()
  statusChart?.dispose()
  budgetChart?.dispose()
})</script>

<style scoped>
.welcome-section {
  margin-bottom: 24px;
}

.welcome-text {
  color: var(--warm-text-light);
  margin: 0;
  font-size: 14px;
}

.stats-row {
  margin-bottom: 24px;
}

.stat-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  border: 1px solid var(--warm-border);
  box-shadow: 0 2px 12px rgba(93, 78, 55, 0.06);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.stat-info {
  flex: 1;
}

.charts-row {
  margin-bottom: 24px;
}

.chart-card {
  padding: 20px;
}

.chart-title {
  font-size: 16px;
  color: var(--warm-brown);
  margin: 0 0 12px 0;
}

.chart-container {
  width: 100%;
  height: 280px;
}

.content-row {
  margin-bottom: 24px;
}

.section-title {
  font-size: 18px;
  color: var(--warm-brown);
  margin: 0 0 16px 0;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px;
  background: var(--warm-cream);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
  color: var(--warm-brown);
}

.action-item:hover {
  background: var(--warm-beige);
  transform: translateY(-2px);
}

.action-item span {
  font-size: 13px;
}

.empty-tip {
  text-align: center;
  color: var(--warm-text-light);
  padding: 24px 0;
}

.message-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.message-item {
  padding: 12px;
  background: var(--warm-cream);
  border-radius: 8px;
  cursor: pointer;
}

.message-title {
  font-weight: 500;
  color: var(--warm-brown);
  margin-bottom: 4px;
}

.message-preview {
  font-size: 13px;
  color: var(--warm-text-light);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
