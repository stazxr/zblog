<script setup>
import { ElDialog } from 'element-plus'
import 'element-plus/es/components/dialog/style/css'
import { MusesMessage } from '../../message'
const props=defineProps({ busy:Boolean, dirty:Boolean, editing:Boolean, width:{type:Number,default:760} })
const emit=defineEmits(['close'])
async function close() {
  if (props.busy) return
  if (props.dirty) {
    try { await MusesMessage.confirm('关闭后将丢失未保存的修改，是否继续？','放弃修改') }
    catch { return }
  }
  emit('close')
}
</script>
<template>
  <ElDialog class="muses-dialog" :model-value="true" align-center append-to-body
    :width="'min(94vw,'+width+'px)'" :show-close="!busy" :before-close="close"
    :close-on-click-modal="!editing" :close-on-press-escape="!busy">
    <slot />
    <template #footer><slot name="footer" :close="close" /></template>
  </ElDialog>
</template>
<style>
.el-dialog.muses-dialog { display:flex; flex-direction:column; max-height:85dvh; padding:0; border-radius:10px; overflow:hidden; color:#303133 }
.muses-dialog .el-dialog__header { padding:18px 48px 18px 24px; border-bottom:1px solid #edf0f4 }
.muses-dialog .el-dialog__headerbtn { top:7px; right:8px }
.muses-dialog .el-dialog__title { font-size:18px; font-weight:600; color:#1d2129 }
.muses-dialog .el-dialog__body { padding:22px 24px; overflow:auto; overscroll-behavior:contain }
.muses-dialog .el-dialog__footer { padding:14px 24px; border-top:1px solid #edf0f4; background:#fafbfd }
@media(max-width:600px){
  .el-dialog.muses-dialog { width:100%!important; height:100dvh; max-height:100dvh; border-radius:0; margin:0 }
  .muses-dialog .el-dialog__body { flex:1; padding:16px }
  .muses-dialog .el-dialog__footer { padding-bottom:calc(14px + env(safe-area-inset-bottom)) }
}
</style>
