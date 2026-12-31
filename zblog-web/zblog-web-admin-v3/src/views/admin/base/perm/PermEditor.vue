<template>
  <muses-dialog
    editing
    :error="saveError"
    :busy="busy"
    :dirty="ready && JSON.stringify(form) !== initial"
    :title="(editing ? '编辑' : '新增') + '权限'"
    :width="600"
    @close="emit('close')"
  >
    <muses-form :disabled="!ready" :aria-busy="!ready" ref="formRef" :model="form" :rules="rules">
      <el-form-item prop="permType" label="权限类型"
        ><el-select v-model="form.permType" :disabled="editing" @change="changeType">
          <el-option v-for="(name, id) in choices.permType" :key="id" :label="name" :value="+id" /> </el-select
      ></el-form-item>
      <el-form-item prop="pid" label="上级类目"
        ><el-tree-select v-model="form.pid" :data="parents" check-strictly filterable
      /></el-form-item>
      <el-form-item v-if="[2, 3].includes(form.permType)" prop="permCode" label="权限编码"
        ><el-select v-model="form.permCode" filterable clearable @change="selectCode">
          <el-option
            v-for="item in codeOptions"
            :key="item.value"
            :value="item.value"
            :label="item.value"
            :disabled="item.disabled && item.value !== detail.permCode"
            >{{ item.value }} {{ item.name }}</el-option
          >
        </el-select></el-form-item
      >
      <el-form-item prop="permName" label="名称"><el-input v-model.trim="form.permName" /></el-form-item>
      <template v-if="form.permType !== 3">
        <el-form-item prop="icon" label="图标"
          ><el-select v-model="form.icon" clearable filterable placeholder="输入中文名称或图标名">
            <template #prefix><menu-icon v-if="form.icon" :name="form.icon" /></template>
            <el-option v-for="icon in menuIcons" :key="icon.name" :value="icon.name" :label="icon.label"><menu-icon :name="icon.name" /> {{ icon.label }}</el-option>
          </el-select></el-form-item
        >
        <el-form-item
          v-if="form.permType !== 1"
          prop="routerPath"
          :label="form.permType === 4 ? '外链地址' : '路由地址'"
          ><el-input
            v-model.trim="form.routerPath"
            :placeholder="form.permType === 2 ? '/模块/页面' : form.permType === 4 ? 'https://' : '目录标识'"
        /></el-form-item>
        <el-form-item prop="hidden" label="隐藏菜单"><el-switch v-model="form.hidden" /></el-form-item>
      </template>
      <template v-if="form.permType === 2">
        <el-form-item prop="componentName" label="页面组件"
          ><el-select v-model="form.componentName" filterable clearable placeholder="搜索组件名称"
            ><el-option v-for="name in pageNames" :key="name" :value="name" :label="name" /></el-select
          ><small v-if="form.componentName">{{
            paths[form.componentName] || '页面未注册，请重新选择'
          }}</small></el-form-item
        >
        <el-form-item prop="cacheable" label="缓存菜单"
          ><el-switch v-model="form.cacheable" aria-label="缓存菜单" />
          <small>开启后切换标签保留页面状态，保存后自动同步。</small></el-form-item
        >
      </template>
      <el-form-item prop="permLevel" label="访问级别"
        ><el-select v-model="form.permLevel">
          <el-option v-for="id in [1, 2, 4]" :key="id" :value="id" :label="choices.permLevel[id]" /> </el-select
      ></el-form-item>
      <el-form-item prop="sort" label="排序"
        ><el-input-number v-model="form.sort" :min="1" :max="99999" step-strictly
      /></el-form-item>
      <el-form-item prop="enabled" label="启用"><el-switch v-model="form.enabled" /></el-form-item>
    </muses-form>
    <template #footer="{ close }">
      <el-button :disabled="busy" @click="close">取消</el-button>
      <el-button type="primary" :disabled="!ready || lookingUp" :loading="busy" @click="save">保存</el-button>
    </template>
  </muses-dialog>
</template>
<script setup>
import { paths } from 'virtual:admin-pages'
const pageNames = Object.keys(paths).sort()
import MusesDialog from '@/plugins/muses/components/dialog'
import MusesForm from '@/plugins/muses/components/form'
import permissionService from '@/services/permission'
import { menus, codes, resource } from '@/services/permission'
import { choices } from './fields'
import { menuIcons } from '@/layouts/menuIcons'
import MenuIcon from '@/layouts/MenuIcon.vue'

const props = defineProps({ mode: String, row: Object, detail: Object })
const emit = defineEmits(['saved', 'close'])
const defaults = {
  version: null,
  pid: 0,
  permName: '',
  permCode: null,
  permType: 1,
  permLevel: 4,
  routerPath: '',
  componentName: null,
  sort: 99999,
  icon: null,
  enabled: true,
  cacheable: null,
  hidden: false
}
const editing = props.mode === 'edit'
const form = reactive({ ...defaults, id: editing ? props.row.id : null })
if (editing) {
  for (const key of Object.keys(defaults)) {
    if (key in props.detail) form[key] = props.detail[key]
  }
}

const parents = ref([])
const codeOptions = ref([])
const busy = ref(false)
const ready = ref(false)
if (form.permType === 2) form.cacheable = [true, 1, '1', 'true'].includes(form.cacheable)
function eligible(nodes) {
  return nodes
    .filter((node) => String(node.id) !== String(form.id))
    .map((node) => ({
      value: node.id,
      label: node.permName,
      children: eligible(node.children || [])
    }))
}
async function init() {
  try {
    const [tree, options] = await Promise.all([menus(), codes()])
    parents.value = [{ value: 0, label: '顶级目录', children: eligible(tree) }]
    form.pid ??= 0
    codeOptions.value = options
    initial.value = JSON.stringify(form)
    ready.value = true
  } catch (e) {
    MusesMessage.error(e.message)
    emit('close')
  }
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
      MusesMessage.error(e.message)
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
  if (type !== 2) form.componentName = null
  if (type === 3) form.routerPath = form.icon = null
}
const initial = ref('')
const formRef = ref()
const required = (message, trigger = 'change') => ({ required: true, message, trigger })
const text = (message) => ({ ...required(message, 'blur'), whitespace: true })
const rules = computed(() => ({
  permType: required('请选择权限类型'),
  permName: text('请输入名称'),
  permCode: form.permType === 3 ? required('请选择按钮权限编码') : [],
  routerPath:
    form.permType === 2
      ? [
          {
            required: true,
            pattern: /^\/[A-Za-z][\w-]*(?:\/:?[A-Za-z][\w-]*)*$/,
            message: '请输入绝对路径，如 /system/user'
          }
        ]
      : text('请输入外链地址'),
  componentName: {
    validator: (_, value, done) => done(Object.hasOwn(paths, value) ? undefined : new Error('请选择已注册页面')),
    trigger: 'change'
  },
  permLevel: required('请选择访问级别'),
  sort: required('请填写排序')
}))
const saveError = ref('')
async function save() {
  if (!ready.value || busy.value || lookingUp.value) return
  saveError.value = ''
  busy.value = true
  try {
    if (!(await formRef.value.validate())) return
    await permissionService.save({ ...form })
    MusesMessage.success('保存成功')
    emit('saved')
    emit('close')
  } catch (e) {
    saveError.value = e.message || '保存失败，请稍后重试'
  } finally {
    busy.value = false
  }
}
</script>
