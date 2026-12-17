<script setup>
import { computed, ref } from 'vue'
import { ElButton, ElTableColumn, ElInput, ElOption, ElSelect } from 'element-plus'
import { useRoute } from 'vue-router'
import { usePermission } from '@/utils/usePermission'
import { MusesMessage as message } from '@/plugins/muses/message'
import { readPosition, writePosition } from '@/services/operations'
import { articleUrl, useStats } from '../ranking'
import StatsPanel from '../StatsPanel.vue'

defineOptions({ name: 'HotArticle' })
const route = useRoute()
const has = usePermission()
const { rows, range, dates, loading, error, allowed, load } = useStats('HARTQ001')
const title = ref('')
const author = ref('')
const category = ref(String(route.query.category || ''))
if (['today', 'week', 'month', 'custom'].includes(route.query.range)) {
  range.value = route.query.range
  if (range.value === 'custom') dates.value = [route.query.start, route.query.end]
}
const groupName =
  route.query.parent === '1' ? (row) => row.parentCategoryName || row.categoryName : (row) => row.categoryName
const categories = computed(() => [...new Set(rows.value.map(groupName))])
const filtered = computed(() =>
  rows.value.filter(
    (row) =>
      (!category.value || groupName(row) === category.value) &&
      (row.title || '').toLowerCase().includes(title.value.toLowerCase()) &&
      (row.authorName || '').includes(author.value)
  )
)
const saving = ref(false)
async function recommend(row) {
  if (saving.value) return
  saving.value = true
  try {
    const position = await readPosition()
    if (position.items.some((item) => item.articleId === row.id)) return message.warning('文章已在推荐名单中')
    if (position.mode === 'auto') return message.warning('请先在推荐管理中切换到手动或混合模式')
    try {
      await message.confirm('将「' + row.title + '」加入首页精选首位？' + '', '加入精选')
    } catch {
      return
    }
    if (!allowed.value || !has('RECOU001')) return
    position.items.unshift({
      articleId: row.id,
      enabled: true,
      title: '',
      summary: '',
      cover: '',
      reason: '',
      start: null,
      end: null
    })
    await writePosition(position)
    message.success('已加入首页精选')
  } catch (e) {
    message.error(e.message)
  } finally {
    saving.value = false
  }
}
</script>
<template>
  <stats-panel
    title="热门文章"
    :rows="filtered"
    v-model:range="range"
    v-model:dates="dates"
    :loading="loading"
    :error="error"
    :allowed="allowed"
    @reload="load"
  >
    <template #filters>
      <el-input v-model.trim="title" clearable placeholder="文章标题" />
      <el-input v-model.trim="author" clearable placeholder="作者" />
      <el-select v-model="category" clearable filterable placeholder="全部分类">
        <el-option v-for="name in categories" :key="name" :label="name" :value="name" />
      </el-select>
    </template>
    <el-table-column label="文章" min-width="220" show-overflow-tooltip>
      <template #default="{ row }"
        ><a :href="articleUrl(row.id)" target="_blank" rel="noopener">{{ row.title }}</a></template
      >
    </el-table-column>
    <el-table-column v-if="has('RECOQ001') && has('RECOU001')" label="操作" width="110">
      <template #default="{ row }"
        ><el-button link type="primary" :disabled="saving" @click="recommend(row)">加入精选</el-button></template
      >
    </el-table-column>
    <el-table-column label="作者" prop="authorName" min-width="120" />
    <el-table-column label="分类" prop="categoryName" min-width="120" />
  </stats-panel>
</template>
