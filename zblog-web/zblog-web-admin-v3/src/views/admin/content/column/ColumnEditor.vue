<template>
  <muses-dialog
    :title="readonly ? '专栏详情' : record.id ? '编辑专栏' : '新增专栏'"
    :width="readonly ? 580 : 920"
    :editing="!readonly"
    :busy="busy"
    :dirty="JSON.stringify(form) !== initial"
    :error="error"
    @close="emit('close')"
  >
    <template v-if="readonly"
      ><strong>{{ form.name }}</strong>
      <p>{{ form.slug }}</p>
      <p>{{ form.description || '暂无简介' }}</p></template
    >
    <fieldset v-else :disabled="busy">
      <el-input v-model="form.name" aria-label="专栏名称" placeholder="专栏名称" maxlength="60" show-word-limit />
      <el-input
        v-model.trim="form.slug"
        aria-label="路径标识"
        placeholder="路径标识，例如 spring-boot"
        maxlength="100"
        show-word-limit
      />
      <el-input
        v-model="form.description"
        aria-label="专栏简介"
        placeholder="专栏简介"
        type="textarea"
        maxlength="1000"
        show-word-limit
      />
      <div class="options">
        排序 <el-input-number v-model="form.sort" :min="1" :max="2147483647" :precision="0" />
        <el-switch v-model="form.enabled" active-text="启用" inactive-text="草稿" />
      </div>
    </fieldset>
    <div class="panes" :class="{ split: !readonly }">
      <template v-if="!readonly">
        <article-picker
          v-if="has('ARTIQ011')"
          :selected="items"
          @add="items.push({ ...$event, originalTitle: $event.articleTitle })"
        />
        <p v-else>选文需要文章管理列表查询权限（ARTIQ011）。</p>
      </template>
      <section>
        <h3>专栏目录 · {{ items.length }} 篇</h3>
        <p v-if="!items.length">{{ readonly ? '暂无文章' : '从已发布文章中添加，按目录顺序展示。' }}</p>
        <p v-if="!readonly && items.length" class="hint">标题仅在本专栏生效，留空使用原文标题。</p>
        <ol>
          <li v-for="(item, i) in items" :key="item.articleId">
            <span v-if="readonly" :title="item.articleTitle">{{ i + 1 }}. {{ item.articleTitle }}</span>
            <template v-else>
              <div class="entry">
                <el-input
                  v-model="item.articleTitle"
                  maxlength="150"
                  :disabled="busy"
                  :aria-label="'第 ' + (i + 1) + ' 篇目录标题'"
                  :placeholder="item.originalTitle || '使用原文标题'"
                >
                  <template #prefix>{{ i + 1 }}.</template>
                </el-input>
                <div v-if="item.originalTitle && item.articleTitle !== item.originalTitle" class="source">
                  <span :title="item.originalTitle">原文：{{ item.originalTitle }}</span>
                  <el-button link type="primary" :disabled="busy" @click="item.articleTitle = item.originalTitle"
                    >恢复原题</el-button
                  >
                </div>
              </div>
              <el-button text :icon="ArrowUp" aria-label="上移" :disabled="busy || !i" @click="move(i, -1)" />
              <el-button
                text
                :icon="ArrowDown"
                aria-label="下移"
                :disabled="busy || i === items.length - 1"
                @click="move(i, 1)"
              />
              <el-button
                text
                type="danger"
                :icon="Close"
                aria-label="移出专栏"
                :disabled="busy"
                @click="items.splice(i, 1)"
              />
            </template>
          </li>
        </ol>
      </section>
    </div>
    <template #footer="{ close }">
      <el-button :disabled="busy" @click="close">{{ readonly ? '关闭' : '取消' }}</el-button>
      <el-button v-if="!readonly" type="primary" :loading="busy" @click="submit">保存</el-button>
    </template>
  </muses-dialog>
</template>
<script setup>
import { computed, ref } from 'vue'
import { ElButton, ElInput, ElInputNumber, ElSwitch } from 'element-plus'
import { ArrowUp, ArrowDown, Close } from '@element-plus/icons-vue'
import MusesDialog from '@/plugins/muses/components/dialog'
import { MusesMessage as message } from '@/plugins/muses/message'
import { usePermission } from '@/utils/usePermission'
import columns from '@/api/column'
import ArticlePicker from './ArticlePicker.vue'

const props = defineProps({ record: Object, readonly: Boolean })
const emit = defineEmits(['saved', 'close'])
const has = usePermission()
const form = ref({
  ...props.record,
  articleList: props.record.articleList.map((item) => ({ ...item })).sort((a, b) => a.sort - b.sort)
})
const initial = JSON.stringify(form.value)
const items = computed(() => form.value.articleList)
const busy = ref(false)
const error = ref('')
function move(i, offset) {
  const [item] = items.value.splice(i, 1)
  items.value.splice(i + offset, 0, item)
}
async function submit() {
  const { id, version, name, slug, description, sort, enabled } = form.value
  if (!name.trim()) return (error.value = '请填写专栏名称')
  if (!/^[a-z0-9]+(?:-[a-z0-9]+)*$/.test(slug)) return (error.value = '路径标识请使用小写字母、数字和中划线')
  if (!Number.isInteger(sort)) return (error.value = '请填写排序')
  if (enabled && !items.value.length) return (error.value = '启用前请至少添加一篇已发布文章')
  busy.value = true
  try {
    const articleList = items.value.map(({ articleId, articleTitle }) => ({
      articleId,
      articleTitle: articleTitle?.trim() || ''
    }))
    const invalid = articleList.findIndex((item) => item.articleTitle.length > 150)
    if (invalid >= 0) return (error.value = '第 ' + (invalid + 1) + ' 篇目录标题不能超过 150 字')
    const submitColumn = id ? columns.editColumn : columns.addColumn
    await submitColumn({ id, version, name: name.trim(), slug, description, sort, enabled, articleList })
    message.success('专栏已保存')
    emit('saved')
    emit('close')
  } catch (e) {
    error.value = e.message || '专栏保存失败'
  } finally {
    busy.value = false
  }
}
</script>
<style scoped>
fieldset {
  border: 0;
  margin: 0 0 18px;
  padding: 0;
  display: grid;
  gap: 12px;
  min-width: 0;
}
.options,
li {
  display: flex;
  align-items: center;
  gap: 6px;
}
.options {
  flex-wrap: wrap;
  gap: 12px;
}
.panes {
  display: grid;
  gap: 16px;
  overflow-wrap: anywhere;
}
.split {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}
section {
  padding: 14px;
  border: 1px solid var(--el-border-color-light);
  border-radius: 10px;
  min-width: 0;
}
h3 {
  margin: 0 0 12px;
  font-size: 15px;
}
ol {
  margin: 0;
  padding: 0;
  max-height: 36vh;
  overflow: auto;
}
li {
  min-height: 44px;
  border-bottom: 1px solid var(--el-border-color-lighter);
}
li span {
  flex: 1;
  min-width: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.entry {
  flex: 1;
  min-width: 0;
  padding: 8px 0;
}
.hint,
.source {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}
.source {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 5px;
}
li > .el-button {
  flex-shrink: 0;
  width: 30px;
  margin: 0;
  padding: 0;
}
@media (max-width: 760px) {
  .split {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
