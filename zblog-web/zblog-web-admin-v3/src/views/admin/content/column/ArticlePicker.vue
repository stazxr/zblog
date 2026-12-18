<template>
  <section>
    <h3>已发布文章</h3>
    <form @submit.prevent="load()">
      <el-input v-model.trim="title" placeholder="搜索文章标题" clearable @clear="load()" />
      <el-button native-type="submit">搜索</el-button>
    </form>
    <p v-if="busy">正在加载…</p>
    <el-button v-else-if="error" @click="load(page)">加载失败，点击重试</el-button>
    <template v-else>
      <p v-if="!rows.length">没有符合条件的已发布文章</p>
      <div class="results">
        <div v-for="row in rows" :key="row.id" class="result">
          <span
            >{{ row.title }}<small>{{ row.authorName }} {{ row.publishTime?.slice(0, 10) }}</small></span
          >
          <el-button
            link
            type="primary"
            :disabled="ids.has(String(row.id))"
            @click="$emit('add', { articleId: String(row.id), articleTitle: row.title })"
          >
            {{ ids.has(String(row.id)) ? '已添加' : '添加' }}
          </el-button>
        </div>
      </div>
      <el-pagination
        v-if="total > 10"
        :current-page="page"
        :total="total"
        layout="prev, pager, next"
        size="small"
        :pager-count="5"
        @current-change="load"
      />
    </template>
  </section>
</template>
<script setup>
import { computed, ref } from 'vue'
import { ElButton, ElInput, ElPagination } from 'element-plus'
import articleApi from '@/api/article'
const props = defineProps({ selected: Array })
defineEmits(['add'])
const ids = computed(() => new Set(props.selected.map((item) => String(item.articleId))))
const title = ref('')
const rows = ref([])
const page = ref(1)
const total = ref(0)
const busy = ref(false)
const error = ref(false)
let sequence = 0
let applied = ''
async function load(next = 1) {
  const request = ++sequence
  if (next === 1) applied = title.value
  page.value = next
  busy.value = true
  error.value = false
  try {
    const result = await articleApi.pageAuditAndPublishList(
      { title: applied, page: next, pageSize: 10, tagStatus: '1', articleStatus: 5 },
      { silent: true, dataOnly: true }
    )
    if (request !== sequence) return
    rows.value = result.records
    total.value = result.total
  } catch {
    if (request === sequence) error.value = true
  } finally {
    if (request === sequence) busy.value = false
  }
}
load()
</script>
<style scoped>
form,
.result {
  display: flex;
  gap: 8px;
  align-items: center;
}
h3 {
  margin: 0 0 12px;
  font-size: 15px;
}
.results {
  max-height: 30vh;
  overflow: auto;
  margin: 8px 0;
}
.result {
  min-height: 52px;
  border-bottom: 1px solid var(--el-border-color-lighter);
}
span {
  flex: 1;
}
small {
  display: block;
  color: var(--el-text-color-secondary);
}
.el-pagination {
  overflow: auto;
}
</style>
