import api from '@/api'
import { defineStore } from 'pinia'

/**
 * 网站配置
 */
export const useWebsiteStore = defineStore('website', {
  state: () => ({
    // 网站配置信息
    websiteConfig: {},
    // 链接信息
    links: {},
    // 页面信息
    pages: {},
  }),

  actions: {
    /**
     * 加载网站初始化信息
     *
     * @returns {Promise<Object>} 网站配置信息
     */
    async init() {
      const res = await api.portal.init()
      const data = res.data || {}
      this.websiteConfig = data.config || {}
      this.links = data.links || {}
      this.pages = data.pages || {}
      return this.websiteConfig
    }
  }
})
