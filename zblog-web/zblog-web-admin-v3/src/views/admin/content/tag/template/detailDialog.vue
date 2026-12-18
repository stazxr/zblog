<template>
  <muses-dialog v-if="dialogVisible" title="标签详情" @close="emit('showDetailDone')">
    <muses-descriptions :data="detail" :groups="groups" :format="format">
      <template #enabled="{ value }">
        <el-tag v-if="value != null" :type="String(value) === 'true' ? 'success' : 'danger'">
          {{ String(value) === 'true' ? '启用' : '禁用' }}
        </el-tag>
        <span v-else>—</span>
      </template>
    </muses-descriptions>
    <template #footer><el-button @click="emit('showDetailDone')">关闭</el-button></template>
  </muses-dialog>
</template>
<script setup>
import { ref } from 'vue'
import { ElButton, ElTag } from 'element-plus'
import MusesDialog from '@/plugins/muses/components/dialog'
import MusesDescriptions from '@/plugins/muses/components/descriptions'
import { auditGroup } from '@/views/admin/system/audit'
import api from '@/api/content'

defineProps({ dialogVisible: Boolean })
const emit = defineEmits(['showDetailDone'])
const detail = ref({})
const groups = [
  {
    title: '标签信息',
    fields: [
      { key: 'name', label: '标签名称' },
      { key: 'slug', label: '路径标识' },
      { key: 'enabled', label: '标签状态' },
      { key: 'articleCount', label: '文章数' },
      { key: 'seoSearch', label: 'SEO 收录' },
      { key: 'seoTitle', label: 'SEO 标题' },
      { key: 'seoKeywords', label: 'SEO 关键字', full: true },
      { key: 'seoDescription', label: 'SEO 描述', full: true }
    ]
  },
  auditGroup
]
let sequence = 0
async function initData(dataId) {
  const current = ++sequence
  detail.value = {}
  try {
    const { data } = await api.queryTagDetail({ tagId: dataId })
    if (current === sequence) detail.value = { ...data, id: data.id ?? dataId }
  } catch {
    if (current === sequence) emit('showDetailDone')
  }
}
defineExpose({ initData })
function format(key, value) {
  if (value == null || value === '') return '—'
  if (key === 'seoSearch') return String(value) === 'true' ? '开启' : '关闭'
  return value
}
</script>
