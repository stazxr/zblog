<template>
  <div ref="root" class="muses-descriptions">
    <details v-for="group in groups" :key="group.title" :open="!group.collapsed">
      <summary>{{ group.title }}</summary>
      <el-descriptions
        :column="groupColumns(group)"
        :border="mode !== 'simple'"
        :direction="mode === 'vertical' ? 'vertical' : 'horizontal'"
      >
        <el-descriptions-item
          v-for="field in group.fields"
          :key="field.key"
          :label="field.label"
          :span="field.full ? groupColumns(group) : 1"
          :label-width="108"
        >
          <slot :name="field.key" :value="data[field.key]">
            {{ format ? format(field.key, data[field.key]) : (data[field.key] ?? '—') }}
          </slot>
          <el-button
            v-if="field.copyable && data[field.key] != null && data[field.key] !== ''"
            link
            type="primary"
            class="field-copy"
            :icon="CopyDocument"
            :title="'复制' + field.label"
            :aria-label="'复制' + field.label"
            @click="copy(field.label, data[field.key])"
          />
        </el-descriptions-item>
      </el-descriptions>
    </details>
  </div>
</template>
<script setup>
import { onMounted, onBeforeUnmount, ref } from 'vue'
import { CopyDocument } from '@element-plus/icons-vue'
import { MusesMessage } from '../../message'
import { ElButton, ElDescriptions, ElDescriptionsItem } from 'element-plus'

defineProps({ groups: Array, data: Object, format: Function, mode: { type: String, default: 'bordered' } })

function groupColumns(group) {
  return Math.min(columns.value, group.maxColumns ?? columns.value)
}

async function copy(label, value) {
  try {
    await navigator.clipboard.writeText(String(value))
    MusesMessage.success(label + '已复制')
  } catch {
    MusesMessage.warning('无法访问剪贴板，请手动复制' + label)
  }
}

const root = ref()
const columns = ref(window.innerWidth < 600 ? 1 : 2)
const observer = new ResizeObserver(([entry]) => {
  columns.value = entry.contentRect.width < 560 ? 1 : entry.contentRect.width < 960 ? 2 : 3
})
onMounted(() => observer.observe(root.value))
onBeforeUnmount(() => observer.disconnect())
</script>
<style>
.muses-descriptions .field-copy {
  margin-left: 6px;
  vertical-align: middle;
  min-width: 26px;
  min-height: 26px;
}

.muses-descriptions details + details {
  margin-top: 16px;
}

.muses-descriptions summary {
  cursor: pointer;
  font-weight: 600;
  font-size: 15px;
  color: #25354a;
  padding: 5px 0 10px;
}

.muses-descriptions summary::marker {
  color: #388add;
  font-size: 12px;
}

.muses-descriptions .el-descriptions__table {
  table-layout: fixed;
  overflow-wrap: anywhere;
}

.muses-descriptions .el-descriptions__label.is-bordered-label {
  background: #f6f8fb;
  color: #59697c;
  font-weight: 500;
}

.muses-descriptions .el-descriptions__content.is-bordered-content {
  color: #263448;
}
</style>
