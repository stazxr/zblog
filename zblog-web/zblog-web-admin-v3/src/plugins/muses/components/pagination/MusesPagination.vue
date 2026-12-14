<script setup>
import { ElPagination } from 'element-plus'
import 'element-plus/es/components/pagination/style/css'
import { onBeforeUnmount, ref } from 'vue'
defineOptions({ inheritAttrs:false })
const viewport = window.matchMedia('(max-width:760px)')
const compact = ref(viewport.matches)
function resize() { compact.value = viewport.matches }
viewport.addEventListener('change',resize)
onBeforeUnmount(() => viewport.removeEventListener('change',resize))
</script>
<template>
  <ElPagination v-bind="$attrs" :layout="compact ? 'prev, pager, next, total, sizes' : $attrs.layout"
    :pager-count="compact ? 5 : 7" :size="compact ? 'small' : 'default'" />
</template>
<style scoped>
@media(max-width:760px) {
  .el-pagination :deep(.el-pagination__total) { flex-basis:100%; justify-content:center; margin:0 }
  .el-pagination :deep(.el-pager li),.el-pagination :deep(button) { min-width:32px; height:36px }
}
</style>
