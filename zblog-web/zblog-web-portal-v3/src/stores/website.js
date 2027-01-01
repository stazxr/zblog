import { ref } from 'vue'
import { defineStore } from 'pinia'
import api from '@/api'

/**
 * 网站配置状态管理。
 */
export const useWebsiteStore = defineStore('website', () => {
  // =========================
  // State
  // =========================

  // 网站配置信息
  const currentVersion = ref('')
  const websiteConfig = ref({})

  // 链接信息
  const links = ref({})

  // 页面信息
  const pages = ref({})

  // =========================
  // Actions
  // =========================

  /**
   * 加载网站初始化信息。
   *
   * @returns {Promise<Object>} 网站配置信息
   */
  async function init() {
    const res = await api.portal.init()
    const data = res.data || {}

    currentVersion.value = String(data.currentVersion || '').trim()
    websiteConfig.value = data.config || {}
    links.value = data.links || {}
    pages.value = data.pages || {}

    return websiteConfig.value
  }

  let revision = 0

  /** 切换账号后立即清除上一账号的封面，忽略过期响应。 */
  async function refreshPages() {
    const request = ++revision
    pages.value = {}
    try {
      const res = await api.portal.queryPageInfo()
      if (request === revision) pages.value = res.data || {}
    } catch (err) {
      console.warn('主题加载失败，使用站点默认封面', err)
    }
  }

  return {
    refreshPages,
    currentVersion,
    websiteConfig,
    links,
    pages,
    init
  }
})
