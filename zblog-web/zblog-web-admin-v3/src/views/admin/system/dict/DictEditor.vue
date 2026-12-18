<template>
  <muses-dialog
    editing
    :error="saveError"
    :busy="busy"
    :dirty="JSON.stringify(form) !== initial"
    :title="(editing ? '编辑' : '新增') + '字典' + choices.dictType[form.dictType]"
    :width="600"
    @close="emit('close')"
  >
    <muses-form ref="formRef" :model="form" :rules="rules">
      <el-form-item prop="dictName" label="字典名称"
        ><el-input v-model.trim="form.dictName" show-word-limit maxlength="50"
      /></el-form-item>
      <el-form-item prop="dictSort" label="排序"
        ><el-input-number v-model="form.dictSort" :min="1" :max="99999" step-strictly
      /></el-form-item>
      <template v-if="form.dictType === 2">
        <el-form-item prop="dictKey" label="字典 KEY"
          ><el-input v-model.trim="form.dictKey" show-word-limit maxlength="50"
        /></el-form-item>
        <el-form-item prop="dictValue" label="字典 VALUE"
          ><el-input v-model="form.dictValue" type="textarea"
        /></el-form-item>
      </template>
      <el-form-item prop="dictDesc" label="字典描述"
        ><el-input v-model="form.dictDesc" type="textarea" show-word-limit maxlength="100"
      /></el-form-item>
      <el-form-item v-if="form.dictType !== 1" prop="enabled" label="启用"
        ><el-switch v-model="form.enabled"
      /></el-form-item>
    </muses-form>
    <template #footer="{ close }">
      <el-button :disabled="busy" @click="close">取消</el-button>
      <el-button type="primary" :loading="busy" @click="save">保存</el-button>
    </template>
  </muses-dialog>
</template>
<script setup>
import MusesDialog from '@/plugins/muses/components/dialog'
import MusesForm from '@/plugins/muses/components/form'
import { reactive, ref } from 'vue'
import { ElFormItem, ElButton, ElInput, ElInputNumber, ElSwitch } from 'element-plus'
import { systemApi } from '@/services/system'
import { MusesMessage as message } from '@/plugins/muses/message'
import { choices } from './fields'

const props = defineProps({ mode: String, row: Object, detail: Object })
const emit = defineEmits(['saved', 'close'])
const defaults = {
  pid: null,
  dictName: '',
  dictKey: null,
  dictValue: null,
  dictType: 1,
  dictSort: 99999,
  dictDesc: '',
  enabled: true
}
const editing = props.mode === 'edit'
const form = reactive({ ...defaults, id: editing ? props.row.id : null })
if (editing) {
  for (const key of Object.keys(defaults)) {
    if (key in props.detail) form[key] = props.detail[key]
  }
}
if (props.mode === 'item') Object.assign(form, { pid: props.row.id, dictType: 2 })

const busy = ref(false)

const initial = JSON.stringify(form)
const formRef = ref()
const required = (message, trigger = 'change') => ({ required: true, message, trigger })
const text = (message) => ({ ...required(message, 'blur'), whitespace: true })
const rules = {
  dictName: text('请输入字典名称'),
  dictKey: text('请输入字典 KEY'),
  dictSort: required('请填写排序')
}
const saveError = ref('')
async function save() {
  if (busy.value) return
  saveError.value = ''
  busy.value = true
  try {
    if (!(await formRef.value.validate())) return
    await systemApi('dict').save({ ...form })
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
