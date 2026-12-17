import { reactive } from 'vue'
import settings from '@/settings'
import api from '@/api/adminConfig'
import { accents, sizes, setDefaults } from '@/stores/preferences'

export const defaults = {
  title: settings.title,
  subtitle: '管理后台',
  logo: '',
  favicon: '',
  copyright: '© {year} Sun Tao',
  icp: settings.icp,
  mode: 'light',
  accent: accents.蓝色,
  size: 'Medium',
  collapsed: false,
  restore: true,
  footer: true,
  watermark: false,
  watermarkText: '',
  statistics: true,
  trend: true,
  articles: true,
  todos: true,
  recent: true
}
export const config = reactive({ ...defaults })
let version = 0

export function imageUrl(value) {
  if (!value) return ''
  try {
    const url = new URL(value, location.origin)
    return /^(https?:)$/.test(url.protocol) && !url.username && !url.password ? url.href : ''
  } catch {
    return ''
  }
}

function apply(values) {
  for (const [field, fallback] of Object.entries(defaults)) {
    config[field] = typeof values?.[field] === typeof fallback ? values[field] : fallback
  }
  if (!Object.hasOwn(sizes, config.size)) config.size = defaults.size
  if (!Object.values(accents).includes(config.accent)) config.accent = defaults.accent
  if (!['light', 'dark', 'system'].includes(config.mode)) config.mode = defaults.mode
  setDefaults(config)
  document.title = [config.title, config.subtitle].filter(Boolean).join(' · ')
  const icon = document.querySelector('link[rel="icon"]') || document.createElement('link')
  icon.rel = 'icon'
  icon.href =
    imageUrl(config.favicon) ||
    imageUrl(config.logo) ||
    new URL('../assets/images/sidebar-logo.png', import.meta.url).href
  document.head.append(icon)
}

export function initConfig(serverConfig) {
  version = serverConfig?.version ?? 0
  apply(serverConfig)
}

export async function saveConfig(values) {
  const result = await api.save({ ...values, version })
  version = result.version
  apply(values)
}
