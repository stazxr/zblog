<template>
  <muses-list :tools="tools" ref="listRef" :query="versions">
    <template #filters="{ filters, search }">
      <muses-search-form-item>
        <el-input v-model="filters.versionName" placeholder="版本名称" clearable />
      </muses-search-form-item>
      <muses-search-form-item>
        <el-input v-model="filters.updateContent" placeholder="更新说明" clearable />
      </muses-search-form-item>
      <muses-search-form-item>
        <el-select v-model="filters.published" placeholder="发布状态" clearable @change="search">
          <el-option label="草稿" :value="false" />
          <el-option label="已发布" :value="true" />
        </el-select>
      </muses-search-form-item>
    </template>
    <template #actions="{ row }">
      <el-button v-perm="'VERSA001'" :disabled="pending" @click="openEditor()" type="primary" :icon="btnPlus">
        新增
      </el-button>
      <el-button v-perm="'VERSU001'" :disabled="!row || pending" @click="openEditor(row)" plain :icon="btnEdit">
        编辑
      </el-button>
      <el-button
        v-perm="'VERSD001'"
        :disabled="!row || !!row.publishedTime || pending"
        @click="removeVersion(row)"
        type="danger"
        plain
        :icon="btnDelete"
        >
        删除
      </el-button>
    </template>
    <el-table-column label="发布状态" width="110">
      <template #default="{ row }">
        <el-tag :type="row.publishedTime ? 'success' : 'info'">
          {{ row.publishedTime ? '已发布' : '草稿' }}
        </el-tag>
      </template>
    </el-table-column>
    <el-table-column
      :width="tools.widths[key]"
      v-for="(label, key) in tools.visible(columns)"
      :key="key"
      :prop="key"
      :label="label"
      :min-width="key === 'updateContent' ? 260 : key.endsWith('Time') ? 170 : key === 'versionName' ? 140 : 100"
      :show-overflow-tooltip="key !== 'updateContent'"
    >
      <template v-if="key === 'updateContent'" #default="{ row }">
        <el-tooltip
          :trigger="['hover', 'focus']"
          :show-after="250"
          :hide-after="180"
          placement="top"
          effect="light"
          :show-arrow="false"
          :disabled="!row.updateContent"
        >
          <template #content>
            <div class="version-preview">
              <strong>{{ row.versionName }} · 更新说明</strong>
              <div class="version-content" tabindex="0">{{ row.updateContent }}</div>
            </div>
          </template>
          <span class="version-summary" tabindex="0">{{ row.updateContent }}</span>
        </el-tooltip>
      </template>
    </el-table-column>
  </muses-list>

  <version-editor v-if="editingVersion" :initial="editingVersion" @close="editingVersion = null" @saved="onSaved" />
</template>

<script setup>
defineOptions({ name: 'Version' })

import { Plus as btnPlus, Edit as btnEdit, Delete as btnDelete } from '@element-plus/icons-vue'
import { versions, versionDetail, deleteVersion } from '@/services/version'
import VersionEditor from './VersionEditor.vue'

// 列表组件实例，用于主动查询、刷新及重新加载列表
const listRef = ref()
// 详情加载或删除流程执行期间锁定操作，防止重复提交
const pending = ref(false)
// 编辑器初始数据
const editingVersion = ref(null)
// 表格列配置
const columns = {
  versionName: '版本名称',
  updateContent: '更新说明',
  publishedTime: '发布时间',
  createUsername: '创建用户',
  createTime: '创建时间',
  updateUsername: '更新用户',
  updateTime: '更新时间'
}
// 初始化版本管理表格工具
const tools = useTableTools('version', columns)

/**
 * 打开版本编辑器
 *
 * @param {Object} [row] 当前选中的版本记录，未传入时为新增操作
 * @returns {Promise<void>}
 */
async function openEditor(row) {
  if (pending.value) return
  if (!row) {
    editingVersion.value = { versionName: '', updateContent: '', published: false }
    return
  }

  try {
    pending.value = true
    const { versionName, updateContent, version, publishedTime } = await versionDetail(row.id)
    editingVersion.value = { id: row.id, versionName, updateContent, version, published: Boolean(publishedTime) }
  } catch (error) {
    MusesMessage.error(error?.message || '加载版本详情失败')
  } finally {
    pending.value = false
  }
}

/**
 * 处理编辑器保存成功事件
 */
function onSaved() {
  editingVersion.value = null
  listRef.value.load()
}

/**
 * 删除未发布的草稿版本
 *
 * @param {Object} row 待删除的版本记录
 * @returns {Promise<void>}
 */
async function removeVersion(row) {
  if (pending.value || !row || row.publishedTime) return

  try {
    pending.value = true
    await MusesMessage.confirmDelete('永久删除草稿「' + row.versionName + '」？', '删除版本')
    await deleteVersion(row.id, row.version)
    MusesMessage.success('版本已删除')
    await listRef.value.load()
  } catch (error) {
    if (error instanceof Error) MusesMessage.error(error.message)
  } finally {
    pending.value = false
  }
}
</script>

<style scoped>
/* 列表中的更新说明以单行省略形式展示，完整内容通过提示层查看 */
.version-summary {
  display: block;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  cursor: help;
}
/* 更新说明预览容器，限制宽度以适配不同视口 */
.version-preview {
  width: min(380px, 75vw);
  padding: 6px 4px;
  color: var(--el-text-color-primary);
  font-size: 14px;
}
/* 完整更新说明：保留换行、长文本自动折行，超出高度时允许滚动和文本选择 */
.version-content {
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid var(--el-border-color-lighter);
  color: var(--el-text-color-regular);
  line-height: 1.75;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
  max-height: min(280px, 35dvh);
  overflow: auto;
  user-select: text;
}
</style>
