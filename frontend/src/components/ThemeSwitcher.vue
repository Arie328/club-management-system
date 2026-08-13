<template>
  <el-switch
    v-model="isDark"
    :active-icon="Moon"
    :inactive-icon="Sunny"
    @change="toggleTheme"
    class="theme-switcher"
  />
</template>

<script setup>
import { computed } from 'vue'
import { Sunny, Moon } from '@element-plus/icons-vue'
import { useThemeStore } from '../stores/theme'

const themeStore = useThemeStore()
const isDark = computed({
  get: () => themeStore.isDark,
  set: (val) => themeStore.setTheme(val ? 'dark' : 'light')
})

const toggleTheme = () => {
  themeStore.toggleTheme()
}
</script>

<style scoped>
.theme-switcher {
  --el-switch-on-color: #5D4E37;
  --el-switch-off-color: #E8A87C;
}
</style>
