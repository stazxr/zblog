<template>
  <template v-if="markdown">
    <details v-if="headings.length > 1" class="article-outline">
      <summary>文章目录 · {{ headings.length }} 个标题</summary>
      <md-catalog :editor-id="editorId" scroll-element=".article-preview-dialog .preview-container" />
    </details>
    <md-preview
      :theme="editorTheme"
      :editor-id="editorId"
      :model-value="markdown"
      :sanitize="sanitize"
      code-foldable
      no-echarts
      @on-get-catalog="headings = $event"
    />
  </template>
  <div v-else class="md-editor-preview" v-html="sanitize(html || '')" />
</template>
<script setup>
import { editorTheme } from '@/stores/preferences'
import { ref, useId } from 'vue'
import { MdPreview, MdCatalog } from 'md-editor-v3'
import { previewHtml as sanitize } from './markdown'

defineProps({ markdown: String, html: String })
const editorId = 'article-' + useId()
const headings = ref([])
</script>
<style scoped>
.article-outline {
  margin: 16px 0;
  background: #f6f8fc;
  border-radius: 8px;
  padding: 12px 16px;
}
.article-outline summary {
  cursor: pointer;
  color: #325579;
  font-weight: 600;
}
.article-outline :deep(.md-editor-catalog) {
  margin-top: 10px;
  max-height: 32vh;
  overflow: auto;
}
</style>
