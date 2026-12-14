<script setup>
import MusesDialog from "@/plugins/muses/components/dialog"
import MusesForm from "@/plugins/muses/components/form"
import { reactive, ref } from 'vue'
import { ElFormItem, ElButton, ElInput, ElSwitch } from 'element-plus'
import 'element-plus/es/components/form-item/style/css'
import 'element-plus/es/components/switch/style/css'
import { systemApi } from '@/api/system'
import { MusesMessage as message } from '@/plugins/muses/message'

const props = defineProps({ mode:String, row:Object, detail:Object })
const emit = defineEmits(['saved','close'])
const defaults = {
  roleName: '',
  roleCode: '',
  roleDesc: '',
  enabled: true
}
const editing = props.mode === 'edit'
const form = reactive({ ...defaults, id:editing ? props.row.id : null })
if (editing) {
  for (const key of Object.keys(defaults)) {
    if (key in props.detail) form[key] = props.detail[key]
  }
}

const busy = ref(false)

const initial = JSON.stringify(form)
const formRef = ref()
const required = (message,trigger='change') => ({ required:true,message,trigger })
const text = message => ({ ...required(message,'blur'),whitespace:true })
const rules = {

  roleName:text('请输入角色名称'), roleCode:text('请输入角色编码'),
}
async function save() {
  if (busy.value) return
  busy.value = true
  try {
    if (!await formRef.value.validate()) return
    await systemApi('role').save({ ...form })
    message.success('保存成功')
    emit('saved')
    emit('close')
  } catch (e) { message.error(e.message) }
  finally { busy.value = false }
}
</script>
<template>
  <MusesDialog editing :busy="busy" :dirty="JSON.stringify(form)!==initial" :title="(editing ? '编辑' : '新增') + '角色'"
    :width="600" @close="emit('close')">
    <MusesForm ref="formRef" :model="form" :rules="rules">
      <ElFormItem prop="roleName" label="角色名称"><ElInput v-model.trim="form.roleName" show-word-limit maxlength="25" /></ElFormItem>
      <ElFormItem prop="roleCode" label="角色编码"><ElInput v-model.trim="form.roleCode" show-word-limit maxlength="25" /></ElFormItem>
      <ElFormItem prop="roleDesc" label="描述"><ElInput v-model="form.roleDesc" type="textarea" show-word-limit maxlength="100" /></ElFormItem>
      <ElFormItem prop="enabled" label="启用"><ElSwitch v-model="form.enabled" /></ElFormItem>
    </MusesForm>
    <template #footer="{close}">
      <ElButton :disabled="busy" @click="close">取消</ElButton>
      <ElButton type="primary" :loading="busy" @click="save">保存</ElButton>
    </template>
  </MusesDialog>
</template>
