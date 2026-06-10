import { defineStore } from 'pinia'
import { ref, computed, watch } from 'vue'

/**
 * 主题状态管理
 * 支持 'dark'（曜石会籍）和 'light'（象牙会籍）两套主题
 */
export const useThemeStore = defineStore('theme', () => {
  // ==================== 状态 ====================
  const theme = ref(localStorage.getItem('app-theme') || 'dark')

  // ==================== 计算属性 ====================
  const isDark = computed(() => theme.value === 'dark')

  // ==================== 方法 ====================

  /** 切换主题 */
  function toggleTheme() {
    theme.value = theme.value === 'dark' ? 'light' : 'dark'
  }

  /** 设置主题 */
  function setTheme(value) {
    if (value === 'dark' || value === 'light') {
      theme.value = value
    }
  }

  // ==================== DOM 同步 ====================
  // 监听主题变化 → 同步到 <html data-theme> + localStorage
  watch(theme, (val) => {
    document.documentElement.dataset.theme = val
    localStorage.setItem('app-theme', val)
  }, { immediate: true })

  return {
    theme,
    isDark,
    toggleTheme,
    setTheme
  }
})
