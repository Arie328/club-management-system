<template>
  <el-dropdown trigger="click" @command="handleCommand">
    <div class="language-switcher">
      <span class="current-flag">{{ currentFlag }}</span>
      <span class="current-label">{{ currentLabel }}</span>
      <el-icon class="arrow-icon"><ArrowDown /></el-icon>
    </div>
    <template #dropdown>
      <el-dropdown-menu>
        <el-dropdown-item
          v-for="lang in languages"
          :key="lang.code"
          :command="lang.code"
          :class="{ 'is-active': currentLang === lang.code }"
        >
          <span class="lang-item">
            <span class="lang-flag">{{ lang.flag }}</span>
            <span class="lang-label">{{ lang.label }}</span>
            <el-icon v-if="currentLang === lang.code" class="check-icon"><Check /></el-icon>
          </span>
        </el-dropdown-item>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>

<script setup>
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { ArrowDown, Check } from '@element-plus/icons-vue'
import { languages, setLanguage } from '../locales'

const { locale } = useI18n()

const currentLang = computed(() => locale.value)

const currentFlag = computed(() => {
  const lang = languages.find(l => l.code === currentLang.value)
  return lang ? lang.flag : '🇨🇳'
})

const currentLabel = computed(() => {
  const lang = languages.find(l => l.code === currentLang.value)
  return lang ? lang.label : '中文'
})

const handleCommand = (langCode) => {
  setLanguage(langCode)
}
</script>

<style scoped>
.language-switcher {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  background: var(--warm-cream);
}

.language-switcher:hover {
  background: var(--warm-beige);
}

.current-flag {
  font-size: 18px;
}

.current-label {
  font-size: 14px;
  color: var(--warm-brown);
  font-weight: 500;
}

.arrow-icon {
  font-size: 12px;
  color: var(--warm-text-light);
}

.lang-item {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
}

.lang-flag {
  font-size: 18px;
}

.lang-label {
  flex: 1;
}

.check-icon {
  color: var(--warm-terracotta);
}

:deep(.el-dropdown-menu__item.is-active) {
  color: var(--warm-terracotta);
  font-weight: 500;
}
</style>
