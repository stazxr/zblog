<template>
  <section class="operations center">
    <div class="op-head">
      <h1>SEO 管理中心</h1>
      <el-button :loading="busy" @click="load(page)">刷新</el-button>
    </div>
    <p>检查文章路径、标题与描述。已发布文章保存后同步当前线上版本。</p>

    <div class="bar">
      <el-radio-group v-model="filter" @change="load()"
        ><el-radio-button value="all">全部文章</el-radio-button
        ><el-radio-button value="missing">待完善</el-radio-button></el-radio-group
      >
      <el-input
        v-if="filter !== 'logs'"
        v-model="keyword"
        clearable
        style="width: 220px"
        placeholder="搜索文章标题"
        @clear="load()"
        @keyup.enter="load()"
      /><el-button v-if="filter !== 'logs'" type="primary" @click="load()">查询</el-button>
    </div>
    <el-alert v-if="error" type="error" :title="error" :closable="false" />
    <el-table :data="items" row-key="id">
      <el-table-column prop="title" label="文章" min-width="220" />
      <el-table-column prop="slug" label="路径" min-width="150" />
      <el-table-column label="搜索结果预览" min-width="300"
        ><template #default="{ row }"
          ><strong>{{ row.seoTitle || row.title }}</strong
          ><br />{{ row.seoDescription || row.summary || '暂无描述' }}</template
        ></el-table-column
      >
      <el-table-column label="检查" min-width="145"
        ><template #default="{ row }">{{
          [!row.slug && '缺路径', !row.seoTitle && '缺标题', !row.seoDescription && '缺描述']
            .filter(Boolean)
            .join(' · ') || '已完善'
        }}</template></el-table-column
      >
      <el-table-column label="操作" width="110"
        ><template #default="{ row }"
          ><el-button link type="primary" @click="show(row)">查看配置</el-button></template
        ></el-table-column
      >
    </el-table>
    <div class="pager">
      <el-button :disabled="busy || page === 1" @click="load(page - 1)">上一页</el-button>第 {{ page }} 页<el-button
        :disabled="busy || !more"
        @click="load(page + 1)"
        >下一页</el-button
      >
    </div>
    <el-dialog v-model="open" append-to-body width="min(580px,94vw)" title="文章 SEO">
      <h3>{{ current.name || current.title }}</h3>
      <el-form label-position="top" :disabled="!editable">
        <el-form-item label="SEO 标题"
          ><el-input v-model="current.seoTitle" maxlength="255" :placeholder="current.title"
        /></el-form-item>
        <el-form-item label="关键词"><el-input v-model="current.seoKeywords" maxlength="255" /></el-form-item>
        <el-form-item label="描述"
          ><el-input
            v-model="current.seoDescription"
            type="textarea"
            :rows="4"
            maxlength="500"
            show-word-limit
            :placeholder="current.summary"
        /></el-form-item>
        <el-button @click="fillDefaults">使用标题和摘要</el-button>
        <el-button type="primary" :loading="busy" @click="save">保存</el-button></el-form
      >
      <p v-if="!editable">当前状态或账号权限仅允许查看。</p></el-dialog
    >
  </section>
</template>
<script setup>
defineOptions({ name: 'OpsSeo' })
function fillDefaults() {
  current.value.seoTitle = current.value.title
  current.value.seoDescription = current.value.summary
}
import { ref, computed } from 'vue'
import {
  ElAlert,
  ElButton,
  ElTable,
  ElTableColumn,
  ElRadioGroup,
  ElRadioButton,
  ElInput,
  ElDialog,
  ElForm,
  ElFormItem
} from 'element-plus'
import { useCenter } from '@/services/center'
import { usePermission } from '@/utils/usePermission'
const has = usePermission()
const { items, filter, page, busy, more, error, load, act, keyword } = useCenter('seo')

const current = ref({}),
  open = ref(false)
const editable = computed(() => has('SEOMU001') && [1, 4, 5].includes(Number(current.value.status)))
function show(row) {
  current.value = { ...row }
  open.value = true
}
async function save() {
  const { id, revision, seoTitle, seoKeywords, seoDescription } = current.value
  if (await act('meta', { id, revision, seoTitle, seoKeywords, seoDescription })) open.value = false
}
</script>
<style scoped>
.bar,
.pager,
.metrics,
.asset {
  display: flex;
  align-items: center;
  gap: 12px;
}
.bar,
.metrics {
  flex-wrap: wrap;
  margin: 18px 0;
}
.metrics span {
  flex: 1;
  padding: 16px;
  background: var(--el-fill-color-light);
  border-radius: 8px;
  white-space: nowrap;
}
.metrics b,
strong {
  color: var(--el-color-primary);
}
.pager {
  margin-top: 20px;
  justify-content: flex-end;
}
small {
  color: var(--el-text-color-secondary);
}
</style>
