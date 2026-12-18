<template>
  <div class="list-tools">
    <el-button
      text
      :disabled="loading"
      :icon="Refresh"
      title="刷新列表"
      aria-label="刷新列表"
      @click="$emit('refresh')"
    />
    <el-popover trigger="click" width="250" placement="bottom-end">
      <template #reference><el-button text :icon="Operation" title="表格密度" aria-label="表格密度" /></template>
      <el-radio-group :model-value="tools.size" size="small" @change="tools.resize">
        <el-radio-button value="">跟随布局</el-radio-button>
        <el-radio-button value="small">紧凑</el-radio-button>
        <el-radio-button value="large">宽松</el-radio-button>
      </el-radio-group>
    </el-popover>
    <el-popover trigger="click" placement="bottom-end" width="210" title="显示列">
      <template #reference><el-button text :icon="SetUp" title="列设置" aria-label="列设置" /></template>
      <div style="max-height: 50dvh; overflow: auto">
        <div v-for="(label, key) in tools.columns" :key="key">
          <el-checkbox
            :disabled="key === tools.first"
            :model-value="tools.show(key)"
            @change="tools.toggle(key, $event)"
            >{{ label }}</el-checkbox
          >
        </div>
      </div>
      <el-button link type="primary" @click="tools.resetColumns()">{{
        resizable ? '恢复默认列和列宽' : '恢复默认列'
      }}</el-button>
    </el-popover>
  </div>
</template>
<script setup>
import { Refresh, Operation, SetUp } from '@element-plus/icons-vue'
import { ElButton, ElPopover, ElCheckbox, ElRadioGroup, ElRadioButton } from 'element-plus'
defineProps({ loading: Boolean, resizable: Boolean, tools: { type: Object, required: true } })
defineEmits(['refresh'])
</script>
<style scoped>
.list-tools {
  display: flex;
  align-items: center;
  margin-left: auto;
}
.list-tools .el-button {
  padding: 6px;
  width: 32px;
  height: 32px;
  margin: 0;
  font-size: 16px;
  color: #52647c;
}
.list-tools .el-button:hover {
  color: #205aca;
  background: #edf4ff;
}
@media (max-width: 760px) {
  .list-tools .el-button {
    width: 42px;
    height: 42px;
  }
}
</style>
