<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElButton, ElInput, ElSelect, ElOption, ElTableColumn, ElDialog, ElTree } from 'element-plus'
import 'element-plus/es/components/input/style/css'
import 'element-plus/es/components/select/style/css'
import 'element-plus/es/components/dialog/style/css'
import 'element-plus/es/components/tree/style/css'
import { systemApi, childItems, publicTree, assigned, authorize } from '@/api/system'
import { getOptions } from '@/api/monitor'
import { usePermission } from '@/utils/usePermission'
import { useSession } from '@/stores/session'
import { MusesMessage as message } from '@/plugins/muses/message'
import { definitions, labels, choices, allowedTypes } from './definitions'
import SystemEditor from './SystemEditor.vue'
import MenuIcon from '@/layouts/MenuIcon.vue'

const { kind } = defineProps({ kind:{ type:String, required:true } })
const config = definitions[kind]
const api = systemApi(kind)
const session = useSession()
const router = useRouter()
const has = usePermission()
const can = suffix => has(kind.toUpperCase() + suffix)
const list = ref()
const busy = ref(false)
const options = reactive({})
const mode = ref('')
const target = ref(null)
const detail = ref({})
const tree = ref()
const permissions = ref([])
const ids = ref([])
const table = reactive({ rowKey:'id' })
const names = {
  ...labels, ...config.columns, roleNames:'角色名称', userAgent:'客户端信息',
  changePasswordTime:'修改密码时间', passwordExpireTime:'密码过期时间',
  lockedExpireTime:'锁定过期时间', website:'个人网站', signature:'个性签名'
}
if (kind === 'dict') {
  table.lazy = true
  table.load = async (row,node,resolve) => {
    try { resolve(await childItems(row.id)) }
    catch (e) { resolve([]); message.error(e.message) }
  }
}
async function query(params) {
  const data = await api.list(params)
  if (kind === 'dict') {
    table.key = (table.key || 0) + 1
    for (const row of data.records) row.hasChildren = row.subCount > 0 || row.hasChildren
  }
  return data
}
function display(key,value) {
  if (value == null || value === '') return '—'
  if (Array.isArray(value)) return value.join('、')
  return options[key]?.find(item => String(item.value) === String(value))?.name ?? choices[key]?.[value] ?? value
}
function editable(row) {
  return row && (kind !== 'user' || allowedTypes[session.user.userType]?.includes(Number(row.userType)))
}
async function open(action,row) {
  if (busy.value) return
  busy.value = true
  target.value = row
  try {
    if (action === 'delete') {
      await message.confirm('确认删除' + config.title + '「' + row[config.name] + '」？','删除' + config.title)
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
  for (const [key,dict] of Object.entries(config.dicts)) {
    getOptions(dict).then(data => { options[key] = data }).catch(e => message.error(e.message))
  }
})
</script>
<template>
  <MusesList ref="list" :query="query" :table-props="table" :unpaged="kind === 'perm'">
    <template #filters="{filters,search}">
      <MusesSearchFormItem v-for="key in config.filters" :key="key">
        <ElSelect v-if="config.dicts[key]" v-model="filters[key]" :placeholder="names[key]" clearable @change="search">
          <ElOption v-for="o in options[key]" :key="o.value" :label="o.name" :value="o.value" />
        </ElSelect>
        <ElInput v-else v-model="filters[key]" :placeholder="names[key]" clearable />
      </MusesSearchFormItem>
    </template>
    <template #actions="{row}">
      <ElButton v-if="can('A001')" type="success" :disabled="busy" @click="open('add')">{{ kind === 'dict' ? '新增组' : '新增' }}</ElButton>
      <ElButton v-if="kind === 'dict' && can('A001')" type="success" :disabled="busy || row?.dictType !== 1" @click="open('item',row)">新增项</ElButton>
      <ElButton v-if="can('Q003')" :disabled="!row || busy" @click="open('detail',row)">详情</ElButton>
      <ElButton v-if="kind === 'role'" type="primary" :disabled="!row || busy"
        @click="router.push({ name:'UserSearch', query:{ businessId:row.id, roleName:row.roleName, type:'role' } })">用户</ElButton>
      <ElButton v-if="can('U001')" type="primary" :disabled="!editable(row) || busy" @click="open('edit',row)">编辑</ElButton>
      <ElButton v-if="kind === 'role' && can('U002')" type="warning" :disabled="!row || busy" @click="open('auth',row)">授权</ElButton>
      <ElButton v-if="can('D001')" type="danger" :disabled="busy || !editable(row) || (kind === 'user' && String(row.id) === String(session.user.id)) || (kind === 'perm' && !!row.children?.length)" @click="open('delete',row)">删除</ElButton>
    </template>
    <ElTableColumn v-if="kind === 'user'" label="头像" width="62">
      <template #default="{row}"><img v-if="row.headImgUrl" :src="row.headImgUrl" width="30" height="30" alt=""></template>
    </ElTableColumn>
    <ElTableColumn v-for="(label,key) in config.columns" :key="key" :label="label" :prop="key" :min-width="key === config.name ? (kind === 'user' ? 120 : 205) : key.endsWith('Time') ? 162 : 108" show-overflow-tooltip>
      <template #default="{row}">
        <MenuIcon v-if="key === 'permName' && row.icon" :name="row.icon" />
        <span :class="{ inactive:key === 'enabled' && !row.enabled }">{{ display(key,row[key]) }}</span>
      </template>
    </ElTableColumn>
  </MusesList>
  <ElDialog v-if="mode === 'detail'" :model-value="true" :title="config.title + '详情'" width="min(94vw,620px)" @close="mode=''">
    <dl><template v-for="(label,key) in names" :key="key">
      <template v-if="detail[key] != null"><dt>{{ label }}</dt><dd>{{ display(key,detail[key]) }}</dd></template>
    </template></dl>
  </ElDialog>
  <ElDialog v-if="mode === 'auth'" :model-value="true" :title="'角色授权 · ' + target.roleName" width="min(94vw,540px)" :close-on-click-modal="false" :show-close="!busy" :close-on-press-escape="!busy" @close="mode=''">
    <ElTree ref="tree" node-key="id" show-checkbox check-strictly :data="permissions" :props="{label:'permName'}" :default-checked-keys="ids" @check="check" />
    <template #footer><ElButton :disabled="busy" @click="mode=''">取消</ElButton><ElButton type="primary" :loading="busy" @click="saveAuth">保存授权</ElButton></template>
  </ElDialog>
  <SystemEditor v-if="['add','edit','item'].includes(mode)" :kind="kind" :mode="mode" :row="target" :detail="detail" @close="mode=''" @saved="list.load()" />
</template>
<style scoped>
dl { display:grid; grid-template-columns:100px 1fr; gap:12px }
dd { margin:0; overflow-wrap:anywhere }
dt { color:#66798d }
.el-tree { max-height:55vh; overflow:auto }
.inactive { color:#bc3434 }
.menu-icon { vertical-align:middle; margin-right:6px }
</style>
