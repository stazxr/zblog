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

    websiteConfig.value = data.config || {}
    links.value = data.links || {}
    pages.value = data.pages || {}

    return websiteConfig.value
  }

  return {
    websiteConfig,
    links,
    pages,
    init
  }
})
