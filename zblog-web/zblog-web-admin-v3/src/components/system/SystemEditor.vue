<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElDialog, ElButton, ElInput, ElInputNumber, ElDatePicker, ElSelect, ElOption, ElSwitch, ElTreeSelect } from 'element-plus'
import 'element-plus/es/components/input-number/style/css'
import 'element-plus/es/components/date-picker/style/css'
import 'element-plus/es/components/switch/style/css'
import 'element-plus/es/components/tree-select/style/css'
import { systemApi, roles, menus, codes, resource } from '@/api/system'
import { useSession } from '@/stores/session'
import { MusesMessage as message } from '@/plugins/muses/message'
import { definitions, allowedTypes, choices } from './definitions'
import MenuIcon from '@/layouts/MenuIcon.vue'

const props = defineProps({ kind:String, mode:String, row:Object, detail:Object })
const emit = defineEmits(['saved','close'])
const config = definitions[props.kind]
const editing = props.mode === 'edit'
const form = reactive({ ...config.defaults, id:editing ? props.row.id : null })
if (editing) {
  for (const key of Object.keys(config.defaults)) {
    if (key in props.detail) form[key] = props.detail[key]
  }
}
if (props.mode === 'item') Object.assign(form,{ pid:props.row.id, dictType:2 })
const types = allowedTypes[useSession().user.userType] || []
const roleOptions = ref([])
const parents = ref([])
const codeOptions = ref([])
const busy = ref(false)
const ready = ref(false)
const icons = Object.keys(import.meta.glob('../../assets/icons/*.svg')).map(path => path.split('/').pop().slice(0,-4))
function eligible(nodes) {
  return nodes.filter(node => String(node.id) !== String(form.id)).map(node => ({
    value:node.id, label:node.permName, children:eligible(node.children || [])
  }))
}
async function init() {
  try {
    if (props.kind === 'user') {
      roleOptions.value = await roles()
      form.roleIds = form.roleIds || []
    }
    if (props.kind === 'perm') {
      const [tree,options] = await Promise.all([menus(),codes()])
      parents.value = [{ value:0, label:'顶级目录', children:eligible(tree) }]
      form.pid ??= 0
      codeOptions.value = options
    }
    ready.value = true
  } catch (e) { message.error(e.message); emit('close') }
}
onMounted(init)
let lookup = 0
const lookingUp = ref(false)
async function selectCode(code) {
  const id = ++lookup
  lookingUp.value = !!code
  if (!code) return
  try {
    const data = await resource(code)
    if (id === lookup) {
      form.permName = data.resourceName
      form.permLevel = data.resourceLevel
    }
  } catch (e) {
    if (id === lookup) {
      form.permCode = null
      message.error(e.message)
    }
  } finally {
    if (id === lookup) lookingUp.value = false
  }
}
function changeType(type) {
  lookup++
  lookingUp.value = false
  form.permCode = null
  form.hidden = type === 3 ? null : false
  form.cacheable = type === 2 ? true : null
  if (type !== 2) form.componentName = form.componentPath = null
  if (type === 3) form.routerPath = form.icon = null
}
function validate() {
  if (!form[config.name]?.trim()) return '请填写' + config.columns[config.name]
  if (props.kind === 'user') {
    if (!/^[a-z0-9]{4,20}$/i.test(form.username)) return '用户名需为 4～20 位字母或数字'
    if (!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(form.email || '')) return '请输入有效邮箱'
    if (!types.includes(form.userType)) return '请选择用户类型'
    if (form.userType === 4 && !form.expireTime) return '请选择临时用户到期时间'
  }
  if (props.kind === 'role' && !form.roleCode?.trim()) return '请填写角色编码'
  if (props.kind === 'dict' && form.dictType === 2 && !form.dictKey?.trim()) return '请填写字典 KEY'
  if (props.kind === 'perm') {
    if (form.permType === 3 && !form.permCode) return '请选择按钮权限编码'
    if (form.permType !== 3 && !form.routerPath?.trim()) return '请填写路由或外链地址'
    if (form.permType === 2 && (!form.componentName?.trim() || !form.componentPath?.trim())) return '请填写组件名称和路径'
    if (!form.permLevel) return '请选择访问级别'
  }
  if (('sort' in form && !form.sort) || ('dictSort' in form && !form.dictSort)) return '请填写排序'
}
async function save() {
  if (!ready.value || busy.value || lookingUp.value) return
  const warning = validate()
  if (warning) return message.warning(warning)
  busy.value = true
  try {
    await systemApi(props.kind).save({ ...form })
    message.success('保存成功')
    emit('saved')
    emit('close')
  } catch (e) { message.error(e.message) }
  finally { busy.value = false }
}
</script>
<template>
  <ElDialog :model-value="true" :title="(editing ? '编辑' : '新增') + config.title + (kind === 'dict' ? choices.dictType[form.dictType] : '')"
    width="min(94vw,580px)" top="6vh" :close-on-click-modal="false" :close-on-press-escape="!busy" :show-close="!busy" @close="emit('close')">
    <div v-if="ready" class="fields">
      <template v-if="kind === 'user'">
        <label>用户名<ElInput v-model.trim="form.username" maxlength="20" :disabled="editing" /></label>
        <label>邮箱<ElInput v-model.trim="form.email" maxlength="100" /></label>
        <label>用户类型<ElSelect v-model="form.userType" @change="form.expireTime = null">
          <ElOption v-for="type in types" :key="type" :label="choices.userType[type]" :value="type" />
        </ElSelect></label>
        <label v-if="form.userType === 4">到期时间<ElDatePicker v-model="form.expireTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" /></label>
        <label>状态<ElSelect v-model="form.userStatus"><ElOption label="正常" :value="0" /><ElOption label="禁用" :value="1" /></ElSelect></label>
        <label>角色<ElSelect v-model="form.roleIds" multiple filterable>
          <ElOption v-for="role in roleOptions" :key="role.id" :label="role.roleName" :value="role.id" />
        </ElSelect></label>
      </template>
      <template v-if="kind === 'role'">
        <label>角色名称<ElInput v-model.trim="form.roleName" maxlength="25" /></label>
        <label>角色编码<ElInput v-model.trim="form.roleCode" maxlength="25" /></label>
        <label>描述<ElInput v-model="form.roleDesc" type="textarea" maxlength="100" /></label>
      </template>
      <template v-if="kind === 'dict'">
        <label>字典名称<ElInput v-model.trim="form.dictName" maxlength="50" /></label>
        <label>排序<ElInputNumber v-model="form.dictSort" :min="1" :max="99999" step-strictly /></label>
        <template v-if="form.dictType === 2">
          <label>字典 KEY<ElInput v-model.trim="form.dictKey" maxlength="50" /></label>
          <label>字典 VALUE<ElInput v-model="form.dictValue" type="textarea" /></label>
        </template>
        <label>字典描述<ElInput v-model="form.dictDesc" type="textarea" maxlength="100" /></label>
      </template>
      <template v-if="kind === 'perm'">
        <label>权限类型<ElSelect v-model="form.permType" :disabled="editing" @change="changeType">
          <ElOption v-for="(name,id) in choices.permType" :key="id" :label="name" :value="+id" />
        </ElSelect></label>
        <label>上级类目<ElTreeSelect v-model="form.pid" :data="parents" check-strictly filterable /></label>
        <label v-if="[2,3].includes(form.permType)">权限编码<ElSelect v-model="form.permCode" filterable clearable @change="selectCode">
          <ElOption v-for="item in codeOptions" :key="item.value" :value="item.value" :label="item.value" :disabled="item.disabled && item.value !== detail.permCode">{{ item.value }} {{ item.name }}</ElOption>
        </ElSelect></label>
        <label>名称<ElInput v-model.trim="form.permName" /></label>
        <template v-if="form.permType !== 3">
          <label>图标<ElSelect v-model="form.icon" clearable filterable>
            <ElOption v-for="icon in icons" :key="icon" :value="icon"><MenuIcon :name="icon" /> {{ icon }}</ElOption>
          </ElSelect></label>
          <label>{{ form.permType === 4 ? '外链地址' : '路由地址' }}<ElInput v-model.trim="form.routerPath" /></label>
          <label>隐藏菜单<ElSwitch v-model="form.hidden" /></label>
        </template>
        <template v-if="form.permType === 2">
          <label>组件名称<ElInput v-model.trim="form.componentName" /></label>
          <label>组件路径<ElInput v-model.trim="form.componentPath" /></label>
          <label>缓存菜单<ElSwitch v-model="form.cacheable" /></label>
        </template>
        <label>访问级别<ElSelect v-model="form.permLevel">
          <ElOption v-for="id in [1,2,4]" :key="id" :value="id" :label="choices.permLevel[id]" />
        </ElSelect></label>
        <label>排序<ElInputNumber v-model="form.sort" :min="1" :max="99999" step-strictly /></label>
      </template>
      <label v-if="kind !== 'user' && form.dictType !== 1">启用<ElSwitch v-model="form.enabled" /></label>
    </div>
    <template #footer>
      <ElButton :disabled="busy" @click="emit('close')">取消</ElButton>
      <ElButton type="primary" :disabled="!ready || lookingUp" :loading="busy" @click="save">保存</ElButton>
    </template>
  </ElDialog>
</template>
<style scoped>
.fields { display:grid; gap:14px; max-height:64vh; overflow:auto; padding:3px }
.fields label { display:grid; grid-template-columns:96px minmax(0,1fr); align-items:center }
.fields :deep(.el-date-editor) { width:100% }
</style>
