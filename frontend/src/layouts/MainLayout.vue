<template>
  <el-container class="main-layout">
    <el-aside :width="collapsed ? '64px' : '220px'" class="sidebar">
      <div class="logo-container">
        <span v-if="!collapsed" class="logo-text">🎓 {{ t('nav.dashboard') }}</span>
        <span v-else class="logo-icon">🎓</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="collapsed"
        :collapse-transition="false"
        background-color="#FFFAF3"
        text-color="#6B5D4E"
        active-text-color="#C77B5C"
        router
      >
        <template v-for="menu in menuList" :key="menu.path">
          <el-menu-item :index="menu.path">
            <el-icon><component :is="menu.icon" /></el-icon>
            <template #title>{{ t(menu.titleKey) }}</template>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="collapsed = !collapsed">
            <Fold v-if="!collapsed" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">{{ t('nav.dashboard') }}</el-breadcrumb-item>
            <el-breadcrumb-item v-if="$route.meta.titleKey && $route.meta.titleKey !== 'nav.dashboard'">
              {{ t($route.meta.titleKey) }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <ThemeSwitcher />
          <LanguageSwitcher />
          
          <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="message-badge">
            <el-icon class="header-icon" @click="$router.push('/messages')">
              <Bell />
            </el-icon>
          </el-badge>
          
          <el-dropdown @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" class="avatar">
                {{ userStore.user?.name?.[0] || 'U' }}
              </el-avatar>
              <span class="username">{{ userStore.user?.name || t('common.loading') }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  {{ t('profile.title') }}
                </el-dropdown-item>
                <el-dropdown-item command="dataScreen">
                  <el-icon><DataAnalysis /></el-icon>
                  {{ t('nav.dataScreen') }}
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  {{ t('common.logout') }}
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <el-main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessageBox, ElNotification } from 'element-plus'
import {
  Odometer,
  OfficeBuilding,
  Calendar,
  Location,
  Clock,
  Money,
  Bell,
  User,
  Fold,
  Expand,
  ArrowDown,
  SwitchButton,
  Document,
  DataAnalysis
} from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { messageApi } from '../api'
import LanguageSwitcher from '../components/LanguageSwitcher.vue'
import ThemeSwitcher from '../components/ThemeSwitcher.vue'
import { useOperationLogStore } from '../stores/operationLog'
import { webSocketService } from '../utils/websocket'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const { t } = useI18n()
const logStore = useOperationLogStore()

const collapsed = ref(false)
const unreadCount = ref(0)

const activeMenu = computed(() => route.path)

const menuList = [
  { path: '/', titleKey: 'nav.dashboard', icon: Odometer },
  { path: '/clubs', titleKey: 'nav.clubs', icon: OfficeBuilding },
  { path: '/activities', titleKey: 'nav.activities', icon: Calendar },
  { path: '/calendar', titleKey: 'nav.calendar', icon: Calendar },
  { path: '/venues', titleKey: 'nav.venues', icon: Location },
  { path: '/reservations', titleKey: 'nav.reservations', icon: Clock },
  { path: '/finances', titleKey: 'nav.finances', icon: Money },
  { path: '/messages', titleKey: 'nav.messages', icon: Bell },
  { path: '/registration', titleKey: 'nav.registration', icon: User },
  { path: '/logs', titleKey: 'nav.logs', icon: Document },
  { path: '/data-screen', titleKey: 'nav.dataScreen', icon: DataAnalysis },
  { path: '/profile', titleKey: 'nav.profile', icon: User }
]

const handleCommand = async (command) => {
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm(t('common.confirm') + '?', t('common.confirm'), {
        confirmButtonText: t('common.confirm'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      })
      logStore.addLog('登出', '用户退出系统')
      userStore.logout()
      router.push('/login')
    } catch {}
  } else if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'dataScreen') {
    router.push('/data-screen')
  }
}

const loadUnreadCount = async () => {
  try {
    const res = await messageApi.getUnreadCount()
    unreadCount.value = res.data || 0
  } catch {}
}

const handleNewMessage = (data) => {
  unreadCount.value += 1
  ElNotification({
    title: data.title || '新消息',
    message: data.content || '您有一条新消息',
    type: 'info',
    duration: 3000,
    onClick: () => {
      router.push('/messages')
    }
  })
}

const handleNotification = (data) => {
  ElNotification({
    title: data.title || '通知',
    message: data.content || '',
    type: data.notificationType || 'info',
    duration: 4000
  })
}

onMounted(() => {
  loadUnreadCount()
  
  webSocketService.on('newMessage', handleNewMessage)
  webSocketService.on('notification', handleNotification)
  
  const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
  const wsUrl = `${protocol}//${window.location.host}/ws?token=${localStorage.getItem('token') || ''}`
  webSocketService.connect(wsUrl)
})

onUnmounted(() => {
  webSocketService.off('newMessage', handleNewMessage)
  webSocketService.off('notification', handleNotification)
  webSocketService.disconnect()
})
</script>

<style scoped>
.main-layout {
  height: 100vh;
}

.sidebar {
  background: var(--warm-cream);
  border-right: 1px solid var(--warm-border);
  transition: width 0.3s;
  overflow: hidden;
}

.logo-container {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 16px;
  border-bottom: 1px solid var(--warm-border);
}

.logo-text {
  font-size: 18px;
  font-weight: 600;
  color: var(--warm-brown);
  white-space: nowrap;
}

.logo-icon {
  font-size: 24px;
}

.sidebar :deep(.el-menu) {
  border-right: none;
}

.sidebar :deep(.el-menu-item) {
  height: 50px;
  line-height: 50px;
  margin: 4px 8px;
  border-radius: 8px;
}

.sidebar :deep(.el-menu-item:hover) {
  background: var(--warm-beige) !important;
}

.sidebar :deep(.el-menu-item.is-active) {
  background: var(--warm-terracotta) !important;
  color: white !important;
}

.sidebar :deep(.el-menu-item.is-active .el-icon),
.sidebar :deep(.el-menu-item.is-active .el-menu-item-title) {
  color: white !important;
}

.sidebar :deep(.el-menu-item .el-icon) {
  font-size: 18px;
}

.header {
  background: white;
  border-bottom: 1px solid var(--warm-border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  height: 60px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: var(--warm-text-light);
  padding: 4px;
  border-radius: 4px;
}

.collapse-btn:hover {
  background: var(--warm-beige);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-icon {
  font-size: 20px;
  cursor: pointer;
  color: var(--warm-text-light);
}

.header-icon:hover {
  color: var(--warm-terracotta);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
}

.user-info:hover {
  background: var(--warm-beige);
}

.avatar {
  background: var(--warm-terracotta);
  color: white;
  font-weight: 600;
}

.username {
  color: var(--warm-text);
  font-weight: 500;
}

.main-content {
  background: var(--warm-beige);
  padding: 24px;
  overflow-y: auto;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
