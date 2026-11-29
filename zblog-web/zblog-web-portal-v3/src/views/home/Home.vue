<template>
  <div>
    <Banner />
    <div class="page-shell home-layout" id="latest">
      <main class="main-column">
        <div class="notice-bar">
          <v-icon icon="mdi-volume-high" color="primary" />
          <span>欢迎来到我的个人博客，愿每一次记录都有意义。</span>
        </div>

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
            <RouterLink to="/category/生活随笔">更多随笔 <v-icon icon="mdi-chevron-double-right" /></RouterLink>
          </div>
          <div class="life-note">
            <div class="life-note-image"></div>
            <div><span>NOTES OF LIFE</span><h3>把平凡日子过得闪闪发光</h3><p>认真生活，慢慢记录。那些看似普通的瞬间，终会成为记忆里温柔的光。</p></div>
          </div>
        </section>
      </main>
      <ProfileSidebar />
    </div>
  </div>
</template>

<script setup>
import Banner from './HomeBanner.vue'
import ArticleCard from '@/components/ArticleCard.vue'
import ProfileSidebar from '@/components/ProfileSidebar.vue'
import { articles } from '@/data/articles'
</script>
