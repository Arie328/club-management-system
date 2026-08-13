<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <div class="logo">🎓</div>
        <h1>{{ t('login.title') }}</h1>
        <p>{{ t('login.subtitle') }}</p>
      </div>
      
      <el-form ref="formRef" :model="form" :rules="rules" class="login-form">
        <el-form-item prop="username">
          <el-input 
            v-model="form.username" 
            :placeholder="t('login.username')" 
            size="large"
            :prefix-icon="User"
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input 
            v-model="form.password" 
            type="password" 
            :placeholder="t('login.password')" 
            size="large"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        
        <el-button 
          type="primary" 
          size="large" 
          class="login-btn"
          :loading="loading"
          @click="handleLogin"
        >
          {{ t('login.login') }}
        </el-button>
        
        <div class="login-footer">
          {{ t('login.noAccount') }}
          <router-link to="/register" class="register-link">{{ t('login.register') }}</router-link>
        </div>
      </el-form>
      
      <div class="demo-accounts">
        <p class="demo-title">{{ t('login.testAccount') }}</p>
        <div class="demo-list">
          <div class="demo-item" @click="fillAccount('admin', 'admin123')">
            <span class="demo-role">{{ t('login.admin') }}</span>
            <span class="demo-user">admin / admin123</span>
          </div>
          <div class="demo-item" @click="fillAccount('leader', 'admin123')">
            <span class="demo-role">{{ t('login.leader') }}</span>
            <span class="demo-user">leader / admin123</span>
          </div>
          <div class="demo-item" @click="fillAccount('student', 'admin123')">
            <span class="demo-role">{{ t('login.student') }}</span>
            <span class="demo-user">student / admin123</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { authApi } from '../api'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const { t } = useI18n()
const formRef = ref(null)
const loading = ref(false)

const form = ref({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: t('login.usernameRequired'), trigger: 'blur' }],
  password: [{ required: true, message: t('login.passwordRequired'), trigger: 'blur' }]
}

const handleLogin = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await authApi.login(form.value)
      userStore.setToken(res.data.token)
      userStore.setUser(res.data.user)
      ElMessage.success(t('login.loginSuccess'))
      router.push('/')
    } catch (err) {
      console.error(err)
    } finally {
      loading.value = false
    }
  })
}

const fillAccount = (username, password) => {
  form.value.username = username
  form.value.password = password
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, var(--warm-beige) 0%, var(--warm-cream) 100%);
  padding: 20px;
}

.login-card {
  width: 100%;
  max-width: 420px;
  background: white;
  border-radius: 20px;
  padding: 40px 32px;
  box-shadow: 0 8px 32px rgba(93, 78, 55, 0.12);
  border: 1px solid var(--warm-border);
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
}

.logo {
  font-size: 48px;
  margin-bottom: 12px;
}

.login-header h1 {
  font-size: 24px;
  color: var(--warm-brown);
  margin: 0 0 8px 0;
}

.login-header p {
  color: var(--warm-text-light);
  margin: 0;
  font-size: 14px;
}

.login-form {
  margin-bottom: 16px;
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  margin-top: 8px;
}

.login-footer {
  text-align: center;
  color: var(--warm-text-light);
  font-size: 14px;
  margin-top: 16px;
}

.register-link {
  color: var(--warm-terracotta);
  text-decoration: none;
  font-weight: 500;
}

.register-link:hover {
  text-decoration: underline;
}

.demo-accounts {
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid var(--warm-border);
}

.demo-title {
  text-align: center;
  color: var(--warm-text-light);
  font-size: 12px;
  margin: 0 0 12px 0;
}

.demo-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.demo-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  background: var(--warm-cream);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.demo-item:hover {
  background: var(--warm-beige);
}

.demo-role {
  font-weight: 500;
  color: var(--warm-brown);
  font-size: 13px;
}

.demo-user {
  color: var(--warm-text-light);
  font-size: 12px;
}

:deep(.el-input__wrapper) {
  padding: 4px 12px;
}
</style>
