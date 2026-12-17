<script setup>
import { ref } from 'vue'
import { ElButton, ElTag } from 'element-plus'
import MusesDialog from '@/plugins/muses/components/dialog'
import MusesDescriptions from '@/plugins/muses/components/descriptions'
import { auditGroup } from '@/views/admin/system/audit'
import website from '@/api/website'

defineProps({ dialogVisible: Boolean })
const emit = defineEmits(['showDetailDone'])
const detail = ref({})
const groups = [
  {
    title: '网站链接信息',
    fields: [
      { key: 'linkName', label: '链接名称' },
      { key: 'linkType', label: '链接类型' },
      { key: 'enabled', label: '链接状态' },
      { key: 'sort', label: '链接排序' },
      { key: 'linkUrl', label: '链接地址', full: true, copyable: true }
    ]
  },
  auditGroup
]
let sequence = 0
async function initData(dataId) {
  const current = ++sequence
  detail.value = {}
  try {
    const { data } = await website.queryWebsiteLinkDetail({ websiteLinkId: dataId })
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
<template>
  <muses-dialog v-if="dialogVisible" title="网站链接详情" @close="emit('showDetailDone')">
    <muses-descriptions :data="detail" :groups="groups" :format="format">
      <template #enabled="{ value }">
        <el-tag v-if="value != null" :type="String(value) === 'true' ? 'success' : 'danger'">
          {{ String(value) === 'true' ? '正常' : '禁用' }}
        </el-tag>
        <span v-else>—</span>
      </template>
    </muses-descriptions>
    <template #footer><el-button @click="emit('showDetailDone')">关闭</el-button></template>
  </muses-dialog>
</template>
