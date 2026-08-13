<template>
  <div class="activity-calendar">
    <div class="calendar-header">
      <el-button-group>
        <el-button @click="prevMonth">
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
        <el-button @click="nextMonth">
          <el-icon><ArrowRight /></el-icon>
        </el-button>
      </el-button-group>
      <h2 class="calendar-title">{{ currentYear }}年{{ currentMonth + 1 }}月</h2>
      <el-radio-group v-model="viewMode" size="small">
        <el-radio-button value="month">{{ t('common.month') || '月' }}</el-radio-button>
        <el-radio-button value="week">{{ t('common.week') || '周' }}</el-radio-button>
      </el-radio-group>
    </div>

    <div v-if="viewMode === 'month'" class="calendar-grid">
      <div class="weekdays">
        <div v-for="day in weekDays" :key="day" class="weekday">{{ day }}</div>
      </div>
      <div class="days">
        <div
          v-for="(day, index) in calendarDays"
          :key="index"
          class="day-cell"
          :class="{
            'other-month': !day.currentMonth,
            'today': day.isToday,
            'has-activity': day.activities.length > 0
          }"
          @click="selectDate(day)"
        >
          <span class="day-number">{{ day.day }}</span>
          <div v-if="day.activities.length > 0" class="activity-dots">
            <span
              v-for="(act, i) in day.activities.slice(0, 3)"
              :key="i"
              class="activity-dot"
              :style="{ backgroundColor: getActivityColor(act.type) }"
            ></span>
          </div>
          <div v-if="day.activities.length > 0" class="activity-count">
            {{ day.activities.length }}
          </div>
        </div>
      </div>
    </div>

    <div v-else class="week-view">
      <div class="week-header">
        <div v-for="(day, i) in weekDays" :key="i" class="week-day-header">
          {{ day }}
        </div>
      </div>
      <div class="week-slots">
        <div
          v-for="(day, dayIndex) in weekDaysData"
          :key="dayIndex"
          class="week-day-column"
        >
          <div
            v-for="hour in 24"
            :key="hour"
            class="time-slot"
          >
            <span class="time-label">{{ hour - 1 }}:00</span>
          </div>
          <div
            v-for="act in day.activities"
            :key="act.activityId"
            class="week-activity"
            :style="getActivityStyle(act)"
            @click.stop="viewActivity(act)"
          >
            {{ act.name }}
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="showDetailDialog" :title="selectedDateLabel" width="400px">
      <div v-if="selectedDateActivities.length === 0" class="empty-activities">
        {{ t('common.noData') || '暂无活动' }}
      </div>
      <div v-else class="activity-list">
        <div
          v-for="act in selectedDateActivities"
          :key="act.activityId"
          class="activity-item"
          @click="viewActivity(act)"
        >
          <div class="activity-color" :style="{ backgroundColor: getActivityColor(act.type) }"></div>
          <div class="activity-info">
            <div class="activity-name">{{ act.name }}</div>
            <div class="activity-time">{{ formatTime(act.startTime) }} - {{ formatTime(act.endTime) }}</div>
          </div>
          <el-tag :type="getStatusTagType(act.status)" size="small">
            {{ getStatusText(act.status) }}
          </el-tag>
        </div>
      </div>
      <template #footer>
        <el-button @click="showDetailDialog = false">{{ t('common.close') || '关闭' }}</el-button>
        <el-button type="primary" @click="createActivity">{{ t('common.create') || '创建活动' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ArrowLeft, ArrowRight } from '@element-plus/icons-vue'
import { activityApi } from '../api'

const emit = defineEmits(['create'])
const router = useRouter()
const { t } = useI18n()

const currentDate = ref(new Date())
const viewMode = ref('month')
const activities = ref([])
const showDetailDialog = ref(false)
const selectedDateActivities = ref([])
const selectedDateLabel = ref('')

const weekDays = computed(() => {
  if (locale.value === 'zh') {
    return ['日', '一', '二', '三', '四', '五', '六']
  }
  return ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat']
})

const locale = ref(localStorage.getItem('language') || 'zh')

const currentYear = computed(() => currentDate.value.getFullYear())
const currentMonth = computed(() => currentDate.value.getMonth())

const calendarDays = computed(() => {
  const year = currentYear.value
  const month = currentMonth.value
  const firstDay = new Date(year, month, 1)
  const lastDay = new Date(year, month + 1, 0)
  const startDayOfWeek = firstDay.getDay()
  const daysInMonth = lastDay.getDate()
  const prevMonthLastDay = new Date(year, month, 0).getDate()

  const days = []
  const today = new Date()

  for (let i = startDayOfWeek - 1; i >= 0; i--) {
    days.push({
      day: prevMonthLastDay - i,
      currentMonth: false,
      isToday: false,
      date: new Date(year, month - 1, prevMonthLastDay - i),
      activities: []
    })
  }

  for (let i = 1; i <= daysInMonth; i++) {
    const isToday = today.getFullYear() === year &&
                    today.getMonth() === month &&
                    today.getDate() === i
    days.push({
      day: i,
      currentMonth: true,
      isToday,
      date: new Date(year, month, i),
      activities: []
    })
  }

  const remainingDays = 42 - days.length
  for (let i = 1; i <= remainingDays; i++) {
    days.push({
      day: i,
      currentMonth: false,
      isToday: false,
      date: new Date(year, month + 1, i),
      activities: []
    })
  }

  activities.value.forEach(act => {
    if (act.startTime) {
      const actDate = new Date(act.startTime)
      const dayIndex = days.findIndex(d =>
        d.date.getFullYear() === actDate.getFullYear() &&
        d.date.getMonth() === actDate.getMonth() &&
        d.date.getDate() === actDate.getDate()
      )
      if (dayIndex !== -1) {
        days[dayIndex].activities.push(act)
      }
    }
  })

  return days
})

const weekDaysData = computed(() => {
  const today = new Date()
  const dayOfWeek = today.getDay()
  const weekStart = new Date(today)
  weekStart.setDate(today.getDate() - dayOfWeek)

  const result = []
  for (let i = 0; i < 7; i++) {
    const date = new Date(weekStart)
    date.setDate(weekStart.getDate() + i)
    result.push({
      date,
      activities: activities.value.filter(act => {
        if (!act.startTime) return false
        const actDate = new Date(act.startTime)
        return actDate.getFullYear() === date.getFullYear() &&
               actDate.getMonth() === date.getMonth() &&
               actDate.getDate() === date.getDate()
      })
    })
  }
  return result
})

const activityColors = ['#E8A87C', '#8BA888', '#6B8EAB', '#D4C5B0', '#C77B5C']

const getActivityColor = (type) => {
  const typeIndex = type ? type.charCodeAt(0) % activityColors.length : 0
  return activityColors[typeIndex]
}

const getActivityStyle = (act) => {
  if (!act.startTime) return {}
  const startHour = new Date(act.startTime).getHours()
  const duration = act.endTime
    ? (new Date(act.endTime) - new Date(act.startTime)) / 3600000
    : 1
  return {
    top: `${startHour * 40}px`,
    height: `${duration * 40}px`,
    backgroundColor: getActivityColor(act.type)
  }
}

const prevMonth = () => {
  currentDate.value = new Date(currentYear.value, currentMonth.value - 1, 1)
}

const nextMonth = () => {
  currentDate.value = new Date(currentYear.value, currentMonth.value + 1, 1)
}

const selectDate = (day) => {
  selectedDateActivities.value = day.activities
  const localeStr = locale.value === 'zh' ? 'zh-CN' : 'en-US'
  selectedDateLabel.value = day.date.toLocaleDateString(localeStr, {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
  showDetailDialog.value = true
}

const viewActivity = (act) => {
  router.push(`/activities/${act.activityId}`)
  showDetailDialog.value = false
}

const createActivity = () => {
  emit('create')
  router.push('/activities')
  showDetailDialog.value = false
}

const formatTime = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return `${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

const getStatusTagType = (status) => {
  const map = { APPROVED: 'success', PENDING_REVIEW: 'warning', REJECTED: 'danger', DRAFT: 'info' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const key = `status.${status}`
  return t(key) === key ? status : t(key)
}

const loadActivities = async () => {
  try {
    const res = await activityApi.getList({ page: 1, size: 100 })
    activities.value = res.data?.records || []
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadActivities()
})
</script>

<style scoped>
.activity-calendar {
  background: var(--warm-card);
  border-radius: 16px;
  padding: 24px;
  border: 1px solid var(--warm-border);
  box-shadow: 0 2px 12px rgba(93, 78, 55, 0.06);
}

.calendar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.calendar-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--warm-brown);
  margin: 0;
}

.calendar-grid {
  display: flex;
  flex-direction: column;
}

.weekdays {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  border-bottom: 1px solid var(--warm-border);
  margin-bottom: 8px;
}

.weekday {
  text-align: center;
  padding: 12px 0;
  font-weight: 600;
  color: var(--warm-text-light);
  font-size: 14px;
}

.days {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 4px;
}

.day-cell {
  min-height: 90px;
  padding: 8px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid transparent;
}

.day-cell:hover {
  background: var(--warm-cream);
  border-color: var(--warm-border);
}

.day-cell.other-month {
  opacity: 0.4;
}

.day-cell.today {
  background: rgba(232, 168, 124, 0.1);
  border-color: var(--warm-terracotta);
}

.day-cell.has-activity {
  border-color: var(--warm-green);
}

.day-number {
  font-size: 14px;
  font-weight: 500;
  color: var(--warm-brown);
}

.today .day-number {
  color: var(--warm-terracotta);
  font-weight: 700;
}

.activity-dots {
  display: flex;
  gap: 2px;
  margin-top: 4px;
}

.activity-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
}

.activity-count {
  font-size: 11px;
  color: var(--warm-text-light);
  margin-top: 2px;
}

.calendar-header .el-button-group {
  --el-button-bg-color: var(--warm-terracotta);
}

.empty-activities {
  text-align: center;
  padding: 24px 0;
  color: var(--warm-text-light);
}

.activity-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.activity-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: var(--warm-cream);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.activity-item:hover {
  background: var(--warm-beige);
}

.activity-color {
  width: 4px;
  height: 40px;
  border-radius: 2px;
}

.activity-info {
  flex: 1;
}

.activity-name {
  font-weight: 500;
  color: var(--warm-brown);
}

.activity-time {
  font-size: 13px;
  color: var(--warm-text-light);
  margin-top: 2px;
}
</style>
