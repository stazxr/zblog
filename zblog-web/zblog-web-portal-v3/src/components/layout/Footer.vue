<script setup>
defineOptions({ name: 'PortalFooter' })

import { computed } from 'vue'
import { useWebsiteStore } from '@/stores/website'

const websiteStore = useWebsiteStore()

/**
 * 网站配置
 */
const websiteConfig = computed(() => websiteStore.websiteConfig || {})

/**
 * Footer 品牌签名
 */
const footerSignature = computed(() => {
  return String(websiteConfig.value.footerSignature || '').trim()
})

/**
 * 网站名称
 */
const websiteName = computed(() => {
  return String(websiteConfig.value.websiteName || '').trim()
})

/**
 * 作者名称
 */
const websiteAuthorName = computed(() => {
  return String(websiteConfig.value.websiteAuthorName || '').trim()
})

/**
 * 网站外部链接配置
 */
const websiteLinks = computed(() => {
  return websiteStore.links || websiteConfig.value.links || []
})

/**
 * 备案号
 */
const websiteIcpNo = computed(() => {
  return String(websiteConfig.value.websiteIcpNo || '').trim()
})
const websitePoliceNo = computed(() => {
  return String(websiteConfig.value.websitePoliceNo || '').trim()
})

/**
 * 当前年份
 */
const currentYear = new Date().getFullYear()

/**
 * 网站创建年份
 */
const createYear = computed(() => {
  const value = websiteConfig.value.websiteCreateTime

  if (!value) {
    return null
  }

  const match = String(value).match(/\d{4}/)

  return match ? Number(match[0]) : null
})

/**
 * 判断配置开关是否开启
 */
function isEnabled(value) {
  return value === true || value === 1 || value === '1'
}

/**
 * Footer 快捷导航
 */
const footerLinks = computed(() => {
  const links = websiteLinks.value
  const version = websiteStore.currentVersion
  const label = /^\d/.test(version) ? `v${version}` : version

  return [
    { title: '首页', path: '/', external: false },
    { title: '文章归档', path: '/archive', external: false },
    { title: label ? `更新日志 · ${label}` : '更新日志', path: '/releases', external: false },
    { title: '搜索', path: '/search', external: false },
    { title: '关于我', path: links.ABOUT_ME, external: true },
    { title: '文档', path: links.DOCUMENT, external: true },
    { title: 'Gitee', path: links.GITEE, external: true },
    { title: 'GitHub', path: links.GITHUB, external: true },
    { title: 'Issue', path: links.ISSUE, external: true }
  ].filter(item => item.path)
})

/**
 * 是否配置了背景图片
 */
const hasFooterBackground = computed(() => {
  return Boolean(String(websiteConfig.value.footerBackground || '').trim())
})

/**
 * Footer 背景样式
 * 第一层为渐变遮罩，第二层为背景图片
 */
const footerStyle = computed(() => {
  const background = String(websiteConfig.value.footerBackground || '').trim()
  if (!background) {
    return {}
  }

  return {
    backgroundImage: `
      linear-gradient(
        180deg,
        rgba(17, 35, 40, .35) 0%,
        rgba(17, 35, 40, .42) 55%,
        rgba(17, 35, 40, .48) 100%
      ),
      url("${background}")
    `
  }
})
</script>

<template>
  <footer class="site-footer">
    <div
      class="footer-background"
      :class="{ 'footer-default-background': !hasFooterBackground }"
      :style="footerStyle"
    >
      <div class="footer-inner">
        <!-- 品牌签名 -->
        <div v-if="footerSignature" class="footer-brand">
          <div class="footer-signature">
            {{ footerSignature }}
          </div>
        </div>

        <!-- 快捷导航 -->
        <nav v-if="isEnabled(websiteConfig.footerNavbarSwitch)" class="footer-nav" aria-label="页脚快捷导航">
          <template v-for="item in footerLinks" :key="item.title">
            <a v-if="item.external" :href="item.path" target="_blank" rel="noopener noreferrer">
              {{ item.title }}
            </a>
            <RouterLink v-else :to="item.path">
              {{ item.title }}
            </RouterLink>
          </template>
        </nav>

        <!-- 分隔线 -->
        <div class="footer-divider" />

        <!-- 版权与备案信息 -->
        <div class="footer-bottom">
          <div class="footer-copyright">
            <span>
              ©
              <template v-if="createYear && createYear <= currentYear">
                {{ createYear }} -
              </template>
              {{ currentYear }}
              {{ websiteName }}
            </span>

            <span v-if="websiteAuthorName && false" class="footer-powered">
              Powered by {{ websiteAuthorName }}
            </span>
          </div>

          <!-- 备案信息 -->
          <div v-if="websiteIcpNo || websitePoliceNo" class="footer-records">
            <a v-if="websiteIcpNo" href="https://beian.miit.gov.cn/" target="_blank" rel="noopener noreferrer">
              {{ websiteIcpNo }}
            </a>
            <a v-if="websitePoliceNo" href="https://www.beian.gov.cn/" target="_blank" rel="noopener noreferrer">
              {{ websitePoliceNo }}
            </a>
          </div>

          <!-- 法律声明 -->
          <nav class="footer-legal" aria-label="法律声明">
            <RouterLink to="/copyright">
              版权声明
            </RouterLink>
            <RouterLink to="/disclaimer">
              免责声明
            </RouterLink>
            <RouterLink to="/infringement">
              侵权联系
            </RouterLink>
          </nav>
        </div>
      </div>
    </div>
  </footer>
</template>
