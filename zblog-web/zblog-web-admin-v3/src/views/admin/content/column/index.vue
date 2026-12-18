<template>
  <muses-list ref="list" :tools="tools" :query="columns.pageColumnList">
    <template #filters="{ filters }">
      <muses-search-form-item
        ><el-input v-model.trim="filters.name" clearable placeholder="专栏名称"
      /></muses-search-form-item>
      <muses-search-form-item
        ><el-input v-model.trim="filters.slug" clearable placeholder="路径标识"
      /></muses-search-form-item>
    </template>
    <template #actions="{ row }">
      <el-button v-if="has('COLUA001')" :disabled="busy" type="primary" :icon="Plus" @click="open()">新增</el-button>
      <el-button v-if="has('COLUQ002')" :disabled="busy || !row" :icon="View" @click="open(row, true)">详情</el-button>
      <el-button v-if="has('COLUU001')" :disabled="busy || !row" :icon="Edit" @click="open(row)">编辑</el-button>
      <el-button v-if="has('COLUD001')" :disabled="busy || !row" :icon="Delete" plain type="danger" @click="remove(row)"
        >删除</el-button
      >
    </template>
    <el-table-column
      v-for="(label, key) in tools.visible(tools.columns)"
      :key="key"
      :prop="key"
      :label="label"
      :width="tools.widths[label]"
      :min-width="key === 'name' ? 180 : key === 'description' ? 240 : 95"
      show-overflow-tooltip
    >
      <template #default="{ row }">
        <el-tag v-if="key === 'enabled'" :type="row.enabled ? 'success' : 'info'">{{
          row.enabled ? '启用' : '草稿'
        }}</el-tag>
        <template v-else>{{ row[key] ?? '—' }}</template>
      </template>
    </el-table-column>
  </muses-list>
  <column-editor v-if="current" :record="current" :readonly="readonly" @close="current = null" @saved="list.load()" />
</template>
<script setup>
import { ref } from 'vue'
import { ElButton, ElInput, ElTableColumn, ElTag } from 'element-plus'
import { Plus, View, Edit, Delete } from '@element-plus/icons-vue'
import { usePermission } from '@/utils/usePermission'
import { useTableTools } from '@/plugins/muses/components/table-toolbar'
import { MusesMessage as message } from '@/plugins/muses/message'
import columns from '@/api/column'
import ColumnEditor from './ColumnEditor.vue'

defineOptions({ name: 'ColumnManagement' })
const has = usePermission()
const tools = useTableTools('columns', {
  name: '专栏名称',
  slug: '路径标识',
  description: '专栏简介',
  articleCount: '文章数',
  sort: '排序',
  enabled: '状态'
})
const list = ref()
const current = ref()
const readonly = ref(false)
const busy = ref(false)
async function open(row, view = false) {
  busy.value = true
  try {
    current.value = row
      ? await columns.queryColumnDetail({ columnId: row.id })
      : { name: '', slug: '', description: '', sort: 1, enabled: false, articleList: [] }
    readonly.value = view
  } catch (e) {
    message.error(e.message)
  } finally {
    busy.value = false
  }
}
async function remove(row) {
  busy.value = true
  try {
    await message.confirmDelete('删除专栏「' + row.name + '」及其目录？原文章将保留。', '删除专栏')
    await columns.deleteColumn({ columnId: row.id })
    message.success('专栏已删除')
    await list.value.load()
  } catch (e) {
    if (e instanceof Error) message.error(e.message)
  } finally {
    busy.value = false
  }
}
</script>
<style scoped>
small {
  margin: 6px 12px;
  color: var(--el-text-color-secondary);
}
</style>
