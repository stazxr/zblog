<template>
  <el-pagination
    v-bind="$attrs"
    :layout="compact ? 'prev, pager, next, total, sizes' : $attrs.layout"
    :pager-count="compact ? 5 : 7"
    :size="compact ? 'small' : 'default'"
  />
</template>
<script setup>
import { ElPagination } from 'element-plus'
import { onBeforeUnmount, ref } from 'vue'
defineOptions({ inheritAttrs: false })
const viewport = window.matchMedia('(max-width:760px)')
const compact = ref(viewport.matches)
function resize() {
  compact.value = viewport.matches
}
viewport.addEventListener('change', resize)
onBeforeUnmount(() => viewport.removeEventListener('change', resize))
</script>
<style scoped>
@media (max-width: 760px) {
  .el-pagination :deep(.el-pagination__total) {
    margin: 0;
    justify-content: center;
  }
  .el-pagination::before {
    content: '';
    order: 1;
    flex-basis: 100%;
    height: 0;
  }
  .el-pagination :deep(.el-pagination__total),
  .el-pagination :deep(.el-pagination__sizes) {
    order: 2;
  }
  .el-pagination :deep(.el-pagination__sizes .el-select) {
    width: 104px;
  }
  .el-pagination :deep(.el-pager li),
  .el-pagination :deep(button) {
    min-width: 32px;
    height: 36px;
  }
}
</style>
