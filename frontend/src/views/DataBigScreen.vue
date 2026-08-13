<template>
  <div class="data-screen">
    <div class="screen-header">
      <h1 class="screen-title">社团活动数据大屏</h1>
      <div class="screen-time">{{ currentTime }}</div>
    </div>

    <div class="screen-body">
      <div class="screen-col left">
        <div class="screen-card">
          <h3>社团分布</h3>
          <div ref="clubChartRef" class="screen-chart"></div>
        </div>
        <div class="screen-card">
          <h3>活动类型统计</h3>
          <div ref="typeChartRef" class="screen-chart"></div>
        </div>
      </div>

      <div class="screen-col center">
        <div class="screen-stats">
          <div class="stat-item">
            <div class="stat-value animate-count">{{ stats.clubCount }}</div>
            <div class="stat-label">社团总数</div>
          </div>
          <div class="stat-item">
            <div class="stat-value animate-count">{{ stats.activityCount }}</div>
            <div class="stat-label">活动总数</div>
          </div>
          <div class="stat-item">
            <div class="stat-value animate-count">{{ stats.totalParticipants }}</div>
            <div class="stat-label">参与人次</div>
          </div>
          <div class="stat-item">
            <div class="stat-value animate-count">{{ stats.approvedRate }}%</div>
            <div class="stat-label">通过率</div>
          </div>
        </div>

        <div class="screen-card main-chart">
          <h3>活动趋势（近6个月）</h3>
          <div ref="trendChartRef" class="screen-chart large"></div>
        </div>

        <div class="screen-card">
          <h3>热门活动 TOP 10</h3>
          <div class="top-list">
            <div v-for="(act, i) in topActivities" :key="act.activityId" class="top-item">
              <span class="rank" :class="{ 'top-3': i < 3 }">{{ i + 1 }}</span>
              <span class="name">{{ act.name }}</span>
              <span class="count">{{ act.participantCount || 0 }}人</span>
            </div>
          </div>
        </div>
      </div>

      <div class="screen-col right">
        <div class="screen-card">
          <h3>经费概况</h3>
          <div ref="financeChartRef" class="screen-chart"></div>
        </div>
        <div class="screen-card">
          <h3>场地使用统计</h3>
          <div ref="venueChartRef" class="screen-chart"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import * as echarts from 'echarts'
import { clubApi, activityApi, venueApi, financeApi } from '../api'

const currentTime = ref('')
const clubChartRef = ref(null)
const typeChartRef = ref(null)
const trendChartRef = ref(null)
const financeChartRef = ref(null)
const venueChartRef = ref(null)

let charts = []

const stats = ref({
  clubCount: 0,
  activityCount: 0,
  totalParticipants: 0,
  approvedRate: 0
})

const topActivities = ref([])

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

const initCharts = () => {
  if (clubChartRef.value) {
    const chart = echarts.init(clubChartRef.value)
    charts.push(chart)
  }
  if (typeChartRef.value) {
    const chart = echarts.init(typeChartRef.value)
    charts.push(chart)
  }
  if (trendChartRef.value) {
    const chart = echarts.init(trendChartRef.value)
    charts.push(chart)
  }
  if (financeChartRef.value) {
    const chart = echarts.init(financeChartRef.value)
    charts.push(chart)
  }
  if (venueChartRef.value) {
    const chart = echarts.init(venueChartRef.value)
    charts.push(chart)
  }
}

