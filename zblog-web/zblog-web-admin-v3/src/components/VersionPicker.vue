<template>
  <el-dialog v-model="open" width="min(620px,94vw)" title="载入历史版本" append-to-body>
    <p>载入标题、摘要、正文、封面和 SEO 配置。保留当前路径、分类、标签与访问权限。</p>
    <div v-for="row in rows" :key="row.id" class="version-row">
      <span
        >V{{ row.version }} · {{ row.title }}<br /><small>{{ row.publishTime }}</small></span
      >
      <el-button :disabled="busy" @click="restore(row)">载入</el-button>
    </div>
    <p v-if="!rows.length && !busy">暂无发布版本</p>
    <template #footer>
      <el-button :disabled="busy || page === 1" @click="show(page - 1)">上一页</el-button>
      <el-button :disabled="busy || page * 10 >= total" @click="show(page + 1)">下一页</el-button>
    </template>
  </el-dialog>
</template>
<script setup>
defineExpose({ openHistory: () => show(1) })
import { ref } from 'vue'
import { ElButton, ElDialog } from 'element-plus'
import api from '@/api/article'
import { confirmAction } from '@/services/ops'
import { MusesMessage } from '@/plugins/muses/message'
const props = defineProps({ articleId: [String, Number] })
const emit = defineEmits(['restore'])
const open = ref(false),
  busy = ref(false),
  rows = ref([]),
  total = ref(0),
  page = ref(1)
async function show(next) {
  busy.value = true
  try {
    const { data } = await api.pageArticleVersionList({ articleId: props.articleId, page: next, pageSize: 10 })
    rows.value = data.records
    total.value = Number(data.total)
    page.value = next
    open.value = true
  } finally {
    busy.value = false
  }
}
async function restore(row) {
  if (!(await confirmAction('将替换编辑器中尚未保存的内容，继续吗？', '载入版本 V' + row.version))) return
  busy.value = true
  try {
    const { data } = await api.pageArticleVersionList({
      articleId: props.articleId,
      versionId: row.id,
      page: 1,
      pageSize: 1
    })
    const version = data.records[0]
    if (
      !version ||
      String(version.articleId) !== String(props.articleId) ||
      version.contentMd == null ||
      version.coverImageList.length !== (version.coverImages || []).length
    )
      return MusesMessage.warning('版本或封面不完整，未覆盖当前内容')
    emit('restore', version)
    open.value = false
  } finally {
    busy.value = false
  }
}
</script>
<style scoped>
.version-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  gap: 16px;
  border-bottom: 1px solid var(--el-border-color-light);
  overflow-wrap: anywhere;
}
</style>
