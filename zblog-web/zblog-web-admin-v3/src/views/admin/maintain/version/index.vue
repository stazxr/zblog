<template>
  <muses-list :tools="tools" ref="list" :query="versions">
    <template #filters="{ filters }">
      <muses-search-form-item
        ><el-input v-model="filters.versionName" placeholder="版本名称" clearable
      /></muses-search-form-item>
      <muses-search-form-item
        ><el-input v-model="filters.updateContent" placeholder="版本描述" clearable
      /></muses-search-form-item>
    </template>
    <template #actions="{ row }">
      <el-button v-if="can('VERSA001')" :disabled="busy" @click="edit()" type="primary" :icon="btnPlus">新增</el-button>
      <el-button v-if="can('VERSU001')" :disabled="!row || busy" @click="edit(row)" plain :icon="btnEdit"
        >编辑</el-button
      >
      <el-button
        v-if="can('VERSD001')"
        :disabled="!row || busy"
        @click="submit(row)"
        type="danger"
        plain
        :icon="btnDelete"
        >删除</el-button
      >
    </template>
    <el-table-column
      :width="tools.widths[label]"
      v-for="(label, key) in tools.visible(columns)"
      :key="key"
      :prop="key"
      :label="label"
      :min-width="key === 'updateContent' ? 260 : key.endsWith('Time') ? 160 : 100"
      show-overflow-tooltip
    />
  </muses-list>
  <muses-dialog
    v-if="visible"
    editing
    :busy="busy"
    :title="form.id == null ? '新增版本' : '编辑版本'"
    :width="560"
    @close="visible = false"
  >
    <muses-form ref="editor" :model="form">
      <el-form-item
        label="版本名称"
        prop="versionName"
        :rules="{ required: true, whitespace: true, message: '请输入版本名称' }"
      >
        <el-input v-model.trim="form.versionName" maxlength="30" show-word-limit />
      </el-form-item>
      <el-form-item label="排序" prop="sort" :rules="{ required: true, message: '请填写排序' }"
        ><el-input-number v-model="form.sort" :min="1" :max="99999" step-strictly
      /></el-form-item>
      <el-form-item
        label="修订内容"
        prop="updateContent"
        :rules="{ required: true, whitespace: true, message: '请输入修订内容' }"
        ><el-input v-model="form.updateContent" type="textarea" :rows="6" maxlength="2000" show-word-limit
      /></el-form-item>
    </muses-form>
    <template #footer>
      <el-button :disabled="busy" @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="busy" @click="submit()">保存</el-button>
    </template>
  </muses-dialog>
</template>
<script setup>
import { Plus as btnPlus, Edit as btnEdit, Delete as btnDelete } from '@element-plus/icons-vue'
import MusesForm from '@/plugins/muses/components/form'
import { useTableTools } from '@/plugins/muses/components/table-toolbar'
import { ref } from 'vue'
import { ElFormItem, ElButton, ElInput, ElInputNumber, ElTableColumn } from 'element-plus'
import { versions, versionDetail, saveVersion, deleteVersion } from '@/services/maintain'
import { MusesMessage as message } from '@/plugins/muses/message'
import { usePermission } from '@/utils/usePermission'
defineOptions({ name: 'VersionManagement' })
const can = usePermission()
const list = ref()
const busy = ref(false)
const visible = ref(false)
const form = ref({})
const columns = {
  versionName: '版本名称',
  updateContent: '版本描述',
  sort: '排序',
  createUsername: '创建用户',
  createTime: '创建时间',
  updateUsername: '更新用户',
  updateTime: '更新时间'
}
const editor = ref()
async function edit(row) {
  busy.value = true
  try {
    const data = row ? await versionDetail(row.id) : { id: null, versionName: '', updateContent: '', sort: 99999 }
    form.value = {
      id: row?.id ?? null,
      versionName: data.versionName,
      updateContent: data.updateContent,
      sort: data.sort
    }
    visible.value = true
  } catch (e) {
    message.error(e.message)
  } finally {
    busy.value = false
  }
}
async function submit(row) {
  if (busy.value) return
  if (!row && !(await editor.value.validate())) return
  busy.value = true
  try {
    if (row) {
      await message.confirmDelete('永久删除版本「' + row.versionName + '」？', '删除版本')
      await deleteVersion(row.id)
    } else {
      const data = form.value
      if (!data.versionName?.trim() || !data.updateContent?.trim() || !data.sort)
        return message.warning('请填写版本名称、排序和修订内容')
      await saveVersion(data)
      visible.value = false
    }
    message.success(row ? '版本已删除' : '版本已保存')
    await list.value.load()
  } catch (e) {
    if (e instanceof Error) message.error(e.message)
  } finally {
    busy.value = false
  }
}

const tools = useTableTools('maintain-version', columns)
</script>
<style scoped>
label {
  display: block;
  margin: 12px 0;
  line-height: 32px;
}
</style>
