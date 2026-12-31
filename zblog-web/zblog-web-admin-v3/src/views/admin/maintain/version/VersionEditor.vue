<template>
  <muses-dialog
    editing
    :title="isEdit ? '编辑版本' : '新增版本'"
    :width="620"
    :dirty="dirty"
    :busy="saving"
    :error="saveError"
    @close="emit('close')"
  >
    <muses-form ref="formRef" class="version-form" :model="form" :rules="rules" label-position="top" :disabled="saving">
      <div class="version-fields">
        <el-form-item label="版本名称" prop="versionName">
          <el-input v-model="form.versionName" placeholder="例如 5.0.0" maxlength="30" show-word-limit />
        </el-form-item>
        <el-form-item prop="sort">
          <template #label>排序值 <span class="sort-hint">越大越靠前</span></template>
          <el-input-number
            v-model="form.sort"
            :min="1"
            :max="99999"
            step-strictly
            controls-position="right"
            aria-label="排序值"
          />
        </el-form-item>
      </div>
      <el-form-item label="更新说明" prop="updateContent">
        <el-input
          v-model="form.updateContent"
          type="textarea"
          :rows="5"
          resize="vertical"
          placeholder="简要说明本次新增功能、改进和修复，可分行填写"
          maxlength="2000"
          show-word-limit
        />
      </el-form-item>
      <div class="publication" :class="{ withdrawing }">
        <div>
          <label for="version-published">发布到门户</label>
          <p aria-live="polite">{{ visibilityHint }}</p>
        </div>
        <el-switch id="version-published" v-model="form.published" aria-label="发布到门户" />
      </div>
    </muses-form>
    <template #footer="{ close }">
      <el-button :disabled="saving" @click="close">取消</el-button>
      <el-button :type="withdrawing ? 'warning' : 'primary'" :loading="saving" @click="save">
        {{ actionLabel }}
      </el-button>
    </template>
  </muses-dialog>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import MusesForm from '@/plugins/muses/components/form'
import { saveVersion } from '@/services/version'

const props = defineProps({ initial: { type: Object, required: true } })
const emit = defineEmits(['close', 'saved'])
const formRef = ref()
const form = reactive({ ...props.initial })
const saving = ref(false)
const saveError = ref('')
const isEdit = props.initial.id != null
const dirty = computed(() => Object.keys(props.initial).some((key) => props.initial[key] !== form[key]))
const withdrawing = computed(() => props.initial.published && !form.published)
const actionLabel = computed(() => {
  if (withdrawing.value) return '保存并撤回'
  if (!form.published) return '保存草稿'
  return props.initial.published ? '保存修改' : '保存并发布'
})
const visibilityHint = computed(() => {
  if (withdrawing.value) return '撤回后仅后台可见，保留草稿。'
  if (!form.published) return '草稿仅在后台可见。'
  return props.initial.published ? '保存后将同步更新门户中的版本说明。' : '保存后访客可在门户更新日志中查看。'
})

const rules = {
  versionName: { required: true, whitespace: true, message: '请输入版本名称', trigger: 'blur' },
  sort: { required: true, type: 'integer', min: 1, max: 99999, message: '请输入 1 至 99999 的整数', trigger: 'blur' },
  updateContent: { required: true, whitespace: true, message: '请输入更新说明', trigger: 'blur' }
}

async function save() {
  if (saving.value) return
  saveError.value = ''
  if (!(await formRef.value.validate()) || saving.value) return
  saving.value = true
  try {
    await saveVersion({ ...form, versionName: form.versionName.trim(), updateContent: form.updateContent.trim() })
    MusesMessage.success(withdrawing.value ? '版本已撤回' : form.published ? '已保存发布内容' : '草稿已保存')
    emit('saved')
  } catch (error) {
    saveError.value = error?.message || '保存失败，请稍后重试'
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.version-fields {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 172px;
  column-gap: 20px;
}
.version-fields :deep(.el-form-item) {
  margin-bottom: 22px;
  min-width: 0;
}
.version-fields :deep(.el-input-number) {
  width: 100%;
}
.sort-hint {
  margin-left: 5px;
  color: var(--el-text-color-secondary);
  font-weight: 400;
  font-size: 12px;
}
.version-form :deep(.el-textarea__inner) {
  padding: 10px 12px 26px;
  height: clamp(140px, 24dvh, 200px);
  line-height: 1.7;
}
.publication {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  background: var(--el-fill-color-light);
  border-radius: 8px;
  padding: 14px 16px;
}
.publication label {
  font-weight: 500;
  color: var(--el-text-color-primary);
  cursor: pointer;
}
.publication p {
  margin: 4px 0 0;
  font-size: 13px;
  line-height: 1.5;
  color: var(--el-text-color-regular);
}
.withdrawing {
  background: var(--el-color-warning-light-9);
}
.withdrawing p {
  color: var(--el-color-warning-dark-2);
}
@media (max-width: 540px) {
  .version-fields {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
