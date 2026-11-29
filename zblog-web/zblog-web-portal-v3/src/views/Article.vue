<template>
  <div class="page-shell inner-page">
    <v-breadcrumbs :items="[{ title: '首页', to: '/' }, { title: '文章', disabled: true }]" />
    <v-card class="article-detail">
      <v-img :src="article.cover" height="360" cover />
      <div class="detail-content">
        <div class="article-date">{{ article.date }} · {{ article.category }} · {{ article.readTime }}</div>
        <h1>{{ article.title }}</h1>
        <p class="detail-summary">{{ article.summary }}</p>
        <v-divider class="my-6" />
        <div class="markdown-placeholder">
          <h2>文章正文</h2>
          <p>这里是文章正文展示区域。接入后端后，可以在这里渲染 Markdown 转换后的 HTML 内容。</p>
          <p>建议后续使用 markdown-it 或后端生成的安全 HTML，并配合代码高亮、数学公式和目录组件。</p>
        </div>
      </div>
    </v-card>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { articles } from '@/data/articles'

const route = useRoute()
const article = computed(() => articles.find(item => String(item.id) === String(route.params.id)) || articles[0])
</script>