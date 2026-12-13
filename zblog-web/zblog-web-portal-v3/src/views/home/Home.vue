<template>
  <div>
    <Banner />
    <div class="page-shell home-layout" id="latest">
      <main class="main-column">
        <!-- 公告栏 -->
        <div class="notice-bar">
          <v-icon icon="mdi-volume-high" color="primary" />
          <span>{{ websiteNotice }}</span>
        </div>

        <!-- 精选文章 -->
        <FeaturedArticle />

        <!-- 内容分类 -->
        <CategoryNavigation />

        <!-- 最新文章 -->
        <section class="content-section">
          <div class="section-heading">
            <div><v-icon icon="mdi-view-grid" color="primary" /><h2>最新文章</h2></div>
            <RouterLink to="/category">更多文章 <v-icon icon="mdi-chevron-double-right" /></RouterLink>
          </div>
          <div class="article-grid">
            <ArticleCard v-for="article in articles" :key="article.id" :article="article" />
          </div>
        </section>

        <section class="content-section">
          <div class="section-heading">
            <div><v-icon icon="mdi-image-multiple-outline" color="primary" /><h2>生活倒影</h2></div>
            <RouterLink to="#">更多随笔 <v-icon icon="mdi-chevron-double-right" /></RouterLink>
          </div>
          <div class="life-note">
            <div class="life-note-image"></div>
            <div><span>NOTES OF LIFE</span><h3>把平凡日子过得闪闪发光</h3><p>认真生活，慢慢记录。那些看似普通的瞬间，终会成为记忆里温柔的光。</p></div>
          </div>
        </section>
      </main>
      <Sidebar />
    </div>
  </div>
</template>

<script setup>
import Banner from './HomeBanner.vue'
import Sidebar from './HomeSidebar.vue'
import FeaturedArticle from '@/components/FeaturedArticle.vue'
import CategoryNavigation from '@/components/CategoryNavigation.vue'
import ArticleCard from '@/components/ArticleCard.vue'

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

import { articles } from '@/data/articles'
</script>
