<template>
  <section class="muses-list">
    <muses-search-form :item-width="160" @submit.prevent="search">
      <slot name="filters" :filters="filters" :search="search" />
      <muses-search-form-item btn>
        <el-button native-type="submit" :disabled="loading" type="primary">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </muses-search-form-item>
    </muses-search-form>
    <div class="actions">
      <slot name="actions" :row="loading ? null : selected" />
      <muses-table-toolbar v-if="tools" resizable :loading="loading" :tools="tools" @refresh="refresh" />
    </div>
    <div class="table-frame" :class="{ refreshing: loading && rows.length }">
      <span v-if="loading" class="sr-only" role="status">正在加载列表</span>
      <el-table
        ref="tableRef"
        border
        @header-dragend="(width, old, column) => tools?.rememberWidth(width, column)"
        v-bind="tableProps"
        :size="tools?.size || tableProps?.size || undefined"
        :data="rows"
        highlight-current-row
        :aria-busy="loading"
        @current-change="selected = $event"
        @sort-change="$emit('sort', $event)"
      >
        <slot />
        <template #empty>
          <el-skeleton v-if="loading" :rows="3" animated aria-label="正在加载" />
          <div v-else-if="error" role="alert" class="load-error">
            <strong>列表加载失败</strong>
            <span>{{ error }}</span>
            <el-button type="primary" plain @click="load">重新加载</el-button>
          </div>
          <muses-empty v-else-if="Object.keys(applied).length" description="没有符合条件的记录">
            <el-button @click="reset">清空筛选</el-button>
          </muses-empty>
          <muses-empty v-else description="暂无数据" />
        </template>
      </el-table>
    </div>
    <muses-pagination
      v-if="!unpaged && total > 0 && !error"
      v-model:current-page="page"
      v-model:page-size="size"
      :total="total"
      :page-sizes="[10, 20, 30, 50]"
      layout="total, prev, pager, next, sizes"
      @size-change="page = 1"
      @change="onPaginationChange"
    />
  </section>
</template>

<script setup>
defineOptions({
  name: 'MusesList'
})
const props = defineProps({
  initialFilters: Object,
  query: { type: Function, required: true },
  tools: Object,
  tableProps: Object,
  unpaged: Boolean
})
defineEmits(['sort'])
const filters = ref({ ...props.initialFilters })
const tableRef = ref(null)
const selected = ref(null)
const rows = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const loading = ref(true)
const error = ref('')
let applied = { ...props.initialFilters }
let sequence = 0
let requestedPage
let requestedSize

function onPaginationChange() {
  // 搜索和删除回退页码时已主动加载，忽略分页组件回传的相同页码和条数
  if (page.value !== requestedPage || size.value !== requestedSize) return load()
}

async function load() {
  const current = ++sequence
  requestedPage = page.value
  requestedSize = size.value
  tableRef.value?.setCurrentRow()
  selected.value = null
  loading.value = true
  error.value = ''
  try {
    const result = await props.query({ ...applied, page: page.value, pageSize: size.value }, applied)
    if (current !== sequence) return
    total.value = Number(result.total)
    const last = Math.max(1, Math.ceil(total.value / size.value))
    if (!props.unpaged && page.value > last) {
      page.value = last
      return load()
    }
    rows.value = result.records
  } catch (cause) {
    if (current !== sequence) return
    error.value = cause?.message || '暂时无法加载列表'
    rows.value = []
    total.value = 0
  } finally {
    if (current === sequence) loading.value = false
  }
}
function refresh() {
  // 使用新的条件对象让 localPage 重新请求全量数据，保留当前页和已提交的筛选条件。
  applied = { ...applied }
  return load()
}
function search() {
  applied = Object.fromEntries(Object.entries(filters.value).filter(([, v]) => v != null && v !== ''))
  page.value = 1
  return load()
}
function reset() {
  filters.value = {}
  return search()
}
onMounted(load)
function searchWith(criteria) {
  filters.value = { ...criteria }
  return search()
}
defineExpose({ load, refresh, search, reset, searchWith })
</script>

<style scoped>
.muses-list {
  min-width: 0;
  --el-color-primary: var(--admin-accent);
  --el-color-primary-light-9: #edf4ff;
}
.actions {
  padding-top: 12px;
  border-top: 1px solid var(--admin-line);
  align-items: center;
  margin-bottom: 12px;
  display: flex;
  flex-wrap: wrap;
  row-gap: 6px;
}
.el-table {
  font-size: 13px;
  font-variant-numeric: tabular-nums;
  --el-table-header-bg-color: #f5f8fc;
  --el-table-header-text-color: #52647c;
  --el-table-text-color: #303f55;
  --el-table-border-color: #e9eef5;
  --el-table-current-row-bg-color: #eaf3ff;
}
.el-pagination {
  margin-top: 14px;
  overflow: auto;
}
.el-table :deep(th) {
  font-size: 12px;
  font-weight: 600;
}
.el-table :deep(.el-table__body td.el-table__cell) {
  transition: none;
}
.el-table :deep(.current-row > td:first-child) {
  box-shadow: inset 3px 0 var(--admin-accent);
}
.el-table :deep(.cell) {
  padding-inline: 10px;
}
.el-pagination :deep(.el-pager li.is-active) {
  background: #eaf2ff;
  border-radius: 5px;
}
.table-frame {
  position: relative;
  min-width: 0;
}
.refreshing::after {
  content: '';
  position: absolute;
  inset: 0 0 auto;
  height: 3px;
  z-index: 4;
  background: linear-gradient(90deg, #dbeafe, var(--admin-accent), #dbeafe);
  background-size: 200% 100%;
  animation: progress 1s linear infinite;
}
.refreshing .el-table {
  opacity: 0.65;
  pointer-events: none;
}
@keyframes progress {
  to {
    background-position: 200% 0;
  }
}
.sr-only {
  position: absolute;
  width: 1px;
  height: 1px;
  overflow: hidden;
  clip-path: inset(50%);
}
.table-frame :deep(.el-table__empty-text) {
  width: 100%;
  padding: 20px;
  box-sizing: border-box;
  line-height: 1.6;
}
.load-error {
  display: grid;
  justify-items: center;
  gap: 10px;
  padding: 18px 0;
  overflow-wrap: anywhere;
  color: #52647c;
}
.load-error strong {
  color: #24344b;
}
@media (prefers-reduced-motion: reduce) {
  .refreshing::after {
    animation: none;
  }
}
@media (max-width: 760px) {
  .actions :deep(.el-button:not(.is-text)) {
    min-height: 38px;
    padding-inline: 9px;
  }
  .table-frame :deep(.el-scrollbar__bar.is-horizontal) {
    height: 6px;
    opacity: 1;
    display: block;
  }
  .table-frame :deep(.el-table__body-wrapper .el-scrollbar__view) {
    padding-bottom: 6px;
  }
  .table-frame :deep(.el-empty__image) {
    width: 84px;
  }
}
</style>