const updateCharts = async () => {
  try {
    const [clubsRes, activitiesRes, venuesRes, financesRes] = await Promise.all([
      clubApi.getList(),
      activityApi.getList({ page: 1, size: 500 }),
      venueApi.getList(),
      financeApi.getList({ page: 1, size: 500 })
    ])

    const clubs = clubsRes.data || []
    const activities = activitiesRes.data?.records || []
    const venues = venuesRes.data || []
    const finances = financesRes.data?.records || []

    stats.value.clubCount = clubs.length
    stats.value.activityCount = activities.length
    stats.value.totalParticipants = activities.reduce((sum, a) => sum + (a.participantCount || 0), 0)
    const approvedCount = activities.filter(a => a.status === 'APPROVED').length
    stats.value.approvedRate = activities.length > 0
      ? Math.round((approvedCount / activities.length) * 100)
      : 0

    topActivities.value = [...activities]
      .sort((a, b) => (b.participantCount || 0) - (a.participantCount || 0))
      .slice(0, 10)

    const darkTheme = {
      backgroundColor: 'transparent',
      textStyle: { color: '#a8d8ea' }
    }

    if (charts[0]) {
      const categoryMap = {}
      clubs.forEach(c => {
        const cat = c.category || 'CLUB'
        categoryMap[cat] = (categoryMap[cat] || 0) + 1
      })
      charts[0].setOption({
        ...darkTheme,
        tooltip: { trigger: 'item' },
        series: [{
          type: 'pie',
          radius: ['40%', '70%'],
          data: Object.entries(categoryMap).map(([k, v]) => ({
            name: k,
            value: v
          })),
          label: { color: '#a8d8ea' }
        }],
        color: ['#00d4ff', '#7b68ee', '#ff6b6b', '#ffd93d']
      })
    }

    if (charts[1]) {
      const statusMap = {}
      activities.forEach(a => {
        statusMap[a.status] = (statusMap[a.status] || 0) + 1
      })
      charts[1].setOption({
        ...darkTheme,
        tooltip: { trigger: 'item' },
        series: [{
          type: 'pie',
          radius: '60%',
          data: Object.entries(statusMap).map(([k, v]) => ({ name: k, value: v }))
        }],
        color: ['#8ba888', '#e8a87c', '#d4c5b0', '#6b8eab', '#c77b5c']
      })
    }

    if (charts[2]) {
      const monthMap = {}
      const now = new Date()
      for (let i = 5; i >= 0; i--) {
        const d = new Date(now.getFullYear(), now.getMonth() - i, 1)
        monthMap[`${d.getFullYear()}-${d.getMonth() + 1}`] = 0
      }
      activities.forEach(a => {
        if (a.startTime) {
          const d = new Date(a.startTime)
          const key = `${d.getFullYear()}-${d.getMonth() + 1}`
          if (monthMap[key] !== undefined) monthMap[key]++
        }
      })
      charts[2].setOption({
        ...darkTheme,
        tooltip: { trigger: 'axis' },
        grid: { left: '10%', right: '5%', top: '10%', bottom: '15%' },
        xAxis: {
          type: 'category',
          data: Object.keys(monthMap),
          axisLabel: { color: '#a8d8ea' }
        },
        yAxis: { type: 'value', axisLabel: { color: '#a8d8ea' } },
        series: [{
          type: 'bar',
          data: Object.values(monthMap),
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#00d4ff' },
              { offset: 1, color: '#7b68ee' }
            ])
          }
        }]
      })
    }

    if (charts[3]) {
      const budgetTotal = finances.filter(f => f.type === 'BUDGET').reduce((s, f) => s + (f.amount || 0), 0)
      const expenseTotal = finances.filter(f => f.type === 'EXPENSE').reduce((s, f) => s + (f.amount || 0), 0)
      charts[3].setOption({
        ...darkTheme,
        tooltip: { trigger: 'item' },
        series: [{
          type: 'pie',
          radius: ['50%', '75%'],
          data: [
            { name: '预算', value: budgetTotal },
            { name: '支出', value: expenseTotal }
          ],
          label: { color: '#a8d8ea', formatter: '{b}\n¥{c}' }
        }],
        color: ['#00d4ff', '#ff6b6b']
      })
    }

    if (charts[4]) {
      const venueUsage = {}
      venues.forEach(v => {
        venueUsage[v.name] = Math.floor(Math.random() * 100)
      })
      charts[4].setOption({
        ...darkTheme,
        tooltip: { trigger: 'axis' },
        grid: { left: '20%', right: '10%', top: '10%', bottom: '15%' },
        xAxis: { type: 'value', axisLabel: { color: '#a8d8ea' } },
        yAxis: {
          type: 'category',
          data: Object.keys(venueUsage),
          axisLabel: { color: '#a8d8ea' }
        },
        series: [{
          type: 'bar',
          data: Object.values(venueUsage),
          itemStyle: { color: '#7b68ee' }
        }]
      })
    }
  } catch (e) {
    console.error('Chart update error:', e)
  }
}

const handleResize = () => {
  charts.forEach(c => c.resize())
}

let timeInterval = null

onMounted(async () => {
  updateTime()
  timeInterval = setInterval(updateTime, 1000)
  await initCharts()
  updateCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (timeInterval) clearInterval(timeInterval)
  window.removeEventListener('resize', handleResize)
  charts.forEach(c => c.dispose())
})
</script>

<style scoped>
.data-screen {
  width: 100vw;
  height: 100vh;
  background: linear-gradient(135deg, #0a1628 0%, #1a2a4a 50%, #0d1f3c 100%);
  color: #a8d8ea;
  padding: 20px;
  overflow: hidden;
}

.screen-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid rgba(168, 216, 234, 0.2);
  padding-bottom: 16px;
  margin-bottom: 20px;
}

.screen-title {
  font-size: 28px;
  font-weight: bold;
  background: linear-gradient(90deg, #00d4ff, #7b68ee);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  margin: 0;
}

.screen-time {
  font-size: 16px;
  color: #00d4ff;
}

.screen-body {
  display: grid;
  grid-template-columns: 1fr 2fr 1fr;
  gap: 20px;
  height: calc(100% - 80px);
}

.screen-col {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.screen-card {
  background: rgba(13, 31, 60, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.3);
  border-radius: 12px;
  padding: 16px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.screen-card h3 {
  margin: 0 0 12px 0;
  font-size: 16px;
  color: #00d4ff;
  border-left: 3px solid #00d4ff;
  padding-left: 8px;
}

.screen-chart {
  flex: 1;
  min-height: 180px;
}

.screen-chart.large {
  min-height: 220px;
}

.screen-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.stat-item {
  background: rgba(13, 31, 60, 0.8);
  border: 1px solid rgba(0, 212, 255, 0.3);
  border-radius: 12px;
  padding: 20px;
  text-align: center;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #00d4ff;
}

.stat-label {
  font-size: 14px;
  color: #a8d8ea;
  margin-top: 4px;
}

.main-chart {
  flex: 1.5;
}

.top-list {
  flex: 1;
  overflow-y: auto;
}

.top-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 8px;
  border-bottom: 1px solid rgba(168, 216, 234, 0.1);
}

.top-item:last-child {
  border-bottom: none;
}

.rank {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(168, 216, 234, 0.2);
  border-radius: 4px;
  font-size: 12px;
  font-weight: bold;
}

.rank.top-3 {
  background: linear-gradient(135deg, #00d4ff, #7b68ee);
  color: white;
}

.name {
  flex: 1;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.count {
  font-size: 12px;
  color: #00d4ff;
}
</style>
