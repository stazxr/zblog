import { ref, reactive, watch, watchEffect } from 'vue'

export const accents = { 蓝色: '#2366dc', 青绿: '#08796c', 靛紫: '#6946c5', 玫红: '#bc355d', 琥珀: '#ab570c' }
export const sizes = { Default: 'large', Medium: 'default', Small: 'small', Mini: 'small' }
export const cacheLimits = [5, 10, 20, 30]
export const dashboardPanels = {
  statistics: '统计卡片',
  trend: '访问趋势',
  articles: '最近文章',
  todos: '待办事项',
  recent: '最近访问',
  shortcuts: '快捷操作',
  favorites: '我的收藏'
}
const defaults = {
  menuBadges: true,
  dashboardHidden: [],
  cacheLimit: 10,
  layout: 'classic',
  mode: 'light',
  accent: accents.蓝色,
  size: 'Medium',
  collapsed: false,
  restore: true,
  footer: true
}
const key = 'admin-preferences'
export const prefs = reactive({ ...defaults })
try {
  const saved = JSON.parse(localStorage.getItem(key) || '{}')
  if (Array.isArray(saved.dashboardHidden))
    prefs.dashboardHidden = saved.dashboardHidden.filter((key) => Object.hasOwn(dashboardPanels, key))
  if (cacheLimits.includes(saved.cacheLimit)) prefs.cacheLimit = saved.cacheLimit
  if (saved.layout === 'double') prefs.layout = saved.layout
  const size = saved.size || localStorage.getItem('admin-size')
  if (Object.hasOwn(sizes, size)) prefs.size = size
  if (Object.values(accents).includes(saved.accent)) prefs.accent = saved.accent
  if (['light', 'dark', 'system'].includes(saved.mode)) prefs.mode = saved.mode
  for (const field of ['collapsed', 'restore', 'footer', 'menuBadges']) {
    if (typeof saved[field] === 'boolean') prefs[field] = saved[field]
  }
} catch {
  /* 无法读取本地设置时沿用默认值 */
}

// 只保存相对站点默认值发生变化的个人偏好。
export function setDefaults(values) {
  for (const field of Object.keys(defaults)) {
    if (!Object.hasOwn(values, field)) continue
    const inherited = prefs[field] === defaults[field]
    defaults[field] = values[field]
    if (inherited) prefs[field] = values[field]
  }
}

export function resetPreferences() {
  Object.assign(prefs, defaults)
}

export const editorTheme = ref('light')
export function applyPreferences() {
  const system = window.matchMedia('(prefers-color-scheme: dark)')
  const root = document.documentElement
  function updateTheme() {
    const dark = prefs.mode === 'system' ? system.matches : prefs.mode === 'dark'
    editorTheme.value = dark ? 'dark' : 'light'
    root.classList.toggle('dark', dark)
    root.style.setProperty('--accent', prefs.accent)
  }
  watchEffect(updateTheme)
  system.addEventListener('change', updateTheme)
  watch(prefs, () => {
    try {
      const overrides = Object.entries(prefs).filter(([field, value]) => value !== defaults[field])
      localStorage.setItem(key, JSON.stringify(Object.fromEntries(overrides)))
      localStorage.removeItem('admin-size')
    } catch {
      /* 仅当前页面生效 */
    }
  })
}
