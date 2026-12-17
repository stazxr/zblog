<script setup>
import { Delete as btnDelete } from '@element-plus/icons-vue'
import { useTableTools } from '@/plugins/muses/components/table-toolbar'
import { onMounted, ref } from 'vue'
import { ElInput, ElButton, ElSelect, ElOption, ElTableColumn } from 'element-plus'
import { scan, cacheValue, deleteCache } from '@/services/maintain'
import monitorApi from '@/api/monitor'
const { getOptions } = monitorApi
import { localPage } from '@/utils/localPage'
import { usePermission } from '@/utils/usePermission'
import { MusesMessage as message } from '@/plugins/muses/message'
defineOptions({ name: 'CacheManagement' })
const list = ref()
const patterns = ref([])
const visible = ref(false)
const content = ref('')
const busy = ref(false)
const can = usePermission()
let order
const query = localPage(
  (filters) => scan(filters.pattern),
  (rows, filters) => {
    const matches = rows.filter((item) => item.key.includes(filters.key || ''))
    if (order) matches.sort((a, b) => (a.ttl - b.ttl) * (order === 'ascending' ? 1 : -1))
    return matches
  }
)
function sort(event) {
  order = event.order
  list.value.load()
}
function ttl(value) {
  if (value == null) return '—'
  if (value === -1) return '永久'
  if (value <= 0) return '已过期'
  const seconds = Math.ceil(value / 1000)
  return [
    Math.floor(seconds / 86400) + '天',
    (Math.floor(seconds / 3600) % 24) + '时',
    (Math.floor(seconds / 60) % 60) + '分',
    (seconds % 60) + '秒'
  ]
    .filter((v) => !v.startsWith('0'))
    .join(' ')
}
async function action(key, remove = false) {
  busy.value = true
  try {
    if (remove) {
      await message.confirmDelete('确认删除缓存「' + key + '」？', '删除缓存')
      await deleteCache(key)
      message.success('缓存已删除')
      await list.value.search()
    } else {
      const value = await cacheValue(key)
      content.value = typeof value === 'string' ? value : JSON.stringify(value, null, 2)
      visible.value = true
    }
  } catch (e) {
    if (e instanceof Error) message.error(e.message)
  } finally {
    busy.value = false
  }
}
onMounted(async () => {
  try {
    patterns.value = await getOptions('CACHE_PATTERN_CONFIG')
  } catch (e) {
    message.error(e.message)
  }
})

const tools = useTableTools('cache', ['KEY', '类型', 'TTL'])
</script>
<template>
  <muses-list :tools="tools" ref="list" :query="query" @sort="sort">
    <template #filters="{ filters }">
      <muses-search-form-item>
        <el-select v-model="filters.pattern" placeholder="缓存类型" clearable filterable>
          <el-option v-for="item in patterns" :key="item.value" :value="item.value" :label="item.name" />
        </el-select>
      </muses-search-form-item>
      <muses-search-form-item><el-input v-model="filters.key" placeholder="KEY" clearable /></muses-search-form-item>
    </template>
    <template #actions="{ row }">
      <el-button v-if="can('CACHQ002')" :disabled="!row || busy" type="primary" @click="action(row.key)"
        >查看内容</el-button
      >
      <el-button
        v-if="can('CACHD001')"
        :disabled="!row || busy"
        @click="action(row.key, true)"
        type="danger"
        plain
        :icon="btnDelete"
        >删除缓存</el-button
      >
    </template>
    <el-table-column
      :width="tools.widths['KEY']"
      v-if="tools.show('KEY')"
      prop="key"
      label="KEY"
      min-width="250"
      show-overflow-tooltip
    />
    <el-table-column v-if="tools.show('类型')" prop="type" label="类型" :width="tools.widths['类型'] ?? 120" />
    <el-table-column
      v-if="tools.show('TTL')"
      prop="ttl"
      label="TTL"
      :width="tools.widths['TTL'] ?? 180"
      sortable="custom"
    >
      <template #default="{ row }">{{ ttl(row.ttl) }}</template>
    </el-table-column>
  </muses-list>
  <muses-dialog
    v-if="visible"
    title="缓存详情"
    :width="600"
    @close="
      visible = false;
      content = ''
    "
  >
    <pre>{{ content }}</pre>
    <template #footer><el-button @click="visible = false">关闭</el-button></template>
  </muses-dialog>
</template>
<style scoped>
pre {
  white-space: pre-wrap;
  overflow-wrap: anywhere;
  max-height: 55vh;
  overflow: auto;
}
</style>
