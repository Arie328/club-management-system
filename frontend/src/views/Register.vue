<template>
  <div class="register-container">
    <div class="register-card">
      <div class="register-header">
        <div class="logo">📝</div>
        <h1>注册账号</h1>
        <p>加入社团活动管理系统</p>
      </div>
      
      <el-form ref="formRef" :model="form" :rules="rules" class="register-form" label-position="top">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" size="large" />
        </el-form-item>
        
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="至少6位字符" size="large" show-password />
        </el-form-item>
        
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" placeholder="再次输入密码" size="large" show-password />
        </el-form-item>
        
        <el-form-item label="学号/工号" prop="userId">
          <el-input v-model="form.userId" placeholder="如: 202305190608" size="large" />
        </el-form-item>
        
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入真实姓名" size="large" />
        </el-form-item>
        
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" placeholder="请选择角色" size="large" style="width: 100%">
            <el-option label="普通学生" value="STUDENT" />
            <el-option label="社团负责人" value="LEADER" />
            <el-option label="指导老师" value="TEACHER" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="所属学院" prop="college">
          <el-input v-model="form.college" placeholder="如: 计算机学院" size="large" />
        </el-form-item>
        
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="选填" size="large" />
        </el-form-item>
        
        <el-button type="primary" size="large" class="register-btn" :loading="loading" @click="handleRegister">
          注册
        </el-button>
        
        <div class="register-footer">
          已有账号？
          <router-link to="/login" class="login-link">返回登录</router-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '../api'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = ref({
  username: '',
  password: '',
  confirmPassword: '',
  userId: '',
  name: '',
  role: 'STUDENT',
  college: '',
  phone: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.value.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, min: 6, message: '密码至少6位', trigger: 'blur' }],
  confirmPassword: [{ required: true, validator: validateConfirmPassword, trigger: 'blur' }],
  userId: [{ required: true, message: '请输入学号/工号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

const handleRegister = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await authApi.register({
        username: form.value.username,
        password: form.value.password,
        userId: form.value.userId,
        name: form.value.name,
        role: form.value.role,
        college: form.value.college,
        phone: form.value.phone
      })
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } catch (err) {
      console.error(err)
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, var(--warm-beige) 0%, var(--warm-cream) 100%);
  padding: 20px;
}

.register-card {
  width: 100%;
  max-width: 480px;
  background: white;
  border-radius: 20px;
  padding: 40px 32px;
  box-shadow: 0 8px 32px rgba(93, 78, 55, 0.12);
  border: 1px solid var(--warm-border);
  max-height: 90vh;
  overflow-y: auto;
}

.register-header {
  text-align: center;
  margin-bottom: 32px;
}

.logo {
  font-size: 48px;
  margin-bottom: 12px;
}

.register-header h1 {
  font-size: 24px;
  color: var(--warm-brown);
  margin: 0 0 8px 0;
}

.register-header p {
  color: var(--warm-text-light);
  margin: 0;
}

.register-form {
  margin-bottom: 16px;
}

.register-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  margin-top: 8px;
}

.register-footer {
  text-align: center;
  color: var(--warm-text-light);
  font-size: 14px;
  margin-top: 16px;
}

.login-link {
  color: var(--warm-terracotta);
  text-decoration: none;
  font-weight: 500;
}

.login-link:hover {
  text-decoration: underline;
}
</style>
