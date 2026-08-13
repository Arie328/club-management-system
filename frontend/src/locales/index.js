import { createI18n } from 'vue-i18n'
import zh from './zh'
import en from './en'
import enElement from 'element-plus/es/locale/lang/en'
import zhCnElement from 'element-plus/es/locale/lang/zh-cn'

const savedLanguage = localStorage.getItem('language') || 'zh'

export const i18n = createI18n({
  legacy: false,
  locale: savedLanguage,
  fallbackLocale: 'zh',
  messages: {
    zh,
    en,
  },
})

export const languages = [
  { code: 'zh', label: '中文', flag: '🇨🇳' },
  { code: 'en', label: 'English', flag: '🇺🇸' },
]

export const elementPlusLocales = {
  zh: zhCnElement,
  en: enElement,
}

let elementPlusLocaleRef = null

export function setElementPlusLocale(ref) {
  elementPlusLocaleRef = ref
}

export function setLanguage(lang) {
  i18n.global.locale.value = lang
  localStorage.setItem('language', lang)
  document.documentElement.lang = lang
  if (elementPlusLocaleRef) {
    elementPlusLocaleRef.value = elementPlusLocales[lang]
  }
}

export function getCurrentLanguage() {
  return i18n.global.locale.value
}
