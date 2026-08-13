import { defineStore } from 'pinia'
import { ref } from 'vue'
import { logApi } from '../api'

export const useOperationLogStore = defineStore('operationLog', () => {
  const logs = ref([])
  const total = ref(0)
  const loading = ref(false)

  const loadLogs = async (params = { page: 1, size: 100 }) => {
    loading.value = true
    try {
      const res = await logApi.getList(params)
      logs.value = res.data?.records || []
      total.value = res.data?.total || 0
    } catch (e) {
      console.error(e)
    } finally {
      loading.value = false
    }
  }

  const addLog = async (action, details) => {
    const user = JSON.parse(localStorage.getItem('user') || 'null')
    try {
      await logApi.add({
        userName: user?.name || 'Unknown',
        action,
        details
      })
    } catch (e) {
      console.error(e)
    }
  }

  const clearLogs = async () => {
    try {
      await logApi.clear()
      logs.value = []
      total.value = 0
    } catch (e) {
      console.error(e)
    }
  }

  return {
    logs,
    total,
    loading,
    loadLogs,
    addLog,
    clearLogs
  }
})
