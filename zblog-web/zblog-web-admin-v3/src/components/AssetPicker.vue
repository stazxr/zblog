<template>
  <el-button v-if="has('RESMQ002') && !headless" :disabled="disabled" @click="showLibrary">{{ label }}</el-button>
  <el-dialog v-model="open" title="我的图片素材" append-to-body width="min(780px,94vw)">
    <el-input v-model="keyword" clearable placeholder="按文件名搜索，回车查询" @keyup.enter="load()" @clear="load()" />
    <p v-if="error">{{ error }}</p>
    <div class="library">
      <button v-for="item in items" :key="item.id" type="button" :title="item.name" @click="choose(item)">
        <img :src="previewUrl(item.url)" alt="" loading="lazy" />{{ item.name }}
      </button>
    </div>
    <p v-if="!busy && !items.length">暂无可复用图片</p>
    <template #footer
      ><el-button :disabled="busy || page === 1" @click="load(page - 1)">上一页</el-button
      ><el-button :disabled="busy || !more" @click="load(page + 1)">下一页</el-button></template
    >
  </el-dialog>
</template>
<script setup>
defineExpose({ showLibrary })
function showLibrary() {
  open.value = true
  load()
}
import { ref } from 'vue'
import { ElButton, ElDialog, ElInput } from 'element-plus'
import { usePermission } from '@/utils/usePermission'
import { useCenter } from '@/services/center'
import { previewUrl } from '@/utils/previewUrl'
defineProps({ label: { type: String, default: '素材库' }, disabled: Boolean, headless: Boolean })
const emit = defineEmits(['choose'])
const has = usePermission(),
  open = ref(false)
const { items, keyword, load, busy, error, page, more } = useCenter('library', false)
function choose(item) {
  open.value = false
  emit('choose', item)
}
</script>
<style scoped>
.library {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(128px, 1fr));
  gap: 14px;
  margin-top: 16px;
  max-height: 55vh;
  overflow: auto;
}
.library button {
  border: 1px solid var(--el-border-color);
  border-radius: 8px;
  padding: 6px;
  cursor: pointer;
  background: var(--el-bg-color);
  color: inherit;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}
.library button:hover {
  border-color: var(--el-color-primary);
}
.library img {
  display: block;
  width: 100%;
  aspect-ratio: 4/3;
  object-fit: cover;
  border-radius: 5px;
  margin-bottom: 6px;
}
</style>
