import { defineStore } from 'pinia'
import { ref } from 'vue'
import { registrationApi } from '../api'

export const useRegistrationStore = defineStore('registration', () => {
  const registrations = ref([])
  const checkIns = ref([])
  const loading = ref(false)

  const loadMyRegistrations = async () => {
    loading.value = true
    try {
      const res = await registrationApi.getMy({ page: 1, size: 100 })
      registrations.value = res.data?.records || []
      checkIns.value = registrations.value.filter(r => r.status === 'CHECKED_IN')
    } catch (e) {
      console.error(e)
    } finally {
      loading.value = false
    }
  }

  const registerActivity = async (activityId, activityName) => {
    try {
      await registrationApi.register({ activityId })
      await loadMyRegistrations()
      return { success: true, message: '报名成功' }
    } catch (e) {
      return { success: false, message: e.response?.data?.message || '报名失败' }
    }
  }

  const cancelRegistration = async (registrationId) => {
    try {
      await registrationApi.cancel(registrationId)
      await loadMyRegistrations()
      return { success: true, message: '已取消报名' }
    } catch (e) {
      return { success: false, message: e.response?.data?.message || '取消失败' }
    }
  }

  const checkIn = async (activityId, qrCode) => {
    try {
      const reg = registrations.value.find(r => r.activityId === activityId && r.status === 'REGISTERED')
      if (!reg) {
        return { success: false, message: '请先报名该活动' }
      }
      await registrationApi.checkIn(reg.registrationId)
      await loadMyRegistrations()
      return { success: true, message: '签到成功' }
    } catch (e) {
      return { success: false, message: e.response?.data?.message || '签到失败' }
    }
  }

  const isRegistered = (activityId) => {
    return registrations.value.some(r =>
      r.activityId === activityId && r.status === 'REGISTERED'
    )
  }

  const isCheckedIn = (activityId) => {
    return registrations.value.some(r =>
      r.activityId === activityId && r.status === 'CHECKED_IN'
    )
  }

  return {
    registrations,
    checkIns,
    loading,
    loadMyRegistrations,
    registerActivity,
    cancelRegistration,
    checkIn,
    isRegistered,
    isCheckedIn
  }
})
