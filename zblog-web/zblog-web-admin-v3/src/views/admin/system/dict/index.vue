<script setup>
import MusesDialog from '@/plugins/muses/components/dialog'
import MusesDescriptions from '@/plugins/muses/components/descriptions'
import { ref, reactive, onMounted } from 'vue'
import { ElButton, ElInput, ElSelect, ElOption, ElTableColumn } from 'element-plus'
import 'element-plus/es/components/input/style/css'
import 'element-plus/es/components/select/style/css'
import { systemApi, childItems } from '@/api/system'
import { getOptions } from '@/api/monitor'
import { usePermission } from '@/utils/usePermission'
import { MusesMessage as message } from '@/plugins/muses/message'
import { columns, filters as searchKeys, dicts, choices } from './fields'
import { auditGroup } from '../audit'
import DictEditor from './DictEditor.vue'

defineOptions({ name:'DictionaryManagement' })
const api = systemApi('dict')
const has = usePermission()
const list = ref()
const busy = ref(false)
const options = reactive({})
const mode = ref('')
const target = ref(null)
const detail = ref({})
const groups = [
  { title:'字典信息', fields:[
    {key:'dictName',label:'字典名称'},
    {key:'dictKey',label:'字典 KEY'},
    {key:'dictValue',label:'字典 VALUE',full:true},
    {key:'dictDesc',label:'字典描述',full:true},
    {key:'dictType',label:'字典类型'},
    {key:'subCount',label:'配置项个数'},
    {key:'dictSort',label:'字典排序'},
    {key:'enabled',label:'字典状态'},
    {key:'pid',label:'上级编号'}
  ] },
  { ...auditGroup, fields:[...auditGroup.fields,{key:'remark',label:'备注',full:true}] }
]
const table = reactive({ rowKey:'id' })
table.lazy = true
table.load = async (row,node,resolve) => {
  try { resolve(await childItems(row.id)) }
  catch (e) { resolve([]); message.error(e.message) }
}
async function query(params) {
  const data = await api.list(params)
    table.key = (table.key || 0) + 1
    for (const row of data.records) row.hasChildren = row.subCount > 0 || row.hasChildren
  return data
}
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
      await message.confirm('确认删除字典「' + row.dictName + '」？','删除字典')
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
  <MusesList ref="list" :query="query" :table-props="table">
    <template #filters="{filters,search}">
      <MusesSearchFormItem v-for="key in searchKeys" :key="key">
        <ElSelect v-if="dicts[key]" v-model="filters[key]" :placeholder="columns[key]" clearable @change="search">
          <ElOption v-for="o in options[key]" :key="o.value" :label="o.name" :value="o.value" />
        </ElSelect>
        <ElInput v-else v-model="filters[key]" :placeholder="columns[key]" clearable />
      </MusesSearchFormItem>
    </template>
    <template #actions="{row}">
      <ElButton v-if="has('DICTA001')" type="success" :disabled="busy" @click="open('add')">新增组</ElButton>
      <ElButton v-if="has('DICTA001')" type="success" :disabled="busy || row?.dictType !== 1" @click="open('item',row)">新增项</ElButton>
      <ElButton v-if="has('DICTQ003')" :disabled="!row || busy" @click="open('detail',row)">详情</ElButton>
      <ElButton v-if="has('DICTU001')" type="primary" :disabled="!row || busy" @click="open('edit',row)">编辑</ElButton>
      <ElButton v-if="has('DICTD001')" type="danger" :disabled="busy || !row" @click="open('delete',row)">删除</ElButton>
    </template>
    <ElTableColumn v-for="(label,key) in columns" :key="key" :label="label" :prop="key" :min-width="key === 'dictName' ? 205 : key.endsWith('Time') ? 162 : 108" show-overflow-tooltip>
      <template #default="{row}">
        <span :class="{ inactive:key === 'enabled' && !row.enabled }">{{ display(key,row[key]) }}</span>
      </template>
    </ElTableColumn>
  </MusesList>
  <MusesDialog v-if="mode === 'detail'" title="字典详情" @close="mode=''">
    <MusesDescriptions :data="detail" :groups="groups" :format="display" />
    <template #footer>
      <ElButton @click="mode=''">关闭</ElButton>
      <ElButton v-if="has('DICTU001') && target" type="primary" @click="mode='edit'">编辑</ElButton>
    </template>
  </MusesDialog>
  <DictEditor v-if="['add','edit','item'].includes(mode)" :mode="mode" :row="target" :detail="detail" @close="mode=''" @saved="list.load()" />
</template>
<style scoped>

.inactive { color:#bc3434 }

</style>
