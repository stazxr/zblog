<template>
  <el-form
    ref="form"
    class="muses-form"
    label-width="100px"
    label-position="right"
    :validate-on-rule-change="false"
    @submit.prevent
  >
    <slot />
  </el-form>
</template>

<script setup>
// Element Plus 表单实例
const form = ref()

/**
 * 校验表单；失败时滚动至首个错误字段，并尝试聚焦可操作元素。
 *
 * @returns {Promise<boolean>} 校验通过返回 true，校验失败返回 false。
 */
async function validate() {
  try {
    return await form.value.validate()
  } catch {
    // 等待校验错误状态更新到 DOM 后再定位字段
    await nextTick()
    const item = form.value.$el.querySelector('.is-error')
    // 将错误字段滚动至可视区域中部，随后聚焦时避免再次滚动
    item?.scrollIntoView({ block: 'center' })
    item?.querySelector('input:not(:disabled),textarea,[tabindex="0"]')?.focus({ preventScroll: true })
    return false
  }
}

// 向父组件暴露统一的表单校验入口
defineExpose({ validate })
</script>

<style>
/* 保留真实字段布局，异步选项就绪前隐藏尚未翻译的值 */
.muses-form[aria-busy='true'] .el-form-item__content {
  background: #eef2f7;
  border-radius: 6px;
  pointer-events: none;
}

/* 加载期间隐藏字段内容，但保留其原有布局空间 */
.muses-form[aria-busy='true'] .el-form-item__content > * {
  visibility: hidden;
}

/* 仅在用户未要求减少动态效果时启用加载动画 */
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

/* 统一表单项间距，最后一项减少底部留白 */
.muses-form .el-form-item {
  margin-bottom: 22px;
}

.muses-form .el-form-item:last-child {
  margin-bottom: 8px;
}

/* 统一表单标签的字重、颜色及右侧间距 */
.muses-form .el-form-item__label {
  font-weight: 500;
  color: #434f60;
  padding-right: 16px;
}

/* 日期输入框占满表单内容区域 */
.muses-form .el-date-editor.el-input {
  width: 100%;
}

/* 统一输入框和选择框的最小高度与圆角 */
.muses-form .el-input__wrapper,
.muses-form .el-select__wrapper {
  min-height: 36px;
  border-radius: 6px;
}

/* 调整右侧数字步进按钮的高度与行高，适配输入框布局 */
.muses-form .el-input-number.is-controls-right :is(.el-input-number__increase, .el-input-number__decrease) {
  box-sizing: border-box;
  height: calc(50% - 1px);
  line-height: 1;
}

/* 允许内容区域收缩，避免长内容撑开表单布局 */
.muses-form .el-form-item__content {
  min-width: 0;
}

/* 小屏幕下采用上下排列的标签与内容布局，并取消横向缩进 */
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
