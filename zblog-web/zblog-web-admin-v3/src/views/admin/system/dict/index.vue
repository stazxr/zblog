<template>
  <muses-list :tools="tools" ref="list" :query="query" :table-props="table">
    <template #filters="{ filters, search }">
      <muses-search-form-item v-for="key in searchKeys" :key="key">
        <el-select v-if="dicts[key]" v-model="filters[key]" :placeholder="columns[key]" clearable @change="search">
          <el-option v-for="o in options[key]" :key="o.value" :label="o.name" :value="o.value" />
        </el-select>
        <el-input v-else v-model="filters[key]" :placeholder="columns[key]" clearable />
      </muses-search-form-item>
    </template>
    <template #actions="{ row }">
      <el-button v-if="has('DICTA001')" :disabled="busy" @click="open('add')" type="primary" :icon="btnPlus"
        >新增组</el-button
      >
      <el-button
        v-if="has('DICTA001')"
        :disabled="busy || row?.dictType !== 1"
        @click="open('item', row)"
        type="primary"
        :icon="btnPlus"
        >新增项</el-button
      >
      <el-button v-if="has('DICTQ003')" :disabled="!row || busy" @click="open('detail', row)" :icon="btnView"
        >详情</el-button
      >
      <el-button v-if="has('DICTU001')" :disabled="!row || busy" @click="open('edit', row)" plain :icon="btnEdit"
        >编辑</el-button
      >
      <el-button
        v-if="has('DICTD001')"
        :disabled="busy || !row"
        @click="open('delete', row)"
        type="danger"
        plain
        :icon="btnDelete"
        >删除</el-button
      >
    </template>
    <el-table-column
      :width="tools.widths[label]"
      v-for="(label, key) in tools.visible(columns)"
      :key="key"
      :label="label"
      :prop="key"
      :min-width="key === 'dictName' ? 205 : key.endsWith('Time') ? 162 : 108"
      show-overflow-tooltip
    >
      <template #default="{ row }">
        <span :class="{ inactive: key === 'enabled' && !row.enabled }">{{ display(key, row[key]) }}</span>
      </template>
    </el-table-column>
  </muses-list>
  <muses-dialog v-if="mode === 'detail'" title="字典详情" @close="mode = ''">
    <muses-descriptions :data="detail" :groups="groups" :format="display" />
    <template #footer>
      <el-button @click="mode = ''">关闭</el-button>
      <el-button v-if="has('DICTU001') && target" @click="mode = 'edit'" plain :icon="btnEdit">编辑</el-button>
    </template>
  </muses-dialog>
  <dict-editor
    v-if="['add', 'edit', 'item'].includes(mode)"
    :mode="mode"
    :row="target"
    :detail="detail"
    @close="mode = ''"
    @saved="list.load()"
  />
</template>
<script setup>
import { Plus as btnPlus, View as btnView, Edit as btnEdit, Delete as btnDelete } from '@element-plus/icons-vue'
import { useTableTools } from '@/plugins/muses/components/table-toolbar'
import MusesDialog from '@/plugins/muses/components/dialog'
import MusesDescriptions from '@/plugins/muses/components/descriptions'
import { ref, reactive, onMounted } from 'vue'
import { ElButton, ElInput, ElSelect, ElOption, ElTableColumn } from 'element-plus'
import { systemApi, childItems } from '@/services/system'
import monitorApi from '@/api/monitor'
const { getOptions } = monitorApi
import { usePermission } from '@/utils/usePermission'
import { MusesMessage as message } from '@/plugins/muses/message'
import { columns, filters as searchKeys, dicts, choices } from './fields'
import { auditGroup } from '../audit'
import DictEditor from './DictEditor.vue'

defineOptions({ name: 'DictionaryManagement' })
const api = systemApi('dict')
const has = usePermission()
const list = ref()
const busy = ref(false)
const options = reactive({})
const mode = ref('')
const target = ref(null)
const detail = ref({})
const groups = [
  {
    title: '字典信息',
    fields: [
      { key: 'dictName', label: '字典名称' },
      { key: 'dictKey', label: '字典 KEY' },
      { key: 'dictValue', label: '字典 VALUE', full: true },
      { key: 'dictDesc', label: '字典描述', full: true },
      { key: 'dictType', label: '字典类型' },
      { key: 'subCount', label: '配置项个数' },
      { key: 'dictSort', label: '字典排序' },
      { key: 'enabled', label: '字典状态' },
      { key: 'pid', label: '上级编号' }
    ]
  },
  { ...auditGroup, fields: [...auditGroup.fields, { key: 'remark', label: '备注', full: true }] }
]
const table = reactive({ rowKey: 'id' })
table.lazy = true
table.load = async (row, node, resolve) => {
  try {
    resolve(await childItems(row.id))
  } catch (e) {
    resolve([])
    message.error(e.message)
  }
}
async function query(params) {
  const data = await api.list(params)
  table.key = (table.key || 0) + 1
  for (const row of data.records) row.hasChildren = row.subCount > 0 || row.hasChildren
  return data
}
function display(key, value) {
  if (value == null || value === '') return '—'
  if (Array.isArray(value)) return value.join('、') || '—'
  const code = String(value)
  return options[key]?.find((item) => String(item.value) === code)?.name ?? choices[key]?.[code] ?? value
}
async function open(action, row) {
  if (busy.value) return
  busy.value = true
  target.value = row
  try {
    if (action === 'delete') {
      await message.confirmDelete('确认删除字典「' + row.dictName + '」？', '删除字典')
      await api.remove(row.id)
      message.success('删除成功')
      await list.value.load()
      return
    }
    if (action === 'detail' || action === 'edit') {
      detail.value = await api.detail(row.id)
    } else detail.value = {}
    mode.value = action
  } catch (e) {
    if (e instanceof Error) message.error(e.message)
  } finally {
    busy.value = false
  }
}
onMounted(() => {
  for (const [key, dict] of Object.entries(dicts)) {
    getOptions(dict)
      .then((data) => {
        options[key] = data
      })
      .catch((e) => message.error(e.message))
  }
})

const tools = useTableTools('system-dict', columns)
</script>
<style scoped>
.inactive {
  color: #bc3434;
}
</style>
