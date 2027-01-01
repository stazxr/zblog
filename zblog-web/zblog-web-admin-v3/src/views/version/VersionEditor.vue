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
      <el-form-item label="版本名称" prop="versionName">
        <el-input v-model="form.versionName" placeholder="例如 5.0.0" maxlength="30" show-word-limit />
      </el-form-item>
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
import { saveVersion } from '@/services/version'

const props = defineProps({
  // 初始版本数据
  initial: {
    type: Object,
    required: true
  }
})
// close 通知父组件关闭编辑器，saved 通知父组件保存成功
const emit = defineEmits(['close', 'saved'])
// 表单引用
const formRef = ref()
// 表单数据
const form = reactive({ ...props.initial })
// 表单校验规则
const rules = {
  versionName: { required: true, whitespace: true, message: '请输入版本名称', trigger: 'blur' },
  updateContent: { required: true, whitespace: true, message: '请输入更新说明', trigger: 'blur' }
}
// 保存状态，防止重复提交
const saving = ref(false)
// 保存失败时的错误信息，由弹窗组件统一展示
const saveError = ref('')
// 根据初始记录是否具有 ID 区分新增和编辑模式
const isEdit = props.initial.id != null
// 逐项比较初始数据与当前表单的顶层属性，供弹窗判断未保存的修改
const dirty = computed(() => Object.keys(props.initial).some((key) => props.initial[key] !== form[key]))
// 原记录已发布且当前关闭发布开关时，视为撤回操作
const withdrawing = computed(() => props.initial.published && !form.published)
// 根据初始发布状态和当前发布开关生成保存按钮文案
const actionLabel = computed(() => {
  if (withdrawing.value) return '保存并撤回'
  if (!form.published) return '保存草稿'
  return props.initial.published ? '保存修改' : '保存并发布'
})
// 提示保存后的门户可见性，以及撤回时保留草稿的行为
const visibilityHint = computed(() => {
  if (withdrawing.value) return '撤回后仅后台可见，保留草稿。'
  if (!form.published) return '草稿仅在后台可见。'
  return props.initial.published ? '保存后将同步更新门户中的版本说明。' : '保存后访客可在门户更新日志中查看。'
})

/**
 * 校验并保存版本信息
 *
 * @returns {Promise<void>}
 */
async function save() {
  if (saving.value) return
  saveError.value = ''
  if (!(await formRef.value.validate()) || saving.value) return

  try {
    saving.value = true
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
/* 调整更新说明文本域的内边距、响应式高度及行高 */
.version-form :deep(.el-textarea__inner) {
  padding: 10px 12px 26px;
  height: clamp(140px, 24dvh, 200px);
  line-height: 1.7;
}
/* 发布设置区域：将状态说明与发布开关并排展示 */
.publication {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  background: var(--el-fill-color-light);
  border-radius: 8px;
  padding: 14px 16px;
}
/* 发布开关标签样式 */
.publication label {
  font-weight: 500;
  color: var(--el-text-color-primary);
  cursor: pointer;
}
/* 发布状态说明文本样式 */
.publication p {
  margin: 4px 0 0;
  font-size: 13px;
  line-height: 1.5;
  color: var(--el-text-color-regular);
}
/* 撤回已发布版本时，使用警告背景突出操作变化 */
.withdrawing {
  background: var(--el-color-warning-light-9);
}
/* 撤回状态下的提示文字使用警告色 */
.withdrawing p {
  color: var(--el-color-warning-dark-2);
}
</style>
