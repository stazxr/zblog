<template>
  <div>
    <Banner />
    <div id="latest" class="page-shell home-layout">
      <main class="main-column">
        <!-- 公告栏 -->
        <div class="notice-bar">
          <v-icon icon="mdi-volume-high" color="primary" />
          <span>{{ websiteNotice }}</span>
        </div>

        <!-- 精选文章 -->
        <FeaturedArticle />

        <!-- 内容分类 -->
        <CategoryNavigation v-if="index?.categories?.length" :items="index.categories" />

        <!-- 最新文章 -->
        <section class="content-section">
          <div class="section-heading">
            <div><v-icon icon="mdi-view-grid" color="primary" /><h2>最新文章</h2></div>
            <RouterLink to="/articles">更多文章 <v-icon icon="mdi-chevron-double-right" /></RouterLink>
          </div>
          <ArticleFeed :size="6" />
        </section>
      </main>
      <Sidebar :index="index" :loading="loading" :error="error" @retry="retry" />
    </div>
  </div>
</template>

<script setup>
defineOptions({ name: 'PortalHome' })

import Banner from './HomeBanner.vue'
import Sidebar from './HomeSidebar.vue'
import FeaturedArticle from '@/components/FeaturedArticle.vue'
import CategoryNavigation from '@/components/CategoryNavigation.vue'
import ArticleFeed from '@/components/ArticleFeed.vue'

import { computed } from 'vue'
import { storeToRefs } from 'pinia'
import { useWebsiteStore } from '@/stores/website'

// 网站配置
const websiteStore = useWebsiteStore()
const { websiteConfig } = storeToRefs(websiteStore)

// 公告内容
const websiteNotice = computed(() => {
  return websiteConfig.value?.websiteNotice?.trim() || '记录技术探索，分享生活点滴，欢迎交流与分享。'
})

import portal from '@/api/portal'
import { useReading } from '@/composables/useReading'

const { data: index, loading, error, retry } = useReading(() => true, portal.queryArticleIndex)
</script>
