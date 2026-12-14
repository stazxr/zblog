<script setup>
import MusesDialog from '@/plugins/muses/components/dialog'
import MusesDescriptions from '@/plugins/muses/components/descriptions'
import { ref, reactive, onMounted } from 'vue'
import { ElButton, ElInput, ElSelect, ElOption, ElTableColumn } from 'element-plus'
import 'element-plus/es/components/input/style/css'
import 'element-plus/es/components/select/style/css'
import { systemApi } from '@/api/system'
import { getOptions } from '@/api/monitor'
import { usePermission } from '@/utils/usePermission'
import { MusesMessage as message } from '@/plugins/muses/message'
import { columns, filters as searchKeys, dicts, choices } from './fields'
import { auditGroup } from '../audit'
import PermEditor from './PermEditor.vue'
import MenuIcon from '@/layouts/MenuIcon.vue'

defineOptions({ name:'PermissionManagement' })
const api = systemApi('perm')
const has = usePermission()
const list = ref()
const busy = ref(false)
const options = reactive({})
const mode = ref('')
const target = ref(null)
const detail = ref({})
const groups = [
  { title:'权限信息', fields:[
    {key:'permName',label:'菜单标题'},
    {key:'permCode',label:'权限编码'},
    {key:'routerPath',label:'路由地址'},
    {key:'componentName',label:'组件名称'},
    {key:'componentPath',label:'组件路径',full:true},
    {key:'hidden',label:'可见性'},
    {key:'cacheable',label:'缓存'},
    {key:'permType',label:'类型'},
    {key:'permLevel',label:'访问级别'},
    {key:'enabled',label:'权限状态'},
    {key:'sort',label:'排序'},
    {key:'pid',label:'上级编号'},
    {key:'icon',label:'菜单图标'}
  ] },
  { ...auditGroup, fields:[...auditGroup.fields,{key:'remark',label:'备注',full:true}] }
]
const names = { ...columns, blurry:'名称或权限编码', onlyShowMenu:'仅显示菜单' }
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
      await message.confirm('确认删除权限「' + row.permName + '」？','删除权限')
      await api.remove(row.id)
      message.success('删除成功')
      await list.value.load()
      return
    }
    if (action === 'detail' || action === 'edit') {
      detail.value = await api.detail(row.id)
    } else detail.value = {}
    mode.value = action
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
  <MusesList ref="list" :query="api.list" unpaged>
    <template #filters="{filters,search}">
      <MusesSearchFormItem v-for="key in searchKeys" :key="key">
        <ElSelect v-if="dicts[key]" v-model="filters[key]" :placeholder="names[key]" clearable @change="search">
          <ElOption v-for="o in options[key]" :key="o.value" :label="o.name" :value="o.value" />
        </ElSelect>
        <ElInput v-else v-model="filters[key]" :placeholder="names[key]" clearable />
      </MusesSearchFormItem>
    </template>
    <template #actions="{row}">
      <ElButton v-if="has('PERMA001')" type="success" :disabled="busy" @click="open('add')">新增</ElButton>
      <ElButton v-if="has('PERMQ003')" :disabled="!row || busy" @click="open('detail',row)">详情</ElButton>
      <ElButton v-if="has('PERMU001')" type="primary" :disabled="!row || busy" @click="open('edit',row)">编辑</ElButton>
      <ElButton v-if="has('PERMD001')" type="danger" :disabled="busy || !row || !!row.children?.length" @click="open('delete',row)">删除</ElButton>
    </template>
    <ElTableColumn v-for="(label,key) in columns" :key="key" :label="label" :prop="key" :min-width="key === 'permName' ? 205 : key.endsWith('Time') ? 162 : 108" show-overflow-tooltip>
      <template #default="{row}">
        <MenuIcon v-if="key === 'permName' && row.icon" :name="row.icon" />
        <span :class="{ inactive:key === 'enabled' && !row.enabled }">{{ display(key,row[key]) }}</span>
      </template>
    </ElTableColumn>
  </MusesList>
  <MusesDialog v-if="mode === 'detail'" title="权限详情" @close="mode=''">
    <MusesDescriptions :data="detail" :groups="groups" :format="display" />
    <template #footer>
      <ElButton @click="mode=''">关闭</ElButton>
      <ElButton v-if="has('PERMU001') && target" type="primary" @click="mode='edit'">编辑</ElButton>
    </template>
  </MusesDialog>
  <PermEditor v-if="['add','edit'].includes(mode)" :mode="mode" :row="target" :detail="detail" @close="mode=''" @saved="list.load()" />
</template>
<style scoped>

.inactive { color:#bc3434 }
.menu-icon { vertical-align:middle; margin-right:6px }
</style>
