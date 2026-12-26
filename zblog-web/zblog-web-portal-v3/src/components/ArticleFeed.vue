<template>
  <div ref="feed" class="feed" :aria-busy="loading">
    <div v-if="loading" class="article-grid">
      <v-skeleton-loader v-for="n in 3" :key="n" type="image, article" />
    </div>
    <v-alert v-else-if="error" type="warning" variant="tonal">
      {{ error }} <v-btn variant="text" @click="retry">重试</v-btn>
    </v-alert>
    <div v-else-if="!articles.length" class="py-12 text-center text-medium-emphasis">
      <v-icon icon="mdi-book-open-page-variant-outline" size="36" class="mb-3" />
      <p>{{ page > 1 ? '当前页没有文章' : filters.keyword ? '没有找到相关文章，试试其他关键词' : '暂无可阅读的文章' }}</p>
      <v-btn v-if="page > 1" variant="text" @click="changePage(1)">回到第一页</v-btn>
    </div>
    <div v-else-if="archive" class="timeline">
      <RouterLink v-for="item in articles" :key="item.id" :to="{ name: 'Article', params: { id: item.id } }">
        <time>{{ item.date }}</time><strong>{{ item.title }}</strong>
      </RouterLink>
    </div>
    <div v-else class="article-grid">
      <ArticleCard v-for="item in articles" :key="item.id" :article="item" />
    </div>
    <v-pagination
      v-if="pages > 1"
      class="mt-6"
      :model-value="page"
      :length="pages"
      :total-visible="mobile ? 3 : 5"
      :density="mobile ? 'compact' : 'default'"
      rounded="circle"
      @update:model-value="changePage"
    />
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useDisplay } from 'vuetify'
import portal from '@/api/portal'
import { useWebsiteStore } from '@/stores/website'
import { useReading, readingTime, dateText } from '@/composables/useReading'
import ArticleCard from './ArticleCard.vue'

const props = defineProps({
  filters: { type: Object, default: () => ({}) },
  archive: Boolean,
  size: { type: Number, default: 12 }
})
const route = useRoute()
const router = useRouter()
const website = useWebsiteStore()
const { smAndDown: mobile } = useDisplay()
const feed = ref()
const page = computed(() => /^[1-9]\d{0,6}$/.test(route.query.page) ? Number(route.query.page) : 1)
const params = computed(() => ({ ...props.filters, page: page.value, pageSize: props.size }))
const { data, loading, error, retry } = useReading(params, portal.queryArticleList)
const pages = computed(() => Math.ceil(Number(data.value?.total || 0) / props.size))
const articles = computed(() => (data.value?.records || data.value?.list || []).map(item => ({
  ...item,
  cover: item.coverImageList?.find(Boolean) || website.websiteConfig?.defaultArticleCover,
  category: item.categoryName || '未分类',
  date: dateText(item.publishTime),
  views: item.viewCount || 0,
  comments: item.commentCount || 0,
  tags: item.tagNames || [],
  readTime: readingTime(item.wordsCount)
})))

async function changePage(value) {
  await router.push({ query: { ...route.query, page: value === 1 ? undefined : value }})
  feed.value?.scrollIntoView({ block: 'start' })
}
</script>

<style scoped>
.feed { scroll-margin-top: 92px; }
.timeline { border-left: 2px solid rgba(var(--v-theme-primary), .25); margin: 12px; }
.timeline a { display: flex; gap: 20px; align-items: baseline; padding: 14px 0; overflow-wrap: anywhere; }
.timeline a::before { content: ''; flex: 0 0 10px; height: 10px; border-radius: 50%; margin-left: -6px; background: rgb(var(--v-theme-primary)); }
.timeline time { white-space: nowrap; opacity: .7; font-size: 14px; }
.timeline a:hover { color: rgb(var(--v-theme-primary)); }
@media (max-width: 600px) { .timeline a { gap: 10px; } }
</style>
