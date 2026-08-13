<template>
  <el-config-provider :locale="elementPlusLocale">
    <router-view />
  </el-config-provider>
</template>

<script setup>
import { ref, computed } from 'vue'
import { elementPlusLocales, setElementPlusLocale } from './locales'

const savedLanguage = localStorage.getItem('language') || 'zh'

const elementPlusLocale = ref(elementPlusLocales[savedLanguage] || elementPlusLocales.zh)

setElementPlusLocale(elementPlusLocale)
</script>
