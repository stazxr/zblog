<template>
  <PageBanner :label="route.meta.pageLabel" :title="route.meta.title" />
  <div class="page-shell library">
    <v-breadcrumbs :items="[{ title: '首页', to: '/' }, { title: route.meta.title, disabled: true }]" />
    <form v-if="search" class="search-form" role="search" @submit.prevent="submit">
      <v-text-field
        v-model="keyword"
        label="搜索标题、摘要和正文"
        maxlength="80"
        hide-details
        clearable
        variant="outlined"
        prepend-inner-icon="mdi-magnify"
        @click:clear="router.push('/search')"
      />
      <v-btn type="submit" color="primary" height="54" :disabled="!keyword?.trim()">搜索</v-btn>
    </form>
    <template v-if="group">
      <v-skeleton-loader v-if="loading" type="list-item" />
      <v-alert v-else-if="error" type="warning" variant="tonal">
        {{ error }} <v-btn variant="text" @click="retry">重试</v-btn>
      </v-alert>
      <nav v-else class="groups" :aria-label="route.meta.title">
        <v-chip :to="route.path" :variant="!selected ? 'flat' : 'tonal'" color="primary">全部</v-chip>
        <template v-for="(item, i) in options" :key="item.id">
          <strong v-if="archive && item.id.slice(0, 4) !== options[i - 1]?.id.slice(0, 4)">{{ item.id.slice(0, 4) }} 年</strong>
          <v-chip
            :to="{ path: route.path, query: { [group.field]: item.id } }"
            :variant="selected === item.id ? 'flat' : 'tonal'"
            color="primary"
          >
            {{ archive ? item.id.slice(5) + ' 月' : item.name }} · {{ item.articleCount }}
          </v-chip>
        </template>
      </nav>
    </template>
    <p v-if="search && !term" class="text-medium-emphasis">输入关键词，查找你想读的文章。</p>
    <template v-else>
      <p v-if="term" class="mb-4">与「{{ term }}」相关的文章</p>
      <ArticleFeed :filters="filters" :archive="archive" :size="archive ? 24 : 12" />
    </template>
  </div>
</template>

<script setup>
defineOptions({ name: 'ArticleLibrary' })

import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import portal from '@/api/portal'
import { useReading } from '@/composables/useReading'
import PageBanner from '@/components/PageBanner.vue'
import ArticleFeed from '@/components/ArticleFeed.vue'

const route = useRoute()
const router = useRouter()
const groups = {
  Column: { field: 'columnId', list: 'columns' },
  Category: { field: 'categoryId', list: 'categories' },
  Tag: { field: 'tagId', list: 'tags' },
  Archive: { field: 'month', list: 'months' }
}
const group = computed(() => groups[route.name])
const archive = computed(() => route.name === 'Archive')
const search = computed(() => route.name === 'Search')
const keyword = ref('')
const term = computed(() => search.value && typeof route.query.q === 'string' ? route.query.q.trim().slice(0, 80) : '')
watch(term, value => { keyword.value = value }, { immediate: true })

const { data, loading, error, retry } = useReading(() => group.value ? true : null, portal.queryArticleIndex)
const options = computed(() => data.value?.[group.value?.list] || [])
const selected = computed(() => {
  const value = route.query[group.value?.field]
  const pattern = archive.value ? /^[0-9]{4}-(0[1-9]|1[0-2])$/ : /^[1-9][0-9]{0,18}$/
  return typeof value === 'string' && pattern.test(value) ? value : ''
})
const filters = computed(() => {
  if (term.value) return { keyword: term.value }
  if (selected.value) return { [group.value.field]: selected.value }
  return {}
})

function submit() {
  const q = keyword.value?.trim()
  if (q) router.push({ path: '/search', query: { q }})
}
</script>

<style scoped>
.library { padding: 24px 0 64px; min-height: 65vh; }
.search-form, .groups { display: flex; align-items: center; gap: 12px; margin-bottom: 28px; }
.search-form { max-width: 760px; }
.groups { flex-wrap: wrap; }
.groups strong { flex-basis: 100%; }
.library p { overflow-wrap: anywhere; }
</style>
