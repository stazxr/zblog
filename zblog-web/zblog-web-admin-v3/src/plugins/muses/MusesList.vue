<script setup>
import { onMounted, ref } from 'vue'
import { ElTable, ElButton } from 'element-plus'
import 'element-plus/es/components/table/style/css'
const props = defineProps({ query:{ type:Function, required:true }, tableProps:Object, unpaged:Boolean })
defineEmits(['sort'])
const filters = ref({})
const selected = ref(null)
const rows = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const loading = ref(false)
const error = ref('')
let applied = {}
let sequence = 0
async function load() {
  const current = ++sequence
  selected.value = null
  loading.value = true
  error.value = ''
  try {
    const result = await props.query({ ...applied, page:page.value, pageSize:size.value }, applied)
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
    error.value = cause.message
    rows.value = []
    total.value = 0
  } finally {
    if (current === sequence) loading.value = false
  }
}
function search() {
  applied = { ...filters.value }
  page.value = 1
  return load()
}
function reset() {
  filters.value = {}
  return search()
}
onMounted(load)
defineExpose({ load, search, reset })
</script>
<template>
  <section>
    <MusesSearchForm :item-width="185" @submit.prevent="search">
      <slot name="filters" :filters="filters" :search="search" />
      <MusesSearchFormItem btn>
        <ElButton native-type="submit" type="success">查询</ElButton>
        <ElButton type="warning" @click="reset">重置</ElButton>
      </MusesSearchFormItem>
    </MusesSearchForm>
    <div class="actions"><slot name="actions" :row="loading ? null : selected" /></div>
    <p v-if="error" role="alert">{{ error }} <ElButton @click="load">重试</ElButton></p>
    <ElTable v-bind="tableProps" :data="rows" highlight-current-row border :aria-busy="loading"
      @current-change="selected = $event" @sort-change="$emit('sort', $event)">
      <slot />
      <template #empty><MusesEmpty :description="loading ? '正在加载…' : '暂无数据'" /></template>
    </ElTable>
    <MusesPagination v-if="!unpaged" v-model:current-page="page" v-model:page-size="size" :total="total" :page-sizes="[10,20,30,50]"
      layout="total, prev, pager, next, sizes" @size-change="page = 1" @change="load" />
  </section>
</template>
<style scoped>
.actions { margin-bottom:12px; display:flex; flex-wrap:wrap; row-gap:6px }
.el-table { font-size:12px; --el-table-header-bg-color:#f8fafc }
.el-pagination { margin-top:14px; overflow:auto }
</style>
