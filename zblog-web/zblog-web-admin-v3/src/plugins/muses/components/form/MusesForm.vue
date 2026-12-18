<template>
  <el-form
    ref="form"
    class="muses-form"
    label-width="100px"
    label-position="right"
    :validate-on-rule-change="false"
    @submit.prevent
    ><slot
  /></el-form>
</template>
<script setup>
import { ref, nextTick } from 'vue'
import { ElForm } from 'element-plus'
const form = ref()
async function validate() {
  try {
    return await form.value.validate()
  } catch {
    await nextTick()
    const item = form.value.$el.querySelector('.is-error')
    item?.scrollIntoView({ block: 'center' })
    item?.querySelector('input:not(:disabled),textarea,[tabindex="0"]')?.focus({ preventScroll: true })
    return false
  }
}
defineExpose({ validate })
</script>
<style>
/* 保留真实字段布局，异步选项就绪前隐藏尚未翻译的值。 */
.muses-form[aria-busy='true'] .el-form-item__content {
  background: #eef2f7;
  border-radius: 6px;
  pointer-events: none;
}
.muses-form[aria-busy='true'] .el-form-item__content > * {
  visibility: hidden;
}
@media (prefers-reduced-motion: no-preference) {
  .muses-form[aria-busy='true'] .el-form-item__content {
    animation: muses-field-loading 1s ease-in-out infinite alternate;
  }
  @keyframes muses-field-loading {
    to {
      background-color: #e2e9f3;
    }
  }
}

.muses-form .el-form-item {
  margin-bottom: 22px;
}
.muses-form .el-form-item:last-child {
  margin-bottom: 8px;
}
.muses-form .el-form-item__label {
  font-weight: 500;
  color: #434f60;
  padding-right: 16px;
}
.muses-form .el-date-editor.el-input {
  width: 100%;
}
.muses-form .el-input__wrapper,
.muses-form .el-select__wrapper {
  min-height: 36px;
  border-radius: 6px;
}
.muses-form .el-form-item__content {
  min-width: 0;
}
@media (max-width: 600px) {
  .muses-form .el-form-item {
    display: block;
  }
  .muses-form .el-form-item__label {
    width: auto !important;
    justify-content: flex-start;
  }
  .muses-form .el-form-item__content {
    margin-left: 0 !important;
  }
}
</style>
