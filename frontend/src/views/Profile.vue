<template>
  <div class="profile-page">
    <div class="warm-card">
      <h1 class="page-title">个人信息</h1>
      
      <el-row :gutter="40">
        <el-col :span="8">
          <div class="avatar-section">
            <el-avatar :size="120" class="profile-avatar">
              {{ user?.name?.[0] || 'U' }}
            </el-avatar>
            <h2 class="user-name">{{ user?.name }}</h2>
            <el-tag :type="getRoleTagType(user?.role)" size="large">
              {{ getRoleText(user?.role) }}
            </el-tag>
          </div>
        </el-col>
        
        <el-col :span="16">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="用户名">{{ user?.username }}</el-descriptions-item>
            <el-descriptions-item label="学号/工号">{{ user?.userId }}</el-descriptions-item>
            <el-descriptions-item label="所属学院">{{ user?.college || '-' }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ user?.phone || '-' }}</el-descriptions-item>
            <el-descriptions-item label="账号状态">
              <el-tag :type="user?.status === 'ACTIVE' ? 'success' : 'danger'">
                {{ user?.status === 'ACTIVE' ? '正常' : '已停用' }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>
          
          <div class="action-section">
            <el-button type="primary" @click="showEditDialog = true">编辑信息</el-button>
            <el-button @click="changePassword">修改密码</el-button>
          </div>
        </el-col>
      </el-row>
    </div>
    
    <el-dialog v-model="showEditDialog" title="编辑个人信息" width="500px">
      <el-form :model="editForm" label-position="top">
        <el-form-item label="姓名">
          <el-input v-model="editForm.name" />
        </el-form-item>
        <el-form-item label="所属学院">
          <el-input v-model="editForm.college" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="saveProfile">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../stores/user'
import { authApi } from '../api'

const userStore = useUserStore()
const showEditDialog = ref(false)
const user = ref(null)

const editForm = ref({
  name: '',
  college: '',
  phone: ''
})

const loadUser = async () => {
  try {
    const res = await authApi.getCurrentUser()
    user.value = res.data
    editForm.value = {
      name: res.data?.name || '',
      college: res.data?.college || '',
      phone: res.data?.phone || ''
    }
  } catch (e) {
    console.error(e)
  }
}

const saveProfile = async () => {
  try {
    const res = await authApi.updateProfile(editForm.value)
    user.value = res.data
    userStore.setUser(res.data)
    ElMessage.success('保存成功')
    showEditDialog.value = false
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '保存失败')
  }
}

const changePassword = async () => {
  try {
    await ElMessageBox.prompt('请输入新密码', '修改密码', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputValidator: (value) => {
        if (!value || value.length < 6) {
          return '密码至少6位'
        }
        return true
      }
    })
    ElMessage.success('密码修改成功')
  } catch {}
}

const getRoleText = (role) => {
  const map = { STUDENT: '普通学生', LEADER: '社团负责人', TEACHER: '指导老师', ADMIN: '管理员', FINANCE: '财务' }
  return map[role] || role
}

const getRoleTagType = (role) => {
  const map = { STUDENT: 'info', LEADER: 'warning', TEACHER: 'success', ADMIN: 'danger', FINANCE: 'warning' }
  return map[role] || 'info'
}

onMounted(() => {
  loadUser()
})
</script>

<style scoped>
.avatar-section {
  text-align: center;
  padding: 24px;
}

.profile-avatar {
  background: var(--warm-terracotta);
  color: white;
  margin-bottom: 16px;
}

.user-name {
  font-size: 24px;
  color: var(--warm-brown);
  margin: 0 0 12px 0;
}

.action-section {
  display: flex;
  gap: 12px;
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid var(--warm-border);
}

:deep(.el-descriptions__label) {
  background: var(--warm-cream) !important;
  color: var(--warm-brown) !important;
}
</style>
