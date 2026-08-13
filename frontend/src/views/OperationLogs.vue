<template>
  <div class="operation-logs-page">
    <div class="page-header">
      <h1 class="page-title">操作日志</h1>
      <el-button @click="handleClear" type="danger">
        <el-icon><Delete /></el-icon>
        清空日志
      </el-button>
    </div>

    <div class="warm-card">
      <el-table :data="logs" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="createTime" label="时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="userName" label="操作人" width="120" />
        <el-table-column prop="action" label="操作类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getActionType(row.action)" size="small">
              {{ row.action }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="details" label="详情" min-width="300" show-overflow-tooltip />
      </el-table>

      <el-empty v-if="!loading && logs.length === 0" description="暂无操作日志" />
      
      <el-pagination
        v-if="total > 0"
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end; display: flex;"
        @current-change="loadLogs"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Delete } from '@element-plus/icons-vue'
import { useOperationLogStore } from '../stores/operationLog'
import { ElMessageBox, ElMessage } from 'element-plus'

const logStore = useOperationLogStore()
const currentPage = ref(1)
const pageSize = ref(20)

const logs = computed(() => logStore.logs)
const total = computed(() => logStore.total)
const loading = computed(() => logStore.loading)

const loadLogs = () => {
  logStore.loadLogs({ page: currentPage.value, size: pageSize.value })
}

const getActionType = (action) => {
  const types = {
    '登录': 'success',
    '创建': 'success',
    '更新': 'warning',
    '删除': 'danger',
    '审核': 'info',
    '报名': 'success',
    '签到': 'success'
  }
  return types[action] || 'info'
}

const formatTime = (timeStr) => {
  if (!timeStr) return '-'
  const date = new Date(timeStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

const handleClear = async () => {
  try {
    await ElMessageBox.confirm('确定要清空所有操作日志吗？', '提示', {
      type: 'warning'
    })
    await logStore.clearLogs()
    ElMessage.success('日志已清空')
  } catch {}
}

onMounted(() => {
  loadLogs()
})
</script>

<style scoped>
.operation-logs-page {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--warm-brown);
  margin: 0;
}
</style>
