<script setup>
import MusesDialog from "@/plugins/muses/components/dialog"
import MusesForm from "@/plugins/muses/components/form"
import { onMounted, reactive, ref } from 'vue'
import { ElFormItem, ElButton, ElInput, ElDatePicker, ElSelect, ElOption } from 'element-plus'
import 'element-plus/es/components/form-item/style/css'
import 'element-plus/es/components/date-picker/style/css'
import { systemApi, roles } from '@/api/system'
import { useSession } from '@/stores/session'
import { MusesMessage as message } from '@/plugins/muses/message'
import { choices, allowedTypes } from './fields'

const props = defineProps({ mode:String, row:Object, detail:Object })
const emit = defineEmits(['saved','close'])
const defaults = {
  username: '',
  email: '',
  userType: null,
  userStatus: 0,
  expireTime: null,
  roleIds: []
}
const editing = props.mode === 'edit'
const form = reactive({ ...defaults, id:editing ? props.row.id : null })
if (editing) {
  for (const key of Object.keys(defaults)) {
    if (key in props.detail) form[key] = props.detail[key]
  }
}

const types = allowedTypes[useSession().user.userType] || []
const roleOptions = ref([])

const busy = ref(false)
const ready = ref(false)

async function init() {
  try {
      roleOptions.value = await roles()
      for (const key of ['userType','userStatus']) {
        if (form[key] != null && form[key] !== '') form[key] = Number(form[key])
      }
      form.roleIds = form.roleIds || []
    initial.value = JSON.stringify(form)
    ready.value = true
  } catch (e) { message.error(e.message); emit('close') }
}
onMounted(init)

const initial = ref('')
const formRef = ref()
const required = (message,trigger='change') => ({ required:true,message,trigger })
const text = message => ({ ...required(message,'blur'),whitespace:true })
const rules = {

  username:[text('请输入用户名'),{pattern:/^[a-z0-9]{4,20}$/i,message:'用户名需为 4～20 位字母或数字',trigger:'blur'}],
  email:[text('请输入邮箱'),{type:'email',message:'请输入有效邮箱',trigger:'blur'}],
  userType:[required('请选择用户类型'),{type:'enum',enum:types,message:'请选择可用的用户类型'}],
  userStatus:required('请选择用户状态'),
  expireTime:required('请选择临时用户到期时间'),
}
async function save() {
  if (!ready.value || busy.value) return
  busy.value = true
  try {
    if (!await formRef.value.validate()) return
    await systemApi('user').save({ ...form })
    message.success('保存成功')
    emit('saved')
    emit('close')
  } catch (e) { message.error(e.message) }
  finally { busy.value = false }
}
</script>
<template>
  <MusesDialog editing :busy="busy" :dirty="ready && JSON.stringify(form)!==initial" :title="(editing ? '编辑' : '新增') + '用户'"
    :width="520" @close="emit('close')">
    <MusesForm v-if="ready" ref="formRef" :model="form" :rules="rules">
      <ElFormItem prop="username" label="用户名"><ElInput v-model.trim="form.username" placeholder="4～20 位字母或数字" show-word-limit maxlength="20" :disabled="editing" /></ElFormItem>
      <ElFormItem prop="email" label="邮箱"><ElInput v-model.trim="form.email" placeholder="请输入邮箱" show-word-limit maxlength="100" /></ElFormItem>
      <ElFormItem prop="userType" label="用户类型"><ElSelect v-model="form.userType" @change="form.expireTime = null">
        <ElOption v-for="type in types" :key="type" :label="choices.userType[type]" :value="type" />
      </ElSelect></ElFormItem>
      <ElFormItem v-if="form.userType === 4" prop="expireTime" label="到期时间"><ElDatePicker v-model="form.expireTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" /></ElFormItem>
      <ElFormItem prop="userStatus" label="用户状态"><ElSelect v-model="form.userStatus"><ElOption label="正常" :value="0" /><ElOption label="禁用" :value="1" /></ElSelect></ElFormItem>
      <ElFormItem prop="roleIds" label="角色"><ElSelect v-model="form.roleIds" placeholder="请选择用户角色" multiple filterable>
        <ElOption v-for="role in roleOptions" :key="role.id" :label="role.roleName" :value="role.id" />
      </ElSelect></ElFormItem>

    </MusesForm>
    <template #footer="{close}">
      <ElButton :disabled="busy" @click="close">取消</ElButton>
      <ElButton type="primary" :disabled="!ready" :loading="busy" @click="save">保存</ElButton>
    </template>
  </MusesDialog>
</template>
