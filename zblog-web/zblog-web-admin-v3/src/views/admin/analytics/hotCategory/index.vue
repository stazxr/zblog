<template>
  <stats-panel
    title="热门分类"
    category
    :rows="groups"
    v-model:range="range"
    v-model:dates="dates"
    :loading="loading"
    :error="error"
    :allowed="allowed"
    @reload="load"
  >
    <template #filters>
      <el-input v-model.trim="name" clearable placeholder="分类名称" />
      <el-switch v-model="parent" active-text="按一级分类汇总" />
    </template>
    <el-table-column type="expand">
      <template #default="{ row }">
        <ol>
          <li v-for="article in row.articles.slice(0, 5)" :key="article.id">
            <a :href="articleUrl(article.id)" target="_blank" rel="noopener">{{ article.title }}</a> · 热度
            {{ article.score }}
          </li>
        </ol>
      </template>
    </el-table-column>
    <el-table-column label="分类（展开查看热门文章）" min-width="220">
      <template #default="{ row }">
        <el-button v-if="has('HARTQ001') && router.hasRoute('HotArticle')" link type="primary" @click="drill(row.title)"
          >{{ row.title }} ›</el-button
        >
        <span v-else>{{ row.title }}</span>
      </template>
    </el-table-column>
  </stats-panel>
</template>
<script setup>
import { computed, ref } from 'vue'
import { ElButton, ElTableColumn, ElInput, ElSwitch } from 'element-plus'
import { useRouter } from 'vue-router'
import { usePermission } from '@/utils/usePermission'
import { metrics, articleUrl, useStats } from '../ranking'
import StatsPanel from '../StatsPanel.vue'

defineOptions({ name: 'HotCategory' })
const has = usePermission()
const router = useRouter()
const { rows, range, dates, loading, error, allowed, load } = useStats('HCATQ001')
const name = ref('')
const parent = ref(false)
const groups = computed(() => {
  const map = new Map()
  let total = 0
  for (const article of rows.value) {
    const title = (parent.value && article.parentCategoryName) || article.categoryName
    if (!map.has(title))
      map.set(title, {
        id: title,
        title,
        articles: [],
        count: 0,
        trend: parent.value ? article.parentTrend : article.categoryTrend,
        previousRanks: parent.value ? article.parentRanks : article.categoryRanks
      })
    const group = map.get(title)
    group.articles.push(article)
    group.count++
    total += article.viewCount
    for (const key of Object.keys(metrics)) group[key] = (group[key] || 0) + article[key]
  }
  return [...map.values()]
    .filter((g) => g.title.includes(name.value))
    .map((g) => ({
      ...g,
      average: Number((g.score / g.count).toFixed(1)),
      share: total ? Number(((100 * g.viewCount) / total).toFixed(2)) : 0
    }))
})
function drill(category) {
  router.push({
    name: 'HotArticle',
    query: {
      category,
      range: range.value,
      start: dates.value?.[0],
      end: dates.value?.[1],
      parent: parent.value ? '1' : '0'
    }
  })
}
</script>
