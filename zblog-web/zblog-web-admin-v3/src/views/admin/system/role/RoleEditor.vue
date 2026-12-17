<script setup>
import MusesDialog from '@/plugins/muses/components/dialog'
import MusesForm from '@/plugins/muses/components/form'
import { reactive, ref } from 'vue'
import { ElFormItem, ElButton, ElInput, ElSwitch } from 'element-plus'
import { systemApi } from '@/services/system'
import { MusesMessage as message } from '@/plugins/muses/message'

const props = defineProps({ mode: String, row: Object, detail: Object })
const emit = defineEmits(['saved', 'close'])
const defaults = {
  roleName: '',
  roleCode: '',
  roleDesc: '',
  enabled: true
}
const editing = props.mode === 'edit'
const form = reactive({ ...defaults, id: editing ? props.row.id : null })
if (editing) {
  for (const key of Object.keys(defaults)) {
    if (key in props.detail) form[key] = props.detail[key]
  }
}

const busy = ref(false)

const initial = JSON.stringify(form)
const formRef = ref()
const required = (message, trigger = 'change') => ({ required: true, message, trigger })
const text = (message) => ({ ...required(message, 'blur'), whitespace: true })
const rules = {
  roleName: text('请输入角色名称'),
  roleCode: text('请输入角色编码')
}
const saveError = ref('')
async function save() {
  if (busy.value) return
  saveError.value = ''
  busy.value = true
  try {
    if (!(await formRef.value.validate())) return
    await systemApi('role').save({ ...form })
    message.success('保存成功')
    emit('saved')
    emit('close')
  } catch (e) {
    saveError.value = e.message || '保存失败，请稍后重试'
  } finally {
    busy.value = false
  }
}
</script>
<template>
  <muses-dialog
    editing
    :error="saveError"
    :busy="busy"
    :dirty="JSON.stringify(form) !== initial"
    :title="(editing ? '编辑' : '新增') + '角色'"
    :width="600"
    @close="emit('close')"
  >
    <muses-form ref="formRef" :model="form" :rules="rules">
      <el-form-item prop="roleName" label="角色名称"
        ><el-input v-model.trim="form.roleName" show-word-limit maxlength="25"
      /></el-form-item>
      <el-form-item prop="roleCode" label="角色编码"
        ><el-input v-model.trim="form.roleCode" show-word-limit maxlength="25"
      /></el-form-item>
      <el-form-item prop="roleDesc" label="描述"
        ><el-input v-model="form.roleDesc" type="textarea" show-word-limit maxlength="100"
      /></el-form-item>
      <el-form-item prop="enabled" label="启用"><el-switch v-model="form.enabled" /></el-form-item>
    </muses-form>
    <template #footer="{ close }">
      <el-button :disabled="busy" @click="close">取消</el-button>
      <el-button type="primary" :loading="busy" @click="save">保存</el-button>
    </template>
  </muses-dialog>
</template>
