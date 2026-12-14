<script setup>
import MusesDialog from '@/plugins/muses/components/dialog'
import MusesDescriptions from '@/plugins/muses/components/descriptions'
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElButton, ElInput, ElSelect, ElOption, ElTableColumn, ElDialog, ElTree } from 'element-plus'
import 'element-plus/es/components/input/style/css'
import 'element-plus/es/components/select/style/css'
import 'element-plus/es/components/dialog/style/css'
import 'element-plus/es/components/tree/style/css'
import { systemApi, publicTree, assigned, authorize } from '@/api/system'
import { getOptions } from '@/api/monitor'
import { usePermission } from '@/utils/usePermission'
import { MusesMessage as message } from '@/plugins/muses/message'
import { columns, filters as searchKeys, dicts, choices } from './fields'
import { auditGroup } from '../audit'
import RoleEditor from './RoleEditor.vue'

defineOptions({ name:'RoleManagement' })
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
  { title:'角色信息', fields:[
    {key:'roleName',label:'角色名称'},
    {key:'roleCode',label:'角色编码'},
    {key:'roleDesc',label:'角色描述',full:true},
    {key:'enabled',label:'角色状态'}
  ] },
  { ...auditGroup, fields:[...auditGroup.fields,{key:'remark',label:'备注',full:true}] }
]
function display(key,value) {
  if (value == null || value === '') return '—'
  if (Array.isArray(value)) return value.join('、') || '—'
  const code = String(value)
  return options[key]?.find(item => String(item.value) === code)?.name ?? choices[key]?.[code] ?? value
}
async function open(action,row) {
  if (busy.value) return
  busy.value = true
  target.value = row
  try {
    if (action === 'delete') {
      await message.confirm('确认删除角色「' + row.roleName + '」？','删除角色')
      await api.remove(row.id)
      message.success('删除成功')
      await list.value.load()
      return
    }
    if (action === 'auth') {
      const [nodes,checked] = await Promise.all([publicTree(), assigned(row.id)])
      permissions.value = nodes
      ids.value = checked
    } else if (action === 'detail' || action === 'edit') {
      detail.value = await api.detail(row.id)
    } else detail.value = {}
    mode.value = action
  } catch (e) { if (e instanceof Error) message.error(e.message) }
  finally { busy.value = false }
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
      tree.value.setChecked(parent.data.id,true,false)
    }
  }
}
async function saveAuth() {
  busy.value = true
  try {
    const selected = tree.value.getCheckedKeys()
    if (!selected.length) await message.confirm('确认清空该角色的所有权限？','角色授权')
    await authorize(target.value.id, selected)
    mode.value = ''
    message.success('授权已保存')
  } catch (e) { if (e instanceof Error) message.error(e.message) }
  finally { busy.value = false }
}
onMounted(() => {
  for (const [key,dict] of Object.entries(dicts)) {
    getOptions(dict).then(data => { options[key] = data }).catch(e => message.error(e.message))
  }
})
</script>
<template>
  <MusesList ref="list" :query="api.list">
    <template #filters="{filters,search}">
      <MusesSearchFormItem v-for="key in searchKeys" :key="key">
        <ElSelect v-if="dicts[key]" v-model="filters[key]" :placeholder="columns[key]" clearable @change="search">
          <ElOption v-for="o in options[key]" :key="o.value" :label="o.name" :value="o.value" />
        </ElSelect>
        <ElInput v-else v-model="filters[key]" :placeholder="columns[key]" clearable />
      </MusesSearchFormItem>
    </template>
    <template #actions="{row}">
      <ElButton v-if="has('ROLEA001')" type="success" :disabled="busy" @click="open('add')">新增</ElButton>
      <ElButton v-if="has('ROLEQ003')" :disabled="!row || busy" @click="open('detail',row)">详情</ElButton>
      <ElButton type="primary" :disabled="!row || busy"
        @click="router.push({ name:'UserSearch', query:{ businessId:row.id, roleName:row.roleName, type:'role' } })">用户</ElButton>
      <ElButton v-if="has('ROLEU001')" type="primary" :disabled="!row || busy" @click="open('edit',row)">编辑</ElButton>
      <ElButton v-if="has('ROLEU002')" type="warning" :disabled="!row || busy" @click="open('auth',row)">授权</ElButton>
      <ElButton v-if="has('ROLED001')" type="danger" :disabled="busy || !row" @click="open('delete',row)">删除</ElButton>
    </template>
    <ElTableColumn v-for="(label,key) in columns" :key="key" :label="label" :prop="key" :min-width="key === 'roleName' ? 205 : key.endsWith('Time') ? 162 : 108" show-overflow-tooltip>
      <template #default="{row}">
        <span :class="{ inactive:key === 'enabled' && !row.enabled }">{{ display(key,row[key]) }}</span>
      </template>
    </ElTableColumn>
  </MusesList>
  <MusesDialog v-if="mode === 'detail'" title="角色详情" @close="mode=''">
    <MusesDescriptions :data="detail" :groups="groups" :format="display" />
    <template #footer>
      <ElButton @click="mode=''">关闭</ElButton>
      <ElButton v-if="has('ROLEU001') && target" type="primary" @click="mode='edit'">编辑</ElButton>
    </template>
  </MusesDialog>
  <ElDialog v-if="mode === 'auth'" :model-value="true" :title="'角色授权 · ' + target.roleName" width="min(94vw,540px)" :close-on-click-modal="false" :show-close="!busy" :close-on-press-escape="!busy" @close="mode=''">
    <ElTree ref="tree" node-key="id" show-checkbox check-strictly :data="permissions" :props="{label:'permName'}" :default-checked-keys="ids" @check="check" />
    <template #footer><ElButton :disabled="busy" @click="mode=''">取消</ElButton><ElButton type="primary" :loading="busy" @click="saveAuth">保存授权</ElButton></template>
  </ElDialog>
  <RoleEditor v-if="['add','edit'].includes(mode)" :mode="mode" :row="target" :detail="detail" @close="mode=''" @saved="list.load()" />
</template>
<style scoped>

.el-tree { max-height:55vh; overflow:auto }
.inactive { color:#bc3434 }

</style>
