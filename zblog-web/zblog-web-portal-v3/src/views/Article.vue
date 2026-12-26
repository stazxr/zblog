<template>
  <PageBanner v-if="article" label="article" :title="article.title" :cover="cover" />
  <PageBanner v-else-if="!loading && !error" label="article404" title="暂时无法阅读" />
  <div class="page-shell reading">
    <v-progress-linear class="progress" :model-value="progress" color="primary" height="3" />
    <v-breadcrumbs :items="[{ title: '首页', to: '/' }, { title: '文章', to: '/articles' }, { title: '阅读', disabled: true }]" />
    <v-skeleton-loader v-if="loading" type="article, image, paragraph" />
    <v-alert v-else-if="error" type="warning" variant="tonal">
      {{ error }} <v-btn variant="text" @click="retry">重新加载</v-btn>
    </v-alert>
    <v-card v-else-if="!article" class="pa-10 text-center">
      <h2>文章不存在或暂时无法阅读</h2>
      <p class="my-4">文章可能已下线，或当前账号没有阅读权限。</p>
      <v-btn to="/articles" color="primary">浏览其他文章</v-btn>
    </v-card>
    <template v-else>
      <v-card ref="card" class="paper">
        <div class="copy">
          <RouterLink v-if="article.categoryId" :to="{ path: '/category', query: { categoryId: article.categoryId } }">
            {{ article.categoryName }}
          </RouterLink>
          <div class="meta">
            <span>{{ article.authorName || '作者' }}</span>
            <time>{{ dateText(article.publishTime) }}</time>
            <span>{{ article.wordsCount || 0 }} 字</span>
            <span>约 {{ readingTime(article.wordsCount) }}</span>
            <span>{{ Number(article.viewCount || 0) + counted }} 次阅读</span>
          </div>
          <div class="meta">
            <v-chip
              v-for="tag in article.labels"
              :key="tag.id"
              size="small"
              color="primary"
              :to="{ path: '/tag', query: { tagId: tag.id } }"
            ># {{ tag.name }}</v-chip>
          </div>
          <p v-if="article.summary" class="abstract">{{ article.summary }}</p>
          <ArticleMarkdown :source="article" />
          <p v-if="sourceLink" class="mt-6">原文 · <a :href="sourceLink" target="_blank" rel="noopener noreferrer">{{ article.sourceName || sourceLink }}</a></p>
        </div>
      </v-card>
      <nav class="neighbors">
        <RouterLink v-if="article.previous" :to="'/article/' + article.previous.id">← 上一篇 · {{ article.previous.title }}</RouterLink>
        <RouterLink v-if="article.next" :to="'/article/' + article.next.id">下一篇 · {{ article.next.title }} →</RouterLink>
      </nav>
      <v-card v-if="article.related?.length" class="pa-6">
        <h3>相关推荐</h3>
        <RouterLink v-for="item in article.related" :key="item.id" class="d-block mt-3" :to="'/article/' + item.id">{{ item.title }}</RouterLink>
      </v-card>
    </template>
  </div>
</template>

<script setup>
import PageBanner from '@/components/PageBanner.vue'
defineOptions({ name: 'ArticleDetail' })

import { computed, ref, watch, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import ArticleMarkdown from '@/components/ArticleMarkdown.vue'
import { useWebsiteStore } from '@/stores/website'
import { useReading, dateText, readingTime } from '@/composables/useReading'
import { updateMeta } from '@/utils/website'
import { recordVisitorLog } from '@/utils/visitor'
import portal from '@/api/portal'

const route = useRoute()
const website = useWebsiteStore()
const id = computed(() => /^[1-9][0-9]{0,18}$/.test(route.params.id) ? route.params.id : null)
const { data: article, loading, error, retry } = useReading(id, portal.queryArticleDetail)
const cover = computed(() => article.value?.coverImageList?.find(Boolean) || '')
const sourceLink = computed(() => /^https?:\/\//i.test(article.value?.sourceUrl) ? article.value.sourceUrl : '')
const counted = ref(0)
const card = ref()
const progress = ref(0)

function updateProgress() {
  const rect = card.value?.$el?.getBoundingClientRect()
  if (!rect) return
  const distance = rect.height - window.innerHeight + 60
  progress.value = distance <= 0 ? 100 : Math.min(100, Math.max(0, (60 - rect.top) / distance * 100))
}

watch(article, async(value, old, cleanup) => {
  counted.value = 0
  progress.value = 0
  if (!value) return
  document.title = (value.seoTitle || value.title) + ' · ' + (website.websiteConfig?.websiteName || '一隅藏记')
  updateMeta('keywords', value.seoKeywords || website.websiteConfig?.websiteKeywords)
  updateMeta('description', value.seoDescription || value.summary || website.websiteConfig?.websiteDescription)
  recordVisitorLog()
  const observer = new ResizeObserver(updateProgress)
  cleanup(() => observer.disconnect())
  await nextTick()
  if (value !== article.value || !card.value) return
  observer.observe(card.value.$el)
  try {
    const result = await portal.viewArticle(value.id)
    if (value === article.value && result.data === true) counted.value = 1
  } catch { /* 统计失败不影响阅读 */ }
})
onMounted(() => window.addEventListener('scroll', updateProgress, { passive: true }))
onBeforeUnmount(() => window.removeEventListener('scroll', updateProgress))
</script>

<style scoped>
.reading { max-width: 960px; padding: calc(var(--header-height) + 22px) 0 64px; overflow-wrap: anywhere; }
.progress { position: fixed; top: 0; left: 0; z-index: 2100; }
.paper { border-radius: 20px; }
.copy { padding: clamp(18px, 5vw, 52px); }
.meta, .neighbors { display: flex; align-items: center; flex-wrap: wrap; gap: 8px 18px; margin-bottom: 16px; }
.meta { font-size: 14px; color: rgba(var(--v-theme-on-surface), .72); }
.abstract { padding: 16px 20px; margin: 24px 0; background: rgba(var(--v-theme-primary), .06); border-radius: 12px; line-height: 1.85; }
.neighbors { justify-content: space-between; padding: 22px 4px; }
a { color: rgb(var(--v-theme-primary)); }
.page-banner + .reading, .plain-title + .reading { padding-top: 22px; }
</style>
