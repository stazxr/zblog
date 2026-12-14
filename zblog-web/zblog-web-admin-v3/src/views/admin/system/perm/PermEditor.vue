<script setup>
import MusesDialog from "@/plugins/muses/components/dialog"
import MusesForm from "@/plugins/muses/components/form"
import { computed, onMounted, reactive, ref } from 'vue'
import { ElFormItem, ElButton, ElInput, ElInputNumber, ElSelect, ElOption, ElSwitch, ElTreeSelect } from 'element-plus'
import 'element-plus/es/components/form-item/style/css'
import 'element-plus/es/components/input-number/style/css'
import 'element-plus/es/components/switch/style/css'
import 'element-plus/es/components/tree-select/style/css'
import { systemApi, menus, codes, resource } from '@/api/system'
import { MusesMessage as message } from '@/plugins/muses/message'
import { choices } from './fields'
import MenuIcon from '@/layouts/MenuIcon.vue'

const props = defineProps({ mode:String, row:Object, detail:Object })
const emit = defineEmits(['saved','close'])
const defaults = {
  pid: 0,
  permName: '',
  permCode: null,
  permType: 1,
  permLevel: 4,
  routerPath: '',
  componentName: null,
  componentPath: null,
  sort: 99999,
  icon: null,
  enabled: true,
  cacheable: null,
  hidden: false
}
const editing = props.mode === 'edit'
const form = reactive({ ...defaults, id:editing ? props.row.id : null })
if (editing) {
  for (const key of Object.keys(defaults)) {
    if (key in props.detail) form[key] = props.detail[key]
  }
}

const parents = ref([])
const codeOptions = ref([])
const busy = ref(false)
const ready = ref(false)
const icons = Object.keys(import.meta.glob('/src/assets/icons/*.svg')).map(path => path.split('/').pop().slice(0,-4))
function eligible(nodes) {
  return nodes.filter(node => String(node.id) !== String(form.id)).map(node => ({
    value:node.id, label:node.permName, children:eligible(node.children || [])
  }))
}
async function init() {
  try {
      const [tree,options] = await Promise.all([menus(),codes()])
      parents.value = [{ value:0, label:'顶级目录', children:eligible(tree) }]
      form.pid ??= 0
      codeOptions.value = options
    initial.value = JSON.stringify(form)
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
const initial = ref('')
const formRef = ref()
const required = (message,trigger='change') => ({ required:true,message,trigger })
const text = message => ({ ...required(message,'blur'),whitespace:true })
const rules = computed(() => ({

  permType:required('请选择权限类型'), permName:text('请输入名称'),
  permCode:form.permType===3 ? required('请选择按钮权限编码') : [],
  routerPath:text('请输入路由或外链地址'), componentName:text('请输入组件名称'),
  componentPath:text('请输入组件路径'), permLevel:required('请选择访问级别'), sort:required('请填写排序')
}))
async function save() {
  if (!ready.value || busy.value || lookingUp.value) return
  busy.value = true
  try {
    if (!await formRef.value.validate()) return
    await systemApi('perm').save({ ...form })
    message.success('保存成功')
    emit('saved')
    emit('close')
  } catch (e) { message.error(e.message) }
  finally { busy.value = false }
}
</script>
<template>
  <MusesDialog editing :busy="busy" :dirty="ready && JSON.stringify(form)!==initial" :title="(editing ? '编辑' : '新增') + '权限'"
    :width="600" @close="emit('close')">
    <MusesForm v-if="ready" ref="formRef" :model="form" :rules="rules">
      <ElFormItem prop="permType" label="权限类型"><ElSelect v-model="form.permType" :disabled="editing" @change="changeType">
        <ElOption v-for="(name,id) in choices.permType" :key="id" :label="name" :value="+id" />
      </ElSelect></ElFormItem>
      <ElFormItem prop="pid" label="上级类目"><ElTreeSelect v-model="form.pid" :data="parents" check-strictly filterable /></ElFormItem>
      <ElFormItem v-if="[2,3].includes(form.permType)" prop="permCode" label="权限编码"><ElSelect v-model="form.permCode" filterable clearable @change="selectCode">
        <ElOption v-for="item in codeOptions" :key="item.value" :value="item.value" :label="item.value" :disabled="item.disabled && item.value !== detail.permCode">{{ item.value }} {{ item.name }}</ElOption>
      </ElSelect></ElFormItem>
      <ElFormItem prop="permName" label="名称"><ElInput v-model.trim="form.permName" /></ElFormItem>
      <template v-if="form.permType !== 3">
        <ElFormItem prop="icon" label="图标"><ElSelect v-model="form.icon" clearable filterable>
          <ElOption v-for="icon in icons" :key="icon" :value="icon"><MenuIcon :name="icon" /> {{ icon }}</ElOption>
        </ElSelect></ElFormItem>
        <ElFormItem prop="routerPath" :label=" form.permType === 4 ? '外链地址' : '路由地址' "><ElInput v-model.trim="form.routerPath" /></ElFormItem>
        <ElFormItem prop="hidden" label="隐藏菜单"><ElSwitch v-model="form.hidden" /></ElFormItem>
      </template>
      <template v-if="form.permType === 2">
        <ElFormItem prop="componentName" label="组件名称"><ElInput v-model.trim="form.componentName" /></ElFormItem>
        <ElFormItem prop="componentPath" label="组件路径"><ElInput v-model.trim="form.componentPath" /></ElFormItem>
        <ElFormItem prop="cacheable" label="缓存菜单"><ElSwitch v-model="form.cacheable" /></ElFormItem>
      </template>
      <ElFormItem prop="permLevel" label="访问级别"><ElSelect v-model="form.permLevel">
        <ElOption v-for="id in [1,2,4]" :key="id" :value="id" :label="choices.permLevel[id]" />
      </ElSelect></ElFormItem>
      <ElFormItem prop="sort" label="排序"><ElInputNumber v-model="form.sort" :min="1" :max="99999" step-strictly /></ElFormItem>
      <ElFormItem prop="enabled" label="启用"><ElSwitch v-model="form.enabled" /></ElFormItem>
    </MusesForm>
    <template #footer="{close}">
      <ElButton :disabled="busy" @click="close">取消</ElButton>
      <ElButton type="primary" :disabled="!ready || lookingUp" :loading="busy" @click="save">保存</ElButton>
    </template>
  </MusesDialog>
</template>
