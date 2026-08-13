<template>
  <div class="venues-page">
    <h1 class="page-title">场地管理</h1>
    
    <div class="filter-bar warm-card">
      <el-select v-model="filterArea" placeholder="所属区域" clearable style="width: 160px">
        <el-option label="一校区" value="一校区" />
        <el-option label="二校区" value="二校区" />
      </el-select>
      <el-button type="primary" @click="loadVenues">搜索</el-button>
      <el-button @click="resetFilter">重置</el-button>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="8" v-for="venue in venueList" :key="venue.venueId">
        <div class="venue-card">
          <div class="venue-header">
            <div class="venue-icon">📍</div>
            <el-tag :type="venue.status === 'AVAILABLE' ? 'success' : 'danger'">
              {{ venue.status === 'AVAILABLE' ? '可用' : '维修中' }}
            </el-tag>
          </div>
          <h3 class="venue-name">{{ venue.name }}</h3>
          <div class="venue-info">
            <span>🏛 {{ venue.area }}</span>
            <span>👥 容纳 {{ venue.capacity }} 人</span>
          </div>
          <p class="venue-facilities">
            <strong>配套设施：</strong>{{ venue.facilities || '暂无信息' }}
          </p>
          <el-button type="primary" @click="reserveVenue(venue)">立即预约</el-button>
        </div>
      </el-col>
    </el-row>
    
    <el-empty v-if="venueList.length === 0" description="暂无场地数据" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { venueApi } from '../api'

const router = useRouter()
const venueList = ref([])
const filterArea = ref('')

const loadVenues = async () => {
  try {
    const res = await venueApi.getList(filterArea.value || undefined)
    venueList.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const resetFilter = () => {
  filterArea.value = ''
  loadVenues()
}

const reserveVenue = (venue) => {
  router.push({ path: '/reservations', query: { venueId: venue.venueId } })
}

onMounted(() => {
  loadVenues()
})
</script>

<style scoped>
.filter-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  padding: 16px 24px;
  align-items: center;
}

.venue-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 20px;
  border: 1px solid var(--warm-border);
  box-shadow: 0 2px 12px rgba(93, 78, 55, 0.06);
}

.venue-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.venue-icon {
  font-size: 32px;
}

.venue-name {
  font-size: 18px;
  color: var(--warm-brown);
  margin: 0 0 12px 0;
}

.venue-info {
  display: flex;
  gap: 20px;
  color: var(--warm-text-light);
  font-size: 14px;
  margin-bottom: 12px;
}

.venue-facilities {
  color: var(--warm-text-light);
  font-size: 13px;
  margin: 0 0 16px 0;
  line-height: 1.6;
}
</style>
