<template>
  <div class="messages-page">
    <h1 class="page-title">消息通知</h1>
    
    <div class="warm-card">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="全部消息" name="all">
          <div v-if="messageList.length === 0" class="empty-tip">暂无消息</div>
          <div v-else class="message-list">
            <div 
              v-for="msg in messageList" 
              :key="msg.messageId" 
              class="message-item"
              :class="{ unread: !msg.isRead }"
              @click="readMessage(msg)"
            >
              <div class="message-header">
                <el-tag :type="getMessageTypeTag(msg.type)" size="small">
                  {{ getMessageTypeText(msg.type) }}
                </el-tag>
                <span class="message-time">{{ formatTime(msg.createTime) }}</span>
              </div>
              <div class="message-title">{{ msg.title }}</div>
              <div class="message-content">{{ msg.content }}</div>
            </div>
          </div>
        </el-tab-pane>
        <el-tab-pane label="未读消息" name="unread">
          <div v-if="unreadList.length === 0" class="empty-tip">没有未读消息</div>
          <div v-else class="message-list">
            <div 
              v-for="msg in unreadList" 
              :key="msg.messageId" 
              class="message-item unread"
              @click="readMessage(msg)"
            >
              <div class="message-header">
                <el-tag :type="getMessageTypeTag(msg.type)" size="small">
                  {{ getMessageTypeText(msg.type) }}
                </el-tag>
                <span class="message-time">{{ formatTime(msg.createTime) }}</span>
              </div>
              <div class="message-title">{{ msg.title }}</div>
              <div class="message-content">{{ msg.content }}</div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { messageApi } from '../api'

const activeTab = ref('all')
const messageList = ref([])
const unreadCount = ref(0)

const unreadList = computed(() => messageList.value.filter(m => !m.isRead))

const loadMessages = async () => {
  try {
    const res = await messageApi.getList({ page: 1, size: 50 })
    messageList.value = res.data?.records || []
  } catch (e) {
    console.error(e)
  }
}

const readMessage = async (msg) => {
  if (!msg.isRead) {
    try {
      await messageApi.markAsRead(msg.messageId)
      msg.isRead = true
    } catch (e) {
      console.error(e)
    }
  }
}

const getMessageTypeTag = (type) => {
  const map = { SYSTEM: 'info', APPROVAL: 'warning', NOTICE: 'success' }
  return map[type] || 'info'
}

const getMessageTypeText = (type) => {
  const map = { SYSTEM: '系统', APPROVAL: '审批', NOTICE: '通知' }
  return map[type] || type
}

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  const now = new Date()
  const diff = now - date
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)} 分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)} 小时前`
  return date.toLocaleDateString('zh-CN')
}

onMounted(() => {
  loadMessages()
})
</script>

<style scoped>
.empty-tip {
  text-align: center;
  color: var(--warm-text-light);
  padding: 48px 0;
}

.message-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.message-item {
  padding: 16px;
  background: var(--warm-cream);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.message-item:hover {
  background: var(--warm-beige);
}

.message-item.unread {
  background: white;
  border: 1px solid var(--warm-terracotta-light);
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.message-time {
  font-size: 12px;
  color: var(--warm-text-light);
}

.message-title {
  font-weight: 500;
  color: var(--warm-brown);
  margin-bottom: 4px;
}

.message-content {
  color: var(--warm-text-light);
  font-size: 14px;
  line-height: 1.5;
}

:deep(.el-tabs__item.is-active) {
  color: var(--warm-terracotta);
}

:deep(.el-tabs__active-bar) {
  background-color: var(--warm-terracotta);
}
</style>
