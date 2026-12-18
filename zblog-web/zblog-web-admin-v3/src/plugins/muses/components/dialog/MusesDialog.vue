<template>
  <el-dialog
    class="muses-dialog"
    :model-value="true"
    align-center
    append-to-body
    :width="'min(94vw,' + width + 'px)'"
    :show-close="!busy"
    :before-close="close"
    :close-on-click-modal="!editing"
    :close-on-press-escape="!busy"
  >
    <slot />
    <template #footer>
      <div v-if="error" class="save-error" role="alert">
        <warning-filled aria-hidden="true" />
        <span>{{ error }}</span>
      </div>
      <div class="dialog-actions"><slot name="footer" :close="close" /></div>
    </template>
  </el-dialog>
</template>
<script setup>
import { usePageChanges } from '@/router/pageChanges'
import { WarningFilled } from '@element-plus/icons-vue'
import { ElDialog } from 'element-plus'
import { MusesMessage } from '../../message'
const props = defineProps({
  error: String,
  busy: Boolean,
  dirty: Boolean,
  editing: Boolean,
  width: { type: Number, default: 760 }
})
usePageChanges(() => props.dirty)
const emit = defineEmits(['close'])
async function close() {
  if (props.busy) return
  if (props.dirty) {
    try {
      await MusesMessage.confirm('关闭后将丢失未保存的修改，是否继续？', '放弃修改')
    } catch {
      return
    }
  }
  emit('close')
}
</script>
<style>
.el-dialog.muses-dialog {
  display: flex;
  flex-direction: column;
  max-height: 85dvh;
  padding: 0;
  border-radius: 14px;
  box-shadow: 0 22px 70px #10254433;
  overflow: hidden;
  color: #303133;
}
.muses-dialog .el-dialog__header {
  padding: 18px 48px 18px 24px;
  border-bottom: 1px solid #edf0f4;
}
.muses-dialog .el-dialog__headerbtn {
  top: 7px;
  right: 8px;
}
.muses-dialog .el-dialog__title {
  font-size: 17px;
  font-weight: 600;
  color: #1d2129;
}
.muses-dialog .el-dialog__body {
  padding: 22px 24px;
  overflow: auto;
  overscroll-behavior: contain;
}
.muses-dialog .el-dialog__footer {
  padding: 14px 24px;
  border-top: 1px solid #edf0f4;
  background: #fafbfd;
}
.muses-dialog .dialog-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
}
.muses-dialog .dialog-actions .el-button {
  margin: 0;
  min-width: 78px;
}
.muses-dialog .el-dialog__footer {
  flex: none;
}
.muses-dialog .save-error {
  display: flex;
  align-items: flex-start;
  gap: 9px;
  padding: 10px 12px;
  margin-bottom: 12px;
  border-radius: 8px;
  background: #fff0ee;
  color: #a32a29;
  font-size: 14px;
  line-height: 21px;
  text-align: left;
  overflow-wrap: anywhere;
  max-height: 22dvh;
  overflow: auto;
}
.save-error svg {
  width: 17px;
  flex: none;
  margin-top: 2px;
}
@media (max-width: 600px) {
  .el-dialog.muses-dialog {
    width: 100% !important;
    height: auto;
    max-height: 94dvh;
    border-radius: 18px 18px 0 0;
    margin: auto 0 0;
  }
  .muses-dialog .el-dialog__body {
    flex: 0 1 auto;
    padding: 16px;
  }
  .muses-dialog .el-dialog__footer {
    padding: 12px 16px calc(12px + env(safe-area-inset-bottom));
  }
  .muses-dialog .dialog-actions .el-button {
    flex: 1;
    height: 44px;
    font-size: 15px;
    border-radius: 9px;
  }
  .muses-dialog .el-dialog__header {
    padding: 16px 48px 16px 18px;
  }
  .muses-dialog .el-dialog__headerbtn {
    width: 44px;
    height: 44px;
  }
  .muses-dialog .el-input__inner {
    font-size: 16px;
  }
  .muses-dialog .el-input__wrapper,
  .muses-dialog .el-select__wrapper {
    min-height: 42px;
  }
  .el-overlay-dialog:has(> .muses-dialog) {
    display: flex;
    align-items: flex-end;
  }
}
</style>
