<script setup>
import MusesDialog from '@/plugins/muses/components/dialog'
import MusesDescriptions from '@/plugins/muses/components/descriptions'
import { ElAvatar, ElTag } from 'element-plus'
import 'element-plus/es/components/avatar/style/css'
import 'element-plus/es/components/tag/style/css'
import { ref, reactive, onMounted } from 'vue'
import { ElButton, ElInput, ElSelect, ElOption, ElTableColumn } from 'element-plus'
import 'element-plus/es/components/input/style/css'
import 'element-plus/es/components/select/style/css'
import { systemApi } from '@/api/system'
import { getOptions } from '@/api/monitor'
import { usePermission } from '@/utils/usePermission'
import { useSession } from '@/stores/session'
import { MusesMessage as message } from '@/plugins/muses/message'
import { columns, filters as searchKeys, dicts, choices, allowedTypes } from './fields'
import { auditGroup } from '../audit'
import UserEditor from './UserEditor.vue'

defineOptions({ name:'UserManagement' })
const api = systemApi('user')
const session = useSession()
const has = usePermission()
const list = ref()
const busy = ref(false)
const options = reactive({})
const mode = ref('')
const target = ref(null)
const detail = ref({})
const groups = [
  { title:'基本信息', fields:[
    {key:'username',label:'用户名'},
    {key:'nickname',label:'用户昵称'},
    {key:'email',label:'邮箱'},
    {key:'gender',label:'性别'},
    {key:'roleNames',label:'角色名称',full:true},
    {key:'website',label:'个人网站'},
    {key:'signature',label:'个性签名',full:true}
  ] },
  { title:'登录信息', fields:[
    {key:'loginChan',label:'登录渠道'},
    {key:'loginType',label:'登录方式'},
    {key:'loginPlatform',label:'登录平台'},
    {key:'loginAddress',label:'登录地址'},
    {key:'loginIp',label:'登录 IP'},
    {key:'successLoginTime',label:'登录时间'},
    {key:'loginBrowser',label:'浏览器'},
    {key:'loginBrowserVersion',label:'浏览器版本'},
    {key:'userAgent',label:'客户端信息',full:true}
  ] },
  { title:'安全信息', collapsed:true, fields:[
    {key:'changePasswordTime',label:'修改密码时间'},
    {key:'passwordExpireTime',label:'密码过期时间'},
    {key:'expireTime',label:'到期时间'},
    {key:'lockedExpireTime',label:'锁定过期时间'}
  ] },
  auditGroup
]
function display(key,value) {
  if (value == null || value === '') return '—'
  if (Array.isArray(value)) return value.join('、') || '—'
  const prefix = {loginChan:/^LC/,loginType:/^LT/}[key]
  const normalize = code => prefix ? String(code).replace(prefix,'').padStart(2,'0') : String(code)
  const code = normalize(value)
  return options[key]?.find(item => normalize(item.value) === code)?.name ?? choices[key]?.[code] ?? value
}
function editable(row) {
  return row && allowedTypes[session.user.userType]?.includes(Number(row.userType))
}
async function open(action,row) {
  if (busy.value) return
  busy.value = true
  target.value = row
  try {
    if (action === 'delete') {
      await message.confirm('确认删除用户「' + row.username + '」？','删除用户')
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
      <ElButton v-if="has('USERA001')" type="success" :disabled="busy" @click="open('add')">新增</ElButton>
      <ElButton v-if="has('USERQ003')" :disabled="!row || busy" @click="open('detail',row)">详情</ElButton>
      <ElButton v-if="has('USERU001')" type="primary" :disabled="!editable(row) || busy" @click="open('edit',row)">编辑</ElButton>
      <ElButton v-if="has('USERD001')" type="danger" :disabled="busy || !editable(row) || String(row.id) === String(session.user.id)" @click="open('delete',row)">删除</ElButton>
    </template>
    <ElTableColumn label="头像" width="62">
      <template #default="{row}"><ElAvatar :size="32" :src="row.headImgUrl">{{ row.username?.[0]?.toUpperCase() }}</ElAvatar></template>
    </ElTableColumn>
    <ElTableColumn v-for="(label,key) in columns" :key="key" :label="label" :prop="key" :min-width="key === 'username' ? 120 : key.endsWith('Time') ? 162 : 108" show-overflow-tooltip>
      <template #default="{row}">
        <ElTag v-if="key==='userStatus'" :type="Number(row[key])===0?'success':'danger'" size="small">{{ display(key,row[key]) }}</ElTag>
        <span v-else :class="{ inactive:key === 'enabled' && !row.enabled }">{{ display(key,row[key]) }}</span>
      </template>
    </ElTableColumn>
  </MusesList>
  <MusesDialog v-if="mode === 'detail'" title="用户详情" @close="mode=''">
    <div class="identity">
      <ElAvatar :size="48" :src="detail.headImgUrl || target.headImgUrl">{{ detail.username?.[0]?.toUpperCase() }}</ElAvatar>
      <strong>{{ detail.nickname || detail.username }}</strong>
      <ElTag :type="Number(detail.userStatus)===0?'success':'danger'">{{ display('userStatus',detail.userStatus) }}</ElTag>
      <ElTag>{{ display('userType',detail.userType) }}</ElTag>
    </div>
    <MusesDescriptions :data="detail" :groups="groups" :format="display" />
    <template #footer>
      <ElButton @click="mode=''">关闭</ElButton>
      <ElButton v-if="has('USERU001') && editable(target)" type="primary" @click="mode='edit'">编辑</ElButton>
    </template>
  </MusesDialog>
  <UserEditor v-if="['add','edit'].includes(mode)" :mode="mode" :row="target" :detail="detail" @close="mode=''" @saved="list.load()" />
</template>
<style scoped>
.identity { display:flex; flex-wrap:wrap; align-items:center; gap:10px; margin-bottom:16px; padding:14px 16px; background:#f4f8fd; border-radius:8px; overflow-wrap:anywhere }
.identity strong { font-size:16px; color:#22344d }

.inactive { color:#bc3434 }

</style>
