<template>
  <v-btn
    class="floating-action-button theme-toggle-button"
    :icon="themeIcon"
    variant="text"
    size="large"
    :aria-label="themeLabel"
    :title="themeLabel"
    @click="toggleTheme"
  />
</template>

<script setup>
import { computed } from 'vue'
import { useTheme } from 'vuetify'
import storage from '@/utils/storage'
import { STORAGE_KEYS } from '@/constants/storage'

const theme = useTheme()

/**
 * 当前是否为暗色主题。
 */
const isDark = computed(() => {
  return theme.global.name.value === 'dark'
})

/**
 * 根据当前主题显示对应图标。
 */
const themeIcon = computed(() => {
  return isDark.value ? 'mdi-weather-sunny' : 'mdi-weather-night'
})

/**
 * 按钮提示文本。
 */
const themeLabel = computed(() => {
  return isDark.value ? '切换到亮色模式' : '切换到暗色模式'
})

/**
 * 切换明暗主题并保存用户选择。
 */
function toggleTheme() {
  const nextTheme = isDark.value ? 'light' : 'dark'

  theme.global.name.value = nextTheme
  storage.set(STORAGE_KEYS.THEME, nextTheme)
}
</script>

<style scoped>
.theme-toggle-button {
  color: var(--theme-text);
}
</style>
