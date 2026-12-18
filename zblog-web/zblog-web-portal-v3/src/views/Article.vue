<template>
  <div class="page-shell inner-page">
    <v-breadcrumbs :items="[{ title: '首页', to: '/' }, { title: '文章', disabled: true }]" />
    <v-card v-if="isPublic" class="article-detail">
      <div class="detail-content">
        <p v-if="loading">正在读取文章…</p>
        <p v-else-if="!source">{{ error || '这篇文章目前无法公开阅读。' }}</p>
        <template v-else>
          <h1>{{ source.title }}</h1>
          <p class="detail-summary">{{ source.summary }}</p>
          <v-divider class="my-6" />
          <article-markdown :source="source" />
        </template>
      </div>
    </v-card>
    <v-card v-else class="article-detail">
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
import { computed, ref, watch } from 'vue'
import ArticleMarkdown from '@/components/ArticleMarkdown.vue'
import ai from '@/api/ai'
import { useRoute } from 'vue-router'
import { articles } from '@/data/articles'

const route = useRoute()
const article = computed(() => articles.find(item => String(item.id) === String(route.params.id)))
const isPublic = computed(() => route.query.source === 'blog' || !article.value)
const source = ref()
const loading = ref(false)
const error = ref('')
watch(() => isPublic.value && route.params.id, async (id, previous, cleanup) => {
  if (!id) return
  let active = true
  cleanup(() => { active = false })
  source.value = null
  loading.value = true
  error.value = ''
  try {
    const result = await ai.article({ id })
    if (active) source.value = result?.data
  } catch {
    if (active) error.value = '文章读取失败，请稍后重试。'
  } finally {
    if (active) loading.value = false
  }
}, { immediate: true })
</script>
