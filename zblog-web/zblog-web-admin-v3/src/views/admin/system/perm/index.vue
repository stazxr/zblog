<template>
  <muses-list :tools="tools" ref="list" :query="api.list" :table-props="{ rowKey: 'id', indent: 18 }" unpaged>
    <template #filters="{ filters, search }">
      <muses-search-form-item v-for="key in searchKeys" :key="key">
        <el-select v-if="dicts[key]" v-model="filters[key]" :placeholder="names[key]" clearable @change="search">
          <el-option v-for="o in options[key]" :key="o.value" :label="o.name" :value="o.value" />
        </el-select>
        <el-input v-else v-model="filters[key]" :placeholder="names[key]" clearable />
      </muses-search-form-item>
    </template>
    <template #actions="{ row }">
      <el-button v-if="has('PERMA001')" :disabled="busy" @click="open('add')" type="primary" :icon="btnPlus"
        >新增</el-button
      >
      <el-button v-if="has('PERMQ003')" :disabled="!row || busy" @click="open('detail', row)" :icon="btnView"
        >详情</el-button
      >
      <el-button v-if="has('PERMU001')" :disabled="!row || busy" @click="open('edit', row)" plain :icon="btnEdit"
        >编辑</el-button
      >
      <el-button
        v-if="has('PERMD001')"
        :disabled="busy || !row || !!row.children?.length"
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
      :min-width="key === 'permName' ? 205 : key.endsWith('Time') ? 162 : 108"
      show-overflow-tooltip
    >
      <template #default="{ row }">
        <menu-icon v-if="key === 'permName' && row.icon" :name="row.icon" />
        <span :class="{ inactive: key === 'enabled' && !row.enabled }">{{ display(key, row[key]) }}</span>
      </template>
    </el-table-column>
  </muses-list>
  <muses-dialog v-if="mode === 'detail'" title="权限详情" @close="mode = ''">
    <muses-descriptions :data="detail" :groups="groups" :format="display" />
    <template #footer>
      <el-button @click="mode = ''">关闭</el-button>
      <el-button v-if="has('PERMU001') && target" @click="mode = 'edit'" plain :icon="btnEdit">编辑</el-button>
    </template>
  </muses-dialog>
  <perm-editor
    v-if="['add', 'edit'].includes(mode)"
    :mode="mode"
    :row="target"
    :detail="detail"
    @close="mode = ''"
    @saved="
      list.load();
      refreshAccess()
    "
  />
</template>
<script setup>
import { Plus as btnPlus, View as btnView, Edit as btnEdit, Delete as btnDelete } from '@element-plus/icons-vue'
import { useTableTools } from '@/plugins/muses/components/table-toolbar'
import MusesDialog from '@/plugins/muses/components/dialog'
import MusesDescriptions from '@/plugins/muses/components/descriptions'
import { inject, ref, reactive, onMounted } from 'vue'
import { ElButton, ElInput, ElSelect, ElOption, ElTableColumn } from 'element-plus'
import { systemApi } from '@/services/system'
import monitorApi from '@/api/monitor'
const { getOptions } = monitorApi
import { usePermission } from '@/utils/usePermission'
import { MusesMessage as message } from '@/plugins/muses/message'
import { columns, filters as searchKeys, dicts, choices } from './fields'
import { auditGroup } from '../audit'
import PermEditor from './PermEditor.vue'
import MenuIcon from '@/layouts/MenuIcon.vue'

const refreshAccess = inject('refreshAccess')
defineOptions({ name: 'PermissionManagement' })
const api = systemApi('perm')
const has = usePermission()
const list = ref()
const busy = ref(false)
const options = reactive({})
const mode = ref('')
const target = ref(null)
const detail = ref({})
const groups = [
  {
    title: '权限信息',
    fields: [
      { key: 'permName', label: '菜单标题' },
      { key: 'permCode', label: '权限编码' },
      { key: 'routerPath', label: '路由地址' },
      { key: 'componentName', label: '组件名称' },
      { key: 'componentPath', label: '组件路径', full: true },
      { key: 'hidden', label: '可见性' },
      { key: 'cacheable', label: '缓存' },
      { key: 'permType', label: '类型' },
      { key: 'permLevel', label: '访问级别' },
      { key: 'enabled', label: '权限状态' },
      { key: 'sort', label: '排序' },
      { key: 'pid', label: '上级编号' },
      { key: 'icon', label: '菜单图标' }
    ]
  },
  { ...auditGroup, fields: [...auditGroup.fields, { key: 'remark', label: '备注', full: true }] }
]
const names = { ...columns, blurry: '名称或权限编码', onlyShowMenu: '仅显示菜单' }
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
      await message.confirmDelete('确认删除权限「' + row.permName + '」？', '删除权限')
      await api.remove(row.id)
      refreshAccess()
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

const tools = useTableTools('system-perm', columns)
</script>
<style scoped>
.inactive {
  color: #bc3434;
}
.menu-icon {
  vertical-align: middle;
  margin-right: 6px;
}
</style>
