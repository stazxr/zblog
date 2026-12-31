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
      <el-button v-perm="'VERSA001'" :disabled="pending" @click="openEditor()" type="primary" :icon="btnPlus"
        >新增</el-button
      >
      <el-button v-perm="'VERSU001'" :disabled="!row || pending" @click="openEditor(row)" plain :icon="btnEdit"
        >编辑</el-button
      >
      <el-button
        v-perm="'VERSD001'"
        :disabled="!row || !!row.publishedTime || pending"
        @click="removeVersion(row)"
        type="danger"
        plain
        :icon="btnDelete"
        >删除</el-button
      >
    </template>
    <el-table-column label="发布状态" width="110">
      <template #default="{ row }">
        <el-tag :type="row.publishedTime ? 'success' : 'info'">{{ row.publishedTime ? '已发布' : '草稿' }}</el-tag>
      </template>
    </el-table-column>
    <el-table-column
      :width="tools.widths[key]"
      v-for="(label, key) in tools.visible(columns)"
      :key="key"
      :prop="key"
      :label="label"
      :min-width="key === 'updateContent' ? 260 : key.endsWith('Time') ? 170 : key === 'versionName' ? 140 : 100"
      show-overflow-tooltip
    />
  </muses-list>

  <version-editor v-if="editingVersion" :initial="editingVersion" @close="editingVersion = null" @saved="onSaved" />
</template>

<script setup>
import { ref } from 'vue'
import { Plus as btnPlus, Edit as btnEdit, Delete as btnDelete } from '@element-plus/icons-vue'
import { versions, versionDetail, deleteVersion } from '@/services/version'
import VersionEditor from './VersionEditor.vue'

defineOptions({ name: 'Version' })

const listRef = ref()
const pending = ref(false)
const editingVersion = ref(null)

const columns = {
  versionName: '版本名称',
  updateContent: '更新说明',
  publishedTime: '发布时间',
  sort: '排序值',
  createUsername: '创建用户',
  createTime: '创建时间',
  updateUsername: '更新用户',
  updateTime: '更新时间'
}

const tools = useTableTools('version', columns)

async function openEditor(row) {
  if (pending.value) return
  if (!row) {
    editingVersion.value = { versionName: '', updateContent: '', sort: 99999, published: false }
    return
  }
  pending.value = true
  try {
    const { versionName, updateContent, sort, version, publishedTime } = await versionDetail(row.id)
    editingVersion.value = { id: row.id, versionName, updateContent, sort, version, published: Boolean(publishedTime) }
  } catch (error) {
    MusesMessage.error(error?.message || '加载版本详情失败')
  } finally {
    pending.value = false
  }
}

function onSaved() {
  editingVersion.value = null
  listRef.value.load()
}

async function removeVersion(row) {
  if (pending.value || !row || row.publishedTime) return
  pending.value = true
  try {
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
