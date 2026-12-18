<template>
  <muses-list :tools="tools" ref="list" :query="api.list">
    <template #filters="{ filters, search }">
      <muses-search-form-item v-for="key in searchKeys" :key="key">
        <el-select v-if="dicts[key]" v-model="filters[key]" :placeholder="columns[key]" clearable @change="search">
          <el-option v-for="o in options[key]" :key="o.value" :label="o.name" :value="o.value" />
        </el-select>
        <el-input v-else v-model="filters[key]" :placeholder="columns[key]" clearable />
      </muses-search-form-item>
    </template>
    <template #actions="{ row }">
      <el-button v-if="has('ROLEA001')" :disabled="busy" @click="open('add')" type="primary" :icon="btnPlus"
        >新增</el-button
      >
      <el-button v-if="has('ROLEQ003')" :disabled="!row || busy" @click="open('detail', row)" :icon="btnView"
        >详情</el-button
      >
      <el-button
        type="primary"
        :disabled="!row || busy"
        @click="
          router.push({ name: 'UserSearch', query: { businessId: row.id, roleName: row.roleName, type: 'role' } })
        "
        >用户</el-button
      >
      <el-button v-if="has('ROLEU001')" :disabled="!row || busy" @click="open('edit', row)" plain :icon="btnEdit"
        >编辑</el-button
      >
      <el-button v-if="has('ROLEU002')" type="warning" :disabled="!row || busy" @click="open('auth', row)"
        >授权</el-button
      >
      <el-button
        v-if="has('ROLED001')"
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
      :min-width="key === 'roleName' ? 205 : key.endsWith('Time') ? 162 : 108"
      show-overflow-tooltip
    >
      <template #default="{ row }">
        <span :class="{ inactive: key === 'enabled' && !row.enabled }">{{ display(key, row[key]) }}</span>
      </template>
    </el-table-column>
  </muses-list>
  <muses-dialog v-if="mode === 'detail'" title="角色详情" @close="mode = ''">
    <muses-descriptions :data="detail" :groups="groups" :format="display" />
    <template #footer>
      <el-button @click="mode = ''">关闭</el-button>
      <el-button v-if="has('ROLEU001') && target" @click="mode = 'edit'" plain :icon="btnEdit">编辑</el-button>
    </template>
  </muses-dialog>
  <muses-dialog
    v-if="mode === 'auth'"
    editing
    :busy="busy"
    :title="'角色授权 · ' + target.roleName"
    :width="540"
    @close="mode = ''"
  >
    <el-tree
      ref="tree"
      node-key="id"
      show-checkbox
      check-strictly
      :data="permissions"
      :props="{ label: 'permName' }"
      :default-checked-keys="ids"
      @check="check"
    />
    <template #footer
      ><el-button :disabled="busy" @click="mode = ''">取消</el-button
      ><el-button type="primary" :loading="busy" @click="saveAuth">保存授权</el-button></template
    >
  </muses-dialog>
  <role-editor
    v-if="['add', 'edit'].includes(mode)"
    :mode="mode"
    :row="target"
    :detail="detail"
    @close="mode = ''"
    @saved="list.load();refreshAccess()"
  />
</template>
<script setup>
import { Plus as btnPlus, View as btnView, Edit as btnEdit, Delete as btnDelete } from '@element-plus/icons-vue'
import { useTableTools } from '@/plugins/muses/components/table-toolbar'
import MusesDialog from '@/plugins/muses/components/dialog'
import MusesDescriptions from '@/plugins/muses/components/descriptions'
import { inject, onActivated, ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElButton, ElInput, ElSelect, ElOption, ElTableColumn, ElTree } from 'element-plus'
import { systemApi, publicTree, assigned, authorize } from '@/services/system'
import monitorApi from '@/api/monitor'
const { getOptions } = monitorApi
import { usePermission } from '@/utils/usePermission'
import { MusesMessage as message } from '@/plugins/muses/message'
import { columns, filters as searchKeys, dicts, choices } from './fields'
import { auditGroup } from '../audit'
import RoleEditor from './RoleEditor.vue'

import { listChanges } from '@/stores/listChanges'
const refreshAccess = inject('refreshAccess')

let seen = listChanges.roles
onActivated(() => {
  if (seen === listChanges.roles) return
  seen = listChanges.roles
  list.value.load()
})
defineOptions({ name: 'RoleManagement' })
const api = systemApi('role')
const router = useRouter()
const has = usePermission()
const list = ref()
const busy = ref(false)
const options = reactive({})
const mode = ref('')
const target = ref(null)
const detail = ref({})
const tree = ref()
const permissions = ref([])
const ids = ref([])
const groups = [
  {
    title: '角色信息',
    fields: [
      { key: 'roleName', label: '角色名称' },
      { key: 'roleCode', label: '角色编码' },
      { key: 'roleDesc', label: '角色描述', full: true },
      { key: 'enabled', label: '角色状态' }
    ]
  },
  { ...auditGroup, fields: [...auditGroup.fields, { key: 'remark', label: '备注', full: true }] }
]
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
      await message.confirmDelete('确认删除角色「' + row.roleName + '」？', '删除角色')
      await api.remove(row.id)
      refreshAccess()
      message.success('删除成功')
      await list.value.load()
      return
    }
    if (action === 'auth') {
      const [nodes, checked] = await Promise.all([publicTree(), assigned(row.id)])
      permissions.value = nodes
      ids.value = checked
    } else if (action === 'detail' || action === 'edit') {
      detail.value = await api.detail(row.id)
    } else detail.value = {}
    mode.value = action
  } catch (e) {
    if (e instanceof Error) message.error(e.message)
  } finally {
    busy.value = false
  }
}
function check(data) {
  const node = tree.value.getNode(data.id)
  const selected = node.checked
  function visit(items) {
    for (const child of items || []) {
      tree.value.setChecked(child.id, selected, false)
      visit(child.children)
    }
  }
  visit(data.children)
  if (selected) {
    for (let parent = node.parent; parent?.level; parent = parent.parent) {
      tree.value.setChecked(parent.data.id, true, false)
    }
  }
}
async function saveAuth() {
  busy.value = true
  try {
    const selected = tree.value.getCheckedKeys()
    if (!selected.length) await message.confirm('确认清空该角色的所有权限？', '角色授权')
    await authorize(target.value.id, selected)
    refreshAccess()
    mode.value = ''
    message.success('授权已保存')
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

const tools = useTableTools('system-role', columns)
</script>
<style scoped>
.el-tree {
  max-height: 55vh;
  overflow: auto;
}
.inactive {
  color: #bc3434;
}
</style>
